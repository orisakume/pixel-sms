package com.pixelsms.app;

import android.app.job.JobInfo;
import android.app.job.JobParameters;
import android.app.job.JobScheduler;
import android.app.job.JobService;
import android.content.ComponentName;
import android.content.Context;
import android.os.Handler;
import android.provider.Telephony;
import android.util.Log;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import org.json.JSONException;
import org.json.JSONObject;

public final class CarrierMaintenance extends JobService {
    private static final int JOB_ID = 7642;
    private static final long HOUR = 3_600_000L;
    private static final AtomicInteger openActivities = new AtomicInteger();
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private volatile JobParameters current;
    private record Code(String thread, long smsId) {}

    static void opened() { openActivities.incrementAndGet(); }
    static void closed() { openActivities.decrementAndGet(); }

    static void schedule(Context context) {
        JobScheduler scheduler = context.getSystemService(JobScheduler.class);
        if (scheduler == null || scheduler.getPendingJob(JOB_ID) != null) return;
        scheduler.schedule(new JobInfo.Builder(JOB_ID, new ComponentName(context, CarrierMaintenance.class))
            .setPeriodic(HOUR).setPersisted(true).build());
    }

    @Override public boolean onStartJob(JobParameters params) {
        if (openActivities.get() > 0 || !NativeMms.isDefault(this)) return false;
        var prefs = getSharedPreferences("pixel", MODE_PRIVATE);
        JSONObject snapshot;
        try {
            snapshot = state(LocalEncryption.readState(prefs, "deviceSmsState", "{}"));
        } catch (IllegalStateException unavailable) {
            new Handler(getMainLooper()).post(() -> jobFinished(params, true));
            return true;
        }
        current = params;
        boolean auto = prefs.getBoolean("otpCleanup", false);
        long now = System.currentTimeMillis();
        worker.execute(() -> {
            var completed = new ArrayList<CarrierTrash.Purge>();
            for (CarrierTrash.Purge purge : CarrierTrash.pending(snapshot, now)) {
                if (current != params || openActivities.get() > 0 || !NativeMms.isDefault(this)) break;
                try {
                    purge.delete(getContentResolver());
                    completed.add(purge);
                } catch (RuntimeException error) {
                    Log.w("PixelSms", "Scheduled carrier purge failed", error);
                }
            }
            List<Code> codes = auto && current == params && openActivities.get() == 0
                ? cleanupCodes(now) : List.of();
            new Handler(getMainLooper()).post(() -> {
                if (current != params) return;
                current = null;
                if (openActivities.get() == 0 && NativeMms.isDefault(this)) {
                    JSONObject latest;
                    try {
                        latest = state(LocalEncryption.readState(prefs, "deviceSmsState", "{}"));
                    } catch (IllegalStateException unavailable) {
                        jobFinished(params, true);
                        return;
                    }
                    for (CarrierTrash.Purge item : completed) CarrierTrash.finish(latest, item);
                    boolean mayArchive = prefs.getBoolean("otpCleanup", false);
                    if (mayArchive) for (Code code : codes) archive(latest, code, now);
                    if (!completed.isEmpty() || mayArchive && !codes.isEmpty()) {
                        if (!LocalEncryption.writeState(prefs, "deviceSmsState", latest.toString())) {
                            jobFinished(params, true);
                            return;
                        }
                    }
                }
                jobFinished(params, false);
            });
        });
        return true;
    }

    private List<Code> cleanupCodes(long now) {
        var result = new ArrayList<Code>();
        try (var rows = getContentResolver().query(Telephony.Sms.Inbox.CONTENT_URI,
            new String[]{"thread_id", "_id", "body"}, "date<=?",
            new String[]{Long.toString(now - 24 * HOUR)}, "date DESC")) {
            int checked = 0;
            while (rows != null && checked++ < 4_000 && rows.moveToNext()) {
                if (!OtpCodes.findForExpiry(rows.getString(2)).isEmpty()) result.add(new Code(rows.getString(0), rows.getLong(1)));
            }
        } catch (RuntimeException error) {
            Log.w("PixelSms", "Scheduled OTP cleanup could not read SMS", error);
        }
        DeliveryCodes deliveries = new DeliveryCodes();
        try (var rows = getContentResolver().query(Telephony.Sms.Inbox.CONTENT_URI,
            new String[]{"thread_id", "_id", "body", "address", "date"},
            "(body LIKE ? OR body LIKE ? OR body LIKE ?) AND date<=?",
            new String[]{"%DAC%", "%delivery%", "%delivered%", Long.toString(now)},
            "date DESC")) {
            int checked = 0;
            while (rows != null && checked++ < 4_000 && rows.moveToNext()) {
                String thread = rows.getString(0);
                String body = rows.getString(2);
                String sender = rows.getString(3);
                long date = rows.getLong(4);
                if (deliveries.wasDelivered(thread, sender, body, date)) {
                    result.add(new Code(thread, rows.getLong(1)));
                } else {
                    deliveries.recordConfirmation(thread, sender, body, date);
                }
            }
        } catch (RuntimeException error) {
            Log.w("PixelSms", "Scheduled delivery code cleanup could not read SMS", error);
        }
        return result;
    }

    private static void archive(JSONObject state, Code code, long now) {
        if (code.thread() == null || !code.thread().matches("[0-9]+") || code.smsId() <= 0) return;
        String id = Long.toString(code.smsId());
        try {
            JSONObject flags = state.optJSONObject(code.thread());
            if (flags == null) {
                flags = new JSONObject();
                state.put(code.thread(), flags);
            }
            JSONObject kept = flags.optJSONObject("keptOtps");
            if (flags.optLong("deletedAt") > 0 || kept != null && kept.optBoolean(id)) return;
            JSONObject messages = flags.optJSONObject("messages");
            if (messages == null) {
                messages = new JSONObject();
                flags.put("messages", messages);
            }
            if (!messages.has(id)) messages.put(id, now);
        } catch (JSONException error) {
            Log.w("PixelSms", "Could not record scheduled OTP cleanup", error);
        }
    }

    private static JSONObject state(String json) {
        try { return new JSONObject(json); }
        catch (JSONException invalid) { return new JSONObject(); }
    }

    @Override public boolean onStopJob(JobParameters params) {
        if (current == params) current = null;
        return true;
    }

    @Override public void onDestroy() {
        worker.shutdownNow();
        super.onDestroy();
    }
}
