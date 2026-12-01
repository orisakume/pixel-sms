package com.pixelsms.app;

import android.app.Activity;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.provider.Telephony;
import android.telephony.SmsManager;
import android.util.Log;
import android.widget.Toast;
import com.android.messaging.mmslib.pdu.*;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Executors;

public class NativeMms extends BroadcastReceiver {
    private static final String TAG = "PixelMms";
    private static final int MAX_PDU = 16 * 1024 * 1024;
    private static final java.util.concurrent.Executor WORKER = Executors.newSingleThreadExecutor();

    static boolean isDefault(Context context) {
        android.app.role.RoleManager roles = context.getSystemService(android.app.role.RoleManager.class);
        return roles != null && roles.isRoleAvailable(android.app.role.RoleManager.ROLE_SMS) &&
            roles.isRoleHeld(android.app.role.RoleManager.ROLE_SMS);
    }

    static void send(Context context, String token, String number, String caption, File photo, int subscription) {
        Context app = context.getApplicationContext();
        WORKER.execute(() -> {
            try {
                SmsManager manager = NativeSms.manager(app, subscription);
                var config = manager.getCarrierConfigValues();
                int limit = config == null ? 300_000 : config.getInt(SmsManager.MMS_CONFIG_MAX_MESSAGE_SIZE, 300_000);
                if (limit <= 0) limit = 300_000;
                SendReq request = new SendReq();
                request.setTo(new EncodedStringValue[]{new EncodedStringValue(number)});
                request.setDate(System.currentTimeMillis() / 1000);
                request.setContentType(bytes("application/vnd.wap.multipart.mixed"));
                PduBody body = new PduBody();
                if (!caption.isEmpty()) body.addPart(part("text/plain", "caption.txt", bytes(caption)));
                body.addPart(part("image/jpeg", "photo.jpg", jpeg(photo, limit - bytes(caption).length - 2048)));
                request.setBody(body);
                byte[] pdu = new PduComposer(app, request).make();
                if (pdu == null || pdu.length > limit) throw new IOException("Carrier size limit");
                Files.write(MmsPduProvider.file(app, token).toPath(), pdu);
                manager.sendMultimediaMessage(app, MmsPduProvider.uri(app, token), null, null,
                    callback(app, "send", token, subscription));
            } catch (Exception error) {
                MmsPduProvider.file(app, token).delete();
                finishSend(app, token, false);
            }
        });
    }

    private static PduPart part(String type, String name, byte[] data) {
        PduPart part = new PduPart();
        part.setContentType(bytes(type));
        part.setName(bytes(name));
        part.setContentLocation(bytes(name));
        part.setContentId(bytes(name));
        if ("text/plain".equals(type)) part.setCharset(CharacterSets.UTF_8);
        part.setData(data);
        return part;
    }

    private static byte[] jpeg(File photo, int budget) throws IOException {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(photo.getPath(), options);
        options.inSampleSize = 1;
        while (Math.max(options.outWidth, options.outHeight) / options.inSampleSize > 1280) options.inSampleSize *= 2;
        options.inJustDecodeBounds = false;
        Bitmap current = BitmapFactory.decodeFile(photo.getPath(), options);
        if (current == null) throw new IOException("Cannot decode photo");
        try {
            while (true) {
                for (int quality : new int[]{86, 68, 48}) {
                    ByteArrayOutputStream output = new ByteArrayOutputStream();
                    if (current.compress(Bitmap.CompressFormat.JPEG, quality, output) && output.size() <= budget) {
                        return output.toByteArray();
                    }
                }
                if (Math.max(current.getWidth(), current.getHeight()) <= 160) throw new IOException("Carrier size limit");
                Bitmap scaled = Bitmap.createScaledBitmap(current, Math.max(1, current.getWidth() * 3 / 4),
                    Math.max(1, current.getHeight() * 3 / 4), true);
                current.recycle();
                current = scaled;
            }
        } finally {
            current.recycle();
        }
    }

    @Override public void onReceive(Context context, Intent intent) {
        int result = getResultCode();
        PendingResult pending = goAsync();
        WORKER.execute(() -> {
            try {
                if (Telephony.Sms.Intents.WAP_PUSH_DELIVER_ACTION.equals(intent.getAction())) receivePush(context, intent);
                else complete(context, intent, result == Activity.RESULT_OK);
            } catch (Exception error) {
                Log.w(TAG, "Carrier MMS could not be processed", error);
            } finally {
                pending.finish();
            }
        });
    }

