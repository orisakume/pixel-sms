package com.pixelsms.app;

import android.app.Activity;
import android.app.Instrumentation;
import android.app.Notification;
import android.app.NotificationManager;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.os.Bundle;
import android.os.SystemClock;
import android.provider.Telephony;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import org.json.JSONArray;
import org.json.JSONObject;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Map;

public final class PixelQaInstrumentation extends Instrumentation {
    private static final String FIXTURE_SENDER = "+12025550147";
    private final StringBuilder report = new StringBuilder();
    private Context context;
    private SharedPreferences prefs;
    private Map<String, ?> baseline;
    private MainActivity activity;
    private String smsRecipient;
    private String incomingFixture;
    private boolean testKeyboard;
    private boolean testCarrierTrash;
    private boolean testMotionTiming;
    private boolean motionOnly;
    private boolean scheduledLive;
    private boolean translationPacks;
    private boolean customizationOnly;
    private boolean lightThemesOnly;
    private boolean wallpaperModesOnly;
    private boolean applyManga;
    private boolean smsOrganization;
    private boolean largeEncryptedBackup;

    @Override public void onCreate(Bundle arguments) {
        super.onCreate(arguments);
        smsRecipient = arguments == null ? null : arguments.getString("smsRecipient");
        incomingFixture = arguments == null ? null : arguments.getString("incomingFixture");
        testKeyboard = arguments != null && "true".equals(arguments.getString("keyboard"));
        testCarrierTrash = arguments != null && "true".equals(arguments.getString("carrierTrash"));
        testMotionTiming = arguments != null && "true".equals(arguments.getString("motionTiming"));
        motionOnly = arguments != null && "true".equals(arguments.getString("motionOnly"));
        scheduledLive = arguments != null && "true".equals(arguments.getString("scheduledLive"));
        translationPacks = arguments != null && "true".equals(arguments.getString("translationPacks"));
        customizationOnly = arguments != null && "true".equals(arguments.getString("customizationOnly"));
        lightThemesOnly = arguments != null && "true".equals(arguments.getString("lightThemesOnly"));
        wallpaperModesOnly = arguments != null && "true".equals(arguments.getString("wallpaperModesOnly"));
        applyManga = arguments != null && "true".equals(arguments.getString("applyManga"));
        smsOrganization = arguments != null && "true".equals(arguments.getString("smsOrganization"));
        largeEncryptedBackup = arguments != null && "true".equals(arguments.getString("largeEncryptedBackup"));
        start();
    }

