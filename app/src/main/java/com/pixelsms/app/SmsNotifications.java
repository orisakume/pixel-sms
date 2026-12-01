package com.pixelsms.app;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Person;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.ImageDecoder;
import android.graphics.drawable.Icon;
import android.provider.ContactsContract.PhoneLookup;
import java.io.IOException;
import android.net.Uri;
import android.os.PersistableBundle;
import java.time.LocalDate;

final class SmsNotifications {
    static final String ENABLED = "smsAlertsEnabled";
    static final String CHANNEL = "received_sms";
    static final String ADDRESS = "sender";
    static final String ARRIVAL = "arrival";
    static final String OTP = "otp";
    private static final int ID = 1;

    static void ensureChannel(Context context) {
        manager(context).createNotificationChannel(new NotificationChannel(CHANNEL, "Incoming messages",
            NotificationManager.IMPORTANCE_DEFAULT));
    }

    static boolean canReceive(Context context) {
        NotificationChannel channel = manager(context).getNotificationChannel(CHANNEL);
        return context.checkSelfPermission(Manifest.permission.RECEIVE_SMS) == PackageManager.PERMISSION_GRANTED &&
            manager(context).areNotificationsEnabled() &&
            (channel == null || channel.getImportance() != NotificationManager.IMPORTANCE_NONE);
    }

    static Notification build(Context context, String sender, String body, long arrival) {
        boolean locked = context.getSharedPreferences("pixel", Context.MODE_PRIVATE).getBoolean("lock", false);
        return build(context, sender, body, arrival, locked ? null : contactProfile(context, sender));
    }

