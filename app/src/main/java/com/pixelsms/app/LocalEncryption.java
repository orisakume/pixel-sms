package com.pixelsms.app;

import android.content.SharedPreferences;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.util.Arrays;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

final class LocalEncryption {
    private static final String ALIAS = "pixel_sms_local_v1";
    private static final String PREFIX = "encrypted:v1:";
    private static final int NONCE_LENGTH = 12;
    private static SecretKey key;

    static boolean isEncrypted(String value) {
        return value.startsWith(PREFIX);
    }

    static String readState(SharedPreferences prefs, String name, String fallback) {
        String raw = prefs.getString(name, null);
        if (raw == null) return fallback;
        if (isEncrypted(raw)) return open("pixel:" + name, raw);
        writeState(prefs, name, raw);
        return raw;
    }

    static boolean writeState(SharedPreferences prefs, String name, String value) {
        try {
            prefs.edit().putString(name, seal("pixel:" + name, value)).apply();
            return true;
        } catch (IllegalStateException unavailable) {
            return false;
        }
    }

    static String seal(String scope, String value) {
        try {
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, key(true));
            cipher.updateAAD(scope.getBytes(StandardCharsets.UTF_8));
            byte[] iv = cipher.getIV();
            if (iv.length != NONCE_LENGTH) throw new IllegalStateException("Unexpected nonce size");
            byte[] plaintext = value.getBytes(StandardCharsets.UTF_8);
            byte[] ciphertext;
            try {
                ciphertext = cipher.doFinal(plaintext);
            } finally {
                Arrays.fill(plaintext, (byte) 0);
            }
            byte[] packet = Arrays.copyOf(iv, iv.length + ciphertext.length);
            System.arraycopy(ciphertext, 0, packet, iv.length, ciphertext.length);
            return PREFIX + Base64.encodeToString(packet, Base64.NO_WRAP);
        } catch (Exception error) {
            throw new IllegalStateException("Local encryption unavailable", error);
        }
    }

    static String open(String scope, String value) {
        if (!isEncrypted(value)) return value;
        try {
            byte[] packet = Base64.decode(value.substring(PREFIX.length()), Base64.NO_WRAP);
            if (packet.length < NONCE_LENGTH + 16) throw new IllegalArgumentException("Incomplete record");
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, key(false), new GCMParameterSpec(128, packet, 0, NONCE_LENGTH));
            cipher.updateAAD(scope.getBytes(StandardCharsets.UTF_8));
            byte[] plaintext = cipher.doFinal(packet, NONCE_LENGTH, packet.length - NONCE_LENGTH);
            try {
                return new String(plaintext, StandardCharsets.UTF_8);
            } finally {
                Arrays.fill(plaintext, (byte) 0);
            }
        } catch (Exception error) {
            throw new IllegalStateException("Encrypted local data is unavailable", error);
        }
    }

    private static synchronized SecretKey key(boolean create) throws Exception {
        if (key != null) return key;
        KeyStore store = KeyStore.getInstance("AndroidKeyStore");
        store.load(null);
        if (store.getKey(ALIAS, null) instanceof SecretKey existing) {
            key = existing;
        } else if (create) {
            KeyGenerator generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
            generator.init(new KeyGenParameterSpec.Builder(ALIAS,
                KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                .setKeySize(256).setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build());
            key = generator.generateKey();
        } else {
            throw new IllegalStateException("Local encryption key missing");
        }
        return key;
    }
}