    private static void receivePush(Context context, Intent intent) throws Exception {
        byte[] data = intent.getByteArrayExtra("data");
        if (!isDefault(context) || data == null || data.length > MAX_PDU) return;
        if (!(parse(data) instanceof NotificationInd notice)) return;
        String location = string(notice.getContentLocation());
        String transaction = string(notice.getTransactionId());
        int sub = NativeSms.subscription(intent);
        SmsManager manager = NativeSms.manager(context, sub);
        var config = manager.getCarrierConfigValues();
        if (location.endsWith("=") && config != null && config.getBoolean(SmsManager.MMS_CONFIG_APPEND_TRANSACTION_ID)) {
            location += transaction;
        }
        if (!validLocation(location)) return;
        String sender = address(notice.getFrom());
        if (sender.isEmpty()) sender = "Unknown MMS sender";
        long noticeId;
        try (var rows = context.getContentResolver().query(Telephony.Mms.Inbox.CONTENT_URI,
            new String[]{"_id", "m_type"}, "ct_l=? AND sub_id=?", new String[]{location, Integer.toString(sub)}, null)) {
            if (rows != null && rows.moveToFirst()) {
                if (rows.getInt(1) != PduHeaders.MESSAGE_TYPE_NOTIFICATION_IND) return;
                noticeId = rows.getLong(0);
            } else {
                ContentValues values = new ContentValues();
                values.put("thread_id", Telephony.Threads.getOrCreateThreadId(context, sender));
                values.put("date", System.currentTimeMillis() / 1000);
                values.put("msg_box", 1);
                values.put("m_type", PduHeaders.MESSAGE_TYPE_NOTIFICATION_IND);
                values.put("sub_id", sub);
                values.put("tr_id", transaction);
                values.put("ct_l", location);
                values.put("read", 0);
                values.put("seen", 0);
                Uri stored = context.getContentResolver().insert(Telephony.Mms.Inbox.CONTENT_URI, values);
                if (stored == null) throw new IOException("MMS notice could not be saved");
                noticeId = android.content.ContentUris.parseId(stored);
                try {
                    addAddress(context, noticeUri(noticeId), sender, PduHeaders.FROM);
                } catch (IOException | RuntimeException error) {
                    context.getContentResolver().delete(stored, null, null);
                    throw error;
                }
            }
        }
        beginDownload(context, noticeId, sub, location, transaction, sender);
    }

    static void retry(Context context, long id, String sender) {
        if (!isDefault(context)) return;
        Context app = context.getApplicationContext();
        WORKER.execute(() -> {
            try (var rows = app.getContentResolver().query(noticeUri(id), new String[]{"sub_id", "ct_l", "tr_id", "m_type"},
                    null, null, null)) {
                if (rows == null || !rows.moveToFirst() || rows.getInt(3) != PduHeaders.MESSAGE_TYPE_NOTIFICATION_IND) return;
                beginDownload(app, id, rows.getInt(0), rows.getString(1), rows.getString(2), sender);
            } catch (Exception failure) {
                showToast(app, "MMS download is unavailable");
            }
        });
    }

    private static Uri noticeUri(long id) {
        return android.content.ContentUris.withAppendedId(Telephony.Mms.CONTENT_URI, id);
    }

    private static boolean validLocation(String location) {
        if (location == null) return false;
        Uri remote = Uri.parse(location);
        return remote.getHost() != null && ("http".equalsIgnoreCase(remote.getScheme()) ||
            "https".equalsIgnoreCase(remote.getScheme()));
    }

    private static void beginDownload(Context context, long noticeId, int sub, String location, String transaction,
                                      String sender) throws IOException {
        if (!validLocation(location)) throw new IOException("Invalid MMS location");
        var received = context.getSharedPreferences("pixel_mms_downloads", Context.MODE_PRIVATE);
        String key = sub + ":" + location;
        long previous = received.getLong(key, 0);
        if (previous > System.currentTimeMillis() - 10 * 60_000L) return;
        String token = UUID.randomUUID().toString();
        File file = MmsPduProvider.file(context, token);
        if (!file.createNewFile()) throw new IOException("Cannot create MMS download");
        Intent callback = resultIntent(context, "download", token, sub).putExtra("location", location)
            .putExtra("transaction", transaction).putExtra("sender", sender).putExtra("noticeId", noticeId);
        received.edit().putLong(key, System.currentTimeMillis()).apply();
        try {
            NativeSms.manager(context, sub).downloadMultimediaMessage(context, location, MmsPduProvider.uri(context, token), null, pending(context, callback));
        } catch (RuntimeException failure) {
            received.edit().remove(key).apply();
            file.delete();
            throw failure;
        }
    }