    static Notification build(Context context, String sender, String body, long arrival, ContactProfile contact) {
        SharedPreferences prefs = context.getSharedPreferences("pixel", Context.MODE_PRIVATE);
        String otp = OtpCodes.find(body);
        boolean locked = prefs.getBoolean("lock", false);
        int scene = FestivalReceiver.scene(prefs, LocalDate.now());
        int color = switch (scene) {
            case FestivalCalendar.DIWALI -> 0xffef9b4e;
            case FestivalCalendar.CHRISTMAS -> 0xff68ccb5;
            case FestivalCalendar.SANKRANTHI -> 0xff68bce8;
            case FestivalCalendar.BHOGI -> 0xfff0a465;
            case FestivalCalendar.KANUMA -> 0xffcd87cf;
            case FestivalCalendar.HALLOWEEN -> 0xffe28d52;
            default -> 0xffa16cdf;
        };
        String summary = locked ? "New message" : otp.isEmpty() ? body : "Verification code";
        String displayName = locked ? "Pixel SMS" : contact == null ? sender : contact.name();
        Notification.Builder builder = new Notification.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.notification_message)
            .setColor(color)
            .setContentTitle(displayName)
            .setContentText(summary)
            .setCategory(Notification.CATEGORY_MESSAGE)
            .setVisibility(locked ? Notification.VISIBILITY_SECRET : Notification.VISIBILITY_PRIVATE)
            .setWhen(arrival)
            .setAutoCancel(true)
            .setContentIntent(PendingIntent.getActivity(context, 0,
                new Intent(context, MainActivity.class).setData(actionUri("open", sender)),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT));
        if (locked) {
            builder.setStyle(new Notification.BigTextStyle().bigText(summary));
        } else {
            Person.Builder author = new Person.Builder().setName(displayName).setKey(sender);
            if (contact != null && contact.photo() != null) {
                Icon photo = Icon.createWithBitmap(contact.photo());
                author.setIcon(photo);
                builder.setLargeIcon(photo);
            }
            builder.setStyle(new Notification.MessagingStyle(new Person.Builder().setName("You").build())
                .setGroupConversation(false).addMessage(summary, arrival, author.build()));
        }
        if (!locked && !otp.isEmpty()) {
            Intent copy = new Intent(context, NotificationActionActivity.class).setData(actionUri("copy", sender))
                .putExtra(OTP, otp).putExtra(ADDRESS, sender);
            builder.addAction(new Notification.Action.Builder(null, "Copy OTP", PendingIntent.getActivity(context, 0, copy,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT)).build());
        } else if (!locked && otp.isEmpty() && sender.matches("\\+?[0-9() .-]+")) {
            Intent reply = new Intent(Intent.ACTION_SENDTO, Uri.fromParts("smsto",
                android.telephony.PhoneNumberUtils.normalizeNumber(sender), null));
            builder.addAction(new Notification.Action.Builder(null, "Reply", PendingIntent.getActivity(context, 0,
                reply, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT)).build());
        }
        Intent read = new Intent(context, NotificationReadReceiver.class).setData(actionUri("read", sender))
            .putExtra(ADDRESS, sender).putExtra(ARRIVAL, arrival);
        builder.addAction(new Notification.Action.Builder(null, "Mark as read", PendingIntent.getBroadcast(context, 0, read,
            PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT)).build());
        return builder.build();
    }

    record ContactProfile(String name, Bitmap photo) {}

    private static ContactProfile contactProfile(Context context, String sender) {
        if (!sender.matches("[+]?[0-9() .-]{3,32}") ||
            context.checkSelfPermission(Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) return null;
        String number = android.telephony.PhoneNumberUtils.normalizeNumber(sender);
        if (number.isEmpty()) return null;
        Uri lookup = PhoneLookup.CONTENT_FILTER_URI.buildUpon().appendPath(number).build();
        String name;
        String photoUri;
        var resolver = context.getContentResolver();
        try (var rows = resolver.query(lookup,
                new String[]{PhoneLookup.DISPLAY_NAME, PhoneLookup.PHOTO_THUMBNAIL_URI}, null, null, null)) {
            if (rows == null || !rows.moveToFirst()) return null;
            name = rows.getString(0);
            photoUri = rows.getString(1);
        } catch (SecurityException | IllegalArgumentException ignored) {
            return null;
        }
        Bitmap photo = null;
        if (photoUri != null && !photoUri.isEmpty()) {
            try {
                photo = ImageDecoder.decodeBitmap(ImageDecoder.createSource(resolver, Uri.parse(photoUri)),
                    (decoder, info, source) -> {
                        int largest = Math.max(info.getSize().getWidth(), info.getSize().getHeight());
                        decoder.setTargetSampleSize(Math.max(1, (largest + 95) / 96));
                        decoder.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);
                    });
            } catch (IOException | SecurityException | IllegalArgumentException ignored) {
                // The saved name is still useful if the thumbnail is unavailable.
            }
        }
        return new ContactProfile(name == null || name.isBlank() ? sender : name, photo);
    }

    static void post(Context context, String sender, String body, long arrival) {
        ensureChannel(context);
        manager(context).notify(sender, ID, build(context, sender, body, arrival));
    }

    static void postMms(Context context, String sender, long arrival) {
        post(context, sender, "Multimedia message", arrival);
    }

    static void cancel(Context context, String sender) {
        if (!sender.isEmpty()) manager(context).cancel(sender, ID);
    }

    static void copy(Context context, String value, boolean sensitive) {
        ClipData clip = ClipData.newPlainText(sensitive ? "OTP" : "Message", value);
        if (sensitive) {
            PersistableBundle extras = new PersistableBundle();
            extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
            clip.getDescription().setExtras(extras);
        }
        context.getSystemService(ClipboardManager.class).setPrimaryClip(clip);
    }

    static String readKey(String thread) { return "notificationRead:" + thread; }

    private static NotificationManager manager(Context context) {
        return context.getSystemService(NotificationManager.class);
    }

    private static Uri actionUri(String action, String sender) {
        return new Uri.Builder().scheme("pixelsms").authority(action).appendPath(sender).build();
    }
}
