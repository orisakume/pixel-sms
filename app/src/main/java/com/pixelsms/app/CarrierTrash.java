package com.pixelsms.app;

import android.content.ContentResolver;
import android.content.ContentUris;
import android.provider.Telephony;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONObject;

final class CarrierTrash {
    private static final long DISCARDED = Long.MAX_VALUE;
    static final long RETENTION = 30L * 24 * 60 * 60 * 1000;

    record Purge(String thread, long id, long cutoff, long mmsThroughId) {
        boolean valid() {
            return thread.matches("[0-9]+") && id != Long.MIN_VALUE &&
                (id != 0 || (cutoff > 0 && cutoff != Long.MAX_VALUE));
        }

        void delete(ContentResolver resolver) {
            if (id > 0) {
                resolver.delete(ContentUris.withAppendedId(Telephony.Sms.CONTENT_URI, id),
                    "thread_id=?", new String[]{thread});
            } else if (id < 0) {
                resolver.delete(ContentUris.withAppendedId(Telephony.Mms.CONTENT_URI, -id),
                    "thread_id=?", new String[]{thread});
            } else {
                resolver.delete(Telephony.Sms.CONTENT_URI, "thread_id=? AND date<=?",
                    new String[]{thread, Long.toString(cutoff)});
                String seconds = Long.toString(cutoff / 1000);
                resolver.delete(Telephony.Mms.CONTENT_URI, "thread_id=? AND (date<? OR (date=? AND _id<=?))",
                    new String[]{thread, seconds, seconds, Long.toString(mmsThroughId)});
            }
        }
    }

    static List<Purge> pending(JSONObject deviceState, long now) {
        var requests = new ArrayList<Purge>();
        for (var keys = deviceState.keys(); keys.hasNext();) {
            String thread = keys.next();
            JSONObject flags = deviceState.optJSONObject(thread);
            if (flags == null) continue;
            long deletedAt = flags.optLong("deletedAt");
            long through = flags.optLong("purgeThrough");
            if (deletedAt > 0 && deletedAt != DISCARDED && now - deletedAt >= CarrierTrash.RETENTION) {
                through = Math.max(through, deletedAt);
            }
            var whole = new Purge(thread, 0, through, flags.optLong("deletedMmsThroughId"));
            if (whole.valid()) requests.add(whole);
            JSONObject removed = flags.optJSONObject("messages");
            if (removed == null) continue;
            JSONObject requested = flags.optJSONObject("purgeMessages");
            for (var ids = removed.keys(); ids.hasNext();) {
                String id = ids.next();
                long stamp = removed.optLong(id);
                if (stamp <= 0 || !(requested != null && requested.optBoolean(id)) &&
                    (stamp == DISCARDED || now - stamp < CarrierTrash.RETENTION)) continue;
                try {
                    var message = new Purge(thread, Long.parseLong(id), stamp, 0);
                    if (message.id() != 0 && message.valid()) requests.add(message);
                } catch (NumberFormatException ignored) {}
            }
        }
        return requests;
    }

    static void finish(JSONObject deviceState, Purge request) {
        JSONObject flags = deviceState.optJSONObject(request.thread());
        if (flags == null) return;
        if (request.id() == 0) {
            if (flags.optLong("purgeThrough") == request.cutoff()) {
                flags.remove("purgeThrough");
                if (flags.optLong("deletedAt") == DISCARDED) flags.remove("deletedAt");
            } else if (flags.optLong("deletedAt") == request.cutoff()) {
                flags.remove("deletedAt");
            }
            return;
        }
        String id = Long.toString(request.id());
        JSONObject removed = flags.optJSONObject("messages");
        if (removed != null && removed.optLong(id) == request.cutoff()) {
            removed.remove(id);
            JSONObject pending = flags.optJSONObject("purgeMessages");
            if (pending != null) pending.remove(id);
            JSONObject kept = flags.optJSONObject("keptOtps");
            if (kept != null) kept.remove(id);
        }
    }

    private CarrierTrash() {}
}
