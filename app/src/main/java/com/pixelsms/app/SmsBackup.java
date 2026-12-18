package com.pixelsms.app;

import android.content.ContentResolver;
import android.content.ContentProviderOperation;
import android.content.ContentValues;
import android.net.Uri;
import android.provider.Telephony.Sms;
import android.util.JsonWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Arrays;
import javax.crypto.Cipher;
import javax.crypto.CipherOutputStream;
import org.json.JSONArray;
import org.json.JSONObject;

final class SmsBackup {
    private static final String[] COLUMNS = {"address", "body", "date", "type", "read"};
    private static final int MAX_BYTES = 64 * 1024 * 1024;
    private static final String FORMAT = "pixel-sms-backup";

    private record Message(String address, String body, long date, int type) {}
    private record Entry(Message message, boolean read) {}

    static int exportSms(ContentResolver resolver, Uri destination) throws IOException {
        return exportSms(resolver, destination, null);
    }

    static int exportSms(ContentResolver resolver, Uri destination, char[] passphrase) throws IOException {
        byte[] header = passphrase == null ? null : BackupEncryption.newHeader();
        Cipher cipher = passphrase == null ? null : cipher(Cipher.ENCRYPT_MODE, passphrase, header);
        try (var rows = resolver.query(Sms.CONTENT_URI, COLUMNS, "type IN (1,2)", null, "_id ASC");
             OutputStream stream = resolver.openOutputStream(destination, "wt")) {
            if (rows == null || stream == null) throw new IOException("SMS or destination unavailable");
            if (header != null) stream.write(header);
            OutputStream payload = cipher == null ? stream : new CipherOutputStream(stream, cipher);
            try (JsonWriter writer = new JsonWriter(new OutputStreamWriter(payload, StandardCharsets.UTF_8))) {
                writer.beginObject().name("format").value(FORMAT).name("version").value(1).name("messages").beginArray();
                int count = 0;
                while (rows.moveToNext()) {
                    String address = rows.getString(0);
                    String body = rows.getString(1);
                    if (address == null || address.isBlank() || body == null) continue;
                    writer.beginObject().name("address").value(address).name("body").value(body)
                        .name("date").value(rows.getLong(2)).name("type").value(rows.getInt(3))
                        .name("read").value(rows.getInt(4) != 0).endObject();
                    count++;
                }
                writer.endArray().endObject();
                return count;
            }
        }
    }

    static synchronized int restoreSms(ContentResolver resolver, Uri source) throws IOException, org.json.JSONException {
        return restoreSms(resolver, source, null);
    }

    static synchronized int restoreSms(ContentResolver resolver, Uri source, char[] passphrase)
            throws IOException, org.json.JSONException {
        List<Entry> entries = new ArrayList<>();
        try (InputStream stream = resolver.openInputStream(source)) {
            if (stream == null) throw new IOException("Backup unavailable");
            byte[] bytes = MainActivity.readFile(stream, MAX_BYTES + BackupEncryption.HEADER_BYTES + BackupEncryption.TAG_BYTES);
            if (BackupEncryption.isEncrypted(bytes)) {
                if (passphrase == null) throw new IOException("Passphrase required");
                int offset = BackupEncryption.HEADER_BYTES;
                if (bytes.length < offset + BackupEncryption.TAG_BYTES) throw new IOException("Truncated backup");
                Cipher cipher = cipher(Cipher.DECRYPT_MODE, passphrase, Arrays.copyOf(bytes, offset));
                try {
                    bytes = cipher.doFinal(bytes, offset, bytes.length - offset);
                } catch (java.security.GeneralSecurityException invalid) {
                    throw new IOException("Wrong passphrase or damaged backup", invalid);
                }
            } else if (passphrase != null) {
                throw new IOException("Expected an encrypted backup");
            }
            if (bytes.length > MAX_BYTES) throw new IOException("Backup exceeds size limit");
            JSONObject backup;
            try {
                backup = new JSONObject(new String(bytes, StandardCharsets.UTF_8));
            } finally {
                Arrays.fill(bytes, (byte) 0);
            }
            if (!FORMAT.equals(backup.getString("format")) || backup.getInt("version") != 1) {
                throw new IOException("Unsupported backup format");
            }
            JSONArray messages = backup.getJSONArray("messages");
            for (int i = 0; i < messages.length(); i++) {
                JSONObject row = messages.getJSONObject(i);
                Message message = new Message(row.getString("address"), row.getString("body"),
                    row.getLong("date"), row.getInt("type"));
                if (message.address().isBlank() || message.date() < 0 ||
                    (message.type() != Sms.MESSAGE_TYPE_INBOX && message.type() != Sms.MESSAGE_TYPE_SENT)) {
                    throw new IOException("Invalid SMS entry");
                }
                entries.add(new Entry(message, row.getBoolean("read")));
            }
        }
        Map<Message, Integer> existing = new HashMap<>();
        try (var rows = resolver.query(Sms.CONTENT_URI, COLUMNS, "type IN (1,2)", null, null)) {
            if (rows == null) throw new IOException("SMS history unavailable");
            while (rows.moveToNext()) {
                Message key = new Message(rows.getString(0), rows.getString(1), rows.getLong(2), rows.getInt(3));
                existing.merge(key, 1, Integer::sum);
            }
        }
        int restored = 0;
        var pending = new ArrayList<ContentProviderOperation>();
        for (Entry entry : entries) {
            Message message = entry.message();
            int copies = existing.getOrDefault(message, 0);
            if (copies > 0) {
                existing.put(message, copies - 1);
                continue;
            }
            ContentValues values = new ContentValues();
            values.put("address", message.address());
            values.put("body", message.body());
            values.put("date", message.date());
            values.put("type", message.type());
            values.put("read", entry.read() ? 1 : 0);
            values.put("seen", 1);
            pending.add(ContentProviderOperation.newInsert(Sms.CONTENT_URI).withValues(values).build());
            if (pending.size() == 100) {
                restored += insertBatch(resolver, pending);
                pending.clear();
            }
        }
        return restored + insertBatch(resolver, pending);
    }

    private static int insertBatch(ContentResolver resolver, ArrayList<ContentProviderOperation> operations)
            throws IOException {
        if (operations.isEmpty()) return 0;
        try {
            var results = resolver.applyBatch(Sms.CONTENT_URI.getAuthority(), operations);
            if (results.length != operations.size()) throw new IOException("Incomplete SMS restore batch");
            for (var result : results) {
                if (result.uri == null) throw new IOException("SMS insert failed");
            }
            return results.length;
        } catch (android.os.RemoteException | android.content.OperationApplicationException failed) {
            throw new IOException("SMS restore batch failed", failed);
        }
    }
    private static Cipher cipher(int mode, char[] passphrase, byte[] header) throws IOException {
        try {
            return BackupEncryption.cipher(mode, passphrase, header);
        } catch (java.security.GeneralSecurityException unavailable) {
            throw new IOException("Backup encryption unavailable", unavailable);
        }
    }

}