    private static void complete(Context context, Intent intent, boolean success) {
        String token = intent.getStringExtra("token");
        if (token == null || !token.matches("[a-f0-9-]{36}")) return;
        String action = intent.getAction();
        int sub = intent.getIntExtra("sub", -1);
        File file = MmsPduProvider.file(context, token);
        try {
            if ("send".equals(action) && success) {
                byte[] response = intent.getByteArrayExtra(SmsManager.EXTRA_MMS_DATA);
                if (response != null && response.length > 0) {
                    try {
                        success = parse(response) instanceof SendConf confirmation &&
                            confirmation.getResponseStatus() == PduHeaders.RESPONSE_STATUS_OK;
                    } catch (RuntimeException invalidResponse) {
                        success = false;
                    }
                }
            }
            if (!success) {
                if ("download".equals(action)) showToast(context, "MMS download failed. Open the conversation to retry.");
                return;
            }
            if ("ack".equals(action)) return;
            if ("download".equals(action) && isDefault(context)) {
                if (!(read(file) instanceof RetrieveConf message) ||
                    (message.getRetrieveStatus() != 0 && message.getRetrieveStatus() != PduHeaders.RETRIEVE_STATUS_OK)) {
                    throw new IOException("Invalid MMS download");
                }
                String sender = address(message.getFrom());
                if (sender.isEmpty()) sender = intent.getStringExtra("sender");
                if (sender == null || sender.isEmpty()) throw new IOException("Missing MMS sender");
                save(context, message, sender, sub, false, intent.getStringExtra("location"),
                    intent.getStringExtra("transaction"));
                long noticeId = intent.getLongExtra("noticeId", -1);
                if (noticeId >= 0) context.getContentResolver().delete(noticeUri(noticeId), "m_type=130", null);
                if (context.getSharedPreferences("pixel", Context.MODE_PRIVATE).getBoolean(SmsNotifications.ENABLED, false)) {
                    SmsNotifications.postMms(context, sender, System.currentTimeMillis());
                }
                acknowledge(context, intent.getStringExtra("transaction"), sub);
            } else if ("send".equals(action) && isDefault(context)) {
                if (!(read(file) instanceof SendReq message) || message.getTo() == null || message.getTo().length == 0) {
                    throw new IOException("Missing sent MMS");
                }
                save(context, message, address(message.getTo()[0]), sub, true, null, string(message.getTransactionId()));
            }
        } catch (Exception error) {
            if ("send".equals(action) && success) {
                showToast(context, "MMS sent, but it could not be saved to history");
            } else {
                Log.w(TAG, "Carrier MMS could not be saved", error);
            }
        } finally {
            file.delete();
            if ("send".equals(action)) finishSend(context, token, success);
            if ("download".equals(action)) context.getSharedPreferences("pixel_mms_downloads", Context.MODE_PRIVATE)
                .edit().remove(sub + ":" + intent.getStringExtra("location")).apply();
        }
    }

    private static void acknowledge(Context context, String transaction, int sub) throws Exception {
        if (transaction == null || transaction.isEmpty()) return;
        var response = new NotifyRespInd(PduHeaders.CURRENT_MMS_VERSION, bytes(transaction), PduHeaders.STATUS_RETRIEVED);
        response.setReportAllowed(PduHeaders.VALUE_NO);
        String token = UUID.randomUUID().toString();
        File file = MmsPduProvider.file(context, token);
        try {
            byte[] pdu = new PduComposer(context, response).make();
            if (pdu == null) return;
            Files.write(file.toPath(), pdu);
            NativeSms.manager(context, sub).sendMultimediaMessage(context, MmsPduProvider.uri(context, token), null,
                null, callback(context, "ack", token, sub));
        } catch (Exception error) {
            file.delete();
            throw error;
        }
    }

