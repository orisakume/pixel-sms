package com.pixelsms.app;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Arrays;
import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

final class BackupEncryption {
    // The format version fixes the KDF and its cost. Header bytes are authenticated.
    private static final byte[] MAGIC = {'P', 'X', 'S', 'M', 'S', 1};
    private static final int SALT_BYTES = 16;
    private static final int NONCE_BYTES = 12;
    static final int HEADER_BYTES = MAGIC.length + SALT_BYTES + NONCE_BYTES;
    static final int TAG_BYTES = 16;

    static byte[] newHeader() {
        byte[] header = new byte[HEADER_BYTES];
        new SecureRandom().nextBytes(header);
        System.arraycopy(MAGIC, 0, header, 0, MAGIC.length);
        return header;
    }

    static boolean isEncrypted(byte[] bytes) {
        return bytes.length >= MAGIC.length &&
            Arrays.equals(bytes, 0, MAGIC.length, MAGIC, 0, MAGIC.length);
    }

    static Cipher cipher(int mode, char[] passphrase, byte[] header)
            throws GeneralSecurityException, IOException {
        if (header.length != HEADER_BYTES || !isEncrypted(header) || passphrase.length == 0) {
            throw new IOException("Invalid encrypted backup header or passphrase");
        }
        PBEKeySpec spec = new PBEKeySpec(passphrase,
            Arrays.copyOfRange(header, MAGIC.length, MAGIC.length + SALT_BYTES), 600_000, 256);
        byte[] key = null;
        try {
            key = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(mode, new SecretKeySpec(key, "AES"),
                new GCMParameterSpec(TAG_BYTES * 8, header, MAGIC.length + SALT_BYTES, NONCE_BYTES));
            cipher.updateAAD(header);
            return cipher;
        } finally {
            spec.clearPassword();
            if (key != null) Arrays.fill(key, (byte) 0);
        }
    }
}