    @Override public void onStart() {
        Bundle outcome = new Bundle();
        int status = Activity.RESULT_OK;
        context = getTargetContext();
        prefs = context.getSharedPreferences("pixel", Context.MODE_PRIVATE);
        if (translationPacks) {
            try {
                expect("1".equals(emulatorFlag()), "Use the emulator for language pack testing");
                exerciseTranslationPacks();
                outcome.putString("stream", "\nFrench pack downloaded, translated, and was removed without downloading again.\n");
            } catch (Exception | AssertionError failure) {
                outcome.putString("stream", failure.toString());
                status = Activity.RESULT_CANCELED;
            }
            finish(status, outcome);
            return;
        }
        if (smsRecipient != null) {
            verifyLiveSms(outcome);
            return;
        }
        if (scheduledLive) {
            verifyScheduledDelivery(outcome);
            return;
        }
        baseline = prefs.getAll();
        if (applyManga) {
            exerciseMangaOnDevice(outcome);
            return;
        }
        try {
            if (!customizationOnly) prefs.edit().putBoolean("lock", false).putBoolean("smsSetupSeen", true)
                .putBoolean("otpCleanup", false).putString("deviceSmsState", "{}").apply();
            activity = (MainActivity) startActivitySync(new Intent(context, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            waitForIdleSync();
            var storagePending = new java.util.concurrent.atomic.AtomicBoolean(true);
            long storageDeadline = android.os.SystemClock.uptimeMillis() + 10_000;
            while (storagePending.get() && android.os.SystemClock.uptimeMillis() < storageDeadline) {
                runOnMainSync(() -> storagePending.set((boolean) get(activity, "startupStoragePending")));
                if (storagePending.get()) android.os.SystemClock.sleep(20);
            }
            expect(!storagePending.get(), "Startup storage did not finish loading");
            if (largeEncryptedBackup) exerciseLargeEncryptedBackup();
            else if (smsOrganization) exerciseSmsOrganization();
            else if (motionOnly) exerciseMotionTiming();
            else if (wallpaperModesOnly) exerciseWallpaperModes();
            else if (lightThemesOnly) runChecked(this::exerciseLightWallpapers);
            else if (customizationOnly) runChecked(() -> {
                exerciseAppPermissions();
                render(3);
                clickLabel("Quick Settings");
                boolean glass = prefs.getBoolean("liquidGlassDock", false);
                checkQuickStatus(glass ? "ON" : "OFF");
                clickDialogLabel("Liquid glass dock");
                checkQuickStatus(glass ? "OFF" : "ON");
                clickDialogLabel("Liquid glass dock");
                ((android.app.Dialog) get(activity, "glassDialog")).dismiss();
                report.append("Quick Settings toggled the glass dock and styled the O in ON and OFF.\n");
                exerciseCustomization();
                try {
                    exerciseAppWallpaper();
                } catch (java.io.IOException error) {
                    throw new AssertionError(error);
                }
            });
            else {
                if (testKeyboard) exerciseVisibleKeyboard();
                exerciseCopyOtpFromChat();
                runChecked(this::exercisePixelIdentity);
                runChecked(this::exercisePrivateVisibility);
                runChecked(this::exerciseConversationSearch);
                runChecked(this::exerciseConversationDates);
                runChecked(this::exerciseAppPermissions);
                runChecked(this::exerciseSharedTabRendering);
                runChecked(this::exerciseInboxStartupCache);
                runChecked(this::exerciseUi);
                if (testCarrierTrash) exerciseCarrierTrashProvider();
                if (testMotionTiming) exerciseMotionTiming();
                exerciseNotifications();
                exerciseNotificationProfile();
                exerciseModernEmoji();
                exerciseMmsCodec();
                exerciseScheduledSms();
                if (incomingFixture != null) verifyIncomingFixture();
            }
        } catch (Throwable failure) {
            failure.printStackTrace();
            report.append("FAILED: ").append(failure).append('\n');
            status = Activity.RESULT_CANCELED;
        } finally {
            if (customizationOnly) {
                restorePreferenceKeys(new String[]{"liquidGlassDock", "dockTransparency", "dockAnimations"});
            } else {
                SmsNotifications.cancel(context, FIXTURE_SENDER);
                restorePreferences();
                FestivalReceiver.refresh(context, prefs);
            }
            if (activity != null) runOnMainSync(activity::finish);
        }
        outcome.putString("stream", "\n" + report);
        finish(status, outcome);
    }

    private void exerciseMangaOnDevice(Bundle outcome) {
        int result = Activity.RESULT_CANCELED;
        try {
            activity = (MainActivity) startActivitySync(new Intent(context, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            waitForIdleSync();
            runChecked(() -> {
                render(2);
                expect(hasLabel((View) get(activity, "root"), "Manga"), "Manga theme is missing from the picker");
                prefs.edit().putInt("iconOverride", -1).apply();
                invoke("applyTheme", new Class<?>[]{int.class}, WorldThemes.MANGA);
                for (int tab : new int[]{0, 1, 2, 3}) {
                    render(tab);
                    expect((int) get(activity, "scene") == WorldThemes.MANGA, "Manga was not active");
                    for (String name : new String[]{"background", "panel", "ink", "muted"}) {
                        int tone = (int) get(activity, name);
                        expect(Color.red(tone) == Color.green(tone) && Color.green(tone) == Color.blue(tone),
                            "Manga palette got a color tint");
                    }
                }
                var sample = new android.widget.LinearLayout(activity);
                View bubble = (View) invoke("addBubble", new Class<?>[]{android.widget.LinearLayout.class, JSONObject.class},
                    sample, chat("Sample", "A quiet evening", "SMS", "Personal", false).optJSONArray("messages").optJSONObject(0));
                expect(bubble.getBackground() instanceof android.graphics.drawable.GradientDrawable, "Manga bubble missing");
                expect(context.getPackageManager().getComponentEnabledSetting(new android.content.ComponentName(
                    context, "com.pixelsms.app.Manga")) == android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                    "Manga launcher icon was not enabled");
                render(0);
            });
            outcome.putString("stream", "\nManga applied on the device. All four tabs, chat bubble and launcher icon checked.\n");
            result = Activity.RESULT_OK;
        } catch (Throwable failure) {
            outcome.putString("stream", failure.toString());
        } finally {
            if (activity != null) runOnMainSync(activity::finish);
            finish(result, outcome);
        }
    }

    private void verifyScheduledDelivery(Bundle outcome) {
        int result = Activity.RESULT_CANCELED;
        String body = "Pixel test scheduled SMS " + System.currentTimeMillis();
        try {
            expect("1".equals(emulatorFlag()), "Scheduled-live test requires an emulator");
            expect(ScheduledSms.add(context, FIXTURE_SENDER, body, -1, System.currentTimeMillis() + 2_000),
                "Could not schedule test SMS");
            long deadline = SystemClock.uptimeMillis() + 45_000;
            while (SystemClock.uptimeMillis() < deadline) {
                try (var rows = context.getContentResolver().query(Telephony.Sms.CONTENT_URI,
                        new String[]{"type"}, "body=?", new String[]{body}, null)) {
                    if (rows != null && rows.moveToFirst()) {
                        expect(rows.getInt(0) != Telephony.Sms.MESSAGE_TYPE_FAILED, "Emulator radio rejected scheduled SMS");
                        if (rows.getInt(0) == Telephony.Sms.MESSAGE_TYPE_SENT) {
                            report.append("Android alarm fired and the scheduled SMS reached Sent.\n");
                            result = Activity.RESULT_OK;
                            break;
                        }
                    }
                }
                SystemClock.sleep(200);
            }
            expect(result == Activity.RESULT_OK, "Timed out waiting for the scheduled carrier send");
        } catch (Throwable error) {
            report.append("FAILED: ").append(error).append('\n');
        } finally {
            for (ScheduledSms.Entry entry : ScheduledSms.entries(context)) {
                if (entry.body().equals(body)) ScheduledSms.cancel(context, entry.id());
            }
        }
        outcome.putString("stream", "\n" + report);
        finish(result, outcome);
    }

    private String emulatorFlag() throws java.io.IOException {
        try (var input = new android.os.ParcelFileDescriptor.AutoCloseInputStream(
                getUiAutomation().executeShellCommand("getprop ro.kernel.qemu"))) {
            return new String(MainActivity.readFile(input, 65_536), StandardCharsets.UTF_8).trim();
        }
    }

    private void exerciseCopyOtpFromChat() {
        var previousClip = new java.util.concurrent.atomic.AtomicReference<android.content.ClipData>();
        runChecked(() -> {
            var clipboard = context.getSystemService(ClipboardManager.class);
            previousClip.set(clipboard.getPrimaryClip());
            Object saved = get(activity, "conversations");
            int previousChat = (int) get(activity, "selectedChat");
            try {
                String text = "Indane DAC 820731. Visit https://example.com/help or call +1-202-555-0187.";
                var chat = chat("OTP test", text, "SMS", "OTP", false);
                JSONObject message = chat.optJSONArray("messages").optJSONObject(0);
                message.put("time", "10:24");
                set(activity, "conversations", new JSONArray().put(chat));
                set(activity, "selectedChat", 0);
                invoke("render");
                View bubble = findLabel((View) get(activity, "root"), text);
                while (bubble != null && !bubble.isLongClickable()) {
                    bubble = bubble.getParent() instanceof View parent ? parent : null;
                }
                expect(bubble != null && bubble.performLongClick(), "OTP message actions unavailable");
                clickDialogLabel("Copy OTP");
                var copied = clipboard.getPrimaryClip();
                expect(copied != null && "820731".contentEquals(copied.getItemAt(0).getText()),
                    "Copy OTP from chat did not copy just the code");
                var messageBody = (android.widget.TextView) findLabel((View) get(activity, "root"), text);
                var styled = (android.text.Spanned) messageBody.getText();
                var highlights = styled.getSpans(0, styled.length(), InlineTokenHighlight.class);
                expect(highlights.length == 3, "Expected three inline token highlights");
                messageBody.measure(View.MeasureSpec.makeMeasureSpec(messageBody.getMaxWidth(), View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
                messageBody.layout(0, 0, messageBody.getMeasuredWidth(), messageBody.getMeasuredHeight());
                for (var highlight : highlights) {
                    String value = highlight.token.value();
                    var path = new android.graphics.Path();
                    var bounds = new android.graphics.RectF();
                    messageBody.getLayout().getSelectionPath(styled.getSpanStart(highlight), styled.getSpanEnd(highlight), path);
                    path.computeBounds(bounds, true);
                    float x = bounds.centerX() + messageBody.getTotalPaddingLeft();
                    float y = bounds.centerY() + messageBody.getTotalPaddingTop();
                    long now = android.os.SystemClock.uptimeMillis();
                    var down = android.view.MotionEvent.obtain(now, now, android.view.MotionEvent.ACTION_DOWN, x, y, 0);
                    messageBody.dispatchTouchEvent(down);
                    down.recycle();
                    expect(messageBody.performLongClick(), "Inline highlight did not handle long press");
                    expect(value.contentEquals(clipboard.getPrimaryClip().getItemAt(0).getText()),
                        "Inline highlight did not copy the exact value");
                    var cancel = android.view.MotionEvent.obtain(now, now, android.view.MotionEvent.ACTION_CANCEL, x, y, 0);
                    messageBody.dispatchTouchEvent(cancel);
                    cancel.recycle();
                }
                expect(bubble.performLongClick(), "Whole-message actions unavailable");
                clickDialogLabel("Copy text");
                expect(text.contentEquals(clipboard.getPrimaryClip().getItemAt(0).getText()),
                    "Whole-message copy changed the original content");
            } catch (org.json.JSONException error) {
                throw new AssertionError(error);
            } finally {
                set(activity, "conversations", saved);
                set(activity, "selectedChat", previousChat);
                if (previousClip.get() == null) clipboard.clearPrimaryClip();
                else clipboard.setPrimaryClip(previousClip.get());
                invoke("render");
            }
        });
        report.append("Chat OTP copy puts only the code on the clipboard.\n");
    }

    private void exercisePixelIdentity() {
        for (PixelIdentity.Category category : PixelIdentity.Category.values()) {
            String address = "AD-ZZZ999-" + category.suffix;
            var header = PixelIdentity.parse(address);
            expect(header != null && address.equals(header.original()) && "ZZZ999".equals(header.id()) &&
                "Airtel".equals(header.operator()) && "Delhi".equals(header.area()) && header.category() == category,
                "Pixel Identity did not decode the sender header");
        }
        expect(PixelIdentity.parse("+12025550196") == null && PixelIdentity.parse("XX-ZZZ999-T") == null,
            "Pixel Identity accepted an ordinary number or invalid prefix");
        expect(PixelIdentity.parse("AD-ZZZ999").category() == null, "Pixel Identity guessed a missing category");
        expect(PixelIdentity.singaporeGovernmentSender("gov.sg") && !PixelIdentity.singaporeGovernmentSender("GOV.SG") &&
            !PixelIdentity.singaporeGovernmentSender("gov.sg.example"), "Singapore sender ID must match exactly");
        expect("HDFC Bank".equals(PixelIdentity.business(PixelIdentity.parse("AD-HDFCBN-S")).name()) &&
            "Kotak Mahindra Bank".equals(PixelIdentity.business(PixelIdentity.parse("VD-KOTAKB")).name()) &&
            "Paytm".equals(PixelIdentity.business(PixelIdentity.parse("JD-IPAYTM")).name()) &&
            PixelIdentity.business(PixelIdentity.parse("AD-HDFCBX-S")) == null,
            "Pixel Identity business names must match exact published sender IDs");
        int previousTab = (int) get(activity, "tab");
        render(3);
        clickLabel("Pixel Shield");
        var shield = (android.app.Dialog) get(activity, "glassDialog");
        expect(hasLabel(shield.getWindow().getDecorView(), "Automatic spam detection") &&
            !hasLabel(shield.getWindow().getDecorView(), "SMS Security & TRAI India"), "Pixel Shield still contains TRAI settings");
        shield.dismiss();
        if (PixelIdentity.availableInRegion(context)) clickLabel("SMS Security & TRAI India");
        else {
            expect(!hasLabel((View) get(activity, "root"), "SMS Security & TRAI India"),
                "TRAI settings should be hidden outside India");
            invoke("pixelIdentitySettings");
        }
        clickDialogLabel("Understanding TRAI headers");
        var guide = (android.app.Dialog) get(activity, "glassDialog");
        View page = guide.getWindow().getDecorView();
        expect(hasLabel(page, "AD-ABCDEF-T") && hasLabel(page, "Sender ID") &&
            hasLabel(page, "-G") && hasLabel(page, "Government"), "TRAI guide sections did not appear");
        guide.dismiss();
        render(previousTab);
        report.append("Pixel Identity decoded all four categories. Separate Pixel Shield and TRAI settings opened the expected pages.\n");
    }

    private void exercisePrivateVisibility() {
        String sender = "+12025550173";
        Object saved = get(activity, "conversations");
        int tab = (int) get(activity, "tab");
        try {
            JSONObject chat = chat("Private QA", "Hidden fixture", "SMS", "Personal", false).put("number", sender);
            set(activity, "conversations", new JSONArray().put(chat));
            expect(PrivateSenders.set(context, sender, true), "Private sender could not be stored");
            var privatePrefs = context.getSharedPreferences("private_sms", Context.MODE_PRIVATE);
            expect(LocalEncryption.isEncrypted(privatePrefs.getString("encrypted_senders", "")) &&
                !privatePrefs.contains(BlockedSenders.key(sender)), "Private sender was stored in plaintext");
            render(0);
            expect(!hasLabel((View) get(activity, "root"), "Private QA"), "Private sender leaked into Inbox");
            render(1);
            expect(!hasLabel((View) get(activity, "root"), "Private QA"), "Private sender leaked into People");
            set(activity, "selectedChat", 0);
            render(0);
            expect((int) get(activity, "selectedChat") == -1, "Private sender opened without authentication");
            set(activity, "unlockedPrivateSender", BlockedSenders.key(sender));
            set(activity, "selectedChat", 0);
            render(0);
            var draft = (android.widget.EditText) ((View) get(activity, "root")).findViewById(android.R.id.edit);
            expect(draft != null && !draft.isSaveEnabled(), "Private draft permits Android view state persistence");
            var savedState = new Bundle();
            invoke("onSaveInstanceState", new Class<?>[]{Bundle.class}, savedState);
            expect(!savedState.containsKey("draft") && !savedState.containsKey("attachment"),
                "Private draft or attachment persisted in activity state");
            set(activity, "unlockedPrivateSender", null);
            PrivateSenders.set(context, sender, false);
            expect(!PrivateSenders.contains(context, sender), "Private sender could not be removed");
            report.append("Private conversation hidden from Inbox and People, and blocked from unauthenticated rendering.\n");
        } catch (org.json.JSONException invalid) {
            throw new AssertionError(invalid);
        } finally {
            set(activity, "unlockedPrivateSender", null);
            set(activity, "selectedChat", -1);
            PrivateSenders.set(context, sender, false);
            set(activity, "conversations", saved);
            render(tab);
        }
    }

    private <T> T awaitTranslation(java.util.function.Consumer<java.util.function.Consumer<T>> action) throws Exception {
        var result = new java.util.concurrent.CompletableFuture<T>();
        runOnMainSync(() -> action.accept(result::complete));
        return result.get(55, java.util.concurrent.TimeUnit.SECONDS);
    }

    private void exerciseTranslationPacks() throws Exception {
        java.util.Set<String> initial = awaitTranslation(MessageTranslation::installed);
        expect(initial != null, "Could not read packs");
        String text = "The library is open until six in the evening.";
        try {
            expect(awaitTranslation(callback -> MessageTranslation.setPack("fr", true, callback)), "French download failed");
            MessageTranslation.Result translated = awaitTranslation(callback -> MessageTranslation.translate(text, "fr", callback));
            expect(translated.text() != null && translated.text().contains("bibliothèque"), "French message translation failed");
            expect(awaitTranslation(callback -> MessageTranslation.setPack("fr", false, callback)), "French removal failed");
            MessageTranslation.Result removed = awaitTranslation(callback -> MessageTranslation.translate(text, "fr", callback));
            expect(removed.text() == null, "Removed pack was still used");
        } finally {
            this.<Boolean>awaitTranslation(callback -> MessageTranslation.setPack("fr", initial.contains("fr"), callback));
        }
    }

    private void exerciseInboxStartupCache() {
        String cacheKey = "inboxStartupV1";
        String previous = prefs.getString(cacheKey, null);
        String sender = "+15550109441";
        var row = new InboxStartupCache.Row("441", sender, "Cache fixture", "Encrypted preview fixture",
            System.currentTimeMillis() - 10 * 86_400_000L, 2, true);
        try {
            InboxStartupCache.write(prefs, java.util.List.of(row));
            String stored = prefs.getString(cacheKey, "");
            expect(LocalEncryption.isEncrypted(stored) && !stored.contains(row.snippet()),
                "Inbox cache was stored in plaintext");
            expect(InboxStartupCache.read(prefs).equals(java.util.List.of(row)), "Older conversation cache row did not restore");
            expect(PrivateSenders.set(context, sender, true), "Could not set cache private fixture");
            expect(!(boolean) invoke("showCachedInboxRow", new Class<?>[]{InboxStartupCache.Row.class}, row),
                "Private sender appeared in cached inbox");
            prefs.edit().putString(cacheKey, stored.substring(0, 20)).apply();
            expect(InboxStartupCache.read(prefs).isEmpty(), "Invalid encrypted cache was accepted");
            report.append("Encrypted inbox cache restored an older row and excluded a sender moved to Private.\n");
        } finally {
            PrivateSenders.set(context, sender, false);
            prefs.edit().putString(cacheKey, previous).apply();
        }
    }

    private void exerciseSharedTabRendering() {
        int initialTab = (int) get(activity, "tab");
        render(0);
        Object shell = get(activity, "root");
        Object wallpaper = get(activity, "sharedWallpaperArt");
        Object inbox = get(activity, "page");
        try {
            for (int tab : new int[]{2, 3, 1, 0, 3, 2, 0}) {
                invoke("navigate", new Class<?>[]{int.class}, tab);
                expect(get(activity, "root") == shell, "Tab switch replaced the window root");
                expect(get(activity, "sharedWallpaperArt") == wallpaper, "Tab switch replaced the wallpaper");
            }
            expect(get(activity, "page") == inbox, "Returning to Messages rebuilt the cached inbox");
            for (boolean lightSurface : new boolean[]{false, true}) {
                TextView date = (TextView) invoke("timestampLabel",
                    new Class<?>[]{String.class, int.class, boolean.class}, "Today", 11, lightSurface);
                int textColor = date.getCurrentTextColor();
                expect(date.getBackground() == null && date.getShadowRadius() > 0 &&
                    (lightSurface ? Color.luminance(textColor) < .05 : textColor == Color.WHITE),
                    "Date should use readable text without a background");
            }
            report.append("Tab switches retained the wallpaper, window and cached inbox. Dates use plain text in both palettes.\n");
        } finally {
            render(initialTab);
        }
    }

    private void exerciseAppPermissions() {
        render(3);
        expect(!hasLabel((View) get(activity, "root"), "Translation packs"), "Settings offers retired translation packs");
        clickLabel("App language");
        expect(hasLabel(dialogContent(), "Interface language") && hasLabel(dialogContent(), "Translation packs"),
            "App language must group interface and message translation settings");
        ((android.app.Dialog) get(activity, "glassDialog")).dismiss();
        expect(!hasLabel((View) get(activity, "root"), "App permissions"), "Permissions should live under About");
        clickLabel("About Pixel SMS");
        clickDialogLabel("App permissions");
        try {
            View page = dialogContent();
            for (String label : new String[]{"SMS and MMS", "Contacts", "Phone and SIM information", "Notifications",
                "Biometric unlock", "Internet and network status", "External apps and links", "After a restart", "Photos and files you select",
                "Open Android app settings"}) {
                expect(hasLabel(page, label), "App permissions is missing " + label);
            }
            report.append("App permissions explains each access category and links to Android app settings.\n");
        } finally {
            ((android.app.Dialog) get(activity, "glassDialog")).dismiss();
        }
    }

    private void exerciseConversationDates() {
        Object previous = get(activity, "conversations");
        try {
            var zone = java.time.ZoneId.systemDefault();
            var today = java.time.LocalDate.now(zone);
            long yesterday = today.minusDays(1).atTime(12, 0).atZone(zone).toInstant().toEpochMilli();
            long now = today.atTime(12, 0).atZone(zone).toInstant().toEpochMilli();
            var empty = chat("Empty date fixture", "", "SMS", "Personal", false).put("messages", new JSONArray());
            var dated = chat("Dated chat fixture", "Yesterday fixture", "SMS", "Personal", false);
            JSONArray messages = dated.getJSONArray("messages");
            messages.getJSONObject(0).put("receivedAt", yesterday);
            messages.put(new JSONObject().put("body", "Today fixture").put("receivedAt", now));
            messages.put(new JSONObject().put("body", "More today").put("receivedAt", now + 1000));
            set(activity, "conversations", new JSONArray().put(empty).put(dated));
            render(0);
            expect(!hasLabel((View) get(activity, "root"), "Empty date fixture") &&
                hasLabel((View) get(activity, "root"), "Dated chat fixture"), "Inbox displayed a conversation without messages");
            set(activity, "selectedChat", 1);
            render(0);
            var bubbles = (android.widget.LinearLayout) get(activity, "conversationBubbles");
            expect(hasLabel(bubbles, "Yesterday") && hasLabel(bubbles, "Today"), "Chat day separators were missing");
            int todayDividers = 0;
            for (int i = 0; i < bubbles.getChildCount(); i++) {
                if (bubbles.getChildAt(i) instanceof TextView text && "Today".contentEquals(text.getText())) todayDividers++;
            }
            expect(todayDividers == 1, "Messages from the same day got duplicate separators");
            var scroll = (android.widget.ScrollView) get(activity, "conversationScroll");
            scroll.measure(View.MeasureSpec.makeMeasureSpec(360, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(70, View.MeasureSpec.EXACTLY));
            scroll.layout(0, 0, 360, 70);
            var headers = (java.util.List<?>) get(activity, "conversationDayHeaders");
            expect(headers.size() == 2, "Unexpected number of date headers");
            scroll.scrollTo(0, ((View) headers.get(0)).getBottom() + 1);
            var floating = new TextView(activity);
            invoke("showConversationScrollDate", new Class<?>[]{android.widget.ScrollView.class, TextView.class, Runnable.class},
                scroll, floating, (Runnable) () -> floating.setVisibility(View.INVISIBLE));
            expect(floating.getVisibility() == View.VISIBLE && "Yesterday".contentEquals(floating.getText()),
                "Scrolling below Yesterday did not show the current date");
            report.append("Empty conversations stayed out of the inbox. Day separators and the scrolling date label passed.\n");
        } catch (org.json.JSONException invalid) {
            throw new AssertionError(invalid);
        } finally {
            set(activity, "conversations", previous);
            set(activity, "selectedChat", -1);
            render(0);
        }
    }

    private void exerciseConversationSearch() {
        try {
            JSONObject thread = chat("Search fixture", "The library closes at six", "SMS", "Personal", false);
            invoke("searchConversation", new Class<?>[]{JSONObject.class}, thread);
            View dialog = dialogContent();
            var fields = new java.util.ArrayList<EditText>();
            collectSearchFields(dialog, fields);
            expect(fields.size() == 1, "Conversation search field missing");
            fields.get(0).setText("LIBRARY");
            expect(hasLabel(dialog, "The library closes at six"), "Conversation search missed case-insensitive match");
            fields.get(0).setText("unrelated");
            expect(hasLabel(dialog, "No matching messages"), "Conversation search missed empty state");
        } finally {
            ((android.app.Dialog) get(activity, "glassDialog")).dismiss();
        }
        report.append("Conversation search matched local message content and showed its empty state.\n");
    }

    private void collectSearchFields(View view, java.util.List<EditText> fields) {
        if (view instanceof EditText input) fields.add(input);
        else if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) collectSearchFields(group.getChildAt(i), fields);
        }
    }

    private void exerciseScheduledSms() {
        long future = System.currentTimeMillis() + 3_600_000;
        var queue = context.getSharedPreferences("scheduled_sms", Context.MODE_PRIVATE);
        String legacyId = java.util.UUID.randomUUID().toString();
        try {
            var legacy = new JSONObject().put("number", FIXTURE_SENDER).put("body", "Legacy scheduled fixture")
                .put("sim", -1).put("when", future);
            queue.edit().putString(legacyId, legacy.toString()).commit();
            expect(ScheduledSms.entries(context).stream().anyMatch(item -> item.id().equals(legacyId) &&
                item.body().equals("Legacy scheduled fixture")), "Legacy scheduled SMS was lost");
            expect(LocalEncryption.isEncrypted(queue.getString(legacyId, "")), "Legacy schedule was not encrypted");
        } catch (org.json.JSONException invalid) {
            throw new AssertionError(invalid);
        } finally {
            ScheduledSms.cancel(context, legacyId);
        }
        var before = ScheduledSms.entries(context).stream().map(ScheduledSms.Entry::id).collect(java.util.stream.Collectors.toList());
        expect(ScheduledSms.add(context, FIXTURE_SENDER, "Scheduled SMS fixture", -1, future), "Could not queue SMS");
        var entry = ScheduledSms.entries(context).stream().filter(item -> !before.contains(item.id()))
            .findFirst().orElseThrow();
        try {
            expect(LocalEncryption.isEncrypted(queue.getString(entry.id(), "")), "New scheduled SMS is plaintext");
            expect(entry.when() == future && entry.number().equals(FIXTURE_SENDER), "Schedule did not persist");
            expect(ScheduledSms.update(context, entry.id(), "2025550198", "Edited fixture", future + 600_000),
                "Scheduled SMS could not be edited");
            var edited = ScheduledSms.entries(context).stream().filter(item -> item.id().equals(entry.id())).findFirst().orElseThrow();
            expect(edited.when() == future + 600_000 && edited.number().equals("2025550198") &&
                edited.body().equals("Edited fixture") && edited.sim() == entry.sim(), "Schedule edit did not persist");
        } finally {
            ScheduledSms.cancel(context, entry.id());
        }
        expect(ScheduledSms.entries(context).stream().noneMatch(item -> item.id().equals(entry.id())),
            "Cancelled SMS remained queued");
        report.append("Scheduled SMS persists, can be edited in place, and can be cancelled.\n");
    }

    private void verifyIncomingFixture() {
        try (var rows = context.getContentResolver().query(Telephony.Sms.Inbox.CONTENT_URI,
                new String[]{"type"}, "body=?", new String[]{incomingFixture}, null)) {
            expect(rows != null && rows.moveToFirst() && rows.getInt(0) == Telephony.Sms.MESSAGE_TYPE_INBOX,
                "Emulated SMS delivery did not reach the Android inbox");
        }
        report.append("Android emulator radio delivered an incoming SMS through the default handler.\n");
    }

    private void exerciseMotionTiming() {
        Object original = get(activity, "conversations");
        var metricsThread = new android.os.HandlerThread("pixel-qa-frame-timing");
        metricsThread.start();
        var handler = new android.os.Handler(metricsThread.getLooper());
        try {
            for (int scene : new int[]{FestivalCalendar.DIWALI, FestivalCalendar.CHRISTMAS, SeasonalThemes.SPRING,
                    SeasonalThemes.SUMMER, SeasonalThemes.MONSOON, SeasonalThemes.AUTUMN,
                    SeasonalThemes.DEW, SeasonalThemes.WINTER}) {
                for (boolean full : new boolean[]{false, true}) {
                    runChecked(() -> {
                        set(activity, "conversations", conversations());
                        set(activity, "selectedChat", -1);
                        prefs.edit().putBoolean("animation", true).putBoolean("autoFestival", false)
                            .putBoolean("fullBackground", full).putBoolean("liquidGlassDock", true)
                            .putInt("scene", scene).apply();
                        render(0);
                    });
                    SystemClock.sleep(500);
                    var durations = new java.util.concurrent.ConcurrentLinkedQueue<Long>();
                    var commands = new java.util.concurrent.ConcurrentLinkedQueue<Long>();
                    var measuredDeadlines = new java.util.concurrent.atomic.AtomicInteger();
                    var missedDeadlines = new java.util.concurrent.atomic.AtomicInteger();
                    android.view.Window.OnFrameMetricsAvailableListener listener = (window, frame, dropped) -> {
                        long duration = frame.getMetric(android.view.FrameMetrics.TOTAL_DURATION);
                        if (duration <= 0) return;
                        durations.add(duration);
                        commands.add(frame.getMetric(android.view.FrameMetrics.COMMAND_ISSUE_DURATION));
                        if (android.os.Build.VERSION.SDK_INT >= 31) {
                            long deadline = frame.getMetric(android.view.FrameMetrics.DEADLINE);
                            if (deadline > 0) {
                                measuredDeadlines.incrementAndGet();
                                if (duration > deadline) missedDeadlines.incrementAndGet();
                            }
                        }
                    };
                    runChecked(() -> activity.getWindow().addOnFrameMetricsAvailableListener(listener, handler));
                    try { SystemClock.sleep(1_200); }
                    finally { runChecked(() -> activity.getWindow().removeOnFrameMetricsAvailableListener(listener)); }
                    var measured = new java.util.ArrayList<>(durations);
                    measured.sort(Long::compareTo);
                    expect(measured.size() >= 15, "No stable frame samples for an animated theme");
                    double p95 = measured.get((int) Math.ceil(measured.size() * .95) - 1) / 1_000_000d;
                    report.append(SeasonalThemes.includes(scene) ? SeasonalThemes.art(scene).name() :
                        scene == FestivalCalendar.DIWALI ? "Diwali" : "Christmas")
                        .append(full ? " full background" : " blended background").append(": p95 ")
                        .append(String.format(java.util.Locale.ROOT, "%.1f ms", p95)).append(" over ")
                        .append(measured.size()).append(" frames");
                    if (measuredDeadlines.get() > 0) report.append(", deadline misses ")
                        .append(missedDeadlines.get()).append('/').append(measuredDeadlines.get());
                    var commandTimes = new java.util.ArrayList<>(commands);
                    commandTimes.sort(Long::compareTo);
                    if (!commandTimes.isEmpty()) report.append(", command issue p95 ")
                        .append(String.format(java.util.Locale.ROOT, "%.1f ms",
                            commandTimes.get((int) Math.ceil(commandTimes.size() * .95) - 1) / 1_000_000d));
                    report.append(".\n");
                }
            }
        } finally {
            metricsThread.quitSafely();
            runChecked(() -> {
                set(activity, "conversations", original);
                prefs.edit().putBoolean("animation", false).apply();
                render(0);
            });
        }
    }

    private void exerciseMmsCodec() throws Exception {
        var bitmap = Bitmap.createBitmap(32, 24, Bitmap.Config.ARGB_8888);
        byte[] jpeg;
        try {
            bitmap.eraseColor(0xff8968d9);
            var bytes = new java.io.ByteArrayOutputStream();
            expect(bitmap.compress(Bitmap.CompressFormat.JPEG, 80, bytes), "MMS JPEG fixture");
            jpeg = bytes.toByteArray();
        } finally {
            bitmap.recycle();
        }
        var pdu = new com.android.messaging.mmslib.pdu.SendReq();
        pdu.setTo(new com.android.messaging.mmslib.pdu.EncodedStringValue[]{
            new com.android.messaging.mmslib.pdu.EncodedStringValue(FIXTURE_SENDER)
        });
        pdu.setContentType("application/vnd.wap.multipart.mixed".getBytes(StandardCharsets.UTF_8));
        var body = new com.android.messaging.mmslib.pdu.PduBody();
        byte[] caption = "Pixel MMS caption".getBytes(StandardCharsets.UTF_8);
        addMmsPart(body, "text/plain", "caption.txt", caption);
        addMmsPart(body, "image/jpeg", "photo.jpg", jpeg);
        pdu.setBody(body);
        byte[] wire = new com.android.messaging.mmslib.pdu.PduComposer(context, pdu).make();
        expect(wire != null && wire.length > jpeg.length, "MMS codec did not encode the attachment");
        var decoded = new com.android.messaging.mmslib.pdu.PduParser(wire, true).parse();
        expect(decoded instanceof com.android.messaging.mmslib.pdu.SendReq received &&
            received.getBody().getPartsNum() == 2 &&
            java.util.Arrays.equals(received.getBody().getPart(0).getData(), caption) &&
            java.util.Arrays.equals(received.getBody().getPart(1).getData(), jpeg),
            "MMS codec round trip changed the caption or image");
        report.append("MMS photo and caption round trip through the MMS wire codec.\n");
    }

    private static void addMmsPart(com.android.messaging.mmslib.pdu.PduBody body,
                                   String mime, String name, byte[] data) {
        var part = new com.android.messaging.mmslib.pdu.PduPart();
        part.setContentType(mime.getBytes(StandardCharsets.UTF_8));
        part.setName(name.getBytes(StandardCharsets.UTF_8));
        part.setContentLocation(name.getBytes(StandardCharsets.UTF_8));
        part.setContentId(name.getBytes(StandardCharsets.UTF_8));
        if ("text/plain".equals(mime)) part.setCharset(com.android.messaging.mmslib.pdu.CharacterSets.UTF_8);
        part.setData(data);
        body.addPart(part);
    }

    private void verifyLiveSms(Bundle outcome) {
        int status = Activity.RESULT_CANCELED;
        try {
            expect(smsRecipient.matches("[+]?[0-9]{3,20}"), "Test recipient is invalid");
            expect(NativeMms.isDefault(context) && NativeSms.allowed(context), "Pixel SMS needs the default SMS role");
            String body = "Pixel SMS test - " + Long.toString(System.currentTimeMillis(), 36);
            Intent compose = new Intent(Intent.ACTION_SENDTO,
                android.net.Uri.fromParts("smsto", smsRecipient, null), context, MainActivity.class)
                .putExtra("sms_body", body).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            activity = (MainActivity) startActivitySync(compose);
            waitForIdleSync();
            runChecked(() -> {
                expect(!(boolean) get(activity, "locked"), "Unlock Pixel SMS before running the carrier test");
                android.app.Dialog setup = (android.app.Dialog) get(activity, "glassDialog");
                if (setup != null && setup.isShowing()) setup.dismiss();
                View root = (View) get(activity, "root");
                EditText field = root.findViewById(android.R.id.edit);
                expect(field != null && body.contentEquals(field.getText()), "Test compose text did not appear");
                View send = findDescription(root, "Send message");
                expect(send != null && send.performClick(), "Send action was unavailable");
                expect(get(activity, "pendingSms") != null, "Android did not accept the send request");
            });
            long deadline = SystemClock.uptimeMillis() + 90_000;
            boolean accepted = false;
            var shown = new java.util.concurrent.atomic.AtomicBoolean();
            while (SystemClock.uptimeMillis() < deadline) {
                try (var row = context.getContentResolver().query(Telephony.Sms.CONTENT_URI,
                        new String[]{"type", "error_code"}, "body=?", new String[]{body}, null)) {
                    if (row != null && row.moveToFirst()) {
                        int type = row.getInt(0);
                        if (type == Telephony.Sms.MESSAGE_TYPE_FAILED) {
                            throw new AssertionError("Android recorded a failed SMS, error " + row.getInt(1));
                        }
                        accepted = type == Telephony.Sms.MESSAGE_TYPE_SENT;
                    }
                }
                runChecked(() -> shown.set(hasLabel((View) get(activity, "root"), body)));
                if (accepted && shown.get()) break;
                SystemClock.sleep(160);
            }
            expect(accepted, "No positive SMS send result was recorded by Android");
            expect(shown.get(), "The sent SMS did not appear in the conversation");
            report.append("Success callback recorded in Android's Sent store and the outgoing bubble is visible.\n");
            status = Activity.RESULT_OK;
        } catch (Throwable failure) {
            report.append("FAILED: ").append(failure).append('\n');
        }
        outcome.putString("stream", "\n" + report);
        finish(status, outcome);
    }

    private static View findDescription(View view, String description) {
        if (description.contentEquals(view.getContentDescription() == null ? "" : view.getContentDescription())) return view;
        if (view instanceof ViewGroup group) {
            for (int index = 0; index < group.getChildCount(); index++) {
                View result = findDescription(group.getChildAt(index), description);
                if (result != null) return result;
            }
        }
        return null;
    }

    private void runChecked(Runnable work) {
        var failure = new java.util.concurrent.atomic.AtomicReference<Throwable>();
        runOnMainSync(() -> {
            try { work.run(); }
            catch (Throwable error) { failure.set(error); }
        });
        if (failure.get() != null) throw new AssertionError(failure.get());
    }

    private void exerciseUi() {
        Object conversations = get(activity, "conversations");
        try {
            set(activity, "conversations", conversations());
            prefs.edit().putBoolean("autoFestival", false).putBoolean("otpCleanup", false)
                .putBoolean("animation", false).putBoolean("liquidGlassDock", false).apply();
            exerciseStartupInbox();
            exerciseMatrix();
            exerciseCalendar();
            exerciseSchedulePicker();
            exerciseLargeSelection();
            exerciseInboxOptions();
            exerciseSpamDetection();
            exerciseFilters();
            exerciseOrganization();
            exerciseCarrierOtp();
            exerciseResponsiveLayout();
            exerciseTrashAndSelection();
            exerciseSettings();
            exerciseCustomization();
            exerciseFileImports();
            exerciseTyping();
            exerciseComposerRefresh();
        } finally {
            set(activity, "conversations", conversations);
        }
    }

    private void exerciseStartupInbox() {
        if (activity.checkSelfPermission(android.Manifest.permission.READ_SMS)
                != android.content.pm.PackageManager.PERMISSION_GRANTED) return;
        Object cachedConversations = get(activity, "conversations");
        Object cachedState = get(activity, "inboxState");
        try {
            set(activity, "conversations", new JSONArray());
            set(activity, "tab", 0);
            set(activity, "filter", 0);
            for (Object state : fieldConstants("inboxState")) {
                set(activity, "inboxState", state);
                invoke("render");
                View root = (View) get(activity, "root");
                String name = state.toString();
                if (name.equals("LOADED")) {
                    set(activity, "conversations", conversations());
                    invoke("refreshThreadList", new Class<?>[]{boolean.class}, true);
                    expect(root == get(activity, "root"), "Carrier result replaced the startup window");
                    View inbox = (View) get(activity, "threadList");
                    expect(hasLabel(inbox, "★  Ada Tester"), "Loaded conversation did not appear");
                    View row = ((ViewGroup) inbox).getChildAt(0);
                    invoke("refreshThreadList", new Class<?>[]{boolean.class}, false);
                    expect(row == ((ViewGroup) inbox).getChildAt(0), "Unchanged inbox rebuilt its rows");
                    set(activity, "conversations", new JSONArray());
                } else {
                    expect(hasLabel(root, "No conversations in All") == name.equals("EMPTY"),
                        "Inbox advertised an empty result in " + name);
                    if (name.equals("LOADING")) {
                        expect(hasLabel(root, "Loading phone SMS…"), "Missing loading state");
                        Object loading = get(activity, "smsLoading");
                        Object previewVisible = get(activity, "smsPreviewVisible");
                        try {
                            set(activity, "smsLoading", true);
                            JSONObject sms = chat("Early SMS", "Text first", "SMS", "Personal", false);
                            invoke("showSmsPreview", new Class<?>[]{int.class, java.util.List.class},
                                get(activity, "smsGeneration"), new java.util.ArrayList<>(java.util.List.of(sms)));
                            expect(root == get(activity, "root") && hasLabel(root, "Early SMS"),
                                "SMS did not appear before the complete carrier result");
                            expect(get(activity, "inboxState") == state && !hasLabel(root, "No conversations in All"),
                                "An SMS preview completed the inbox load prematurely");
                        } finally {
                            set(activity, "conversations", new JSONArray());
                            set(activity, "smsLoading", loading);
                            set(activity, "smsPreviewVisible", previewVisible);
                        }
                    }
                    if (name.equals("ERROR")) expect(hasLabel(root, "Could not read phone SMS. Tap to retry."), "Missing retry state");
                }
            }
            report.append("Startup inbox loading, loaded, empty and retry states. Carrier results retain the window and unchanged rows.\n");
        } finally {
            set(activity, "conversations", cachedConversations);
            set(activity, "inboxState", cachedState);
        }
    }

    private static Object[] fieldConstants(String fieldName) {
        try { return field(fieldName).getType().getEnumConstants(); }
        catch (ReflectiveOperationException error) { throw new AssertionError(error); }
    }

    private void exerciseWallpaperModes() throws java.io.IOException {
        int width = 240, height = 420;
        Bitmap frame = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(frame);
        int[] before = new int[width * height];
        int[] after = new int[width * height];
        try {
            for (int mode : new int[]{1, 2, 3}) {
                for (int scene : new int[]{2, FestivalCalendar.DIWALI, FestivalCalendar.CHRISTMAS, LunarNewYear.SCENE}) {
                    Landscape[] layer = new Landscape[1];
                    runChecked(() -> {
                        layer[0] = new Landscape(activity, scene, mode == 1, true, false, false, mode == 3);
                        layer[0].layout(0, 0, width, height);
                        frame.eraseColor(0);
                        layer[0].draw(canvas);
                        frame.getPixels(before, 0, width, 0, 0, width, height);
                    });
                    SystemClock.sleep(240);
                    runChecked(() -> {
                        frame.eraseColor(0);
                        layer[0].draw(canvas);
                        frame.getPixels(after, 0, width, 0, 0, width, height);
                    });
                    expect(!java.util.Arrays.equals(before, after),
                        "Wallpaper motion did not draw for mode " + mode + ", scene " + scene);
                    expect(java.util.Arrays.stream(after).distinct().limit(64).count() == 64,
                        "Wallpaper artwork was flattened for mode " + mode + ", scene " + scene);
                }
                for (int screen : new int[]{2, 3, 4}) {
                    runChecked(() -> {
                        prefs.edit().putInt("mode", mode).putInt("scene", 2)
                            .putBoolean("autoFestival", false).putBoolean("autoSeason", false)
                            .putBoolean("themesEnabled", true).putBoolean("classicTheme", false)
                            .putBoolean("appWallpaperEnabled", false).putBoolean("animation", true)
                            .putBoolean("fullBackground", true).apply();
                        set(activity, "selectedChat", -1);
                        set(activity, "themeCategory", 0);
                        render(screen == 4 ? 2 : screen);
                        if (screen == 4) clickLabel("Personalize");
                    });
                    SystemClock.sleep(550);
                    Bitmap screenshot = getUiAutomation().takeScreenshot();
                    expect(screenshot != null, "Could not capture mode " + mode + ", screen " + screen);
                    try (var output = context.openFileOutput("wallpaper-qa-" + mode + "-" + screen + ".png",
                        Context.MODE_PRIVATE)) {
                        expect(screenshot.compress(Bitmap.CompressFormat.PNG, 100, output), "Screenshot write failed");
                    } finally {
                        screenshot.recycle();
                    }
                }
            }
            report.append("12 Light, Dark and AMOLED artwork and animation checks passed.\n");
        } finally {
            frame.recycle();
        }
    }

    private void exerciseLightWallpapers() {
        Object original = get(activity, "conversations");
        Bitmap bitmap = Bitmap.createBitmap(360, 800, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        try {
            set(activity, "conversations", conversations());
            prefs.edit().putInt("mode", 1).putBoolean("autoFestival", false).putBoolean("autoSeason", false)
                .putBoolean("animation", false).apply();
            int renders = 0;
            for (int scene = 0; scene <= WorldThemes.MANGA; scene++) {
                if (scene > SeasonalThemes.WINTER && scene < LunarNewYear.SCENE) continue;
                for (boolean full : new boolean[]{true, false}) {
                    prefs.edit().putInt("scene", scene).putBoolean("fullBackground", full).apply();
                    for (int tab : new int[]{0, 2, 3}) {
                        render(tab);
                        expect((int) get(activity, "scene") == scene, "Wrong Light-mode scene");
                        View screen = (View) get(activity, "root");
                        screen.measure(View.MeasureSpec.makeMeasureSpec(360, View.MeasureSpec.EXACTLY),
                            View.MeasureSpec.makeMeasureSpec(800, View.MeasureSpec.EXACTLY));
                        screen.layout(0, 0, 360, 800);
                        screen.draw(canvas);
                        renders++;
                    }
                }
            }
            report.append(renders).append(" Light-mode renders across Messages, Themes and Settings with both background modes.\n");
        } finally {
            bitmap.recycle();
            set(activity, "conversations", original);
        }
    }

    private void exerciseMatrix() {
        int[] icons = (int[]) get(null, "ICONS");
        int themes = WorldThemes.MANGA + 1;
        Bitmap londonFrame = Bitmap.createBitmap(360, 520, Bitmap.Config.ARGB_8888);
        Canvas londonCanvas = new Canvas(londonFrame);
        var londonPaint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        try {
            LondonScene.motion(londonCanvas, londonPaint, 0);
            int boardingPosition = londonFrame.getPixel(166, 365);
            londonFrame.eraseColor(0);
            LondonScene.motion(londonCanvas, londonPaint, 3);
            expect(boardingPosition != 0 && londonFrame.getPixel(166, 365) != boardingPosition,
                "London ferry did not move between wallpaper frames");
        } finally {
            londonFrame.recycle();
        }
        expect(ShrineScene.journey(5 * 3600).progress() == 0, "Shrine visitors must start at the dock");
        expect(ShrineScene.journey(9 * 3600).progress() == .5f, "Shrine ascent must follow local time");
        expect(ShrineScene.journey(13 * 3600).praying(), "Shrine visitors must pause to pray");
        var returnTrip = ShrineScene.journey(17 * 3600);
        expect(returnTrip.descending() && returnTrip.progress() == .5f, "Shrine visitors must descend after praying");
        expect(ShrineScene.journey(20 * 3600).progress() == 0, "Shrine visitors must return to the dock");
        int count = 0;
        Bitmap drawing = Bitmap.createBitmap(360, 780, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(drawing);
        try {
            for (int theme = 0; theme < themes; theme++) {
                if (theme > SeasonalThemes.WINTER && theme < LunarNewYear.SCENE) continue;
                boolean newFestival = NewFestival.customArt(theme);
                int[] overrides = newFestival ? new int[]{-1, 0} :
                    java.util.stream.IntStream.range(0, NewFestival.FIRST_ICON).toArray();
                for (int icon : overrides) {
                    for (boolean full : new boolean[]{false, true}) {
                        for (int mode : newFestival || icon == 0 ? new int[]{1, 2, 3} : new int[]{2}) {
                            prefs.edit().putInt("scene", theme).putInt("iconOverride", icon)
                                .putInt("mode", mode).putBoolean("fullBackground", full).apply();
                            render(0);
                            int expectedIcon = icon >= 0 ? icon : FestivalReceiver.icon(prefs, theme);
                            expect(context.getDrawable(icons[expectedIcon]) != null, "Missing icon art");
                            expect((int) get(activity, "scene") == theme, "Wrong active theme");
                            expect((int) invoke("activeIcon") == expectedIcon, "Wrong icon");
                            View screen = (View) get(activity, "root");
                            screen.measure(View.MeasureSpec.makeMeasureSpec(360, View.MeasureSpec.EXACTLY),
                                View.MeasureSpec.makeMeasureSpec(780, View.MeasureSpec.EXACTLY));
                            screen.layout(0, 0, 360, 780);
                            screen.draw(canvas);
                            count++;
                        }
                    }
                }
            }
        } finally {
            drawing.recycle();
        }
        for (int icon = 0; icon < icons.length; icon++) {
            FestivalReceiver.updateIcon(context, icon);
            Intent launcher = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
                .setPackage(context.getPackageName());
            expect(context.getPackageManager().queryIntentActivities(launcher, 0).size() == 1,
                "Launcher icon selection exposed more than one launcher entry");
        }
        report.append(count).append(" theme × icon × background combinations rendered, ")
            .append(icons.length).append(" launcher selections.\n");
    }

    private void exerciseCalendar() {
        expect(FestivalCalendar.festivalOn(LocalDate.of(2027, 10, 31)) == FestivalCalendar.HALLOWEEN, "Halloween date");
        expect(FestivalCalendar.festivalOn(LocalDate.of(2027, 10, 29)) == FestivalCalendar.DIWALI, "Diwali date");
        expect(FestivalCalendar.festivalOn(LocalDate.of(2027, 12, 25)) == FestivalCalendar.CHRISTMAS, "Christmas date");
        expect(FestivalCalendar.festivalOn(LocalDate.of(2027, 1, 14)) == FestivalCalendar.BHOGI, "Bhogi date");
        expect(FestivalCalendar.festivalOn(LocalDate.of(2027, 1, 15)) == FestivalCalendar.SANKRANTHI, "Sankranthi date");
        expect(FestivalCalendar.festivalOn(LocalDate.of(2027, 1, 16)) == FestivalCalendar.KANUMA, "Kanuma date");
        expect(FestivalCalendar.resolve(LocalDate.of(2027, 10, 31), 0, false, "") == 0, "Automatic off");
        expect(FestivalCalendar.resolve(LocalDate.of(2027, 10, 31), 0, true, "2027-10-31") == 0, "Manual override");
        expect(FestivalCalendar.resolve(LocalDate.of(2027, 10, 31), 0, true, "") == FestivalCalendar.HALLOWEEN,
            "Automatic Halloween");
        expect(FestivalCalendar.festivalOn(LocalDate.of(2027, 3, 22)) == NewFestival.HOLI, "Holi date");
        expect(FestivalCalendar.festivalOn(LocalDate.of(2027, 4, 7)) == NewFestival.UGADI, "Ugadi date");
        expect(FestivalCalendar.festivalOn(LocalDate.of(2027, 9, 4)) == NewFestival.GANESH, "Ganesh date");
        expect(FestivalCalendar.festivalOn(LocalDate.of(2027, 9, 12)) == NewFestival.ONAM, "Onam date");
        for (int day = 0; day < 9; day++) {
            expect(FestivalCalendar.festivalOn(LocalDate.of(2027, 9, 30).plusDays(day)) ==
                NewFestival.NAVARATRI + day, "Navaratri day " + (day + 1));
        }
        render(2);
        View themePage = (View) get(activity, "root");
        expect(hasLabel(themePage, "Spring Bloom") || hasLabel(themePage, "Spring Bloom ✓"),
            "Seasonal themes should appear directly on the Themes page");
        clickLabel(hasLabel(themePage, "Navaratri · Nine days ✓") ? "Navaratri · Nine days ✓" : "Navaratri · Nine days");
        var picker = (android.app.Dialog) get(activity, "glassDialog");
        for (int day = 0; day < 9; day++) {
            String name = (day + 1) + " · " + NewFestival.art(NewFestival.NAVARATRI + day).name();
            View menu = picker.getWindow().getDecorView();
            expect(hasLabel(menu, name) || hasLabel(menu, name + " ✓"), "Missing Navaratri picker day " + (day + 1));
        }
        picker.dismiss();
        clickLabel("Featured");
        View filteredThemePage = (View) get(activity, "root");
        expect(hasLabel(filteredThemePage, "Purple Night") || hasLabel(filteredThemePage, "Purple Night ✓"),
            "Featured filter must retain its previews");
        expect(!hasLabel(filteredThemePage, "Spring Bloom") && !hasLabel(filteredThemePage, "Spring Bloom ✓"),
            "Featured filter must not add unrelated seasonal previews");
        clickLabel("Personalize");
        View optionsPage = (View) get(activity, "root");
        expect(hasLabel(optionsPage, "Colors") && hasLabel(optionsPage, "App wallpaper")
            && hasLabel(optionsPage, "Automatic Themes") && hasLabel(optionsPage, "Appearance"),
            "Personalization shortcuts should be accessible without scrolling every theme");
        android.widget.ScrollView galleryScroll = optionsPage.findViewById(android.R.id.list);
        expect(galleryScroll != null, "Missing scrollable theme body");
        int expectedClearance = (int) invoke("dp", new Class<?>[]{float.class},
            (boolean) invoke("festivalDockHasBottomLane") ? 112f : 91f);
        expect(galleryScroll.getChildAt(0).getPaddingBottom() >= expectedClearance,
            "Last theme controls must scroll above the dock");
        clickLabel("All");
        View restoredThemePage = (View) get(activity, "root");
        expect(hasLabel(restoredThemePage, "Spring Bloom") || hasLabel(restoredThemePage, "Spring Bloom ✓"),
            "All themes must be recoverable after filtering");
        report.append("Theme category shortcuts, complete gallery recovery and dock clearance checked.\n");
        for (int month = 1; month <= 12; month++) {
            int season = SeasonalThemes.current(LocalDate.of(2027, month, 1), 0);
            expect(SeasonalThemes.includes(season), "Missing India season");
        }
        expect(SeasonalThemes.current(LocalDate.of(2027, 1, 1), 1) == SeasonalThemes.WINTER, "Northern winter");
        expect(SeasonalThemes.current(LocalDate.of(2027, 1, 1), 2) == SeasonalThemes.SUMMER, "Southern summer");
        var automatic = context.getSharedPreferences("seasonal_calendar_qa", Context.MODE_PRIVATE);
        try {
            automatic.edit().putBoolean("autoSeason", true).putBoolean("autoFestival", true)
                .putInt("seasonRegion", 0).putInt("scene", 1).commit();
            expect(FestivalReceiver.scene(automatic, LocalDate.of(2027, 12, 25)) == FestivalCalendar.CHRISTMAS,
                "Festival did not take priority over season");
            expect(FestivalReceiver.scene(automatic, LocalDate.of(2027, 12, 26)) == SeasonalThemes.DEW,
                "Season did not resume after festival");
            automatic.edit().putString("festivalOverrideDay", "2027-12-25").commit();
            expect(FestivalReceiver.scene(automatic, LocalDate.of(2027, 12, 25)) == 1,
                "Manual override did not take priority");
            var restored = context.getSharedPreferences("seasonal_calendar_qa", Context.MODE_PRIVATE);
            expect(restored.getBoolean("autoSeason", false), "Seasonal setting did not persist");
            automatic.edit().putInt("scene", 30).putInt("featuredScene", 30)
                .putBoolean("autoSeason", false).putBoolean("autoFestival", false).commit();
            expect(FestivalReceiver.scene(automatic, LocalDate.of(2027, 12, 25)) == 1,
                "Removed featured theme did not fall back to Mountain");
        } finally { automatic.edit().clear().commit(); }
        report.append("Festival dates, automatic mode and manual override.\n");
    }

    private void exerciseSchedulePicker() {
        var scheduled = new java.util.concurrent.atomic.AtomicLong();
        invoke("showSchedulePicker", new Class<?>[]{java.util.function.LongConsumer.class},
            (java.util.function.LongConsumer) scheduled::set);
        var dialog = (android.app.Dialog) get(activity, "glassDialog");
        try {
            View root = dialog.getWindow().getDecorView();
            View next = findDescription(root, "Next month");
            expect(next != null && next.performClick(), "Next month control could not be used");
            var nextMonth = java.time.LocalDate.now().plusMonths(1).withDayOfMonth(1);
            String dateDescription = nextMonth.format(java.time.format.DateTimeFormatter
                .ofLocalizedDate(java.time.format.FormatStyle.FULL));
            View date = findDescription(root, dateDescription);
            expect(date != null && date.performClick(), "Future date was not available in the calendar");
            var hours = (EditText) findDescription(root, "Hour");
            var minutes = (EditText) findDescription(root, "Minute");
            expect(hours != null && minutes != null, "Time fields were not visible");
            hours.setText("99");
            clickDialogLabel("Schedule message");
            expect(hours.getError() != null && scheduled.get() == 0, "An invalid hour was accepted");
            hours.setText("09");
            minutes.setText("15");
            clickDialogLabel("Schedule message");
            var chosen = java.time.Instant.ofEpochMilli(scheduled.get()).atZone(java.time.ZoneId.systemDefault());
            expect(chosen.toLocalDate().equals(nextMonth) && chosen.getHour() % 12 == 9 && chosen.getMinute() == 15,
                "Schedule picker returned the wrong date or time");
        } finally {
            dialog.dismiss();
        }
        report.append("Schedule sheet: month navigation, date selection, time validation and confirmation.\n");
    }

    private void exerciseLargeSelection() {
        Object saved = get(activity, "conversations");
        int oldFilter = (int) get(activity, "filter");
        try {
            JSONArray threads = new JSONArray();
            for (int index = 0; index < 120; index++) {
                threads.put(chat("Selection fixture " + index, "Message", "SMS", "Personal", false));
            }
            set(activity, "conversations", threads);
            set(activity, "filter", 2);
            render(0);
            layoutSelectionRoot();
            var scroll = selectionScroll();
            scroll.scrollTo(0, 2300);
            int expected = scroll.getScrollY();
            expect(expected == 2300, "Large inbox did not scroll");
            ViewGroup threadsList = (ViewGroup) get(activity, "threadList");
            for (int index = 0; index < threadsList.getChildCount(); index++) {
                View thread = threadsList.getChildAt(index);
                if (thread.getTop() < expected) continue;
                expect(thread.performClick(), "Could not open the scrolled inbox row");
                expect((int) get(activity, "selectedChat") >= 0, "Scrolled inbox row did not open");
                invoke("back");
                layoutSelectionRoot();
                expect(selectionScroll().getScrollY() == expected, "Closing a message reset the inbox scroll");
                break;
            }
            invoke("selectThread", new Class<?>[]{int.class}, 40);
            layoutSelectionRoot();
            expect(selectionScroll().getScrollY() == expected, "Long press changed inbox scroll");
            for (int index = 41; index < 65; index++) invoke("selectThread", new Class<?>[]{int.class}, index);
            for (int index = 48; index < 55; index++) invoke("selectThread", new Class<?>[]{int.class}, index);
            expect(selectionScroll().getScrollY() == expected, "Rapid selection changed inbox scroll");
            expect(((java.util.Set<?>) get(activity, "selectedThreads")).size() == 18, "Selection count changed offscreen");
            invoke("back");
            layoutSelectionRoot();
            expect(selectionScroll().getScrollY() == expected && (int) get(activity, "filter") == 2,
                "Back did not preserve category and scroll");
            invoke("inboxOptions");
            View menu = ((android.app.Dialog) get(activity, "glassDialog")).getWindow().getDecorView();
            for (String option : new String[]{"Mark all as read", "Select conversations", "Archived", "Spam & blocked",
                    "Scheduled messages", "Recently deleted"}) expect(hasLabel(menu, option), "Missing inbox action " + option);
            clickDialogLabel("Select conversations");
            layoutSelectionRoot();
            expect(selectionScroll().getScrollY() == expected && hasLabel((View) get(activity, "root"), "0 selected"),
                "Select conversations lost inbox position");
            invoke("back");
        } finally {
            set(activity, "conversations", saved);
            set(activity, "filter", oldFilter);
            render(0);
        }
        report.append("120 conversations: rapid selection, offscreen selections, scroll position, category and Back.\n");
    }

    private void exerciseInboxOptions() {
        Object saved = get(activity, "conversations");
        int filter = (int) get(activity, "filter");
        String blockedSender = "+12025550197";
        try {
            JSONObject unread = chat("Unread fixture", "Hello", "SMS", "Personal", false)
                .put("unread", 2).put("number", "+12025550196");
            JSONObject archived = chat("Archived fixture", "Kept", "SMS", "Personal", false)
                .put("archived", true).put("unread", 1);
            JSONObject blocked = chat("Blocked fixture", "Silenced", "SMS", "Personal", false)
                .put("number", blockedSender);
            BlockedSenders.set(context, blockedSender, true);
            set(activity, "conversations", new JSONArray().put(unread).put(archived).put(blocked));
            set(activity, "filter", 0);
            render(0);
            View root = (View) get(activity, "root");
            expect(!hasLabel(root, "Archived fixture") && !hasLabel(root, "Blocked fixture"), "Hidden thread leaked into Inbox");
            invoke("inboxOptions");
            clickDialogLabel("Mark all as read");
            clickDialogLabel("Cancel");
            expect(unread.optInt("unread") == 2, "Cancel changed read state");
            invoke("inboxOptions");
            clickDialogLabel("Mark all as read");
            clickDialogLabel("Mark as read");
            expect(unread.optInt("unread") == 0 && archived.optInt("unread") == 1, "Mark all as read changed wrong threads");
            for (String[] pair : new String[][]{{"Archived", "Archived fixture"}, {"Spam & blocked", "Blocked fixture"},
                    {"Scheduled messages", "Scheduled SMS"}, {"Recently deleted", "Recently deleted"}}) {
                invoke("inboxOptions");
                clickDialogLabel(pair[0]);
                var dialog = (android.app.Dialog) get(activity, "glassDialog");
                expect(dialog.isShowing() && hasLabel(dialog.getWindow().getDecorView(), pair[1]), "Inbox option failed: " + pair[0]);
                dialog.dismiss();
            }
            render(1);
            root = (View) get(activity, "root");
            expect(findDescription(root, "Inbox options").performClick(), "People inbox options unavailable");
            ((android.app.Dialog) get(activity, "glassDialog")).dismiss();
            expect(findDescription(root, "New conversation").performClick(), "People compose unavailable");
            var composer = (android.app.Dialog) get(activity, "glassDialog");
            expect(hasLabel(composer.getWindow().getDecorView(), "New conversation"), "People compose did not open");
            composer.dismiss();
            expect(findDescription(root, "Search messages").performClick(), "People search unavailable");
            root = (View) get(activity, "root");
            var search = (EditText) root.findViewById(android.R.id.input);
            search.setText("Hello");
            expect(hasLabel(root, "Unread fixture"), "People search missed a numbered conversation");
            search.setText("different");
            expect(!hasLabel(root, "Unread fixture"), "People search retained an unrelated conversation");
            invoke("closeSearch");
        } catch (org.json.JSONException error) {
            throw new AssertionError(error);
        } finally {
            BlockedSenders.set(context, blockedSender, false);
            set(activity, "conversations", saved);
            set(activity, "filter", filter);
            render(0);
        }
        report.append("All six inbox actions, mark-read confirmation, archive and blocked inbox isolation.\n");
    }

    private void exerciseSpamDetection() {
        expect(SpamDetection.matches("+919876543210", "SBI: Review your account"), "Bank sender mismatch was missed");
        expect(!SpamDetection.matches("AD-SBIINB-S", "SBI: Review your account"), "Sender header was mistaken for a number");
        expect(!SpamDetection.matches("+919876543210", "I will meet you at SBI"), "Ordinary bank mention was flagged");
        expect(SpamDetection.matches("Urgent: update your KYC at https://example.com"), "KYC scam was missed");
        expect(SpamDetection.matches("Your electricity service will be disconnected https://example.com"),
            "Disconnection scam was missed");
        expect(SpamDetection.matches("Your parcel is held. Details https://example.com"), "Parcel scam was missed");
        expect(LinkSafety.inspect("https://example.com@fake.xyz/") == null, "Link allowed misleading user info");
        var unsafe = LinkSafety.inspect("https://sbi-secure-login.xyz/file.apk");
        expect(unsafe != null && unsafe.domain().equals("sbi-secure-login.xyz") && unsafe.warnings().size() == 3,
            "Link checker missed the domain, impersonation or installer");
        expect(LinkSafety.inspect("https://bit.ly/example").warnings().size() == 1, "Shortener warning missing");
        expect(!SpamDetection.reason("Download https://example.com/update.apk").isEmpty() &&
            !SpamDetection.matches("Download https://example.com/update.apk"), "Bare APK links should warn without filtering");
        expect(SpamDetection.matches("Part-time job: pay registration fee at https://example.com"),
            "Upfront-fee job message was missed");
        String sender = "+12025550182";
        String scam = "Final warning: your account will be suspended. Verify your bank immediately: https://example.invalid";
        expect(SpamDetection.matches(scam), "Likely phishing was missed");
        expect(!SpamDetection.matches("Today only: see https://example.invalid"), "Ordinary promotion was flagged");
        expect(!SpamDetection.matches(scam + " Your OTP is 483921"), "An OTP was flagged as spam");
        Object saved = get(activity, "conversations");
        int filter = (int) get(activity, "filter");
        boolean hadPreference = prefs.contains(SpamDetection.ENABLED);
        boolean wasEnabled = SpamDetection.enabled(context);
        try {
            prefs.edit().remove(SpamDetection.ENABLED).apply();
            expect(SpamDetection.enabled(context), "Spam detection should default to on");
            JSONObject chat = chat(sender, scam, "SMS", "Personal", false)
                .put("device", true).put("threadKey", "qa-spam-thread").put("number", sender).put("rawAddress", sender);
            set(activity, "conversations", new JSONArray().put(chat));
            set(activity, "filter", 0);
            prefs.edit().putBoolean(SpamDetection.ENABLED, false).apply();
            expect(!SpamDetection.enabled(context), "Saved spam detection opt-out was ignored");
            render(0);
            expect(hasLabel((View) get(activity, "root"), sender), "Opt-out hid a sender");
            if (context.checkSelfPermission(android.Manifest.permission.READ_CONTACTS)
                    != android.content.pm.PackageManager.PERMISSION_GRANTED) return;
            render(3);
            clickLabel("Pixel Shield");
            clickDialogLabel("Automatic spam detection");
            clickDialogLabel("Spam");
            expect(!hasLabel(dialogContent(), "Automatic spam detection"), "Spam repeats the automatic detection setting");
            expect(hasLabel(dialogContent(), sender), "Suspected spam did not reach Spam");
            set(activity, "tab", 0);
            clickDialogLabel(sender);
            invoke("conversationOptions", new Class<?>[]{JSONObject.class}, chat);
            clickDialogLabel("Not spam");
            expect(hasLabel((View) get(activity, "root"), sender), "Not spam did not restore the sender");
            report.append("Default-on spam detection, saved opt-out, scam classification, OTP exemption and Not spam restoration.\n");
        } catch (org.json.JSONException error) {
            throw new AssertionError(error);
        } finally {
            context.getSharedPreferences("trusted_sms", Context.MODE_PRIVATE).edit()
                .remove(BlockedSenders.key(sender)).apply();
            if (hadPreference) prefs.edit().putBoolean(SpamDetection.ENABLED, wasEnabled).apply();
            else prefs.edit().remove(SpamDetection.ENABLED).apply();
            set(activity, "conversations", saved);
            set(activity, "filter", filter);
            render(0);
        }
    }

    private android.widget.ScrollView selectionScroll() {
        return (android.widget.ScrollView) ((View) get(activity, "threadList")).getParent();
    }

    private void layoutSelectionRoot() {
        View root = (View) get(activity, "root");
        root.measure(View.MeasureSpec.makeMeasureSpec(780, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(1500, View.MeasureSpec.EXACTLY));
        root.layout(0, 0, 780, 1500);
    }

    private void exerciseFilters() {
        JSONArray data = (JSONArray) get(activity, "conversations");
        JSONObject person = data.optJSONObject(0);
        JSONObject otp = data.optJSONObject(1);
        JSONObject update = data.optJSONObject(2);
        JSONObject photo = data.optJSONObject(3);
        JSONObject internet = data.optJSONObject(4);
        JSONObject[] matches = {person, person, person, otp, person, photo, internet, update, person};
        for (int i = 0; i < matches.length; i++) {
            set(activity, "filter", i);
            expect((boolean) invoke("inCategory", new Class<?>[]{JSONObject.class}, matches[i]), "Filter " + i);
        }
        set(activity, "filter", 3);
        expect(!(boolean) invoke("inCategory", new Class<?>[]{JSONObject.class}, person), "Personal chat in OTP");
        set(activity, "filter", 0);
        for (String query : new String[]{"Ada Tester", "2025550147", "library tonight", "from:ada library"}) {
            set(activity, "query", query);
            LinearLayout results = new LinearLayout(activity);
            invoke("populateInbox", new Class<?>[]{LinearLayout.class}, results);
            expect(hasLabel(results, "★  Ada Tester"), "Search did not match a fixture");
            expect(!hasLabel(results, "Bank OTP"), "Search returned an unrelated fixture");
        }
        set(activity, "query", "");
        for (int digits = 4; digits <= 8; digits++) {
            String code = "1".repeat(digits);
            expect(OtpCodes.find("Your verification code is " + code).equals(code), "OTP length " + digits);
        }
        expect(OtpCodes.find("Order 612345 was delivered").isEmpty(), "Order number mistaken for OTP");
        expect(OtpCodes.find("Indane DAC 0042").equals("0042"), "Four-digit DAC lost its leading zeros");
        expect(OtpCodes.find("Indane DAC: 045678").equals("045678"), "Six-digit DAC was missed");
        expect(OtpCodes.find("Indane DAC 12345").isEmpty(), "Invalid DAC length was accepted");
        expect(OtpCodes.findForExpiry("Indane DAC 045678").isEmpty(), "DAC changed existing expiry eligibility");
        expect("045678".equals(OtpCodes.find("Indane delivery OTP (DAC): ___045678")), "Gas DAC was not extracted");
        expect(OtpCodes.findForExpiry("Indane delivery OTP (DAC): ___045678").isEmpty(),
            "A delivery access code must survive time-based cleanup even if the SMS calls it an OTP");
        expect("045678".equals(OtpCodes.findForExpiry("Your login OTP is 045678")),
            "Regular OTPs should remain eligible for time-based cleanup");
        String[][] handover = {
            {"Order AB-4521. Delivery code: 789012.", "789012"},
            {"Your pickup PIN is 0042", "0042"},
            {"Your handover verification code is 000123", "000123"},
            {"OTP for your parcel delivery: 012345", "012345"},
            {"OTP 123456 for your order delivery.", "123456"},
            {"Your OTP is 393939. Share with your delivery executive on arrival.", "393939"}
        };
        for (String[] sample : handover) {
            expect(sample[1].equals(OtpCodes.find(sample[0])), "Delivery/pickup extraction failed: " + sample[0]);
            expect(OtpCodes.isDeliveryCode(sample[0]) && OtpCodes.findForExpiry(sample[0]).isEmpty(),
                "Delivery/pickup code eligible for time-based cleanup: " + sample[0]);
        }
        expect(!OtpCodes.isDeliveryCode("Your login OTP is 045678. Track delivery of your statement online."),
            "Unrelated delivery mention exempted a login OTP");
        expect(!OtpCodes.isDeliveryCode("Your transaction OTP is 123456. Do not share with a delivery agent."),
            "A payment OTP was mistaken for a delivery code");
        var tokens = MessageTokens.extract("DAC 0042. Visit https://example.com/redeem or call +1-202-555-0187.", "0042");
        expect(tokens.size() == 3 && tokens.get(0).value().equals("0042") && tokens.get(0).sensitive() &&
            tokens.get(1).value().equals("https://example.com/redeem") &&
            tokens.get(2).value().equals("+1-202-555-0187"), "Glass bubbles did not isolate the three copy values");
        report.append("Name, number and body search, nine filters, and 4–8 digit OTP detection.\n");
    }

    private void exerciseCarrierOtp() {
        Object original = get(activity, "conversations");
        try {
            long now = System.currentTimeMillis();
            JSONObject conversation = chat("Carrier OTP fixture", "Your verification code is 482619", "SMS", "", false)
                .put("device", true).put("threadKey", "otp-qa");
            JSONObject old = conversation.optJSONArray("messages").optJSONObject(0)
                .put("receivedAt", now - 25 * 3_600_000L).put("smsId", 991);
            JSONObject recent = new JSONObject().put("body", "Your verification code is 123456")
                .put("receivedAt", now - 23 * 3_600_000L).put("smsId", 992);
            conversation.optJSONArray("messages").put(recent);
            JSONObject delayed = new JSONObject().put("body", "Invoice details. Indane booking no. 91827364. DAC: 045678")
                .put("receivedAt", now - 73 * 3_600_000L).put("smsId", 994).put("rawAddress", "VM-INDANE-S");
            JSONObject delivered = new JSONObject().put("body", "Indane cylinder booking no. 91827364 was delivered successfully.")
                .put("receivedAt", now - 2 * 3_600_000L).put("smsId", 995).put("rawAddress", "VM-INDANE-S");
            JSONObject pickup = new JSONObject().put("body", "Your pickup PIN is 0042")
                .put("receivedAt", now - 49 * 3_600_000L).put("smsId", 996).put("rawAddress", "VM-COURIER-S");
            JSONObject otherRef = new JSONObject().put("body", "Booking no. 91827365. DAC: 0022")
                .put("receivedAt", now - 49 * 3_600_000L).put("smsId", 997).put("rawAddress", "VM-INDANE-S")
                .put("subscriptionId", 1);
            JSONObject anotherSim = new JSONObject().put("body", "Booking no. 91827364. DAC: 0033")
                .put("receivedAt", now - 49 * 3_600_000L).put("smsId", 998).put("rawAddress", "VM-INDANE-S")
                .put("subscriptionId", 2);
            delayed.put("subscriptionId", 1);
            delivered.put("subscriptionId", 1);
            conversation.optJSONArray("messages").put(delayed).put(delivered).put(pickup).put(otherRef).put(anotherSim);
            JSONObject local = chat("Local OTP fixture", "Your OTP is 654321", "SMS", "", false);
            JSONObject localOld = local.optJSONArray("messages").optJSONObject(0)
                .put("receivedAt", now - 49 * 3_600_000L);
            JSONObject localDelivery = new JSONObject().put("body", "Your OTP 000123 for your delivery")
                .put("receivedAt", now - 73 * 3_600_000L);
            local.optJSONArray("messages").put(localDelivery);
            prefs.edit().putBoolean("otpCleanup", true).apply();
            set(activity, "conversations", new JSONArray().put(conversation).put(local));
            invoke("cleanUp", new Class<?>[]{boolean.class}, false);
            expect(old.optLong("deletedAt") > 0 && recent.optLong("deletedAt") == 0,
                "Carrier OTP cutoff did not archive only the old code");
            expect(delayed.optLong("deletedAt") == 0 && delivered.optLong("deletedAt") == 0 &&
                pickup.optLong("deletedAt") == 0 && otherRef.optLong("deletedAt") == 0 &&
                anotherSim.optLong("deletedAt") == 0,
                "Delivery/pickup messages disappeared despite delayed delivery or confirmation");
            expect(localOld.optLong("deletedAt") > 0 && localDelivery.optLong("deletedAt") == 0,
                "Local cleanup should archive regular OTPs, not delivery codes");
            invoke("setMessageDeleted", new Class<?>[]{JSONObject.class, JSONObject.class, long.class}, conversation, old, 0L);
            invoke("cleanUp", new Class<?>[]{boolean.class}, false);
            expect(old.optLong("deletedAt") == 0, "Restored carrier OTP was immediately archived again");

            JSONObject reloaded = new JSONObject(conversation.toString()).put("activity", now + 1);
            invoke("putThreadFlag", new Class<?>[]{JSONObject.class, String.class, Object.class}, conversation, "deletedAt", now);
            reloaded.getJSONArray("messages").put(new JSONObject().put("body", "New message").put("smsId", 993)
                .put("receivedAt", now + 1));
            invoke("applyDeviceFlags", new Class<?>[]{JSONObject.class}, reloaded);
            expect(reloaded.optLong("deletedAt") == 0 && reloaded.getJSONArray("messages").getJSONObject(0).optLong("deletedAt") > 0 &&
                reloaded.getJSONArray("messages").getJSONObject(
                    reloaded.getJSONArray("messages").length() - 1).optLong("deletedAt") == 0,
                "A new carrier message was hidden by a previously archived conversation");
            report.append("Carrier/local OTP cutoff, delivery and pickup retention at 49–73 hours despite confirmation, restored-code exemption, and new messages after thread deletion.\n");
        } catch (org.json.JSONException error) { throw new AssertionError(error); }
        finally {
            prefs.edit().putBoolean("otpCleanup", false).apply();
            set(activity, "conversations", original);
        }
    }

    private void exerciseResponsiveLayout() {
        android.graphics.Rect bounds = activity.getWindowManager().getCurrentWindowMetrics().getBounds();
        var config = activity.getResources().getConfiguration();
        int width = bounds.width();
        int height = bounds.height();
        for (int tab : new int[]{0, 1, 2, 3}) {
            set(activity, "selectedChat", -1);
            render(tab);
            View root = (View) get(activity, "root");
            View page = (View) get(activity, "page");
            root.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
            root.layout(0, 0, width, height);
            expect(page.getWidth() > 0 && page.getWidth() <= width, "Tab overflowed the device width");
            expect(Math.abs(page.getLeft() + page.getRight() - width - root.getPaddingLeft() + root.getPaddingRight()) < 6, "Tab was not centered");
            if (config.screenWidthDp > 900) {
                int cap = Math.round(activity.getResources().getDisplayMetrics().density * 820);
                expect(page.getWidth() <= cap, "Tablet tab exceeded its readable width");
            }
        }
        set(activity, "selectedChat", 0);
        render(0);
        View root = (View) get(activity, "root");
        root.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
        root.layout(0, 0, width, height);
        View send = findDescription(root, "Send message");
        expect(send != null && send.getWidth() > 0 && send.getHeight() > 0, "Conversation send action had no layout");
        set(activity, "selectedChat", -1);
        report.append("All tabs and composer fit at ").append(config.screenWidthDp).append(" × ")
            .append(config.screenHeightDp).append(" dp.\n");
    }

    private void exerciseCarrierTrashProvider() {
        expect(android.os.Build.MODEL.startsWith("sdk_gphone"), "Carrier deletion QA requires an isolated emulator");
        expect(NativeMms.isDefault(context), "Carrier deletion QA requires the default SMS role");
        var resolver = context.getContentResolver();
        long now = System.currentTimeMillis();
        String address = "+12025550188";
        long thread = Telephony.Threads.getOrCreateThreadId(context, address);
        var inserted = new java.util.ArrayList<android.net.Uri>();
        try {
            for (long time : new long[]{now - 10_000, now - 1_000, now + 1}) {
                var values = new android.content.ContentValues();
                values.put("thread_id", thread);
                values.put("address", address);
                values.put("body", "Synthetic carrier trash fixture");
                values.put("date", time);
                android.net.Uri uri = resolver.insert(Telephony.Sms.Inbox.CONTENT_URI, values);
                expect(uri != null, "Could not create the emulator SMS fixture");
                inserted.add(uri);
            }
            String key = Long.toString(thread);
            long target = android.content.ContentUris.parseId(inserted.get(0));
            long retained = android.content.ContentUris.parseId(inserted.get(1));
            try {
                JSONObject removed = new JSONObject().put(Long.toString(target), now - CarrierTrash.RETENTION - 1)
                    .put(Long.toString(retained), now - CarrierTrash.RETENTION + 1_000);
                JSONObject state = new JSONObject().put(key, new JSONObject().put("messages", removed));
                var eligible = CarrierTrash.pending(state, now);
                expect(eligible.size() == 1 && eligible.get(0).id() == target, "30-day retention selected the wrong SMS");
                eligible.get(0).delete(resolver);
                CarrierTrash.finish(state, eligible.get(0));
                expect(!removed.has(Long.toString(target)) && removed.has(Long.toString(retained)),
                    "Successful physical deletion left a stale tombstone");
            } catch (org.json.JSONException error) { throw new AssertionError(error); }
            expect(!rowExists(inserted.get(0)) && rowExists(inserted.get(1)) && rowExists(inserted.get(2)),
                "Individual permanent delete removed the wrong message");
            new CarrierTrash.Purge(key, 0, now, 0).delete(resolver);
            expect(!rowExists(inserted.get(1)) && rowExists(inserted.get(2)),
                "Conversation purge removed a newer message or left an older one");
            var multimedia = new android.content.ContentValues();
            multimedia.put("thread_id", thread);
            multimedia.put("date", now / 1000);
            multimedia.put("msg_box", 1);
            multimedia.put("m_type", 132);
            android.net.Uri mms = resolver.insert(Telephony.Mms.Inbox.CONTENT_URI, multimedia);
            expect(mms != null, "Could not create the emulator MMS fixture");
            inserted.add(mms);
            long mmsId = android.content.ContentUris.parseId(mms);
            var part = new android.content.ContentValues();
            part.put("ct", "text/plain");
            part.put("text", "Synthetic MMS attachment");
            android.net.Uri partUri = resolver.insert(android.net.Uri.parse("content://mms/" + mmsId + "/part"), part);
            expect(partUri != null && rowExists(partUri), "Could not create the emulator MMS part");
            var from = new android.content.ContentValues();
            from.put("address", address);
            from.put("type", 137);
            from.put("charset", 106);
            expect(resolver.insert(android.net.Uri.parse("content://mms/" + mmsId + "/addr"), from) != null,
                "Could not create the emulator MMS sender");
            var scoped = (java.util.List<?>) invoke("readDeviceSms",
                new Class<?>[]{int.class, java.util.concurrent.Future.class, boolean.class, String.class, int.class},
                (int) get(activity, "smsGeneration"), null, false, key, 50);
            expect(scoped.size() == 1 && ((JSONObject) scoped.get(0)).optString("threadKey").equals(key) &&
                ((JSONObject) scoped.get(0)).optJSONArray("messages").length() == 2,
                "On-demand loading did not return the selected SMS and MMS thread");
            new CarrierTrash.Purge(key, -mmsId, now, 0).delete(resolver);
            expect(!rowExists(mms) && !rowExists(partUri), "MMS purge left a message or attachment behind");
            report.append("Verified SMS and MMS provider deletion, attachment cleanup, and preservation of newer arrivals.\n");
        } finally {
            for (android.net.Uri each : inserted) resolver.delete(each, null, null);
        }
    }

    private boolean rowExists(android.net.Uri uri) {
        try (var row = context.getContentResolver().query(uri, new String[]{"_id"}, null, null, null)) {
            return row != null && row.moveToFirst();
        }
    }

    private void exerciseOrganization() {
        try {
            JSONObject original = chat("Carrier fixture", "Hello", "SMS", "", false)
                .put("device", true).put("threadKey", "pixel-qa")
                .put("rawAddress", FIXTURE_SENDER);
            JSONObject message = original.getJSONArray("messages").getJSONObject(0)
                .put("smsId", 901).put("providerUnread", true);
            String copy = original.toString();
            invoke("applyDeviceFlags", new Class<?>[]{JSONObject.class}, original);
            expect(original.optInt("unread") == 1, "Initial unread status");
            invoke("markRead", new Class<?>[]{JSONObject.class}, original);
            invoke("setMessageDeleted", new Class<?>[]{JSONObject.class, JSONObject.class, long.class},
                original, message, System.currentTimeMillis());
            invoke("putThreadFlag", new Class<?>[]{JSONObject.class, String.class, Object.class},
                original, "deletedAt", System.currentTimeMillis());
            JSONObject reloaded = new JSONObject(copy);
            invoke("applyDeviceFlags", new Class<?>[]{JSONObject.class}, reloaded);
            expect(reloaded.optLong("deletedAt") > 0, "Conversation delete did not persist");
            expect(reloaded.getJSONArray("messages").getJSONObject(0).optLong("deletedAt") > 0,
                "Message delete did not persist");
            invoke("putThreadFlag", new Class<?>[]{JSONObject.class, String.class, Object.class},
                original, "deletedAt", 0L);
            invoke("setMessageDeleted", new Class<?>[]{JSONObject.class, JSONObject.class, long.class},
                original, message, 0L);
            reloaded = new JSONObject(copy);
            invoke("applyDeviceFlags", new Class<?>[]{JSONObject.class}, reloaded);
            expect(reloaded.optLong("deletedAt") == 0 && reloaded.optInt("unread") == 0 &&
                reloaded.getJSONArray("messages").getJSONObject(0).optLong("deletedAt") == 0,
                "Read state or restore failed");
            report.append("Read state, message deletion and restoration, and conversation deletion and restoration.\n");
        } catch (org.json.JSONException error) { throw new AssertionError(error); }
    }

    private void exerciseTrashAndSelection() {
        try {
            JSONArray original = (JSONArray) get(activity, "conversations");
            JSONObject first = chat("Trash QA One", "Deleted text one", "SMS", "", false);
            JSONObject second = chat("Trash QA Two", "Deleted text two", "SMS", "", false);
            JSONObject active = chat("Organize QA", "Active", "SMS", "", true).put("pinned", true);
            set(activity, "conversations", new JSONArray().put(first).put(second).put(active));
            try {
                first.put("deletedAt", System.currentTimeMillis());
                second.getJSONArray("messages").getJSONObject(0).put("deletedAt", System.currentTimeMillis());
                render(3);
                clickLabel("Recently deleted");
                View trash = dialogContent();
                var arrows = new java.util.ArrayList<View>();
                trash.findViewsWithText(arrows, "Expand deleted item", View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION);
                expect(arrows.size() == 2 && arrows.get(0).performClick() && dialogContent() == trash &&
                    "Collapse deleted item".contentEquals(arrows.get(0).getContentDescription()),
                    "Trash arrow did not expand in place");
                expect(hasLabel(trash, "Translate with Google"), "Expanded trash entry offers no translation action");
                clickDialogLabel("Trash QA Two");
                expect(second.getJSONArray("messages").getJSONObject(0).optLong("deletedAt") > 0,
                    "Opening trash preview restored the message");
                clickDialogLabel("Back to recently deleted");
                longPressDialogLabel("Trash QA One");
                clickDialogLabel("Trash QA Two");
                clickDialogLabel("Restore selected");
                expect(first.optLong("deletedAt") == 0 && second.getJSONArray("messages").getJSONObject(0)
                    .optLong("deletedAt") == 0, "Bulk restore did not restore both items");
                first.put("deletedAt", System.currentTimeMillis());
                second.getJSONArray("messages").getJSONObject(0).put("deletedAt", System.currentTimeMillis());
                invoke("recentlyDeleted");
                clickDialogLabel("Delete all");
                clickDialogLabel("Cancel");
                expect(hasLabel(dialogContent(), "Trash QA One") && hasLabel(dialogContent(), "Trash QA Two"),
                    "Cancel Delete all removed items");
                longPressDialogLabel("Trash QA One");
                clickDialogLabel("Trash QA Two");
                clickDialogLabel("Delete selected");
                clickDialogLabel("Cancel");
                expect(hasLabel(dialogContent(), "2 selected"), "Cancel lost bulk selection");
                clickDialogLabel("Clear selection");
                clickDialogLabel("Delete all");
                clickDialogLabel("Delete permanently");
                JSONArray remaining = (JSONArray) get(activity, "conversations");
                expect(remaining.length() == 2 && second.getJSONArray("messages").length() == 0,
                    "Bulk delete did not remove just the selected entries");
                ((android.app.Dialog) get(activity, "glassDialog")).dismiss();
                int activeIndex = 1;
                invoke("selectThread", new Class<?>[]{int.class}, activeIndex);
                invoke("selectionActions");
                clickDialogLabel("Unpin");
                expect(!active.optBoolean("pinned"), "Unpin did not clear the flag");
                invoke("selectThread", new Class<?>[]{int.class}, activeIndex);
                invoke("selectionActions");
                clickDialogLabel("Remove from favorites");
                expect(!active.optBoolean("favorite"), "Unfavorite did not clear the flag");
            } finally {
                set(activity, "conversations", original);
            }
            report.append("Trash preview, bulk restore, cancel and bulk delete, Unpin and Remove from favorites.\n");
        } catch (org.json.JSONException error) { throw new AssertionError(error); }
    }

    private View dialogContent() {
        android.app.Dialog dialog = (android.app.Dialog) get(activity, "glassDialog");
        return dialog.getWindow().getDecorView();
    }

    private void longPressDialogLabel(String label) {
        View target = findLabel(dialogContent(), label);
        while (target != null && !target.isLongClickable() && target.getParent() instanceof View parent) target = parent;
        expect(target != null && target.performLongClick(), "Could not select trash item");
    }

    private void exerciseSettings() {
        String[] names = {"Full background", "Liquid glass dock", "Animations", "Haptic feedback",
            "Screen privacy", "Regular OTP auto-delete after 24 hours"};
        String[] keys = {"fullBackground", "liquidGlassDock", "animation", "haptics", "secure", "otpCleanup"};
        for (int i = 0; i < names.length; i++) {
            prefs.edit().putBoolean(keys[i], false).apply();
            render(3);
            clickLabel("Quick Settings");
            checkQuickStatus("OFF");
            clickDialogLabel(names[i]);
            checkQuickStatus("ON");
            expect(prefs.getBoolean(keys[i], false), "Setting did not turn on: " + names[i]);
            if (keys[i].equals("secure")) {
                expect((activity.getWindow().getAttributes().flags & 8192) != 0, "Screen privacy flag missing");
            }
            clickDialogLabel(names[i]);
            expect(!prefs.getBoolean(keys[i], true), "Setting did not turn off: " + names[i]);
            ((android.app.Dialog) get(activity, "glassDialog")).dismiss();
        }
        String[] appearances = {"System", "Light", "Dark", "AMOLED"};
        for (int i = 0; i < appearances.length; i++) {
            clickLabel("Appearance");
            clickDialogLabel(appearances[i]);
            expect(prefs.getInt("mode", -1) == i, "Appearance " + appearances[i]);
        }
        for (String font : new String[]{"Atkinson Hyperlegible Next", "Lexend", "Noto Sans Telugu", "System", "Serif", "Mono"}) {
            clickLabel("Fonts");
            clickDialogLabel(font);
            expect(prefs.getString("font", "").equals(font), "Font " + font);
            if (!java.util.List.of("System", "Serif", "Mono").contains(font)) {
                expect(get(activity, "face") != android.graphics.Typeface.DEFAULT, "Bundled font failed to load: " + font);
            }
        }
        if (context.getSystemService(android.app.KeyguardManager.class).isDeviceSecure()) {
            clickLabel("App lock");
            expect(!prefs.getBoolean("lock", false) && !(boolean) get(activity, "locked"), "Opening App Lock enabled it");
            clickDialogLabel("PIN, pattern or password");
            expect(prefs.getBoolean("lock", false) && !(boolean) get(activity, "locked"), "App Lock did not enable without locking immediately");
            set(activity, "locked", false);
            render(3);
            clickLabel("App lock");
            clickDialogLabel("Turn off app lock");
            expect(!prefs.getBoolean("lock", true), "App lock setting did not turn off");
            report.append("App lock on/off and locked state; credential entry excluded.\n");
        }
        prefs.edit().putString("font", "Noto Sans Telugu").apply();
        int savedChat = (int) get(activity, "selectedChat");
        try {
            set(activity, "selectedChat", 0);
            invoke("render");
            View root = (View) get(activity, "root");
            EditText composer = root.findViewById(android.R.id.edit);
            expect(composer != null && composer.getTypeface() == get(activity, "face"), "Composer dropped the Telugu typeface");
            composer.setText("నమస్తే తెలుగు");
            expect("నమస్తే తెలుగు".contentEquals(composer.getText()) && composer.getPaint().hasGlyph("త"),
                "Telugu text did not render in the composer");
        } finally {
            set(activity, "selectedChat", savedChat);
            set(activity, "draftText", "");
            prefs.edit().putString("font", "System").apply();
        }
        render(2);
        clickLabel("Automatic Themes");
        clickDialogLabel("Automatic festivals");
        expect(prefs.getBoolean("autoFestival", false), "Automatic festivals did not turn on");
        clickDialogLabel("Automatic festivals");
        expect(!prefs.getBoolean("autoFestival", true), "Automatic festivals did not turn off");
        ((android.app.Dialog) get(activity, "glassDialog")).dismiss();
        for (String palette : (String[]) get(null, "PALETTES")) {
            clickLabel("Colors");
            clickDialogLabel(palette);
        }
        expect(prefs.getInt("palette", -1) == 9, "Palette selection");
        clickLabel("Material You");
        boolean dynamic = prefs.getBoolean("dynamic", false);
        clickLabel("Material You");
        expect(prefs.getBoolean("dynamic", false) != dynamic, "Material You toggle");
        report.append("Six settings on/off, four appearances, six built-in font choices, ten palettes and Material You.\n");
    }

    private void exerciseFileImports() {
        java.io.File current = new java.io.File(activity.getFilesDir(), "font");
        byte[] old = null;
        java.io.File theme = null;
        try {
            if (current.isFile()) old = java.nio.file.Files.readAllBytes(current.toPath());
            java.io.File sample = new java.io.File("/system/fonts/Roboto-Regular.ttf");
            if (sample.isFile()) {
                invoke("onActivityResult", new Class<?>[]{int.class, int.class, Intent.class}, 2, Activity.RESULT_OK,
                    new Intent().setData(android.net.Uri.fromFile(sample)));
                expect("Custom".equals(prefs.getString("font", "")) && current.isFile(), "Custom font import");
                report.append("Imported a local TTF through the custom-font flow.\n");
            }
            theme = java.io.File.createTempFile("pixel-theme-qa", ".json", activity.getCacheDir());
            java.nio.file.Files.write(theme.toPath(), "{\"accent\":\"#7265AB\"}".getBytes(StandardCharsets.UTF_8));
            invoke("onActivityResult", new Class<?>[]{int.class, int.class, Intent.class}, 3, Activity.RESULT_OK,
                new Intent().setData(android.net.Uri.fromFile(theme)));
            expect("#7265AB".equals(prefs.getString("accent", "")), "Theme import");
            report.append("Imported a local community theme JSON.\n");
            exerciseAppWallpaper();
        } catch (java.io.IOException error) {
            throw new AssertionError(error);
        } finally {
            try {
                if (old != null) java.nio.file.Files.write(current.toPath(), old);
                else java.nio.file.Files.deleteIfExists(current.toPath());
                if (theme != null) java.nio.file.Files.deleteIfExists(theme.toPath());
            } catch (java.io.IOException error) { throw new AssertionError(error); }
        }
    }

    private void checkQuickStatus(String label) {
        TextView status = (TextView) findLabel(dialogContent(), label);
        expect(status != null && status.getText() instanceof android.text.Spanned, "Missing styled " + label);
        android.text.Spanned styled = (android.text.Spanned) status.getText();
        var spans = styled.getSpans(0, styled.length(), android.text.style.ForegroundColorSpan.class);
        expect(spans.length == 1 && styled.getSpanStart(spans[0]) == 0 && styled.getSpanEnd(spans[0]) == 1,
            "Quick Settings should color only the O");
    }

    private void exerciseAppWallpaper() throws java.io.IOException {
        java.io.File fixture = java.io.File.createTempFile("pixel-wallpaper-qa", ".png", activity.getCacheDir());
        java.io.File saved = new java.io.File(activity.getFilesDir(), "app-wallpaper.webp");
        byte[] original = saved.isFile() ? java.nio.file.Files.readAllBytes(saved.toPath()) : null;
        try {
            android.graphics.Bitmap image = android.graphics.Bitmap.createBitmap(48, 80, android.graphics.Bitmap.Config.ARGB_8888);
            image.eraseColor(0xff273c6f);
            try (var output = new java.io.FileOutputStream(fixture)) {
                expect(image.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, output), "Wallpaper fixture");
            }
            render(2);
            invoke("onActivityResult", new Class<?>[]{int.class, int.class, Intent.class}, 90, Activity.RESULT_OK,
                new Intent().setData(android.net.Uri.fromFile(fixture)));
            expect(saved.isFile(), "Custom wallpaper was not saved");
            set(activity, "customAppWallpaper", null);
            for (int tab = 0; tab < 4; tab++) {
                render(tab);
                expect(get(activity, "customAppWallpaper") != null, "Could not display saved wallpaper");
            }
            render(2);
            clickLabel("Custom app wallpaper");
            clickDialogLabel("Use theme wallpaper");
            expect(saved.isFile() && !prefs.getBoolean("appWallpaperEnabled", true),
                "Theme wallpaper should hide the saved photo");
            clickLabel("Custom app wallpaper");
            clickDialogLabel("Use saved photo");
            expect(prefs.getBoolean("appWallpaperEnabled", false), "Saved photo was not restored");
            String encoded = android.util.Base64.encodeToString(java.nio.file.Files.readAllBytes(fixture.toPath()),
                android.util.Base64.NO_WRAP);
            String pack = "{\"accent\":\"#5DCF8A\",\"wallpaper\":\"" + encoded + "\"}";
            invoke("importTheme", new Class<?>[]{byte[].class},
                (Object) pack.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            expect(prefs.getBoolean("appWallpaperEnabled", false), "Community theme wallpaper was not enabled");
            expect(MainActivity.themeAccent(context, prefs, 1, true) == MainActivity.color("#5DCF8A"),
                "Community theme accent was not enabled");
            invoke("applyTheme", new Class<?>[]{int.class}, WorldThemes.MANGA);
            expect(MainActivity.themeAccent(context, prefs, WorldThemes.MANGA, true) == MainActivity.color("#828282"),
                "Manga kept the community theme accent");
            expect(MainActivity.themeAccent(context, prefs, 1, true) != MainActivity.color("#5DCF8A"),
                "Community theme accent leaked into the app preference");
            android.widget.FrameLayout preview = new android.widget.FrameLayout(activity);
            expect(Boolean.FALSE.equals(invoke("addAppWallpaper", new Class<?>[]{android.widget.FrameLayout.class}, preview))
                && saved.isFile(), "Manga must show its own wallpaper and keep the saved photo");
            report.append("Verified custom photo controls and switching from a community wallpaper to Manga.\n");
        } finally {
            java.nio.file.Files.deleteIfExists(fixture.toPath());
            if (original == null) java.nio.file.Files.deleteIfExists(saved.toPath());
            else java.nio.file.Files.write(saved.toPath(), original);
            set(activity, "customAppWallpaper", null);
            restorePreferenceKeys(new String[]{"appWallpaperEnabled", "wallpaperAccent", "accent", "dynamic", "mode", "scene",
                "featuredScene", "autoFestival", "autoSeason", "fullBackground", "festivalOverrideDay"});
            invoke("updateLauncherIcon", new Class<?>[0]);
            render(3);
        }
    }

    private void exerciseCustomization() {
        render(3);
        clickLabel("Customization");
        if (!prefs.getBoolean("liquidGlassDock", false)) clickDialogLabel("Liquid glass dock");
        View dialog = dialogContent();
        android.widget.SeekBar slider = findSeekBar(dialog);
        expect(slider != null && slider.isEnabled() && slider.getMax() == 100, "Transparency slider unavailable");
        int setProgress = android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction.ACTION_SET_PROGRESS.getId();
        Object dock = get(activity, "liveDockSurface");
        for (int amount : new int[]{0, 50, 100}) {
            slider.performAccessibilityAction(setProgress, progress(amount));
            expect(prefs.getInt("dockTransparency", -1) == amount, "Transparency was not saved");
            expect(dock == get(activity, "liveDockSurface"), "Changing transparency rebuilt the dock");
            int[] colors = ((android.graphics.drawable.GradientDrawable) dock).getColors();
            expect(android.graphics.Color.alpha(colors[0]) == Math.round(255 * (1 - amount / 100f)),
                "Dock did not update live");
        }
        expect(findDescription(dialog, "Reset dock transparency").performClick(), "Reset button unavailable");
        expect(slider.getProgress() == 36 && prefs.getInt("dockTransparency", -1) == 36, "Reset must restore 36%");
        boolean motion = prefs.getBoolean("dockAnimations", true);
        boolean wallpaperMotion = prefs.getBoolean("animation", true);
        clickDialogLabel("Dock animations");
        expect(prefs.getBoolean("dockAnimations", true) != motion, "Dock animation toggle did not change");
        expect(prefs.getBoolean("animation", true) == wallpaperMotion, "Dock toggle changed wallpaper motion");
        clickDialogLabel("Dock animations");
        if (motion) clickDialogLabel("Dock animations");
        View settings = findDescription((View) get(activity, "root"), "Settings");
        View dockView = (View) settings.getParent().getParent();
        expect(dockView.getLayoutParams().height == (Integer) invoke("dp", new Class<?>[]{float.class}, 66f),
            "Dock did not return to normal height when its animations were disabled");
        if (motion) clickDialogLabel("Dock animations");
        clickDialogLabel("Liquid glass dock");
        expect(!slider.isEnabled() && get(activity, "liveDockSurface") == null, "Glass dock did not turn off");
        ((android.app.Dialog) get(activity, "glassDialog")).dismiss();
        report.append("Dock transparency updated in place at 0%, 50%, and 100%, and reset to 36%. Turning off dock motion restored normal height.\n");
    }

    private static Bundle progress(int amount) {
        Bundle args = new Bundle();
        args.putFloat(android.view.accessibility.AccessibilityNodeInfo.ACTION_ARGUMENT_PROGRESS_VALUE, amount);
        return args;
    }

    private static android.widget.SeekBar findSeekBar(View view) {
        if (view instanceof android.widget.SeekBar slider) return slider;
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                android.widget.SeekBar slider = findSeekBar(group.getChildAt(i));
                if (slider != null) return slider;
            }
        }
        return null;
    }

    private void exerciseTyping() {
        set(activity, "selectedChat", 0);
        render(0);
        View root = (View) get(activity, "root");
        EditText composer = root.findViewById(android.R.id.edit);
        expect(composer != null && composer.getMaxLines() == 4, "Composer does not accept multiple lines");
        composer.setText("First line\nSecond line");
        expect("First line\nSecond line".equals(get(activity, "draftText")), "Typing did not update the draft");
        set(activity, "draftText", "");
        set(activity, "selectedChat", -1);
        render(0);
        report.append("Multiline typing and draft updates.\n");
    }

    private void exerciseVisibleKeyboard() throws Exception {
        Object original = get(activity, "conversations");
        JSONObject fixture = chat("Keyboard QA", "First message", "SMS", "", false)
            .put("number", FIXTURE_SENDER).put("device", true).put("threadKey", "on-screen-keyboard-fixture");
        JSONArray messages = fixture.getJSONArray("messages");
        for (int i = 0; i < 30; i++) messages.put(new JSONObject().put("body", "Previous message " + i));
        try {
            runChecked(() -> {
                set(activity, "conversations", new JSONArray().put(fixture));
                set(activity, "selectedChat", 0);
                render(0);
            });
            var wallpaperHeight = new java.util.concurrent.atomic.AtomicInteger();
            awaitUi(() -> {
                var root = (android.widget.FrameLayout) get(activity, "root");
                if (root.getChildAt(0).getHeight() <= 0) return false;
                wallpaperHeight.set(root.getChildAt(0).getHeight());
                return true;
            }, "The conversation wallpaper never laid out");
            runChecked(() -> invoke("focusComposer"));
            awaitUi(() -> {
                View root = (View) get(activity, "root");
                return root.getRootWindowInsets() != null &&
                    root.getRootWindowInsets().isVisible(android.view.WindowInsets.Type.ime());
            }, "The on-screen keyboard did not open");
            String newest = "Newest outgoing keyboard fixture";
            JSONObject refreshed = new JSONObject(fixture.toString());
            refreshed.getJSONArray("messages").put(new JSONObject().put("body", newest).put("outgoing", true));
            runChecked(() -> invoke("mergeDeviceSms", new Class<?>[]{java.util.List.class}, java.util.List.of(refreshed)));
            awaitUi(() -> {
                View root = (View) get(activity, "root");
                if (root.getRootWindowInsets() == null ||
                    !root.getRootWindowInsets().isVisible(android.view.WindowInsets.Type.ime())) return false;
                View message = findLabel(root, newest);
                if (message == null) return false;
                android.graphics.Rect visible = new android.graphics.Rect();
                android.graphics.Rect viewport = new android.graphics.Rect();
                var scroll = (android.widget.ScrollView) get(activity, "conversationScroll");
                return message.getGlobalVisibleRect(visible) && scroll.getGlobalVisibleRect(viewport) &&
                    visible.height() == message.getHeight() && visible.bottom <= viewport.bottom;
            }, "The newest message was hidden while the on-screen keyboard was visible");
            runChecked(() -> {
                var root = (android.widget.FrameLayout) get(activity, "root");
                expect(root.getChildAt(0).getHeight() == wallpaperHeight.get(),
                    "The keyboard changed the wallpaper height");
            });
            report.append("Newest outgoing message visible and wallpaper height stable with the on-screen keyboard open.\n");
        } finally {
            runChecked(() -> {
                invoke("hideKeyboard");
                set(activity, "conversations", original);
                set(activity, "selectedChat", -1);
                render(0);
            });
        }
    }

    private void awaitUi(java.util.function.BooleanSupplier condition, String failure) {
        var matched = new java.util.concurrent.atomic.AtomicBoolean();
        long deadline = SystemClock.uptimeMillis() + 8_000;
        do {
            runChecked(() -> matched.set(condition.getAsBoolean()));
            if (matched.get()) return;
            SystemClock.sleep(120);
        } while (SystemClock.uptimeMillis() < deadline);
        throw new AssertionError(failure);
    }

    private void exerciseComposerRefresh() {
        try {
            JSONObject chat = chat("Keyboard layout fixture", "A previous message", "SMS", "", false)
                .put("device", true).put("threadKey", "keyboard-fixture").put("number", FIXTURE_SENDER);
            set(activity, "conversations", new JSONArray().put(chat));
            set(activity, "selectedChat", 0);
            render(0);
            View root = (View) get(activity, "root");
            EditText composer = root.findViewById(android.R.id.edit);
            var viewport = (android.widget.ScrollView) get(activity, "conversationScroll");
            root.measure(View.MeasureSpec.makeMeasureSpec(360, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(530, View.MeasureSpec.EXACTLY));
            root.layout(0, 0, 360, 530);
            expect(((android.widget.FrameLayout.LayoutParams) viewport.getLayoutParams()).bottomMargin > 0,
                "The conversation viewport overlaps the composer");
            composer.setText("Typing while Android updates the inbox");
            JSONObject refreshed = new JSONObject(chat.toString());
            refreshed.getJSONArray("messages").put(new JSONObject().put("body", "A newly sent message")
                .put("outgoing", true));
            invoke("mergeDeviceSms", new Class<?>[]{java.util.List.class}, java.util.List.of(refreshed));
            expect(root == get(activity, "root") && composer == root.findViewById(android.R.id.edit) &&
                composer.getText().toString().equals("Typing while Android updates the inbox"),
                "A provider update replaced the composer or discarded the draft");
            expect(hasLabel(viewport, "A newly sent message"), "Refreshed message was not added to the viewport");
            report.append("Conversation refresh retains the composer and fits the message viewport above it.\n");
        } catch (org.json.JSONException error) { throw new AssertionError(error); }
        finally {
            set(activity, "draftText", "");
            set(activity, "selectedChat", -1);
        }
    }

    private void exerciseModernEmoji() {
        var emoji = androidx.emoji2.text.EmojiCompat.get();
        var loadError = new java.util.concurrent.atomic.AtomicReference<Throwable>();
        emoji.registerInitCallback(new androidx.emoji2.text.EmojiCompat.InitCallback() {
            @Override public void onFailed(Throwable error) { loadError.set(error); }
        });
        awaitUi(() -> {
            if (loadError.get() != null) throw new AssertionError("Could not load the bundled emoji font", loadError.get());
            return emoji.getLoadState() == androidx.emoji2.text.EmojiCompat.LOAD_STATE_SUCCEEDED;
        }, "The bundled emoji font did not load");
        for (String sample : new String[]{"🫩", "🐦‍🔥", "👩🏽‍🦽‍➡️", "🩷"}) {
            var rendered = androidx.emoji2.text.EmojiCompat.get().process(sample, 0, sample.length(),
                Integer.MAX_VALUE, androidx.emoji2.text.EmojiCompat.REPLACE_STRATEGY_ALL);
            boolean fullSpan = false;
            if (rendered instanceof android.text.Spanned spans) {
                var parts = spans.getSpans(0, spans.length(), androidx.emoji2.text.EmojiSpan.class);
                fullSpan = parts.length == 1 && spans.getSpanStart(parts[0]) == 0 &&
                    spans.getSpanEnd(parts[0]) == sample.length();
            }
            boolean platformGlyph = new android.text.TextPaint().hasGlyph(sample);
            expect(sample.contentEquals(rendered) && (fullSpan || platformGlyph),
                "Emoji sequence was split or missing: " + sample);
        }
        report.append("Four modern emoji sequences render without changing the message text.\n");
    }

    private void exerciseNotificationProfile() {
        Bitmap portrait = Bitmap.createBitmap(48, 48, Bitmap.Config.ARGB_8888);
        portrait.eraseColor(0xff9d71cc);
        var profile = new SmsNotifications.ContactProfile("Test contact", portrait);
        Notification notice = SmsNotifications.build(context, FIXTURE_SENDER, "Hello", System.currentTimeMillis(), profile);
        int scene = FestivalReceiver.scene(prefs, LocalDate.now());
        int artwork = MainActivity.launcherArtwork(FestivalReceiver.icon(prefs, scene));
        expect("Test contact".contentEquals(notice.extras.getCharSequence(Notification.EXTRA_TITLE)) &&
            notice.getLargeIcon().getResId() == artwork, "Notification name or theme artwork was missing");
        prefs.edit().putBoolean("lock", true).apply();
        try {
            Notification hidden = SmsNotifications.build(context, FIXTURE_SENDER, "Hello", System.currentTimeMillis(), profile);
            expect("Pixel SMS".contentEquals(hidden.extras.getCharSequence(Notification.EXTRA_TITLE)) &&
                hidden.getLargeIcon().getResId() == artwork &&
                !hidden.extras.containsKey(Notification.EXTRA_PEOPLE_LIST) && !hidden.extras.containsKey(Notification.EXTRA_MESSAGES),
                "App lock exposed the saved contact");
        } finally {
            prefs.edit().putBoolean("lock", false).apply();
        }
        report.append("Notification contact name, photo and app-lock privacy.\n");
    }

    private void exerciseSmsOrganization() throws Exception {
        expect("1".equals(emulatorFlag()), "Run backup tests on an emulator");
        expect(NativeMms.isDefault(context), "Pixel SMS must be the emulator's default SMS app");
        String sender = "+15550109373";
        var options = SmsNotifications.conversationOptions(context);
        String mute = SmsNotifications.optionKey(sender, "muted");
        String preview = SmsNotifications.optionKey(sender, "preview");
        String snooze = SmsNotifications.optionKey(sender, "snoozedUntil");
        String previousKeywords = prefs.getString("mutedKeywords", null);
        String previousAttempts = prefs.getString("appUnlockAttempts", null);
        String previousPrefixes = prefs.getString(BlockedSenders.PREFIXES, null);
        var provider = android.provider.Telephony.Sms.CONTENT_URI;
        var resolver = context.getContentResolver();
        java.io.File input = java.io.File.createTempFile("restore-sms", ".json", context.getCacheDir());
        java.io.File output = java.io.File.createTempFile("export-sms", ".json", context.getCacheDir());
        String body = "Your verification code is 449163";
        long date = System.currentTimeMillis();
        try {
            UnlockAttempts.reset(prefs);
            for (int i = 0; i < 4; i++) expect(UnlockAttempts.failure(prefs, date) == 0, "Cooldown started too early");
            expect(UnlockAttempts.failure(prefs, date) == 30_000 &&
                UnlockAttempts.remaining(prefs, date + 1_000) == 29_000 &&
                LocalEncryption.isEncrypted(prefs.getString("appUnlockAttempts", "")), "Cooldown was not persisted");
            expect(UnlockAttempts.failure(prefs, date + 30_000) == 60_000, "Cooldown did not escalate");
            UnlockAttempts.reset(prefs);
            expect(UnlockAttempts.remaining(prefs, date) == 0, "Cooldown failed to reset");
            prefs.edit().putString(BlockedSenders.PREFIXES, "1555010").apply();
            expect(BlockedSenders.matchesPrefix(context, sender) &&
                !BlockedSenders.matchesPrefix(context, "+15550209373"), "Sender prefix matching is incorrect");
            prefs.edit().putString(BlockedSenders.PREFIXES, previousPrefixes).apply();
            var row = new JSONObject().put("address", sender).put("body", body).put("date", date)
                .put("type", 1).put("read", false);
            var fixture = new JSONObject().put("format", "pixel-sms-backup").put("version", 1)
                .put("messages", new JSONArray().put(row).put(row));
            java.nio.file.Files.write(input.toPath(), fixture.toString().getBytes(StandardCharsets.UTF_8));
            expect(SmsBackup.restoreSms(resolver, android.net.Uri.fromFile(input)) == 2, "Restore lost a repeated SMS");
            expect(SmsBackup.restoreSms(resolver, android.net.Uri.fromFile(input)) == 0, "Retry duplicated an SMS");
            SmsBackup.exportSms(resolver, android.net.Uri.fromFile(output));
            expect(new String(java.nio.file.Files.readAllBytes(output.toPath()), StandardCharsets.UTF_8).contains(body),
                "Export omitted a restored SMS");
            var outputUri = android.net.Uri.fromFile(output);
            char[] passphrase = "Synthetic backup test passphrase".toCharArray();
            SmsBackup.exportSms(resolver, outputUri, passphrase);
            byte[] encrypted = java.nio.file.Files.readAllBytes(output.toPath());
            expect(BackupEncryption.isEncrypted(encrypted) &&
                !new String(encrypted, java.nio.charset.StandardCharsets.ISO_8859_1).contains(body),
                "Encrypted backup exposed an SMS");
            expect(SmsBackup.restoreSms(resolver, outputUri, passphrase) == 0, "Encrypted restore duplicated an SMS");
            try {
                SmsBackup.restoreSms(resolver, outputUri, "Wrong backup passphrase".toCharArray());
                throw new AssertionError("Wrong passphrase was accepted");
            } catch (java.io.IOException expected) { }
            encrypted[encrypted.length - 1] ^= 1;
            java.nio.file.Files.write(output.toPath(), encrypted);
            try {
                SmsBackup.restoreSms(resolver, outputUri, passphrase);
                throw new AssertionError("Tampered backup was accepted");
            } catch (java.io.IOException expected) { }

            options.edit().putInt(preview, 1).apply();
            Notification senderOnly = SmsNotifications.build(context, sender, body, date);
            expect(!senderOnly.extras.getCharSequence(Notification.EXTRA_TEXT).toString().contains("449163")
                && !hasAction(senderOnly, "Copy OTP"), "Sender-only notification leaked the body or OTP");
            options.edit().putInt(preview, 2).apply();
            expect(SmsNotifications.build(context, sender, body, date).visibility == Notification.VISIBILITY_SECRET,
                "Hidden preview must use secret visibility");
            options.edit().putBoolean(mute, true).apply();
            SmsNotifications.post(context, sender, body, date);
            expect(java.util.Arrays.stream(context.getSystemService(NotificationManager.class).getActiveNotifications())
                .noneMatch(notification -> sender.equals(notification.getTag())), "Muted notification posted");
            options.edit().remove(mute).putLong(snooze, date + 60_000).apply();
            expect(SmsNotifications.alertsMuted(context, sender, date) &&
                !SmsNotifications.alertsMuted(context, sender, date + 60_000), "Snooze did not expire");
            SmsNotifications.post(context, sender, body, date);
            expect(java.util.Arrays.stream(context.getSystemService(NotificationManager.class).getActiveNotifications())
                .noneMatch(notification -> sender.equals(notification.getTag())), "Snoozed notification posted");
            options.edit().remove(snooze).apply();
            expect(MutedKeywords.set(context, "verification CODE\nAnother phrase") &&
                MutedKeywords.silences(context, body) && !MutedKeywords.silences(context, "Hello"),
                "Keyword matching did not respect phrase or case");
            SmsNotifications.post(context, sender, body, date);
            expect(java.util.Arrays.stream(context.getSystemService(NotificationManager.class).getActiveNotifications())
                .noneMatch(notification -> sender.equals(notification.getTag())), "Keyword-muted notification posted");
            exerciseNotificationProfile();
            prefs.edit().putInt("iconOverride", ShrineScene.LAUNCHER_ICON + 2).apply();
            Notification manga = SmsNotifications.build(context, sender, body, date);
            expect(manga.getLargeIcon().getResId() == R.drawable.logo_manga &&
                manga.getSmallIcon().getResId() == R.drawable.notification_manga, "Selected Manga icons were ignored");

            runChecked(() -> {
                JSONObject thread = chat("Star fixture", "Saved text", "SMS", "", false);
                JSONObject message = thread.optJSONArray("messages").optJSONObject(0);
                invoke("setStarred", new Class<?>[]{JSONObject.class, JSONObject.class, boolean.class}, thread, message, true);
                expect(message.optBoolean("starred"), "Message did not star");
                expect(LocalEncryption.isEncrypted(prefs.getString("conversations", "")) &&
                    LocalEncryption.isEncrypted(prefs.getString("deviceSmsState", "")),
                    "Conversation data was stored in plaintext");
                invoke("setStarred", new Class<?>[]{JSONObject.class, JSONObject.class, boolean.class}, thread, message, false);
                expect(!message.optBoolean("starred"), "Message did not unstar");
            });
            report.append("SMS export, duplicate-safe restore, mute, preview privacy, and message starring passed.\n");
        } finally {
            resolver.delete(provider, "address=? AND date=? AND body=?", new String[]{sender, Long.toString(date), body});
            options.edit().remove(mute).remove(preview).remove(snooze).apply();
            prefs.edit().putString("mutedKeywords", previousKeywords).apply();
            prefs.edit().putString("appUnlockAttempts", previousAttempts)
                .putString(BlockedSenders.PREFIXES, previousPrefixes).apply();
            SmsNotifications.cancel(context, sender);
            java.nio.file.Files.deleteIfExists(input.toPath());
            java.nio.file.Files.deleteIfExists(output.toPath());
        }
    }

    private void exerciseLargeEncryptedBackup() throws Exception {
        expect("1".equals(emulatorFlag()), "Run large backup tests only on an emulator");
        expect(NativeMms.isDefault(context), "Pixel SMS must hold the emulator SMS role");
        int count = 4_000;
        String sender = "+15550109374";
        long seed = System.currentTimeMillis();
        var resolver = context.getContentResolver();
        var provider = Telephony.Sms.CONTENT_URI;
        String[] selection = {sender, String.valueOf(seed), String.valueOf(seed + count)};
        var source = java.io.File.createTempFile("pixel-large-fixture", ".json", context.getCacheDir());
        var encrypted = java.io.File.createTempFile("pixel-large-encrypted", ".pxsms", context.getCacheDir());
        char[] passphrase = "Synthetic backup test passphrase".toCharArray();
        try {
            runOnMainSync(activity::finish);
            waitForIdleSync();
            resolver.delete(provider, "address=? AND body LIKE ?", new String[]{sender, "Synthetic QA %"});
            var messages = new JSONArray();
            String padding = new String(new char[500]).replace('\0', ' ');
            for (int i = 0; i < count; i++) {
                messages.put(new JSONObject().put("address", sender).put("body", "Synthetic QA " + i + padding)
                    .put("date", seed + i).put("type", 1).put("read", true));
            }
            var fixture = new JSONObject().put("format", "pixel-sms-backup").put("version", 1).put("messages", messages);
            java.nio.file.Files.write(source.toPath(), fixture.toString().getBytes(StandardCharsets.UTF_8));
            expect(SmsBackup.restoreSms(resolver, android.net.Uri.fromFile(source)) == count, "Could not seed SMS history");
            var encryptedUri = android.net.Uri.fromFile(encrypted);
            expect(SmsBackup.exportSms(resolver, encryptedUri, passphrase) >= count, "Large encrypted export lost SMS");
            resolver.delete(provider, "address=? AND date>=? AND date<?", selection);
            expect(SmsBackup.restoreSms(resolver, encryptedUri, passphrase) == count, "Large encrypted restore lost SMS");
            expect(SmsBackup.restoreSms(resolver, encryptedUri, passphrase) == 0, "Large encrypted retry duplicated SMS");
            report.append("4,000 synthetic SMS exported, restored, and restored again without duplication.\n");
        } finally {
            resolver.delete(provider, "address=? AND date>=? AND date<?", selection);
            java.nio.file.Files.deleteIfExists(source.toPath());
            java.nio.file.Files.deleteIfExists(encrypted.toPath());
            java.util.Arrays.fill(passphrase, (char) 0);
        }
    }

    private void exerciseNotifications() throws Exception {
        expect(SmsNotifications.canReceive(context), "Notification test needs SMS and notification permission");
        runChecked(() -> {
            prefs.edit().putBoolean("lock", false).apply();
            render(3);
            expect(!hasLabel((View) get(activity, "root"), "SMS notifications"), "Removed setting is still visible");
        });
        var previousClip = new java.util.concurrent.atomic.AtomicReference<android.content.ClipData>();
        runChecked(() -> previousClip.set(context.getSystemService(ClipboardManager.class).getPrimaryClip()));
        String code = "482619";
        postFixture("Your OTP is " + code);
        Notification otp = awaitNotification("Copy OTP");
        expect(hasAction(otp, "Copy OTP") && hasAction(otp, "Mark as read"), "OTP actions missing");
        expect(otp.extras.getCharSequence(Notification.EXTRA_TEXT, "").toString().contains(code),
            "OTP message body missing from notification text");
        otp.actions[0].actionIntent.send();
        SystemClock.sleep(700);
        waitForIdleSync();
        runChecked(() -> {
            var clip = context.getSystemService(ClipboardManager.class).getPrimaryClip();
            expect(clip != null && code.contentEquals(clip.getItemAt(0).getText()), "Copy OTP did not reach clipboard");
            expect(clip.getDescription().getExtras().getBoolean("android.content.extra.IS_SENSITIVE"),
                "OTP clipboard preview was not hidden");
        });
        runChecked(() -> {
            var clipboard = context.getSystemService(ClipboardManager.class);
            var prior = previousClip.get();
            if (prior == null) clipboard.clearPrimaryClip();
            else clipboard.setPrimaryClip(prior);
        });
        SmsNotifications.cancel(context, FIXTURE_SENDER);
        postFixture("Notification QA message");
        Notification normal = awaitNotification("Reply");
        expect(hasAction(normal, "Reply") && hasAction(normal, "Mark as read"), "Normal actions missing");
        for (Notification.Action action : normal.actions) {
            if ("Mark as read".contentEquals(action.title)) action.actionIntent.send();
        }
        var notifications = context.getSystemService(NotificationManager.class);
        long dismissDeadline = SystemClock.uptimeMillis() + 4_000;
        boolean present;
        do {
            present = java.util.Arrays.stream(notifications.getActiveNotifications())
                .anyMatch(item -> FIXTURE_SENDER.equals(item.getTag()));
            if (present) SystemClock.sleep(80);
        } while (present && SystemClock.uptimeMillis() < dismissDeadline);
        expect(!present, "Mark as read did not dismiss the notification");
        report.append("SMS notification fixture, OTP copy and privacy, Reply action and Mark as read.\n");
    }

    private void postFixture(String body) {
        if (NativeMms.isDefault(context)) {
            SmsNotifications.post(context, FIXTURE_SENDER, body, System.currentTimeMillis());
        } else {
            Intent received = new Intent(Telephony.Sms.Intents.SMS_RECEIVED_ACTION)
                .putExtra("format", "3gpp").putExtra("pdus", new Object[]{pdu(body)});
            new IncomingSmsReceiver().onReceive(context, received);
        }
    }

    private Notification awaitNotification(String action) {
        long deadline = SystemClock.uptimeMillis() + 3000;
        do {
            for (var item : context.getSystemService(NotificationManager.class).getActiveNotifications()) {
                if (FIXTURE_SENDER.equals(item.getTag()) && hasAction(item.getNotification(), action)) {
                    return item.getNotification();
                }
            }
            SystemClock.sleep(80);
        } while (SystemClock.uptimeMillis() < deadline);
        throw new AssertionError("Notification action missing: " + action);
    }

    private static boolean hasAction(Notification notification, String title) {
        if (notification.actions == null) return false;
        for (Notification.Action action : notification.actions) if (title.contentEquals(action.title)) return true;
        return false;
    }

    private static byte[] pdu(String text) {
        byte[] body = text.getBytes(StandardCharsets.UTF_16BE);
        byte[] header = {0, 0, 11, (byte) 0x91, 0x21, 0x20, 0x55, 0x05, 0x41, (byte) 0xf7,
            0, 8, 0x62, 0x11, 0x03, 0x71, 0, 0, 0, (byte) body.length};
        byte[] message = java.util.Arrays.copyOf(header, header.length + body.length);
        System.arraycopy(body, 0, message, header.length, body.length);
        return message;
    }

    private static JSONArray conversations() {
        return new JSONArray().put(chat("Ada Tester", "Meet at the library tonight", "SMS", "Personal", true))
            .put(chat("Bank OTP", "Your OTP is 482619", "SMS", "OTP", false))
            .put(chat("Update Bot", "Order delivered", "SMS", "Updates", false))
            .put(chat("Photo chat", "A photo", "MMS", "Personal", false))
            .put(chat("Internet chat", "Hello", "Internet", "Personal", false));
    }

    private static JSONObject chat(String name, String body, String transport, String category, boolean favorite) {
        try {
            return new JSONObject().put("name", name).put("number", favorite ? FIXTURE_SENDER : "")
                .put("transport", transport).put("category", category).put("favorite", favorite)
                .put("unread", favorite ? 1 : 0).put("messages", new JSONArray().put(new JSONObject().put("body", body)
                    .put("receivedAt", System.currentTimeMillis())));
        } catch (org.json.JSONException error) { throw new AssertionError(error); }
    }

    private void render(int tab) {
        set(activity, "tab", tab);
        invoke("render");
    }

    private void clickLabel(String label) { click((View) get(activity, "root"), label); }

    private void clickDialogLabel(String label) {
        android.app.Dialog dialog = (android.app.Dialog) get(activity, "glassDialog");
        click(dialog.getWindow().getDecorView(), label);
    }

    private static void click(View root, String label) {
        View target = findLabel(root, label);
        expect(target != null, "Missing setting: " + label);
        while (!target.isClickable() && target.getParent() instanceof View parent) target = parent;
        if (target instanceof android.widget.Switch control) control.toggle();
        else expect(target.performClick(), "Unable to choose " + label);
    }

    private static boolean hasLabel(View view, String label) { return findLabel(view, label) != null; }

    private static View findLabel(View view, String label) {
        if (view instanceof TextView text && label.contentEquals(text.getText())) return text;
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = findLabel(group.getChildAt(i), label);
                if (found != null) return found;
            }
        }
        return null;
    }

    private void restorePreferences() {
        restorePreferenceKeys(new String[]{"lock", "lockBiometric", "autoSeason", "seasonRegion", "autoFestival", SpamDetection.ENABLED, "otpCleanup", "animation", "liquidGlassDock",
            "scene", "iconOverride", "fullBackground", "haptics", "secure", "mode", "font", "accent", "palette",
            "dynamic", "festivalOverrideDay", "deviceSmsState", "smsSetupSeen", "conversations", "dockTransparency", "dockAnimations"});
        if (activity != null && android.os.Build.VERSION.SDK_INT >= 31) {
            runOnMainSync(() -> invoke("syncStartupNightMode", new Class<?>[]{int.class}, prefs.getInt("mode", 2)));
        }
    }

    private void restorePreferenceKeys(String[] keys) {
        var editor = prefs.edit();
        for (String key : keys) {
            Object value = baseline.get(key);
            if (value instanceof Boolean flag) editor.putBoolean(key, flag);
            else if (value instanceof Integer number) editor.putInt(key, number);
            else if (value instanceof String text) editor.putString(key, text);
            else editor.remove(key);
        }
        editor.commit();
    }

    private Object invoke(String name) { return invoke(name, new Class<?>[0]); }

    private Object invoke(String name, Class<?>[] types, Object... values) {
        try {
            Method method = MainActivity.class.getDeclaredMethod(name, types);
            method.setAccessible(true);
            return method.invoke(activity, values);
        } catch (ReflectiveOperationException error) { throw new AssertionError(error); }
    }

    private static Object get(Object target, String name) {
        try { return field(name).get(target); }
        catch (ReflectiveOperationException error) { throw new AssertionError(error); }
    }

    private static void set(Object target, String name, Object value) {
        try { field(name).set(target, value); }
        catch (ReflectiveOperationException error) { throw new AssertionError(error); }
    }

    private static Field field(String name) throws ReflectiveOperationException {
        Field field = MainActivity.class.getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }

    private static void expect(boolean valid, String message) {
        if (!valid) throw new AssertionError(message);
    }
}