    private static void save(Context context, MultimediaMessagePdu message, String peer, int sub, boolean sent,
                             String location, String transaction) throws IOException {
        var resolver = context.getContentResolver();
        if (transaction != null && !transaction.isEmpty()) {
            try (var rows = resolver.query(sent ? Telephony.Mms.Sent.CONTENT_URI : Telephony.Mms.Inbox.CONTENT_URI,
                new String[]{"_id"}, "tr_id=? AND sub_id=? AND m_type<>130", new String[]{transaction, Integer.toString(sub)}, null)) {
                if (rows != null && rows.moveToFirst()) return;
            }
        }
        Set<String> recipients = new LinkedHashSet<>();
        recipients.add(peer);

        ContentValues values = new ContentValues();
        values.put("thread_id", Telephony.Threads.getOrCreateThreadId(context, recipients));
        values.put("date", System.currentTimeMillis() / 1000);
        values.put("msg_box", sent ? 2 : 1);
        values.put("m_type", message.getMessageType());
        values.put("v", message.getMmsVersion());
        values.put("sub_id", sub);
        values.put("read", sent ? 1 : 0);
        values.put("seen", sent ? 1 : 0);
        values.put("tr_id", transaction);
        values.put("ct_l", location);
        if (message.getSubject() != null) {
            values.put("sub", new String(message.getSubject().getTextString(), StandardCharsets.ISO_8859_1));
            values.put("sub_cs", message.getSubject().getCharacterSet());
        }
        if (message instanceof RetrieveConf downloaded) values.put("m_id", string(downloaded.getMessageId()));
        Uri stored = resolver.insert(sent ? Telephony.Mms.Sent.CONTENT_URI : Telephony.Mms.Inbox.CONTENT_URI, values);
        if (stored == null) throw new IOException("MMS insert failed");
        try {
            Uri base = android.content.ContentUris.withAppendedId(Telephony.Mms.CONTENT_URI, android.content.ContentUris.parseId(stored));
            addAddress(context, base, peer, sent ? PduHeaders.TO : PduHeaders.FROM);
            if (message.getBody() != null) {
                for (int index = 0; index < message.getBody().getPartsNum(); index++) {
                    PduPart part = message.getBody().getPart(index);
                    byte[] payload = part.getData();
                    String type = string(part.getContentType());
                    if (payload == null || type.isEmpty()) continue;
                    ContentValues data = new ContentValues();
                    data.put("ct", type);
                    data.put("chset", part.getCharset());
                    if (part.getName() != null) data.put("name", string(part.getName()));
                    if (part.getContentLocation() != null) data.put("cl", string(part.getContentLocation()));
                    if (part.getContentId() != null) data.put("cid", string(part.getContentId()));
                    boolean text = type.equals("text/plain") || type.equals("text/html") || type.equals("application/smil");
                    if (text) data.put("text", new EncodedStringValue(part.getCharset(), payload).getString());
                    Uri storedPart = resolver.insert(Uri.withAppendedPath(base, "part"), data);
                    if (storedPart == null) throw new IOException("MMS part insert failed");
                    if (!text) {
                        try (OutputStream output = resolver.openOutputStream(storedPart)) {
                            if (output == null) throw new IOException("MMS attachment storage unavailable");
                            output.write(payload);
                        }
                    }
                }
            }
        } catch (IOException | RuntimeException error) {
            resolver.delete(stored, null, null);
            throw error;
        }
    }

    private static void addAddress(Context context, Uri base, String address, int type) throws IOException {
        ContentValues values = new ContentValues();
        values.put("address", address);
        values.put("type", type);
        values.put("charset", CharacterSets.UTF_8);
        if (context.getContentResolver().insert(Uri.withAppendedPath(base, "addr"), values) == null) {
            throw new IOException("MMS address insert failed");
        }
    }

    private static GenericPdu read(File file) throws IOException {
        if (file.length() > MAX_PDU) throw new IOException("Carrier PDU is too large");
        return parse(Files.readAllBytes(file.toPath()));
    }

    private static GenericPdu parse(byte[] bytes) {
        GenericPdu parsed = null;
        try { parsed = new PduParser(bytes, true).parse(); } catch (RuntimeException ignored) {}
        return parsed != null ? parsed : new PduParser(bytes, false).parse();
    }

    private static PendingIntent callback(Context context, String action, String token, int sub) {
        return pending(context, resultIntent(context, action, token, sub));
    }

    private static PendingIntent pending(Context context, Intent callback) {
        int flags = PendingIntent.FLAG_ONE_SHOT;
        if ("send".equals(callback.getAction())) {
            if (android.os.Build.VERSION.SDK_INT >= 31) flags |= PendingIntent.FLAG_MUTABLE;
        } else flags |= PendingIntent.FLAG_IMMUTABLE;
        return PendingIntent.getBroadcast(context, 0, callback, flags);
    }

    private static Intent resultIntent(Context context, String action, String token, int sub) {
        return new Intent(context, MmsResultReceiver.class).setAction(action)
            .setData(Uri.parse("pixelsms://mms/" + token)).putExtra("token", token).putExtra("sub", sub);
    }

    private static void finishSend(Context context, String token, boolean success) {
        context.getSharedPreferences(NativeSms.RESULTS, Context.MODE_PRIVATE).edit()
            .putString(token, success ? "sent" : "failed").apply();
        if (!success) showToast(context, "MMS could not be sent. Check your carrier connection and try again.");
    }

    private static void showToast(Context context, String message) {
        new android.os.Handler(context.getMainLooper()).post(
            () -> Toast.makeText(context, message, Toast.LENGTH_LONG).show());
    }

    private static String address(EncodedStringValue value) {
        return value == null ? "" : value.getString().replaceFirst("(?i)/TYPE=[^/]+$", "");
    }

    private static byte[] bytes(String value) { return value.getBytes(StandardCharsets.UTF_8); }
    private static String string(byte[] value) { return value == null ? "" : new String(value, StandardCharsets.ISO_8859_1); }
}
