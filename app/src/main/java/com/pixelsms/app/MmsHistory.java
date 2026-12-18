package com.pixelsms.app;

import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.ContentValues;
import android.net.Uri;
import android.provider.Telephony;
import com.android.messaging.mmslib.pdu.EncodedStringValue;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

final class MmsHistory {
    record Entry(String thread, String address, String body, long date, long id, boolean outgoing,
                 boolean unread, boolean pendingDownload, JSONArray media) {}

    static List<Entry> read(ContentResolver resolver, java.util.function.BooleanSupplier cancelled) {
        return read(resolver, cancelled, null, 4_000);
    }

    static List<Entry> read(ContentResolver resolver, java.util.function.BooleanSupplier cancelled,
                            String thread, int limit) {
        var result = new ArrayList<Entry>();
        String selection = "((msg_box=1 AND m_type IN (130,132)) OR (msg_box=2 AND m_type=128))";
        if (thread != null) selection += " AND thread_id=?";
        try (var rows = resolver.query(Telephony.Mms.CONTENT_URI,
            new String[]{"_id", "thread_id", "date", "msg_box", "read", "sub", "sub_cs", "m_type"},
            selection, thread == null ? null : new String[]{thread}, "date DESC")) {
            if (rows == null) return null;
            int count = 0;
            while (count++ < limit && rows.moveToNext()) {
                if (cancelled.getAsBoolean()) return null;
                long id = rows.getLong(0);
                boolean sent = rows.getInt(3) == 2;
                Uri base = ContentUris.withAppendedId(Telephony.Mms.CONTENT_URI, id);
                var peers = new ArrayList<String>();
                try (var addresses = resolver.query(Uri.withAppendedPath(base, "addr"), new String[]{"address"},
                    "type=?", new String[]{sent ? "151" : "137"}, null)) {
                    while (addresses != null && addresses.moveToNext()) {
                        String address = addresses.getString(0);
                        if (address != null && !address.isBlank() && !address.equals("insert-address-token")) peers.add(address);
                    }
                }
                if (peers.isEmpty()) continue;
                var body = new StringBuilder();
                String subject = rows.getString(5);
                if (subject != null && !subject.isBlank()) {
                    int charset = rows.getInt(6);
                    body.append(charset == 0 ? subject :
                        new EncodedStringValue(charset, subject.getBytes(StandardCharsets.ISO_8859_1)).getString());
                }
                JSONArray media = new JSONArray();
                try (var parts = resolver.query(Uri.withAppendedPath(base, "part"), new String[]{"_id", "ct", "text"},
                    null, null, "seq ASC")) {
                    while (parts != null && parts.moveToNext()) {
                        String type = parts.getString(1);
                        if ("text/plain".equals(type) || "text/html".equals(type)) {
                            String text = parts.getString(2);
                            if (text != null && !text.isBlank()) {
                                if (body.length() != 0) body.append('\n');
                                body.append("text/html".equals(type) ? android.text.Html.fromHtml(text,
                                    android.text.Html.FROM_HTML_MODE_COMPACT).toString().strip() : text);
                            }
                        } else if (type != null && (type.startsWith("image/") || type.startsWith("video/") || type.startsWith("audio/"))) {
                            media.put(new JSONObject().put("uri", "content://mms/part/" + parts.getLong(0)).put("type", type));
                        }
                    }
                }
                boolean pending = rows.getInt(7) == 130;
                String text = pending ? "MMS ready to download" : body.length() == 0 ? "Multimedia message" : body.toString();
                result.add(new Entry(rows.getString(1), String.join(", ", peers), text, rows.getLong(2) * 1000, id,
                    sent, !sent && rows.getInt(4) == 0, pending, media));
            }
        } catch (RuntimeException | org.json.JSONException error) {
            android.util.Log.w("PixelMms", "Could not read carrier MMS history", error);
            return null;
        }
        return result;
    }

    static void markRead(ContentResolver resolver, String thread, long through) {
        ContentValues values = new ContentValues();
        values.put("read", 1);
        values.put("seen", 1);
        resolver.update(Telephony.Mms.Inbox.CONTENT_URI, values, "thread_id=? AND date<=? AND read=0",
            new String[]{thread, Long.toString(through / 1000)});
    }
}
