package com.pixelsms.app;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.Dialog;
import android.text.Editable;
import android.text.TextWatcher;
import android.app.KeyguardManager;
import android.content.ComponentName;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.Locale;

public final class MainActivity extends Activity {
    private static final String[] PALETTES = {
        "Orchid", "Iris", "Rose", "Berry", "Lagoon", "Sky", "Mint", "Amber", "Clay", "Slate"
    };
    private static final String[] COLORS = {
        "#B95BF2", "#8B82F8", "#E66E9F", "#CB63DA", "#46BDBA",
        "#59A9EF", "#70C894", "#E9AC57", "#E88371", "#929FBF"
    };
    private static final String[] WALLPAPERS = {"Purple Night", "Mountain", "Cherry Blossom"};
    private static final String[] FESTIVALS = {"Diwali", "Christmas", "Sankranthi", "Bhogi", "Kanuma", "Halloween"};
    private static final Object ACTION_GRID_ROW = new Object();
    private static final Object SETTINGS_GRID = new Object();
    private static final Object QUICK_SETTINGS_GRID = new Object();
    private static final Object LOCALIZED_ACTIONS = new Object();
    private boolean indiaIdentity;
    private boolean singaporeIdentity;
    private int languageColumn;
    private static final String[] FILTERS = {"All", "Unread", "Personal", "OTP", "SMS", "MMS", "Internet", "Updates", "Favorites"};
    private static final String[] THEME_ACCENTS = {"#B95BF2", "#8199EF", "#F17FB9", "#F4A24F", "#60C4A5", "#67C4EE", "#FFA859", "#D892DA", "#F4A35F"};
    private static final String[] LIGHT_PAPERS = {
        "#F9F4FF", "#F2F7FF", "#FFF3F8", "#FFF5E8", "#F3FAF7", "#FFF7E9", "#FFF0E3", "#FFF2FA", "#FFF2E6"
    };
    private static final String[] LIGHT_INKS = {
        "#2C1944", "#172D48", "#472139", "#462814", "#163C36", "#283A51", "#522D24", "#432645", "#422940"
    };
    private static final int[] ICONS = {R.drawable.logo, R.drawable.logo_dark, R.drawable.art_diwali,
        R.drawable.art_christmas, R.drawable.art_sankranthi, R.drawable.logo_opal, R.drawable.logo_bhogi,
        R.drawable.art_kanuma, R.drawable.art_sakura, R.drawable.collection_diwali, R.drawable.collection_harvest,
        R.drawable.collection_kanuma, R.drawable.collection_kites, R.drawable.collection_christmas,
        R.drawable.collection_sakura, R.drawable.collection_holi, R.drawable.logo_halloween,
        R.drawable.festival_holi, R.drawable.festival_ugadi, R.drawable.festival_ganesh, R.drawable.festival_onam, R.drawable.festival_shailaputri, R.drawable.festival_brahmacharini, R.drawable.festival_chandraghanta, R.drawable.festival_kushmanda, R.drawable.festival_skandamata, R.drawable.festival_katyayani, R.drawable.festival_kalaratri, R.drawable.festival_mahagauri, R.drawable.festival_siddhidatri,
        R.drawable.season_spring, R.drawable.season_summer, R.drawable.season_monsoon, R.drawable.season_autumn,
        R.drawable.season_dew, R.drawable.season_winter, R.drawable.logo_japanese_shrine, R.drawable.logo_old_london,
        R.drawable.logo_manga };
    private static final String[] ICON_NAMES = {"Pixel", "Midnight", "Diwali", "Christmas", "Sankranthi",
        "Opal", "Bhogi", "Kanuma", "Cherry Blossom", "Diwali · Diyas", "Sankranthi · Harvest pot",
        "Kanuma · Cattle", "Sankranthi · Kite and drum", "Christmas · Snowman",
        "Cherry Blossom · Sakura", "Holi · Collection", "Halloween",
        "Holi", "Ugadi", "Ganesh Chaturthi", "Onam", "Shailaputri", "Brahmacharini", "Chandraghanta", "Kushmanda", "Skandamata", "Katyayani", "Kalaratri", "Mahagauri", "Siddhidatri",
        "Spring Bloom", "Summer Breeze", "Monsoon Mist", "Autumn Leaves", "Morning Dew", "Winter Frost", "Japanese Shrine", "Old London", "Manga" };
    private static final String[] FESTIVAL_MARKS = {"🪔", "✦", "🪁", "✦", "✿", "🎃"};
    private static final String[] TABS = {"Messages", "People", "Themes", "Settings"};
    private static final String[] SYMBOLS = {"chat", "people", "grid", "settings"};
    private static final int PICK_WALLPAPER = 1, PICK_FONT = 2, PICK_THEME = 3, UNLOCK = 4, PICK_IMAGE = 5, PICK_CONTACT = 6, SIM_PERMISSION = 7;
    private static final int PICK_APP_WALLPAPER = 90;
    private static final int EXPORT_SMS = 91, IMPORT_SMS = 92, EXPORT_ENCRYPTED_SMS = 93, IMPORT_ENCRYPTED_SMS = 94;
    private static final String[] APP_LOCK_DELAYS = {"Immediately", "30 seconds", "1 minute", "5 minutes"};
    private static final long[] APP_LOCK_DELAY_MS = {0, 30_000, 60_000, 300_000};
    private long appBackgroundAt = -1;
    private static final String APP_WALLPAPER = "app-wallpaper.webp";
    private static final String APP_WALLPAPER_ENABLED = "appWallpaperEnabled";
    private static final String WALLPAPER_ACCENT = "wallpaperAccent";
    private static final String DOCK_TRANSPARENCY = "dockTransparency";
    private static final int DEFAULT_DOCK_TRANSPARENCY = 36;
    private static final String DOCK_ANIMATIONS = "dockAnimations";
    private SharedPreferences prefs;
    private JSONArray conversations;
    private FrameLayout root;
    private LinearLayout page;
    private View inboxDockContent;
    private GradientDrawable liveDockSurface;
    private DockGlassBackdrop liveDockBlur;
    private FrameLayout tabDock;
    private LinearLayout dockButtons;
    private DockPill dockSelectionPill;
    private ValueAnimator dockGlide;
    private ValueAnimator appearanceWipe;
    private FrameLayout tabContentHost;
    private final LinearLayout[] tabPages = new LinearLayout[4];
    private final LinearLayout[] tabThreadLists = new LinearLayout[2];
    private final long[] tabInboxRevisions = new long[2];
    private long inboxRevision;
    private final View[] tabDockContent = new View[2];
    private FrameLayout sharedWallpaperArt;
    private WallpaperStyle sharedWallpaperStyle;
    private record WallpaperStyle(int scene, boolean dark, boolean amoled, boolean wide,
                                  boolean motion, android.graphics.Bitmap photo) {}
    private android.graphics.Bitmap customAppWallpaper;
    private View idleAnimationPage;
    private final Runnable cacheIdleAnimationPage = () -> {
        View idle = idleAnimationPage;
        if (idle == null || !motion() || !idle.isAttachedToWindow() || !idle.isHardwareAccelerated() ||
            getSystemService(android.app.ActivityManager.class).isLowRamDevice()) return;
        if ((long) idle.getWidth() * idle.getHeight() <= 3_000_000) {
            idle.setLayerType(View.LAYER_TYPE_HARDWARE, null);
        }
    };
    private int tab, selectedChat = -1, filter, scene, festival;
    private String unlockedPrivateSender;
    private boolean privateFolderShowing;
    private static final long DAY = 86_400_000L;
    private final java.util.Set<Integer> selectedThreads = new java.util.LinkedHashSet<>();
    private boolean searching, openingConversation, selecting;
    private TextView selectionCountLabel;
    private String attachment = "";
    private static final String READ_SMS = android.Manifest.permission.READ_SMS;
    private final java.util.concurrent.ExecutorService smsWorker = java.util.concurrent.Executors.newSingleThreadExecutor();
    private final java.util.concurrent.ExecutorService mmsWorker = java.util.concurrent.Executors.newSingleThreadExecutor();
    private final android.database.ContentObserver smsChanges = new android.database.ContentObserver(
        new android.os.Handler(android.os.Looper.getMainLooper())) {
        @Override public void onChange(boolean selfChange) { loadDeviceSms(); }
    };
    private String notificationSender;
    private final SharedPreferences.OnSharedPreferenceChangeListener notificationReads = this::refreshNotificationRead;
    private enum InboxState { LOADING, LOADED, EMPTY, ERROR }
    private InboxState inboxState = InboxState.LOADING;
    private boolean hasCarrierSnapshot;
    private boolean smsPreviewVisible;
    private java.util.List<InboxStartupCache.Row> startupInbox = java.util.List.of();
    private String pendingStartupThread;
    private String loadingStartupThread;
    private boolean firstInboxFrameReported;
    private final Runnable saveStartupInbox = this::saveStartupInbox;
    private java.text.DateFormat carrierMessageTime;
    private LinearLayout threadList;
    private ScrollAnchor inboxReturnAnchor;
    private boolean observingSms, observingContactNames, smsForeground, smsLoading, smsReloadRequested;
    private boolean carrierDirty = true;
    private volatile int smsGeneration;
    private JSONObject deviceState = new JSONObject();
    private String loadedCarrierState;
    private boolean carrierStateLoaded;
    private boolean purgingCarrierTrash;
    private long retryCarrierTrashAt;
    private final Runnable checkTrashAfterDelay = this::checkTrashDeadline;
    private final android.content.BroadcastReceiver dateChanges = new android.content.BroadcastReceiver() {
        @Override public void onReceive(android.content.Context context, Intent intent) {
            if (android.os.PowerManager.ACTION_POWER_SAVE_MODE_CHANGED.equals(intent.getAction())) {
                if (!classicTheme() && sharedWallpaperStyle != null && sharedWallpaperStyle.motion() != motion()) render();
            } else refreshFestival();
        }
    };
    private static final int CONTACTS_PERMISSION = 9;
    private static final int SMS_SETUP_PERMISSION = 11;
    private SharedPreferences sendResults;
    private PendingSms pendingSms;
    private long pendingSmsRowId;
    private LinearLayout conversationBubbles;
    private ScrollView conversationScroll;
    private final java.util.ArrayList<TextView> conversationDayHeaders = new java.util.ArrayList<>();
    private boolean pinConversationTail;
    private final SharedPreferences.OnSharedPreferenceChangeListener sendResultListener = this::updateSendResult;

    private record PendingSms(String id, String number, String body, String photo, long startedAt) {}
    private static final int DEFAULT_SMS_ROLE = 32;
    private Intent composeIntent;
    private static final String READ_CONTACTS = android.Manifest.permission.READ_CONTACTS;
    private final java.util.concurrent.ExecutorService contactWorker = java.util.concurrent.Executors.newSingleThreadExecutor();
    private final android.os.Handler contactHandler = new android.os.Handler(android.os.Looper.getMainLooper());
    private Runnable queuedContactSearch, contactsPermissionResult;
    private android.os.CancellationSignal contactSignal;

    private record Recipient(String name, String number) {}
    private String draftText = "";
    private record RotationState(JSONArray conversations, int openChat, boolean unlocked, boolean storageAvailable,
                                 InboxState inboxState, boolean hasCarrierSnapshot) {}
    private Dialog glassDialog;
    private int background, panel, ink, muted, accent, bright;
    private boolean dark, locked, authenticating, picking;
    private boolean automaticUnlockPromptShown;
    private View unlockRetry;
    private Runnable updateWallpaperMode;
    private String query = "";
    private record BuiltInFont(String name, String file, String notice, String description) {}
    private static final BuiltInFont[] BUILT_IN_FONTS = {
        new BuiltInFont("Atkinson Hyperlegible Next", "AtkinsonHyperlegibleNext[wght].ttf",
            "AtkinsonHyperlegibleNext-OFL.txt", "Clearer letter shapes"),
        new BuiltInFont("Lexend", "Lexend[wght].ttf", "Lexend-OFL.txt", "Spacious lettering"),
        new BuiltInFont("Noto Sans Telugu", "NotoSansTelugu[wdth,wght].ttf",
            "NotoSansTelugu-OFL.txt", "Telugu preview · తెలుగు")
    };
    private final android.util.ArrayMap<String, Typeface> bundledFaces = new android.util.ArrayMap<>();

    private Typeface face = Typeface.DEFAULT;
    private boolean localConversationStorageAvailable = true;
    private boolean carrierStateStorageAvailable = true;
    private boolean startupStoragePending;
    private Intent startupLaunchIntent;
    private record StoredCarrierState(JSONObject state, String raw) {}

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        if (state != null) setupPermissionStep = state.getInt("setupPermissionStep", -1);
        if (android.os.Build.VERSION.SDK_INT >= 31) {
            getSplashScreen().setOnExitAnimationListener(android.window.SplashScreenView::remove);
        }
        androidx.emoji2.text.EmojiCompat.init(new androidx.emoji2.bundled.BundledEmojiCompatConfig(this)
            .setMetadataLoadStrategy(androidx.emoji2.text.EmojiCompat.LOAD_STRATEGY_MANUAL));
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT, this::back);
        }
        prefs = getSharedPreferences("pixel", MODE_PRIVATE);
        sendResults = getSharedPreferences(NativeSms.RESULTS, MODE_PRIVATE);
        RotationState rotation = getLastNonConfigurationInstance() instanceof RotationState prior ? prior : null;
        startupStoragePending = rotation == null && state == null;
        if (rotation != null) {
            conversations = rotation.conversations();
            localConversationStorageAvailable = rotation.storageAvailable();
            inboxState = rotation.inboxState();
            hasCarrierSnapshot = rotation.hasCarrierSnapshot();
        } else if (!startupStoragePending) {
            try { conversations = new JSONArray(LocalEncryption.readState(prefs, "conversations", "[]")); }
            catch (org.json.JSONException | IllegalStateException unavailable) {
                localConversationStorageAvailable = false;
                conversations = new JSONArray();
            }
        } else conversations = new JSONArray();
        if (!startupStoragePending) {
            loadProtectedCarrierState();
            if (!prefs.getBoolean("demoRemoved", false)) removeDemoMessages();
        }
        if (state != null) {
            tab = state.getInt("tab");
            selectedChat = rotation == null ? state.getInt("chat", -1) : rotation.openChat();
            if (selectedChat >= conversations.length()) selectedChat = -1;
            filter = state.getInt("filter");
            query = state.getString("query", "");
            searching = state.getBoolean("searching");
            draftText = state.getString("draft", "");
            picking = state.getBoolean("picking");
            String sendId = state.getString("sendId");
            pendingSmsRowId = state.getLong("sendRowId");
            if (sendId != null) pendingSms = new PendingSms(sendId, state.getString("sendNumber", ""),
                state.getString("sendBody", ""), state.getString("sendPhoto", ""),
                state.getLong("sendStartedAt", System.currentTimeMillis()));
        }
        locked = prefs.getBoolean("lock", false) && (rotation == null || !rotation.unlocked());
        attachment = state == null ? "" : state.getString("attachment", "");
        smsForeground = true;
        connectDeviceSms(false);
        render();
        if (android.os.Build.VERSION.SDK_INT >= 31 && !prefs.getBoolean("startupNightModeSynced", false)) {
            syncStartupNightMode(prefs.getInt("mode", 2));
        }
        if (state == null) handleLaunch(getIntent());
        boolean deferredStorage = startupStoragePending;
        if (deferredStorage) loadStartupStorage();
        root.postDelayed(() -> {
            androidx.emoji2.text.EmojiCompat.get().load();
            if (state == null && !deferredStorage && !isDestroyed()) cleanUp(true);
            CarrierMaintenance.schedule(this);
            if (!smsWorker.isShutdown()) smsWorker.execute(() -> ScheduledSms.rearm(getApplicationContext()));
        }, 350);
    }

    @Override public Object onRetainNonConfigurationInstance() {
        if (startupStoragePending) return null;
        return new RotationState(conversations, selectedChat, !locked, localConversationStorageAvailable,
            inboxState, hasCarrierSnapshot);
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        boolean privateChat = isPrivate(conversations.optJSONObject(selectedChat));
        boolean privateSend = pendingSms != null && PrivateSenders.contains(this, pendingSms.number());
        state.putInt("setupPermissionStep", setupPermissionStep);
        state.putInt("tab", tab);
        state.putInt("chat", selectedChat >= 0 && !privateChat && !deviceChat(conversations.optJSONObject(selectedChat))
            ? selectedChat : -1);
        state.putInt("filter", filter);
        state.putString("query", query);
        state.putBoolean("searching", searching);
        if (!privateChat) {
            state.putString("draft", draftText);
            state.putString("attachment", attachment);
        }
        state.putBoolean("picking", picking);
        if (pendingSms != null && !privateSend) {
            state.putString("sendId", pendingSms.id());
            state.putString("sendNumber", pendingSms.number());
            state.putString("sendBody", pendingSms.body());
            state.putString("sendPhoto", pendingSms.photo());
            state.putLong("sendStartedAt", pendingSms.startedAt());
            state.putLong("sendRowId", pendingSmsRowId);
        }
    }

    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        handleLaunch(intent);
    }

    private void handleLaunch(Intent intent) {
        if (startupStoragePending) {
            if (Intent.ACTION_SENDTO.equals(intent.getAction()) || intent.getData() != null) startupLaunchIntent = intent;
            return;
        }
        if (Intent.ACTION_SENDTO.equals(intent.getAction())) {
            composeIntent = intent;
            openExternalComposer();
        } else openFromNotification(intent);
    }

    private void openExternalComposer() {
        if (composeIntent == null || locked) return;
        Intent intent = composeIntent;
        composeIntent = null;
        Uri target = intent.getData();
        if (target == null || target.getSchemeSpecificPart() == null ||
            !java.util.Set.of("sms", "smsto", "mms", "mmsto").contains(String.valueOf(target.getScheme()))) return;
        String recipient = target.getSchemeSpecificPart().split("[?]", 2)[0];
        String number = recipient.matches("[+]?[0-9() .-]+") ? phoneNumber(recipient) : "";
        if (number.isEmpty()) {
            tab = 0;
            compose();
            return;
        }
        if (PrivateSenders.contains(this, number)) {
            String sender = BlockedSenders.key(number);
            authenticatePrivate(() -> openPrivateSender(sender));
            return;
        }
        openRecipient(savedSmsName(number), number);
        String body = intent.getStringExtra("sms_body");
        if (body == null) body = intent.getStringExtra(Intent.EXTRA_TEXT);
        EditText field = root.findViewById(android.R.id.edit);
        if (body != null && field != null) field.setText(body);
        focusComposer();
    }

    private void openFromNotification(Intent intent) {
        Uri destination = intent.getData();
        if (destination == null || !"pixelsms".equals(destination.getScheme()) ||
            !"open".equals(destination.getAuthority())) return;
        notificationSender = destination.getLastPathSegment();
        openNotifiedConversation();
    }

    private boolean openNotifiedConversation() {
        if (notificationSender == null || locked) return false;
        for (int i = 0; i < conversations.length(); i++) {
            JSONObject chat = conversations.optJSONObject(i);
            if (!deleted(chat) && notificationSender.equals(chat.optString("rawAddress"))) {
                notificationSender = null;
                openChat(i);
                return true;
            }
        }
        return false;
    }

    @Override protected void onStart() {
        super.onStart();
        if (appBackgroundAt >= 0) {
            long elapsed = android.os.SystemClock.elapsedRealtime() - appBackgroundAt;
            appBackgroundAt = -1;
            if (prefs.getBoolean("lock", false) && elapsed >= APP_LOCK_DELAY_MS[appLockDelay()]) {
                lockAfterBackground();
            }
        }
        CarrierMaintenance.opened();
        smsForeground = true;
        if (!startupStoragePending) loadProtectedCarrierState();
        android.content.IntentFilter filter = new android.content.IntentFilter(Intent.ACTION_DATE_CHANGED);
        filter.addAction(Intent.ACTION_TIME_CHANGED);
        filter.addAction(Intent.ACTION_TIMEZONE_CHANGED);
        filter.addAction(android.os.PowerManager.ACTION_POWER_SAVE_MODE_CHANGED);
        if (android.os.Build.VERSION.SDK_INT >= 33) registerReceiver(dateChanges, filter, RECEIVER_NOT_EXPORTED);
        else registerReceiver(dateChanges, filter);
        refreshFestival();
        prefs.registerOnSharedPreferenceChangeListener(notificationReads);
        sendResults.registerOnSharedPreferenceChangeListener(sendResultListener);
        connectDeviceSms(false);
        if (!startupStoragePending && !smsLoading) {
            cleanUp(false);
            refreshThreadList(false);
        }
        if (pendingSms != null) updateSendResult(sendResults, pendingSms.id());
        if (pendingSms != null) watchSendTimeout(pendingSms);
        if (!locked && !prefs.getBoolean("smsSetupSeen", false)) root.post(this::showSmsSetup);
    }

    private void refreshFestival() {
        int next = FestivalReceiver.scene(prefs, java.time.LocalDate.now());
        if (next != scene && (glassDialog == null || !glassDialog.isShowing())) render();
        updateLauncherIcon();
    }

    @Override public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus && locked && !authenticating && !automaticUnlockPromptShown) {
            automaticUnlockPromptShown = true;
            unlockApp();
        }
    }

    @Override protected void onStop() {
        if (dockGlide != null && dockButtons != null) positionDockSelection(false);
        cancelAppearanceWipe();
        releaseIdleAnimationLayer();
        CarrierMaintenance.closed();
        unregisterReceiver(dateChanges);
        prefs.unregisterOnSharedPreferenceChangeListener(notificationReads);
        sendResults.unregisterOnSharedPreferenceChangeListener(sendResultListener);
        smsForeground = false;
        carrierDirty |= smsLoading;
        smsGeneration++;
        smsLoading = false;
        smsReloadRequested = false;
        contactHandler.removeCallbacks(checkTrashAfterDelay);
        super.onStop();
        if (privateFolderShowing && glassDialog != null) glassDialog.dismiss();
        if (unlockedPrivateSender != null) {
            unlockedPrivateSender = null;
            if (glassDialog != null) glassDialog.dismiss();
            render();
        }
        if (prefs.getBoolean("lock", false) && !isChangingConfigurations() && !authenticating && !picking) {
            if (appLockDelay() == 0) lockAfterBackground();
            else appBackgroundAt = android.os.SystemClock.elapsedRealtime();
        }
    }

    private int appLockDelay() {
        return Math.max(0, Math.min(APP_LOCK_DELAYS.length - 1, prefs.getInt("appLockDelay", 0)));
    }

    private void lockAfterBackground() {
        if (glassDialog != null) glassDialog.dismiss();
        locked = true;
        automaticUnlockPromptShown = false;
        render();
    }

    private void removeDemoMessages() {
        java.util.Map<String, java.util.Set<String>> fixtures = java.util.Map.of(
            "Amma ❤️", java.util.Set.of("Dinner by 8 PM?", "Okay Amma ❤️"),
            "Nanna", java.util.Set.of("Call me when free."),
            "APGENCO", java.util.Set.of("Exam hall ticket released. Check the portal."),
            "Bank OTP", java.util.Set.of("Your OTP is 482619. Do not share it."),
            "Ravi", java.util.Set.of("Trip this weekend? 🏕️"),
            "Zomato", java.util.Set.of("Your order has been delivered."),
            "Akhil", java.util.Set.of("Shared an image"));
        for (int i = conversations.length() - 1; i >= 0; i--) {
            JSONObject chat = conversations.optJSONObject(i);
            var demo = fixtures.get(chat.optString("name"));
            if (demo == null || "Preview".equals(chat.optString("transport"))) continue;
            JSONArray messages = chat.optJSONArray("messages");
            boolean removed = false;
            for (int j = messages.length() - 1; j >= 0; j--) {
                JSONObject item = messages.optJSONObject(j);
                if (demo.contains(item.optString("body")) && !item.has("image")) {
                    messages.remove(j);
                    removed = true;
                }
            }
            if (removed) {
                chat.remove("preview");
                if (messages.length() == 0 && !chat.has("number") && !chat.has("photo")) conversations.remove(i);
            }
        }
        prefs.edit().putBoolean("demoRemoved", true).apply();
        save();
    }

    private void addChat(String name, String body, String time, String transport, int unread) {
        JSONObject chat = new JSONObject();
        put(chat, "name", name);
        put(chat, "time", time);
        put(chat, "transport", transport);
        put(chat, "unread", unread);
        JSONArray messages = new JSONArray();
        if (!body.isEmpty()) messages.put(message(body, time, false));
        put(chat, "messages", messages);
        conversations.put(chat);
    }

    private static JSONObject message(String body, String time, boolean outgoing) {
        JSONObject result = new JSONObject();
        put(result, "body", body);
        put(result, "time", time);
        put(result, "outgoing", outgoing);
        return result;
    }

    private static void put(JSONObject data, String key, Object value) {
        try { data.put(key, value); }
        catch (org.json.JSONException error) { throw new IllegalArgumentException(key, error); }
    }

    private void save() {
        inboxRevision++;
        if (startupStoragePending || !localConversationStorageAvailable) return;
        JSONArray local = new JSONArray();
        for (int i = 0; i < conversations.length(); i++) {
            JSONObject chat = conversations.optJSONObject(i);
            if (!deviceChat(chat)) local.put(chat);
        }
        if (!LocalEncryption.writeState(prefs, "conversations", local.toString())) {
            toast("Local conversations could not be saved");
        }
    }

    private static boolean deviceChat(JSONObject chat) {
        return chat != null && chat.optBoolean("device");
    }

    private boolean canReadCarrierSms() {
        return NativeMms.isDefault(this) && checkSelfPermission(READ_SMS) == PackageManager.PERMISSION_GRANTED;
    }

    private void connectDeviceSms() {
        connectDeviceSms(true);
    }

    private void connectDeviceSms(boolean forceRefresh) {
        if (startupStoragePending) return;
        if (!canReadCarrierSms()) {
            if (observingSms) getContentResolver().unregisterContentObserver(smsChanges);
            observingSms = false;
            startupInbox = java.util.List.of();
            pendingStartupThread = null;
            return;
        }
        if (!observingSms) {
            try {
                getContentResolver().registerContentObserver(android.provider.Telephony.Sms.CONTENT_URI, true, smsChanges);
                getContentResolver().registerContentObserver(android.provider.Telephony.Mms.CONTENT_URI, true, smsChanges);
                getContentResolver().registerContentObserver(android.provider.Telephony.MmsSms.CONTENT_URI, true, smsChanges);
                observingSms = true;
            } catch (SecurityException unavailable) {
                getContentResolver().unregisterContentObserver(smsChanges);
                inboxState = InboxState.ERROR;
                refreshThreadList(false);
                return;
            }
        }
        if (!observingContactNames && checkSelfPermission(READ_CONTACTS) == PackageManager.PERMISSION_GRANTED) {
            try {
                getContentResolver().registerContentObserver(android.provider.ContactsContract.Contacts.CONTENT_URI,
                    true, smsChanges);
                observingContactNames = true;
                carrierDirty = true;
            } catch (SecurityException ignored) { }
        }
        if (forceRefresh || carrierDirty || !hasCarrierSnapshot && !smsLoading) loadDeviceSms();
    }

    private void loadDeviceSms() {
        if (!observingSms || !canReadCarrierSms() || smsWorker.isShutdown()) return;
        if (!smsForeground) {
            carrierDirty = true;
            return;
        }
        if (smsLoading) {
            smsReloadRequested = true;
            return;
        }
        carrierDirty = false;
        int generation = smsGeneration;
        boolean previewSms = !hasCarrierSnapshot && !smsPreviewVisible;
        smsLoading = true;
        if (inboxState == InboxState.EMPTY || !hasCarrierSnapshot && inboxState == InboxState.ERROR) {
            inboxState = InboxState.LOADING;
            refreshThreadList(false);
        }
        smsWorker.execute(() -> {
            if (generation != smsGeneration) return;
            java.util.concurrent.Future<java.util.List<MmsHistory.Entry>> mms = null;
            java.util.List<JSONObject> updates;
            android.os.Trace.beginSection("PixelSMS.refreshCarrierInbox");
            try {
                if (!canReadCarrierSms()) throw new SecurityException("Default SMS access is required");
                mms = mmsWorker.submit(() -> MmsHistory.read(getContentResolver(),
                    () -> generation != smsGeneration || !canReadCarrierSms() || Thread.currentThread().isInterrupted()));
                updates = readDeviceSms(generation, mms, previewSms);
            } catch (InterruptedException cancelled) {
                Thread.currentThread().interrupt();
                updates = null;
            } catch (java.util.concurrent.ExecutionException | RuntimeException unavailable) {
                android.util.Log.w("PixelSms", "Could not read carrier conversations", unavailable);
                updates = null;
            } finally {
                if (mms != null && !mms.isDone()) mms.cancel(true);
                android.os.Trace.endSection();
            }
            var result = updates;
            runOnUiThread(() -> {
                if (generation != smsGeneration || !observingSms || !canReadCarrierSms()) {
                    if (generation == smsGeneration) smsLoading = false;
                    return;
                }
                smsLoading = false;
                boolean reload = smsReloadRequested;
                smsReloadRequested = false;
                if (result == null) {
                    inboxState = InboxState.ERROR;
                    carrierDirty = true;
                    refreshThreadList(false);
                } else {
                    boolean firstLoad = !hasCarrierSnapshot;
                    hasCarrierSnapshot = true;
                    startupInbox = java.util.List.of();
                    inboxState = result.isEmpty() ? InboxState.EMPTY : InboxState.LOADED;
                    mergeDeviceSms(result, firstLoad && !smsPreviewVisible);
                    smsPreviewVisible = false;
                    openPendingStartupThread(true);
                    reportFirstInboxFrame();
                    contactHandler.removeCallbacks(saveStartupInbox);
                    contactHandler.postDelayed(saveStartupInbox, 150);
                }
                if (reload) loadDeviceSms();
            });
        });
    }

    private java.util.List<JSONObject> readDeviceSms(int generation,
            java.util.concurrent.Future<java.util.List<MmsHistory.Entry>> mmsRead, boolean previewSms)
            throws InterruptedException, java.util.concurrent.ExecutionException {
        return readDeviceSms(generation, mmsRead, previewSms, null, 4_000);
    }

    private java.util.List<JSONObject> readDeviceSms(int generation,
            java.util.concurrent.Future<java.util.List<MmsHistory.Entry>> mmsRead, boolean previewSms,
            String onlyThread, int limit) throws InterruptedException, java.util.concurrent.ExecutionException {
        if (!canReadCarrierSms()) return null;
        var provider = android.provider.Telephony.Sms.CONTENT_URI;
        String[] fields = {"thread_id", "address", "body", "date", "type", "read", "_id"};
        var threads = new java.util.LinkedHashMap<String, JSONObject>();
        var grouped = new java.util.LinkedHashMap<String, java.util.List<JSONObject>>();
        var contactNames = new java.util.HashMap<String, String>();
        String selection = "type IN (1,2,4,5,6)";
        if (onlyThread != null) selection += " AND thread_id=?";
        try (android.database.Cursor cursor = getContentResolver().query(provider, fields, selection,
            onlyThread == null ? null : new String[]{onlyThread}, "date DESC")) {
            if (cursor == null) return null;
            int rows = 0;
            while (generation == smsGeneration && rows++ < limit && cursor.moveToNext()) {
                String sender = cursor.getString(1);
                if (sender == null || sender.trim().isEmpty()) continue;
                String key = cursor.getString(0);
                if (key == null) key = sender;
                long time = cursor.getLong(3);
                int type = cursor.getInt(4);
                boolean outgoing = type != 1;
                JSONObject chat = threads.get(key);
                if (chat == null) {
                    chat = new JSONObject();
                    put(chat, "device", true);
                    put(chat, "threadKey", key);
                    put(chat, "rawAddress", sender);
                    String number = phoneNumber(sender);
                    put(chat, "name", number.isEmpty() ? sender : contactNames.computeIfAbsent(sender, this::savedSmsName));
                    if (!number.isEmpty()) put(chat, "number", sender);
                    put(chat, "transport", "SMS");
                    put(chat, "activity", time);
                    threads.put(key, chat);
                    grouped.put(key, new java.util.ArrayList<>());
                }
                String body = cursor.getString(2);
                JSONObject item = message(body == null ? "" : body, "", outgoing);
                put(item, "device", true);
                put(item, "smsId", cursor.getLong(6));
                put(item, "rawAddress", sender);
                if (type == 4 || type == 6) put(item, "sendStatus", System.currentTimeMillis() - time > 120_000
                    ? "Send status unavailable" : "Sending…");
                if (type == 5) put(item, "sendStatus", "Could not send");
                put(item, "providerUnread", !outgoing && cursor.getInt(5) == 0);
                put(item, "receivedAt", time);
                grouped.get(key).add(item);
                if (previewSms && rows >= 64) {
                    postSmsPreview(generation, threads, grouped);
                    previewSms = false;
                }
            }
        } catch (SecurityException | IllegalArgumentException unavailable) {
            return null;
        }
        if (generation != smsGeneration) return null;
        if (previewSms && !mmsRead.isDone() && !threads.isEmpty()) {
            postSmsPreview(generation, threads, grouped);
        }
        var mmsEntries = mmsRead != null ? mmsRead.get() : MmsHistory.read(getContentResolver(),
            () -> generation != smsGeneration || Thread.currentThread().isInterrupted(), onlyThread, limit);
        if (mmsEntries == null && onlyThread == null) return null;
        if (mmsEntries == null) mmsEntries = java.util.List.of();
        for (MmsHistory.Entry mms : mmsEntries) {
            String key = mms.thread() == null ? mms.address() : mms.thread();
            JSONObject chat = threads.get(key);
            if (chat == null) {
                chat = new JSONObject();
                put(chat, "device", true);
                put(chat, "threadKey", key);
                put(chat, "rawAddress", mms.address());
                String number = mms.address().contains(",") ? "" : phoneNumber(mms.address());
                put(chat, "name", number.isEmpty() ? mms.address() : contactNames.computeIfAbsent(mms.address(), this::savedSmsName));
                if (!number.isEmpty()) put(chat, "number", mms.address());
                put(chat, "transport", "MMS");
                threads.put(key, chat);
                grouped.put(key, new java.util.ArrayList<>());
            }
            if (mms.date() >= chat.optLong("activity")) {
                put(chat, "activity", mms.date());
                put(chat, "transport", "MMS");
            }
            JSONObject item = message(mms.body(), "", mms.outgoing());
            put(item, "device", true);
            put(item, "smsId", -mms.id());
            put(item, "mmsId", mms.id());
            put(item, "providerUnread", mms.unread());
            put(item, "receivedAt", mms.date());
            put(item, "media", mms.media());
            if (mms.pendingDownload()) put(item, "mmsDownloadSender", mms.address());
            grouped.get(key).add(item);
        }
        for (var entry : threads.entrySet()) {
            var recent = grouped.get(entry.getKey());
            recent.sort(java.util.Comparator.comparingLong(item -> item.optLong("receivedAt")));
            put(entry.getValue(), "messages", new JSONArray(recent));
        }
        return new java.util.ArrayList<>(threads.values());
    }

    private static JSONObject copySmsObject(JSONObject source) throws org.json.JSONException {
        // SMS fields are scalar. Isolate them from UI changes while the worker merges MMS.
        JSONObject copy = new JSONObject();
        for (var keys = source.keys(); keys.hasNext();) {
            String key = keys.next();
            copy.put(key, source.get(key));
        }
        return copy;
    }

    private void postSmsPreview(int generation, java.util.Map<String, JSONObject> threads,
                                java.util.Map<String, java.util.List<JSONObject>> grouped) {
        var preview = new java.util.ArrayList<JSONObject>(threads.size());
        try {
            for (var entry : threads.entrySet()) {
                JSONObject chat = copySmsObject(entry.getValue());
                var newestFirst = grouped.get(entry.getKey());
                JSONArray messages = new JSONArray();
                for (int i = newestFirst.size() - 1; i >= 0; i--) messages.put(copySmsObject(newestFirst.get(i)));
                put(chat, "messages", messages);
                preview.add(chat);
            }
            runOnUiThread(() -> showSmsPreview(generation, preview));
        } catch (org.json.JSONException invalidPreview) {
            android.util.Log.w("PixelSms", "Could not prepare early SMS rows");
        }
    }

    private void showSmsPreview(int generation, java.util.List<JSONObject> preview) {
        if (generation != smsGeneration || !smsForeground || !smsLoading || locked ||
            selectedChat >= 0 || notificationSender != null) return;
        // Leave archived threads to the complete merge so its trash cutoff sees both transports.
        preview.removeIf(chat -> {
            JSONObject flags = deviceState.optJSONObject(chat.optString("threadKey"));
            return flags != null && (flags.optLong("deletedAt") > 0 || flags.optLong("purgeThrough") > 0);
        });
        if (preview.isEmpty()) return;
        smsPreviewVisible = true;
        mergeDeviceSms(preview, true);
        openPendingStartupThread(false);
        reportFirstInboxFrame();
    }

    private String savedSmsName(String number) {
        if (checkSelfPermission(READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) return number;
        var lookup = android.provider.ContactsContract.PhoneLookup.CONTENT_FILTER_URI.buildUpon().appendPath(number).build();
        String nameColumn = android.provider.ContactsContract.PhoneLookup.DISPLAY_NAME;
        try (android.database.Cursor cursor = getContentResolver().query(lookup, new String[]{nameColumn}, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                String name = cursor.getString(0);
                if (name != null && !name.trim().isEmpty()) return name;
            }
        } catch (SecurityException ignored) {
            return number;
        }
        return number;
    }

    private void refreshNotificationRead(SharedPreferences settings, String key) {
        if (key == null || !key.startsWith("notificationRead:")) return;
        for (int i = 0; i < conversations.length(); i++) {
            JSONObject chat = conversations.optJSONObject(i);
            if (deviceChat(chat) && SmsNotifications.readKey(chat.optString("threadKey")).equals(key)) applyDeviceFlags(chat);
        }
        refreshThreadList(false);
    }

    private JSONObject flagsFor(JSONObject chat) {
        String key = chat.optString("threadKey");
        JSONObject flags = deviceState.optJSONObject(key);
        if (flags == null) {
            flags = new JSONObject();
            put(deviceState, key, flags);
        }
        return flags;
    }

    private void persistDeviceFlags() {
        if (carrierStateStorageAvailable) {
            if (LocalEncryption.writeState(prefs, "deviceSmsState", deviceState.toString())) {
                loadedCarrierState = prefs.getString("deviceSmsState", null);
                carrierStateLoaded = true;
            } else toast("Conversation settings could not be saved");
        }
    }

    private void loadProtectedCarrierState() {
        String raw = prefs.getString("deviceSmsState", null);
        if (carrierStateLoaded && java.util.Objects.equals(loadedCarrierState, raw)) return;
        applyProtectedCarrierState(readProtectedCarrierState());
    }

    private StoredCarrierState readProtectedCarrierState() {
        try {
            String saved = LocalEncryption.readState(prefs, "deviceSmsState", "{}");
            return new StoredCarrierState(new JSONObject(saved), prefs.getString("deviceSmsState", null));
        } catch (org.json.JSONException | IllegalStateException unavailable) {
            return null;
        }
    }

    private void applyProtectedCarrierState(StoredCarrierState stored) {
        carrierStateStorageAvailable = stored != null;
        if (stored != null) {
            carrierDirty = true;
            deviceState = stored.state();
            loadedCarrierState = stored.raw();
            carrierStateLoaded = true;
        }
    }

    private void loadStartupStorage() {
        smsWorker.execute(() -> {
            JSONArray saved = null;
            try {
                saved = new JSONArray(LocalEncryption.readState(prefs, "conversations", "[]"));
            } catch (org.json.JSONException | IllegalStateException unavailable) {
                // Leave the encrypted record intact if Android cannot open it.
            }
            JSONArray local = saved;
            StoredCarrierState stored = readProtectedCarrierState();
            java.util.List<InboxStartupCache.Row> cached = java.util.List.of();
            if (stored != null && canReadCarrierSms()) {
                android.os.Trace.beginSection("PixelSMS.readInboxCache");
                try { cached = InboxStartupCache.read(prefs); }
                finally { android.os.Trace.endSection(); }
            }
            var initialInbox = cached;
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                startupStoragePending = false;
                localConversationStorageAvailable = local != null;
                if (local != null) conversations = local;
                applyProtectedCarrierState(stored);
                if (canReadCarrierSms()) startupInbox = initialInbox;
                if (!prefs.getBoolean("demoRemoved", false)) removeDemoMessages();
                contactHandler.postDelayed(() -> {
                    if (!isDestroyed()) cleanUp(true);
                }, 350);
                refreshThreadList(false);
                if (!startupInbox.isEmpty()) reportFirstInboxFrame();
                if (tab == 3 && (!localConversationStorageAvailable || !carrierStateStorageAvailable)) render();
                if (smsForeground) connectDeviceSms(false);
                if (startupLaunchIntent != null) {
                    Intent intent = startupLaunchIntent;
                    startupLaunchIntent = null;
                    handleLaunch(intent);
                }
            });
        });
    }

    private void reportFirstInboxFrame() {
        if (firstInboxFrameReported || locked || tab != 0 || threadList == null ||
            !threadList.isHardwareAccelerated() || threadList.getChildCount() == 0 ||
            !(threadList.getChildAt(0).getTag() instanceof InboxRow)) return;
        firstInboxFrameReported = true;
        threadList.getViewTreeObserver().registerFrameCommitCallback(this::reportFullyDrawn);
    }

    private void saveStartupInbox() {
        if (isDestroyed() || !hasCarrierSnapshot || !canReadCarrierSms() || smsWorker.isShutdown()) return;
        var rows = new java.util.ArrayList<InboxStartupCache.Row>();
        for (int index : orderedThreads()) {
            JSONObject chat = conversations.optJSONObject(index);
            if (!deviceChat(chat) || hiddenFromInbox(chat)) continue;
            String sender = senderOf(chat);
            String snippet = preview(chat);
            if (snippet.length() > 220) snippet = snippet.substring(0, 220);
            rows.add(new InboxStartupCache.Row(chat.optString("threadKey"), sender, senderDisplayName(chat),
                snippet, chat.optLong("activity"), chat.optInt("unread"), !sender.equals(chat.optString("name"))));
            if (rows.size() == InboxStartupCache.MAX_ROWS) break;
        }
        smsWorker.execute(() -> {
            if (!canReadCarrierSms()) return;
            rows.removeIf(row -> PrivateSenders.contains(this, row.sender()));
            InboxStartupCache.write(prefs, rows);
        });
    }

    private void applyDeviceFlags(JSONObject chat) {
        JSONObject flags = deviceState.optJSONObject(chat.optString("threadKey"));
        long seen = Math.max(flags == null ? 0 : flags.optLong("seenThroughId"),
            prefs.getLong(SmsNotifications.readKey(chat.optString("threadKey")), 0));
        JSONObject removedMessages = flags == null ? null : flags.optJSONObject("messages");
        if (flags != null) {
            for (String field : new String[]{"pinned", "favorite", "deletedAt", "wallpaper", "photo", "subscription", "archived"}) {
                if (flags.has(field)) put(chat, field, flags.opt(field));
            }
        }
        long mmsSeen = Math.max(flags == null ? 0 : flags.optLong("seenThroughMms"),
            prefs.getLong(SmsNotifications.readKey(chat.optString("threadKey")) + ":mms", 0));
        JSONArray messages = chat.optJSONArray("messages");
        long threadStamp = chat.optLong("deletedAt");
        long purgeThrough = flags == null ? 0 : flags.optLong("purgeThrough");
        long now = System.currentTimeMillis();
        if (threadStamp > 0 && threadStamp != DISCARDED && now - threadStamp < CarrierTrash.RETENTION &&
            chat.optLong("activity") > threadStamp) {
            // Only messages present when the thread was moved to trash stay archived.
            if (removedMessages == null) {
                removedMessages = new JSONObject();
                put(flags, "messages", removedMessages);
            }
            for (int i = 0; i < messages.length(); i++) {
                JSONObject item = messages.optJSONObject(i);
                String id = item.optString("smsId");
                if (item.optLong("receivedAt") <= threadStamp && !removedMessages.has(id)) {
                    put(removedMessages, id, threadStamp);
                }
            }
            put(chat, "deletedAt", 0);
            flags.remove("deletedAt");
            persistDeviceFlags();
        } else if (purgeThrough > 0 && chat.optLong("activity") > purgeThrough) {
            put(chat, "deletedAt", 0);
        }
        int unread = 0;
        JSONObject stars = flags == null ? null : flags.optJSONObject("stars");
        for (int i = 0; i < messages.length(); i++) {
            JSONObject message = messages.optJSONObject(i);
            long id = message.optLong("smsId");
            if (stars != null && stars.optBoolean(Long.toString(id))) put(message, "starred", true);
            if (removedMessages != null) {
                long deletedAt = removedMessages.optLong(Long.toString(id));
                if (deletedAt > 0) put(message, "deletedAt", deletedAt);
            }
            if (purgeThrough > 0 && message.optLong("receivedAt") <= purgeThrough) {
                put(message, "deletedAt", DISCARDED);
            }
            if (!deleted(message) && message.optBoolean("providerUnread") &&
                (id < 0 ? -id > mmsSeen : id > seen)) unread++;
        }
        put(chat, "unread", unread);
    }

    private void markRead(JSONObject chat) {
        put(chat, "unread", 0);
        if (!deviceChat(chat)) return;
        JSONObject flags = flagsFor(chat);
        long latest = flags.optLong("seenThroughId");
        long latestMms = flags.optLong("seenThroughMms");
        JSONArray messages = chat.optJSONArray("messages");
        for (int i = 0; i < messages.length(); i++) {
            JSONObject message = messages.optJSONObject(i);
            latest = Math.max(latest, message.optLong("smsId"));
            latestMms = Math.max(latestMms, message.optLong("mmsId"));
        }
        put(flags, "seenThroughId", latest);
        put(flags, "seenThroughMms", latestMms);
        if (NativeMms.isDefault(this) && !smsWorker.isShutdown()) {
            String thread = chat.optString("threadKey");
            long now = System.currentTimeMillis();
            smsWorker.execute(() -> {
                android.content.ContentValues values = new android.content.ContentValues();
                values.put("read", 1);
                values.put("seen", 1);
                try {
                    getContentResolver().update(android.provider.Telephony.Sms.Inbox.CONTENT_URI, values,
                        "thread_id=? AND date<=? AND read=0", new String[]{thread, Long.toString(now)});
                    MmsHistory.markRead(getContentResolver(), thread, now);
                } catch (RuntimeException error) {
                    android.util.Log.w("PixelSms", "Could not update carrier read state", error);
                }
            });
        }
        SmsNotifications.cancel(this, chat.optString("rawAddress"));
        persistDeviceFlags();
    }

    private void putThreadFlag(JSONObject chat, String key, Object value) {
        put(chat, key, value);
        if (!deviceChat(chat)) return;
        JSONObject flags = flagsFor(chat);
        put(flags, key, value);
        if ("deletedAt".equals(key) && value instanceof Number stamp &&
            stamp.longValue() > 0 && stamp.longValue() != DISCARDED) {
            long latestMms = 0;
            JSONArray messages = chat.optJSONArray("messages");
            for (int i = 0; i < messages.length(); i++) {
                latestMms = Math.max(latestMms, messages.optJSONObject(i).optLong("mmsId"));
            }
            put(flags, "deletedMmsThroughId", latestMms);
        }
        for (int i = 0; i < conversations.length(); i++) {
            JSONObject current = conversations.optJSONObject(i);
            if (current != chat && deviceChat(current) && chat.optString("threadKey").equals(current.optString("threadKey"))) {
                put(current, key, value);
                break;
            }
        }
        persistDeviceFlags();
    }

    private void setMessageDeleted(JSONObject chat, JSONObject message, long stamp) {
        if (stamp > 0) put(message, "deletedAt", stamp);
        else message.remove("deletedAt");
        if (!deviceChat(chat)) return;
        JSONObject flags = flagsFor(chat);
        JSONObject messages = flags.optJSONObject("messages");
        if (messages == null) {
            messages = new JSONObject();
            put(flags, "messages", messages);
        }
        String id = Long.toString(message.optLong("smsId"));
        if (stamp > 0) put(messages, id, stamp);
        else {
            messages.remove(id);
            if (!otp(message).isEmpty()) {
                JSONObject kept = flags.optJSONObject("keptOtps");
                if (kept == null) {
                    kept = new JSONObject();
                    put(flags, "keptOtps", kept);
                }
                put(kept, id, true);
            }
        }
        persistDeviceFlags();
    }

    private void mergeDeviceSms(java.util.List<JSONObject> updates) {
        mergeDeviceSms(updates, false);
    }

    private void mergeDeviceSms(java.util.List<JSONObject> updates, boolean firstLoad) {
        inboxRevision++;
        int selectionCount = selectedThreads.size();
        JSONObject opened = selectedChat >= 0 ? conversations.optJSONObject(selectedChat) : null;
        String openKey = deviceChat(opened) ? opened.optString("threadKey") : null;
        String draftNumber = opened != null && !deviceChat(opened) && opened.optJSONArray("messages").length() == 0 ?
            normalizePhone(opened.optString("number")) : "";
        var previous = new java.util.HashMap<String, JSONObject>();
        var selectedKeys = new java.util.HashSet<String>();
        var selectedLocal = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<JSONObject, Boolean>());
        for (int index : selectedThreads) {
            JSONObject chat = conversations.optJSONObject(index);
            if (deviceChat(chat)) selectedKeys.add(chat.optString("threadKey"));
            else if (chat != null) selectedLocal.add(chat);
        }
        selectedThreads.clear();
        for (int i = conversations.length() - 1; i >= 0; i--) {
            JSONObject chat = conversations.optJSONObject(i);
            if (deviceChat(chat)) {
                String key = chat.optString("threadKey");
                previous.put(key, chat);
                conversations.remove(i);
            }
        }
        selectedChat = -1;
        for (int i = 0; i < conversations.length(); i++) {
            JSONObject chat = conversations.optJSONObject(i);
            if (opened == chat) selectedChat = i;
            if (selectedLocal.contains(chat)) selectedThreads.add(i);
        }
        for (JSONObject chat : updates) {
            String key = chat.optString("threadKey");
            JSONObject old = previous.get(key);
            if (old != null) {
                if (old.has("photo")) put(chat, "photo", old.optString("photo"));
                if (old.has("wallpaper")) put(chat, "wallpaper", old.optInt("wallpaper"));
                if (old.has("subscription")) put(chat, "subscription", old.optInt("subscription"));
            }
            applyDeviceFlags(chat);
            if (key.equals(openKey) || !draftNumber.isEmpty() && !chat.optString("number").isEmpty() &&
                    android.telephony.PhoneNumberUtils.compare(draftNumber, chat.optString("number"))) {
                selectedChat = conversations.length();
            }
            if (selectedKeys.contains(key) && !deleted(chat)) selectedThreads.add(conversations.length());
            conversations.put(chat);
        }
        cleanUp(false);
        if (!openNotifiedConversation() && !picking) {
            if (selectedChat < 0) {
                if (opened != null) render();
                else if (selectionCount != selectedThreads.size()) renderKeepingThreadScroll();
                else refreshThreadList(firstLoad);
            }
            else if (opened != null && updatedOpenThread(opened, conversations.optJSONObject(selectedChat))) {
                JSONObject updated = conversations.optJSONObject(selectedChat);
                if (conversationBubbles != null && conversationScroll != null) {
                    boolean follow = pinConversationTail || nearConversationEnd();
                    ScrollAnchor anchor = follow ? null : rememberConversationPosition();
                    drawConversationMessages(updated);
                    if (follow) scrollConversationToEnd();
                    else restoreConversationPosition(anchor);
                } else render();
            }
        }
    }

    private boolean updatedOpenThread(JSONObject before, JSONObject after) {
        if (!deviceChat(after)) return false;
        JSONArray oldMessages = before.optJSONArray("messages");
        JSONArray newMessages = after.optJSONArray("messages");
        if (!deviceChat(before) || oldMessages.length() != newMessages.length() ||
            before.optLong("activity") != after.optLong("activity")) return true;
        for (int i = 0; i < oldMessages.length(); i++) {
            JSONObject old = oldMessages.optJSONObject(i);
            JSONObject current = newMessages.optJSONObject(i);
            if (old.optLong("smsId") != current.optLong("smsId") ||
                !old.optString("sendStatus").equals(current.optString("sendStatus")) ||
                !old.optString("body").equals(current.optString("body"))) return true;
        }
        return false;
    }

    private void colors() {
        int mode = prefs.getInt("mode", 2);
        dark = mode >= 2 || (mode == 0 &&
            (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES);
        scene = themesEnabled() ? FestivalReceiver.scene(prefs, java.time.LocalDate.now()) : 1;
        migrateDoomsdayAccent();
        festival = scene >= 3 && scene < SeasonalThemes.FIRST ? scene - 3 : -1;
        accent = themeAccent(this, prefs, scene, dark);
        background = mode == 3 ? Color.BLACK : mix(dark ? color("#110D19") : color((NewFestival.customArt(scene) ? NewFestival.art(scene).paper() : LIGHT_PAPERS[scene])), accent, dark ? .10f : .055f);
        panel = mix(mode == 3 ? color("#101014") : background, accent, dark ? .16f : .11f);
        ink = color(dark ? "#FAF3FF" : (NewFestival.customArt(scene) ? NewFestival.art(scene).ink() : LIGHT_INKS[scene]));
        muted = dark ? color("#C0AECF") :
            scene == WorldThemes.OLD_LONDON ? color("#283749") : mix(ink, background, .16f);
        if (classicTheme()) {
            background = mode == 3 ? Color.BLACK : color(dark ? "#121820" : "#F4F6F9");
            panel = color(dark ? "#202833" : "#FFFFFF");
            ink = color(dark ? "#F1F5F9" : "#19232E");
            muted = color(dark ? "#BAC8D8" : "#45566A");
            accent = color(dark ? "#9AC3FF" : "#235EA6");
        } else if (scene == WorldThemes.MANGA) {
            background = mode == 3 ? Color.BLACK : dark ? color("#141414") : color("#F8F8F8");
            panel = dark ? color("#222222") : color("#F1F1F1");
            ink = dark ? color("#FAFAFA") : color("#171717");
            muted = dark ? color("#C1C1C1") : color("#414141");
        }
        bright = mix(accent, Color.WHITE, dark ? .42f : .38f);
        face = Typeface.DEFAULT;
        File font = new File(getFilesDir(), "font");
        String fontChoice = prefs.getString("font", "System");
        if (fontChoice.equals("Serif")) face = Typeface.SERIF;
        if (fontChoice.equals("Mono")) face = Typeface.MONOSPACE;
        for (BuiltInFont option : BUILT_IN_FONTS) {
            if (option.name().equals(fontChoice)) {
                face = bundledFace(option);
                break;
            }
        }
        if (fontChoice.equals("Custom") && font.isFile()) {
            try { face = Typeface.createFromFile(font); } catch (RuntimeException ignored) { }
        }
    }

    private void updateScreenPrivacy() {
        boolean hide = prefs.getBoolean("lock", false) || prefs.getBoolean("secure", false) ||
            privateFolderShowing || unlockedPrivateSender != null;
        if (android.os.Build.VERSION.SDK_INT >= 33) setRecentsScreenshotEnabled(!hide);
        if (hide) {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        } else {
            getWindow().clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
        }
    }

    private void render() {
        cancelAppearanceWipe();
        cancelDockGlide();
        dockSelectionPill = null;
        dockButtons = null;
        tabDock = null;
        indiaIdentity = PixelIdentity.availableInRegion(this);
        singaporeIdentity = PixelIdentity.availableInRegion(this, "SG");
        languageColumn = AppLanguage.column(prefs.getString(AppLanguage.KEY, ""));
        JSONObject current = conversations == null ? null : conversations.optJSONObject(selectedChat);
        if (current != null && isPrivate(current) && !privateAccess(current)) {
            selectedChat = -1;
            draftText = "";
            attachment = "";
        }
        colors();
        getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(background));
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.TRANSPARENT);
        if (android.os.Build.VERSION.SDK_INT >= 30) getWindow().setDecorFitsSystemWindows(false);
        getWindow().setStatusBarContrastEnforced(false);
        getWindow().setNavigationBarContrastEnforced(false);
        updateScreenPrivacy();
        updateWallpaperMode = null;
        inboxDockContent = null;
        liveDockSurface = null;
        liveDockBlur = null;
        threadList = null;
        selectionCountLabel = null;
        releaseIdleAnimationLayer();
        conversationBubbles = null;
        conversationDayHeaders.clear();
        translationRows.clear();
        conversationScroll = null;
        pinConversationTail = false;
        tabContentHost = null;
        java.util.Arrays.fill(tabPages, null);
        java.util.Arrays.fill(tabThreadLists, null);
        java.util.Arrays.fill(tabDockContent, null);
        root = new FrameLayout(this);
        root.setBackgroundColor(background);
        page = column();
        boolean conversationVisible = !locked && selectedChat >= 0;
        FrameLayout screenWallpaper = !locked && !conversationVisible && !classicTheme() ? new FrameLayout(this) : null;
        FrameLayout christmasStage = screenWallpaper != null && scene == FestivalCalendar.CHRISTMAS && motion()
            ? new FrameLayout(this) : null;
        FrameLayout contentHost = christmasStage == null ? root : christmasStage;
        if (christmasStage != null) {
            christmasStage.setClipChildren(false);
            christmasStage.setClipToPadding(false);
            root.addView(christmasStage, new FrameLayout.LayoutParams(-1, -1));
        }
        if (screenWallpaper != null) {
            attachSharedWallpaper(screenWallpaper);
            View tint = new View(this);
            screenWallpaper.addView(tint, new FrameLayout.LayoutParams(-1, -1));
            contentHost.addView(screenWallpaper);
            updateWallpaperMode = () -> {
                boolean full = prefs.getBoolean("fullBackground", true);
                root.setClipToPadding(!full);
                tint.setBackground(full ? screenWallpaperTint() :
                    wallpaperFade(dark
                        ? new int[]{255, 235, 173, 109, 96, 139, 255}
                        : new int[]{255, 250, 208, 63, 98, 208, 255},
                        new float[]{0, .10f, .24f, .47f, .64f, .87f, 1}));
                screenWallpaper.setLayoutParams(new FrameLayout.LayoutParams(-1, full ? -1 : dp(360),
                    full ? Gravity.TOP : Gravity.BOTTOM));
                root.requestApplyInsets();
            };
            updateWallpaperMode.run();
        }
        contentHost.addView(page, new FrameLayout.LayoutParams(contentWidth(820, 24), -1,
            Gravity.TOP | Gravity.CENTER_HORIZONTAL));
        setContentView(root);
        if (android.os.Build.VERSION.SDK_INT >= 30) {
            WindowInsetsController bars = getWindow().getInsetsController();
            if (bars != null) {
                int light = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS |
                    WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                bars.setSystemBarsAppearance(dark ? 0 : light, light);
            }
            root.setOnApplyWindowInsetsListener((view, insets) -> {
                android.graphics.Insets system = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                android.graphics.Insets ime = insets.getInsets(WindowInsets.Type.ime());
                if (conversationVisible) {
                    int extra = Math.max(0, ime.bottom - system.bottom);
                    boolean follow = conversationBubbles != null && conversationScroll != null &&
                        (pinConversationTail || nearConversationEnd());
                    view.setPadding(system.left, system.top, system.right, system.bottom);
                    if (page.getPaddingBottom() != extra) {
                        page.setPadding(0, 0, 0, extra);
                        if (follow) scrollConversationToEnd();
                    }
                } else {
                    view.setPadding(system.left, system.top, system.right, Math.max(system.bottom, ime.bottom));
                }
                boolean fullBackground = prefs.getBoolean("fullBackground", true);
                if (christmasStage != null) {
                    int top = fullBackground ? system.top : 0;
                    FrameLayout.LayoutParams stage = (FrameLayout.LayoutParams) christmasStage.getLayoutParams();
                    if (stage.topMargin != -top) {
                        stage.topMargin = -top;
                        christmasStage.setLayoutParams(stage);
                        christmasStage.setPadding(0, top, 0, 0);
                    }
                }
                if (screenWallpaper != null && fullBackground) {
                    FrameLayout.LayoutParams full = (FrameLayout.LayoutParams) screenWallpaper.getLayoutParams();
                    if (full.topMargin != -system.top) {
                        full.topMargin = -system.top;
                        screenWallpaper.setLayoutParams(full);
                    }
                }
                return insets;
            });
        } else {
            getWindow().setStatusBarColor(background);
            getWindow().setNavigationBarColor(background);
            getWindow().getDecorView().setSystemUiVisibility(dark ? 0 :
                View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        }
        if (locked) {
            lockedPage();
        } else if (selectedChat >= 0) {
            conversation();
        } else {
            tabContentHost = contentHost;
            populateTabPage();
            if (!searching && !selectionActive()) rememberTabPage();
            dock();
            if (!searching && (christmasStage != null ||
                !classicTheme() && motion() && tab == 0 && scene == FestivalCalendar.DIWALI)) {
                idleAnimationPage = christmasStage == null ? page : christmasStage;
                idleAnimationPage.postDelayed(cacheIdleAnimationPage, 350);
            }
        }
        root.requestApplyInsets();
    }

    private void populateTabPage() {
        switch (tab) {
            case 0, 1 -> inbox();
            case 2 -> {
                if (themesEnabled()) themes();
                else showTrash(new java.util.LinkedHashSet<>());
            }
            case 3 -> settings();
            default -> throw new IllegalStateException();
        }
    }

    private void rememberTabPage() {
        if (trashTabActive()) return;
        tabPages[tab] = page;
        if (tab < 2) {
            tabThreadLists[tab] = threadList;
            tabDockContent[tab] = inboxDockContent;
            tabInboxRevisions[tab] = inboxRevision;
        }
    }

    private void replaceTabPage() {
        cancelAppearanceWipe();
        releaseIdleAnimationLayer();
        page.animate().cancel();
        page.setAlpha(1f);
        tabContentHost.removeView(page);
        inboxDockContent = null;
        threadList = null;
        selectionCountLabel = null;
        page = tabPages[tab];
        boolean cached = page != null;
        if (!cached) page = column();
        tabContentHost.addView(page, new FrameLayout.LayoutParams(contentWidth(820, 24), -1,
            Gravity.TOP | Gravity.CENTER_HORIZONTAL));
        if (!cached) {
            populateTabPage();
            rememberTabPage();
        } else if (tab < 2) {
            threadList = tabThreadLists[tab];
            inboxDockContent = tabDockContent[tab];
            if (threadList != null && tabInboxRevisions[tab] != inboxRevision) {
                populateThreads(threadList, tab == 1);
                tabInboxRevisions[tab] = inboxRevision;
            }
        }
        updateDockBackdrop();
        if (updateWallpaperMode != null) updateWallpaperMode.run();
        else root.requestApplyInsets();
    }

    private void releaseIdleAnimationLayer() {
        if (idleAnimationPage != null) {
            idleAnimationPage.removeCallbacks(cacheIdleAnimationPage);
            idleAnimationPage.setLayerType(View.LAYER_TYPE_NONE, null);
            idleAnimationPage = null;
        }
    }

    @Override public boolean dispatchTouchEvent(android.view.MotionEvent event) {
        View active = idleAnimationPage;
        if (active != null) {
            if (event.getActionMasked() == android.view.MotionEvent.ACTION_DOWN) {
                active.removeCallbacks(cacheIdleAnimationPage);
                active.setLayerType(View.LAYER_TYPE_NONE, null);
            } else if (event.getActionMasked() == android.view.MotionEvent.ACTION_UP ||
                event.getActionMasked() == android.view.MotionEvent.ACTION_CANCEL) {
                active.postDelayed(cacheIdleAnimationPage, 425);
            }
        }
        return super.dispatchTouchEvent(event);
    }

    private void inbox() {
        boolean people = tab == 1;
        LinearLayout header = row();
        header.setPadding(dp(16), 0, dp(14), 0);
        page.addView(header, new LinearLayout.LayoutParams(-1, dp(68)));
        EditText searchField = null;
        if (selectionActive()) {
            header.addView(iconButton("close", "Clear selection", () -> { exitSelection(); }));
            selectionCountLabel = label(selectedThreads.size() + " selected", 20, ink, true);
            header.addView(selectionCountLabel, new LinearLayout.LayoutParams(0, -2, 1));
            header.addView(iconButton("more", "Selected conversation actions", this::selectionActions));
        } else if (searching) {
            header.addView(iconButton("back", "Close search", this::closeSearch));
            searchField = glassInput("Name, number, or message");
            searchField.setText(query);
            searchField.setSelection(searchField.length());
            searchField.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH);
            searchField.setOnEditorActionListener((view, action, event) -> {
                if (action != android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH) return false;
                hideKeyboard();
                view.clearFocus();
                return true;
            });
            header.addView(searchField, new LinearLayout.LayoutParams(0, dp(48), 1));
            EditText liveField = searchField;
            header.addView(iconButton("close", "Clear search", () -> liveField.setText("")));
        } else if (people) {
            header.addView(label(ui("People"), 25, ink, true), new LinearLayout.LayoutParams(0, -2, 1));
            header.addView(iconButton("search", "Search messages", this::startSearch));
            header.addView(iconButton("more", "Inbox options", this::inboxOptions));
        } else {
            ImageView logo = artworkIcon(ICONS[activeIcon()]);
            header.addView(logo, new LinearLayout.LayoutParams(dp(39), dp(39)));
            LinearLayout title = column();
            title.setPadding(dp(10), 0, 0, 0);
            title.addView(inboxTitle());
            if (festival >= 0 || SeasonalThemes.hasArt(scene)) title.addView(label(festivalName(scene), 11, muted, false));
            header.addView(title, new LinearLayout.LayoutParams(0, -2, 1));
            header.addView(iconButton("search", "Search messages", this::startSearch));
            header.addView(iconButton("more", "Inbox options", this::inboxOptions));
        }

        int[] selected = {filter};
        HorizontalScrollView strip = new HorizontalScrollView(this);
        strip.setHorizontalScrollBarEnabled(false);
        strip.setClipToPadding(false);
        strip.setPadding(dp(17), 0, dp(17), dp(8));
        LinearLayout filters = row();
        strip.addView(filters);
        page.addView(strip);
        if (people) strip.setVisibility(View.GONE);

        FrameLayout feed = new FrameLayout(this);
        page.addView(feed, new LinearLayout.LayoutParams(-1, 0, 1));
        ScrollView scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        FrameLayout.LayoutParams inboxViewport = new FrameLayout.LayoutParams(-1, -1);
        if ((!searching || selectionActive()) && !glassDockEnabled()) inboxViewport.bottomMargin = dp(81);
        feed.addView(scroll, inboxViewport);
        LinearLayout list = column();
        list.setPadding(dp(17), dp(4), dp(17), dp(searching && !selectionActive() ? 12 :
            glassDockEnabled() ? 150 : 69));
        scroll.addView(list);
        threadList = list;
        if (glassDockEnabled()) inboxDockContent = list;
        TextView[] chips = new TextView[FILTERS.length];
        for (int index = 0; index < FILTERS.length; index++) {
            int value = index;
            TextView chip = pill(FILTERS[index], filter == index);
            chip.setPadding(dp(15), 0, dp(15), 0);
            chip.setSelected(filter == index);
            LinearLayout.LayoutParams size = new LinearLayout.LayoutParams(-2, dp(42));
            size.rightMargin = dp(7);
            filters.addView(chip, size);
            chips[index] = chip;
            click(chip, () -> {
                styleChip(chips[selected[0]], false);
                filter = value;
                selected[0] = value;
                styleChip(chip, true);
                populateInbox(list);
                scroll.scrollTo(0, 0);
            });
        }
        strip.post(() -> strip.scrollTo(chips[filter].getLeft() - dp(16), 0));
        populateThreads(list, people);
        if (searchField != null) {
            watch(searchField, value -> {
                query = value;
                populateThreads(list, people);
                scroll.scrollTo(0, 0);
            });
            searchField.setId(android.R.id.input);
        } else if (!selectionActive()) {
            View compose = festivalButton("compose", "New conversation", true, this::compose);
            FrameLayout.LayoutParams placement = new FrameLayout.LayoutParams(dp(62), dp(62), Gravity.BOTTOM | Gravity.END);
            placement.setMargins(0, 0, dp(19), dp(festivalDockHasBottomLane() ? 109 : 89));
            feed.addView(compose, placement);
        }
    }

    private View inboxTitle() {
        TextView title = label("Pixel SMS", 25, ink, true);
        if (scene != FestivalCalendar.CHRISTMAS) return title;
        FrameLayout decorated = new FrameLayout(this);
        title.setPadding(0, dp(7), 0, 0);
        decorated.addView(title, new FrameLayout.LayoutParams(-1, -2));
        View cap = new View(this) {
            private final android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
            private final android.graphics.Path shape = new android.graphics.Path();

            @Override protected void onDraw(android.graphics.Canvas canvas) {
                float width = title.getPaint().measureText("S");
                float x = title.getPaint().measureText("Pixel SM") + width * .48f;
                float y = title.getBaseline() + title.getPaint().getFontMetrics().ascent + dp(1);
                canvas.save();
                canvas.translate(x, y);
                canvas.rotate(-14);
                canvas.scale(dp(1), dp(1));
                shape.rewind();
                shape.moveTo(-7, 2);
                shape.quadTo(-6, -7, 0, -8);
                shape.quadTo(5, -8, 8, -2);
                shape.quadTo(2, -5, 3, 2);
                shape.close();
                paint.setColor(0xffd33451);
                canvas.drawPath(shape, paint);
                paint.setColor(0xfffff1e4);
                canvas.drawRoundRect(-8, 0, 5, 3.5f, 1.7f, 1.7f, paint);
                canvas.drawCircle(8, -2, 2.6f, paint);
                canvas.restore();
            }
        };
        cap.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        decorated.addView(cap, new FrameLayout.LayoutParams(-1, -1));
        return decorated;
    }

    private void startSearch() {
        searching = true;
        render();
        View input = root.findViewById(android.R.id.input);
        if (input != null) {
            input.requestFocus();
            input.post(() -> getSystemService(android.view.inputmethod.InputMethodManager.class)
                .showSoftInput(input, android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT));
        }
    }

    private void closeSearch() {
        hideKeyboard();
        searching = false;
        query = "";
        render();
    }

    private void hideKeyboard() {
        getSystemService(android.view.inputmethod.InputMethodManager.class)
            .hideSoftInputFromWindow(root.getWindowToken(), 0);
    }

    private void inboxOptions() {
        LinearLayout content = sheet("Inbox options");
        content.setTag(LOCALIZED_ACTIONS);
        actionTile(content, "Private conversations", null,
            () -> replaceIdentitySheet(() -> authenticatePrivate(this::showPrivateConversations)));
        actionTile(content, "Mark all as read", null, this::confirmMarkInboxRead);
        actionTile(content, "Select conversations", null, () -> {
            glassDialog.dismiss();
            selecting = true;
            renderKeepingThreadScroll();
        });
        actionTile(content, "Archived", null, () -> openOrganizedInbox(false));
        actionTile(content, "Starred messages", null, () -> replaceIdentitySheet(this::starredMessages));
        actionTile(content, "Spam & blocked", null, () -> openOrganizedInbox(true));
        actionTile(content, "Scheduled messages", null, () -> {
            glassDialog.dismiss();
            scheduledMessages();
        });
        actionTile(content, "Recently deleted", null, () -> {
            glassDialog.dismiss();
            recentlyDeleted();
        });
        showSheet(content);
    }

    private void confirmMarkInboxRead() {
        glassDialog.dismiss();
        LinearLayout content = sheet("Mark all as read?");
        section(content, "Mark all conversations in the inbox as read.");
        actionTile(content, "Cancel", null, () -> glassDialog.dismiss());
        actionTile(content, "Mark as read", null, () -> {
            glassDialog.dismiss();
            for (int i = 0; i < conversations.length(); i++) {
                JSONObject chat = conversations.optJSONObject(i);
                if (!hiddenFromInbox(chat) && chat.optInt("unread") > 0) markRead(chat);
            }
            save();
            refreshThreadList(false);
        });
        showSheet(content);
    }

    private static String senderOf(JSONObject chat) {
        return chat == null ? "" : chat.optString("rawAddress", chat.optString("number"));
    }

    private boolean isBlocked(JSONObject chat) {
        String sender = senderOf(chat);
        return BlockedSenders.contains(this, sender) || BlockedSenders.matchesPrefix(this, sender) ||
            (deviceChat(chat) && BlockedSenders.blocksUnknown(this, sender) && sender.equals(chat.optString("name")));
    }

    private boolean hiddenFromInbox(JSONObject chat) {
        return deleted(chat) || latestVisibleMessage(chat) == null || isPrivate(chat) ||
            chat.optBoolean("archived") || isBlocked(chat) || isSuspectedSpam(chat);
    }

    private boolean isSuspectedSpam(JSONObject chat) {
        String sender = senderOf(chat);
        if (!deviceChat(chat) || !sender.equals(chat.optString("name")) ||
            !SpamDetection.available(this, sender)) return false;
        JSONArray messages = chat.optJSONArray("messages");
        JSONObject newest = null;
        for (int i = messages.length() - 1; i >= 0; i--) {
            JSONObject item = messages.optJSONObject(i);
            if (item.optBoolean("outgoing")) return false;
            if (newest == null && !deleted(item)) newest = item;
        }
        return newest != null && !newest.has("mmsId") && SpamDetection.matches(sender, newest.optString("body"));
    }

    private enum OrganizedInbox { ARCHIVED, SPAM, BLOCKED, SPAM_AND_BLOCKED }

    private void openOrganizedInbox(boolean spam) {
        openOrganizedInbox(spam ? OrganizedInbox.SPAM_AND_BLOCKED : OrganizedInbox.ARCHIVED);
    }

    private void openOrganizedInbox(OrganizedInbox folder) {
        glassDialog.dismiss();
        String name = switch (folder) {
            case ARCHIVED -> "Archived";
            case SPAM -> "Spam";
            case BLOCKED -> "Blocked";
            case SPAM_AND_BLOCKED -> "Spam & blocked";
        };
        LinearLayout content = sheet(name);
        boolean found = false;
        var displayedSenders = new java.util.HashSet<String>();
        for (int index : orderedThreads()) {
            JSONObject chat = conversations.optJSONObject(index);
            boolean blocked = isBlocked(chat);
            boolean suspected = !blocked && isSuspectedSpam(chat);
            boolean includes = switch (folder) {
                case ARCHIVED -> chat.optBoolean("archived") && !blocked && !suspected;
                case SPAM -> suspected;
                case BLOCKED -> blocked;
                case SPAM_AND_BLOCKED -> blocked || suspected;
            };
            if (deleted(chat) || isPrivate(chat) || !includes) continue;
            found = true;
            if (blocked) displayedSenders.add(BlockedSenders.key(senderOf(chat)));
            actionTile(content, chat.optString("name"), suspected ? "Suspected spam · " + preview(chat) : preview(chat), () -> {
                glassDialog.dismiss();
                openChat(index);
            });
        }
        if (folder == OrganizedInbox.BLOCKED || folder == OrganizedInbox.SPAM_AND_BLOCKED) for (String sender : BlockedSenders.entries(this)) {
            if (PrivateSenders.contains(this, sender)) continue;
            if (displayedSenders.contains(sender)) continue;
            found = true;
            actionTile(content, sender, "Unblock sender", () -> {
                BlockedSenders.set(this, sender, false);
                openOrganizedInbox(folder);
            });
        }
        if (!found) section(content, "No entries in " + name);
        showSheet(content);
    }

    private GradientDrawable screenWallpaperTint() {
        if (tab == 2 && themesEnabled()) {
            int[] opacity = dark ? new int[]{155, 88, 78, 94, 87, 139}
                : new int[]{144, 83, 80, 96, 88, 132};
            return wallpaperFade(opacity, new float[]{0, .14f, .37f, .61f, .83f, 1});
        }
        if (FestivalWallpaper.resource(scene) != 0) {
            int[] opacity = dark ? new int[]{167, 118, 115, 112, 72, 139}
                : new int[]{164, 113, 110, 113, 81, 134};
            return wallpaperFade(opacity, new float[]{0, .14f, .37f, .61f, .83f, 1});
        }
        if (scene == WorldThemes.MANGA) {
            int[] opacity = dark ? new int[]{223, 218, 216, 215, 202, 220}
                : new int[]{158, 172, 178, 175, 143, 153};
            return wallpaperFade(opacity, new float[]{0, .14f, .37f, .61f, .83f, 1});
        }
        if (!dark && scene == WorldThemes.OLD_LONDON) {
            int[] opacity = {102, 102, 123, 130, 111, 124};
            return wallpaperFade(color("#EBF7FC"), opacity, new float[]{0, .14f, .37f, .61f, .83f, 1});
        }
        if (dark) {
            // Text-heavy areas keep more shading. Let the art show through near the dock and card edges.
            int[] opacity = {161, 143, 152, 132, 96, 153};
            return wallpaperFade(opacity, new float[]{0, .14f, .37f, .61f, .83f, 1});
        }
        boolean darkArtwork = scene == NewFestival.UGADI || scene == NewFestival.GANESH;
        int[] opacity = darkArtwork ? new int[]{194, 190, 199, 195, 166, 183}
            : new int[]{148, 136, 148, 146, 122, 139};
        return wallpaperFade(mix(background, Color.WHITE, .22f), opacity,
            new float[]{0, .14f, .37f, .61f, .83f, 1});
    }

    private GradientDrawable wallpaperFade(int[] opacity, float[] stops) {
        return wallpaperFade(background, opacity, stops);
    }

    private GradientDrawable wallpaperFade(int tint, int[] opacity, float[] stops) {
        int[] colors = new int[opacity.length];
        for (int i = 0; i < opacity.length; i++) colors[i] = alpha(tint, opacity[i]);
        GradientDrawable fade = new GradientDrawable();
        fade.setOrientation(GradientDrawable.Orientation.TOP_BOTTOM);
        fade.setColors(colors, stops);
        return fade;
    }

    private record InboxRow(int index, Object stableKey, String name, String snippet, String time, int unread,
                            boolean pinned, boolean favorite, boolean selected) {}

    private void refreshThreadList(boolean firstLoad) {
        inboxRevision++;
        if (threadList == null || locked || selectedChat >= 0) return;
        boolean people = tab == 1;
        boolean changed = populateThreads(threadList, people);
        tabInboxRevisions[tab] = inboxRevision;
        if (firstLoad && changed && motion() && !searching &&
            threadList.getChildCount() > 0 && threadList.getChildAt(0).getTag() instanceof InboxRow) {
            threadList.setAlpha(.84f);
            threadList.animate().alpha(1f).setDuration(120).start();
        }
    }

    private void populateInbox(LinearLayout list) {
        populateThreads(list, false);
    }

    private boolean hasStructuredSearch(String[] terms) {
        for (String term : terms) {
            if (term.startsWith("from:") || term.startsWith("date:") || term.startsWith("has:")) return true;
        }
        return false;
    }

    private JSONObject findStructuredMatch(JSONObject chat, String[] terms, java.time.ZoneId zone) {
        String sender = (senderDisplayName(chat) + " " + chat.optString("name") + " " + chat.optString("rawAddress") + " " +
            chat.optString("number")).toLowerCase(Locale.ROOT);
        JSONArray messages = chat.optJSONArray("messages");
        if (messages == null) return null;
        for (int index = messages.length() - 1; index >= 0; index--) {
            JSONObject item = messages.optJSONObject(index);
            if (item == null || deleted(item)) continue;
            String body = item.optString("body");
            String lowerBody = body.toLowerCase(Locale.ROOT);
            boolean matches = true;
            for (String term : terms) {
                matches = switch (term) {
                    case "has:otp" -> !otp(item).isEmpty();
                    case "has:link" -> android.util.Patterns.WEB_URL.matcher(body).find();
                    case "has:attachment" -> !item.optString("image").isEmpty() ||
                        (item.optJSONArray("media") != null && item.optJSONArray("media").length() > 0);
                    default -> {
                        if (term.startsWith("from:")) yield sender.contains(term.substring(5));
                        if (term.startsWith("date:")) {
                            long timestamp = item.optLong("receivedAt");
                            yield timestamp > 0 && java.time.Instant.ofEpochMilli(timestamp).atZone(zone)
                                .toLocalDate().toString().equals(term.substring(5));
                        }
                        yield lowerBody.contains(term);
                    }
                };
                if (!matches) break;
            }
            if (matches) return item;
        }
        return null;
    }

    private boolean populateThreads(LinearLayout list, boolean people) {
        var rows = new java.util.ArrayList<InboxRow>();
        java.text.DateFormat timeFormat = null;
        java.text.DateFormat dateFormat = null;
        var zone = java.time.ZoneId.systemDefault();
        var today = java.time.LocalDate.now(zone);
        String search = query.trim().toLowerCase(Locale.ROOT);
        String[] terms = search.isEmpty() ? new String[0] : search.split("\\s+");
        for (int index : orderedThreads()) {
            JSONObject chat = conversations.optJSONObject(index);
            if (hiddenFromInbox(chat) || (people ? phoneNumber(chat.optString("number")).isEmpty() : !inCategory(chat))) continue;
            String snippet = preview(chat);
            if (hasStructuredSearch(terms)) {
                JSONObject match = findStructuredMatch(chat, terms, zone);
                if (match == null) continue;
                snippet = match.optString("body");
            } else if (terms.length > 0) {
                String name = (senderDisplayName(chat) + " " + chat.optString("name")).toLowerCase(Locale.ROOT);
                JSONArray messages = chat.optJSONArray("messages");
                StringBuilder corpus = new StringBuilder(name);
                boolean foundSnippet = matches(name, terms);
                for (int i = messages.length() - 1; i >= 0; i--) {
                    JSONObject item = messages.optJSONObject(i);
                    if (deleted(item)) continue;
                    String body = item.optString("body");
                    corpus.append(' ').append(body.toLowerCase(Locale.ROOT));
                    if (!foundSnippet && matches(name + " " + body.toLowerCase(Locale.ROOT), terms)) {
                        snippet = body;
                        foundSnippet = true;
                    }
                }
                String number = phoneNumber(search);
                if (!matches(corpus.toString(), terms) &&
                    (number.isEmpty() || !normalizePhone(chat.optString("number")).contains(number))) continue;
            }
            if (timeFormat == null) {
                timeFormat = android.text.format.DateFormat.getTimeFormat(this);
                dateFormat = android.text.format.DateFormat.getDateFormat(this);
            }
            rows.add(new InboxRow(index, deviceChat(chat) ? "carrier:" + chat.optString("threadKey") : chat, senderDisplayName(chat), snippet, inboxTimestamp(chat, timeFormat, dateFormat, zone, today), chat.optInt("unread"),
                chat.optBoolean("pinned"), chat.optBoolean("favorite"), selectedThreads.contains(index)));
        }
        if (!hasCarrierSnapshot && !startupInbox.isEmpty() && !people && !searching &&
            !selectionActive() && filter == 0 && canReadCarrierSms()) {
            addCachedInboxRows(rows, zone, today);
        }
        boolean showPermission = !searching && !people && !canReadCarrierSms();
        String status = null;
        if (people && searching && rows.isEmpty() && !search.isEmpty()) {
            status = switch (inboxState) {
                case LOADING -> "Loading phone SMS…";
                case ERROR -> "Could not read phone SMS. Tap to retry.";
                case EMPTY, LOADED -> "No matching conversations";
            };
        }
        if (rows.isEmpty() && !searching && !showPermission) {
            if (!canReadCarrierSms()) {
                status = "Set Pixel SMS as your default messaging app to show phone conversations";
            } else {
                status = switch (inboxState) {
                    case LOADING -> "Loading phone SMS…";
                    case ERROR -> "Could not read phone SMS. Tap to retry.";
                    case EMPTY, LOADED -> people ? "No conversations with phone numbers" : "No conversations in " + FILTERS[filter];
                };
            }
        }
        var content = new ThreadListContent(rows, status, showPermission);
        if (!searching && content.equals(list.getTag())) return false;
        list.setTag(content);
        var reusable = new java.util.HashMap<InboxRow, View>();
        for (int i = 0; i < list.getChildCount(); i++) {
            View child = list.getChildAt(i);
            if (child.getTag() instanceof InboxRow row) reusable.put(row, child);
        }
        list.removeAllViews();
        for (InboxRow row : rows) {
            View existing = reusable.get(row);
            if (existing == null) chatRow(list, row);
            else list.addView(existing);
        }
        if (showPermission) {
            actionTile(list, "Show phone SMS", "Set Pixel SMS as your default messaging app",
                this::requestDefaultSms);
        }
        if (searching && !selectionActive() && !people) {
            LinearLayout contacts = column();
            list.addView(contacts, 0);
            findRecipients(contacts, query, false, !rows.isEmpty() || inboxState == InboxState.LOADING);
        }
        if (status != null) {
            TextView empty = label(ui(status), 16, people ? muted : ink, !people);
            if (people) empty.setPadding(dp(5), dp(10), dp(5), dp(10));
            else {
                empty.setGravity(Gravity.CENTER);
                empty.setPadding(dp(14), dp(24), dp(14), dp(24));
                empty.setBackground(glass(24, false));
            }
            if (people && !canReadCarrierSms()) {
                click(empty, this::requestDefaultSms);
            } else if (inboxState == InboxState.ERROR) click(empty, this::connectDeviceSms);
            list.addView(empty, new LinearLayout.LayoutParams(-1, -2));
        }
        return true;
    }

    private void addCachedInboxRows(java.util.List<InboxRow> rows, java.time.ZoneId zone, java.time.LocalDate today) {
        var visible = new java.util.HashSet<Object>();
        for (InboxRow row : rows) visible.add(row.stableKey());
        var time = android.text.format.DateFormat.getTimeFormat(this);
        var date = android.text.format.DateFormat.getDateFormat(this);
        boolean contacts = checkSelfPermission(READ_CONTACTS) == PackageManager.PERMISSION_GRANTED;
        for (InboxStartupCache.Row cached : startupInbox) {
            String key = "carrier:" + cached.thread();
            if (visible.contains(key) || !showCachedInboxRow(cached)) continue;
            JSONObject flags = deviceState.optJSONObject(cached.thread());
            rows.add(new InboxRow(-1, key, contacts ? cached.name() : cached.sender(), cached.snippet(),
                formatInboxTimestamp(cached.date(), time, date, zone, today), cached.unread(),
                flags != null && flags.optBoolean("pinned"), flags != null && flags.optBoolean("favorite"), false));
        }
    }

    private boolean showCachedInboxRow(InboxStartupCache.Row row) {
        if (!carrierStateStorageAvailable || PrivateSenders.contains(this, row.sender()) ||
            BlockedSenders.contains(this, row.sender()) || BlockedSenders.matchesPrefix(this, row.sender()) ||
            (!row.savedContact() && BlockedSenders.blocksUnknown(this, row.sender()))) return false;
        JSONObject flags = deviceState.optJSONObject(row.thread());
        return flags == null || (!flags.optBoolean("archived") && flags.optLong("deletedAt") == 0 &&
            flags.optLong("purgeThrough") < row.date() && flags.optJSONObject("messages") == null);
    }

    private void openPendingStartupThread(boolean refreshFinished) {
        if (pendingStartupThread == null) return;
        if (tab != 0 || locked || searching || selectionActive() || selectedChat >= 0) {
            pendingStartupThread = null;
            return;
        }
        for (int i = 0; i < conversations.length(); i++) {
            JSONObject chat = conversations.optJSONObject(i);
            if (deviceChat(chat) && pendingStartupThread.equals("carrier:" + chat.optString("threadKey")) &&
                !hiddenFromInbox(chat)) {
                pendingStartupThread = null;
                openChat(i);
                return;
            }
        }
        if (refreshFinished && !pendingStartupThread.equals(loadingStartupThread)) {
            pendingStartupThread = null;
            toast("Conversation is no longer in the inbox");
        }
    }

    private void loadCachedThread(String key) {
        if (key.equals(loadingStartupThread)) return;
        String thread = key.substring("carrier:".length());
        if (!thread.matches("[0-9]+") || contactWorker.isShutdown()) return;
        loadingStartupThread = key;
        int generation = smsGeneration;
        contactWorker.execute(() -> {
            java.util.List<JSONObject> result;
            try {
                result = readDeviceSms(generation, null, false, thread, 50);
            } catch (InterruptedException cancelled) {
                Thread.currentThread().interrupt();
                result = null;
            } catch (java.util.concurrent.ExecutionException | RuntimeException unavailable) {
                result = null;
            }
            var loaded = result;
            runOnUiThread(() -> {
                if (!key.equals(loadingStartupThread)) return;
                loadingStartupThread = null;
                if (isDestroyed() || generation != smsGeneration || !key.equals(pendingStartupThread) ||
                    tab != 0 || locked || searching || selectedChat >= 0 || !canReadCarrierSms()) return;
                openPendingStartupThread(false);
                if (!key.equals(pendingStartupThread)) return;
                if (loaded != null && !loaded.isEmpty()) {
                    JSONObject chat = loaded.get(0);
                    applyDeviceFlags(chat);
                    if (!hiddenFromInbox(chat)) {
                        int index = conversations.length();
                        conversations.put(chat);
                        pendingStartupThread = null;
                        openChat(index);
                        return;
                    }
                }
                openPendingStartupThread(hasCarrierSnapshot || inboxState == InboxState.ERROR);
            });
        });
    }

    private record ThreadListContent(java.util.List<InboxRow> rows, String status, boolean showPermission) {}

    private java.util.List<Integer> orderedThreads() {
        java.util.List<Integer> order = new java.util.ArrayList<>();
        java.util.Set<String> carrierAddresses = new java.util.HashSet<>();
        for (int i = 0; i < conversations.length(); i++) {
            JSONObject chat = conversations.optJSONObject(i);
            if (deviceChat(chat) && !deleted(chat) && !chat.optString("number").isEmpty()) {
                carrierAddresses.add(normalizePhone(chat.optString("number")));
            }
        }
        for (int i = 0; i < conversations.length(); i++) {
            JSONObject chat = conversations.optJSONObject(i);
            boolean duplicateDraft = !deviceChat(chat) && chat.optJSONArray("messages").length() == 0 &&
                carrierAddresses.contains(normalizePhone(chat.optString("number")));
            if (!duplicateDraft) order.add(i);
        }
        order.sort(java.util.Comparator
            .comparing((Integer i) -> conversations.optJSONObject(i).optBoolean("pinned")).reversed()
            .thenComparing(java.util.Comparator.comparingLong((Integer i) ->
                conversations.optJSONObject(i).optLong("activity")).reversed()));
        return order;
    }

    private boolean inCategory(JSONObject chat) {
        return switch (filter) {
            case 0 -> true;
            case 1 -> chat.optInt("unread") > 0;
            case 2, 7 -> FILTERS[filter].equals(category(chat));
            case 3 -> hasOtp(chat);
            case 8 -> chat.optBoolean("favorite");
            case 4, 5 -> hasTransport(chat, filter == 5);
            default -> FILTERS[filter].equals(chat.optString("transport"));
        };
    }

    private String category(JSONObject chat) {
        String assigned = chat.optString("category");
        if (!assigned.isEmpty()) return assigned;
        if (hasOtp(chat)) return "OTP";
        if (deviceChat(chat) && !chat.has("number")) return "Updates";
        return "Personal";
    }

    private static boolean matches(String text, String[] terms) {
        for (String term : terms) if (!text.contains(term)) return false;
        return true;
    }

    private String preview(JSONObject chat) {
        JSONObject last = latestVisibleMessage(chat);
        return last == null ? "No messages yet" : chat.optString("preview", last.optString("body", "Photo"));
    }

    private static JSONObject latestVisibleMessage(JSONObject chat) {
        JSONArray messages = chat.optJSONArray("messages");
        if (messages == null) return null;
        for (int i = messages.length() - 1; i >= 0; i--) {
            JSONObject last = messages.optJSONObject(i);
            if (last != null && !deleted(last)) return last;
        }
        return null;
    }

    private void chatRow(LinearLayout list, InboxRow item) {
        int index = item.index();
        String name = item.name();
        int unread = item.unread();
        LinearLayout line = row();
        line.setTag(item);
        line.setPadding(dp(5), dp(6), dp(5), dp(6));
        if (item.selected()) line.setBackground(glass(17, false));
        int avatarIndex = index >= 0 ? index : Math.floorMod(item.stableKey().hashCode(), 100);
        line.addView(item.selected() ? selectionBadge() : avatar(name, avatarIndex), new LinearLayout.LayoutParams(dp(47), dp(47)));
        LinearLayout content = column();
        content.setPadding(dp(13), 0, dp(10), 0);
        TextView title = label((item.pinned() ? "◆  " : item.favorite() ? "★  " : "")
            + name, 16, ink, true);
        title.setSingleLine();
        title.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout senderLine = row();
        senderLine.addView(title, new LinearLayout.LayoutParams(-2, -2, 1));
        if (!selectionActive() && index >= 0) addPixelIdentity(senderLine, conversations.optJSONObject(index));
        content.addView(senderLine, new LinearLayout.LayoutParams(-2, -2));
        TextView subtitle = label(item.snippet(), 14, muted, false);
        subtitle.setSingleLine();
        subtitle.setEllipsize(android.text.TextUtils.TruncateAt.END);
        content.addView(subtitle);
        line.addView(content, new LinearLayout.LayoutParams(0, -2, 1));
        LinearLayout end = column();
        end.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        TextView time = timestampLabel(item.time(), 11, !dark);
        time.setSingleLine();
        if (dark) {
            title.setShadowLayer(dp(2), 0, dp(1), Color.BLACK);
            subtitle.setShadowLayer(dp(2), 0, dp(1), Color.BLACK);
        }
        end.addView(time, new LinearLayout.LayoutParams(-2, -2));
        if (unread > 0) {
            TextView tag = pill(String.valueOf(unread), true);
            tag.setGravity(Gravity.CENTER);
            tag.setMinWidth(dp(19));
            tag.setTextSize(9);
            LinearLayout.LayoutParams tagParams = new LinearLayout.LayoutParams(-2, dp(19));
            tagParams.topMargin = dp(4);
            end.addView(tag, tagParams);
        }
        line.addView(end);
        LinearLayout.LayoutParams placement = new LinearLayout.LayoutParams(-1, dp(63));
        list.addView(line, placement);
        click(line, () -> {
            if (index < 0) {
                pendingStartupThread = (String) item.stableKey();
                openPendingStartupThread(hasCarrierSnapshot);
                if (pendingStartupThread != null) {
                    toast("Loading conversation…");
                    loadCachedThread(pendingStartupThread);
                    if (!smsLoading) loadDeviceSms();
                }
            } else if (!selectionActive()) openChat(index);
            else selectThread(index);
        });
        if (index >= 0 && (tab == 0 || tab == 1)) line.setOnLongClickListener(view -> {
            selectThread(index);
            return true;
        });
    }

    private String messageTime(JSONObject message) {
        String time = message.optString("time");
        long receivedAt = message.optLong("receivedAt");
        if (!time.isEmpty() || !message.optBoolean("device") || receivedAt <= 0) return time;
        if (carrierMessageTime == null) {
            carrierMessageTime = java.text.DateFormat.getDateTimeInstance(
                java.text.DateFormat.SHORT, java.text.DateFormat.SHORT);
        }
        return carrierMessageTime.format(new java.util.Date(receivedAt));
    }

    private String inboxTimestamp(JSONObject chat, java.text.DateFormat timeFormat, java.text.DateFormat dateFormat,
                                  java.time.ZoneId zone, java.time.LocalDate today) {
        long stamp = chat.optLong("activity");
        if (stamp <= 0 || chat.optJSONArray("messages").length() == 0) return "";
        return formatInboxTimestamp(stamp, timeFormat, dateFormat, zone, today);
    }

    private String formatInboxTimestamp(long stamp, java.text.DateFormat timeFormat, java.text.DateFormat dateFormat,
                                        java.time.ZoneId zone, java.time.LocalDate today) {
        if (stamp <= 0) return "";
        java.util.Date date = new java.util.Date(stamp);
        java.time.LocalDate day = java.time.Instant.ofEpochMilli(stamp).atZone(zone).toLocalDate();
        return (day.equals(today) ? timeFormat : dateFormat).format(date);
    }

    private TextView avatar(String name, int index) {
        String sender = name.toUpperCase(Locale.ROOT).replaceFirst("^[A-Z]{2}-", "").replaceFirst("-[A-Z]$", "");
        String[] brand = switch (sender.replaceAll("[^A-Z]", "")) {
            case "AMAZON", "AMAZONIN", "AMAZNS", "AMAZONPAY" -> new String[]{"a", "#202D3D"};
            case "FLIPKART", "FLPKRT" -> new String[]{"f", "#2467CE"};
            case "SBI", "SBIINB", "SBIBNK", "SBICRD" -> new String[]{"SBI", "#176AB0"};
            case "ICICI", "ICICIB", "ICICIBANK" -> new String[]{"ICICI", "#A94720"};
            case "HSBC", "HSBCIN" -> new String[]{"HSBC", "#C42137"};
            case "HDFC", "HDFCBK", "HDFCBANK" -> new String[]{"HDFC", "#244685"};
            case "AXIS", "AXISBK", "AXISBANK" -> new String[]{"AXIS", "#88204D"};
            case "KOTAK", "KOTAKB", "KOTAKBANK" -> new String[]{"Kotak", "#B5273B"};
            case "PNB", "PNBSMS" -> new String[]{"PNB", "#A42A4C"};
            case "ZEPTO", "ZEPTOP" -> new String[]{"zepto", "#6827A0"};
            case "SWIGGY" -> new String[]{"S", "#B64C15"};
            case "OLA", "OLACAB", "OLACABS" -> new String[]{"OLA", "#28382E"};
            case "RAPIDO" -> new String[]{"Rapido", "#705713"};
            case "UBER", "UBERIN" -> new String[]{"Uber", "#171717"};
            case "BLINKIT", "BLNKIT" -> new String[]{"blinkit", "#506C27"};
            case "ZOMATO" -> new String[]{"zomato", "#AD2440"};
            default -> null;
        };
        TextView avatar = label(brand == null ? name.substring(0, name.offsetByCodePoints(0, 1)).toUpperCase(Locale.ROOT) : brand[0],
            brand == null || brand[0].length() < 2 ? 19 : brand[0].length() < 5 ? 12 : 9, Color.WHITE, true);
        if (scene == WorldThemes.MANGA) {
            avatar.setGravity(Gravity.CENTER);
            int tone = 25 + index % 4 * 13;
            avatar.setBackground(shape(Color.rgb(tone, tone, tone), 12));
            avatar.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            return avatar;
        }
        if (brand != null) {
            avatar.setGravity(Gravity.CENTER);
            avatar.setBackground(shape(color(brand[1]), 50));
            avatar.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            return avatar;
        }
        avatar.setGravity(Gravity.CENTER);
        int identity = color(COLORS[(index * 3 + 1) % COLORS.length]);
        int tint = festival >= 0 || SeasonalThemes.hasArt(scene) ? mix(identity, accent, .45f) : identity;
        avatar.setBackground(gradient(mix(tint, Color.BLACK, 0.12f), mix(tint, color("#250C47"), 0.64f), 50));
        avatar.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        return avatar;
    }

    private boolean festivalDockHasBottomLane() {
        return festivalDockMotion() && (WorldThemes.includes(scene) && scene != WorldThemes.MANGA ||
            scene == NewFestival.ONAM || scene == NewFestival.GANESH ||
            (scene >= NewFestival.NAVARATRI && NewFestival.includes(scene)));
    }

    private boolean dockMotion() {
        return prefs.getBoolean(DOCK_ANIMATIONS, true) && motion();
    }

    private boolean festivalDockMotion() {
        return !classicTheme() && dockMotion();
    }

    private void dock() {
        if (searching && (tab == 0 || tab == 1)) return;
        FrameLayout dock = new FrameLayout(this);
        boolean floating = glassDockEnabled();
        liveDockSurface = floating ? translucentDock() : null;
        if (!floating) dock.setBackground(glass(36, false));
        dock.setElevation(classicTheme() ? 0 : dp(9));
        boolean innerLane = festivalDockHasBottomLane();
        FrameLayout.LayoutParams dockParams = new FrameLayout.LayoutParams(contentWidth(560, 32), dp(dockHeight()),
            Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        dockParams.setMargins(dp(16), 0, dp(16), dp(9));
        root.addView(dock, dockParams);
        tabDock = dock;
        dock.setClipChildren(false);
        if (floating) {
            View finish = new View(this);
            finish.setBackground(liveDockSurface);
            dock.addView(finish, new FrameLayout.LayoutParams(-1, -1));
            updateDockBackdrop();
        }

        boolean shrineDock = !classicTheme() && scene == WorldThemes.JAPANESE_SHRINE;
        GradientDrawable lensShape = shrineDock ? gradient(color("#FFF0DF"), color("#ED9EAE"), 30) : glass(30, true);
        lensShape.setCornerRadius(dp(30));
        if (shrineDock) lensShape.setStroke(dp(1), color("#FFF5E8"));
        DockPill lens = new DockPill(this, lensShape);
        dockSelectionPill = lens;
        FrameLayout.LayoutParams lensSize = new FrameLayout.LayoutParams(-1, dp(innerLane ? 50 : 54));
        lensSize.topMargin = dp(6);
        dock.addView(lens, lensSize);

        LinearLayout buttons = row();
        dockButtons = buttons;
        buttons.setPadding(dp(6), 0, dp(6), 0);
        dock.addView(buttons, new FrameLayout.LayoutParams(-1, innerLane ? dp(59) : -1));
        if (festivalDockMotion() && (scene == FestivalCalendar.DIWALI || scene == FestivalCalendar.CHRISTMAS)) {
            buttons.setLayerType(View.LAYER_TYPE_HARDWARE, null);
        }
        for (int index = 0; index < TABS.length; index++) {
            int destination = index;
            boolean active = tab == index;
            int tint = active ? color("#231127") : ink;
            LinearLayout item = column();
            item.setGravity(Gravity.CENTER);
            boolean trash = index == 2 && !themesEnabled();
            String title = trash ? "Bin" : TABS[index];
            item.addView(decoratedGlyph(dockSymbol(index), tint),
                new LinearLayout.LayoutParams(dp(27), dp(27)));
            TextView tabLabel = label(ui(title), classicTheme() ? 12 : 10, tint, active);
            tabLabel.setGravity(Gravity.CENTER);
            item.addView(tabLabel, new LinearLayout.LayoutParams(-2, -2));
            item.setContentDescription(ui(title));
            item.setSelected(active);
            buttons.addView(item, new LinearLayout.LayoutParams(0, -1, 1));
            click(item, () -> navigate(destination));
            item.setForeground(null);
        }

        if (festivalDockMotion()) addDockOrnaments(dock, innerLane);
        buttons.addOnLayoutChangeListener((view, l, t, r, b, oldL, oldT, oldR, oldB) -> {
            if (r - l != oldR - oldL || lens.rightEdge <= lens.leftEdge) positionDockSelection(false);
        });
    }

    private String dockSymbol(int index) {
        return index == 2 && !themesEnabled() ? "trash" : SYMBOLS[index];
    }

    private void updateDockBackdrop() {
        if (tabDock == null || liveDockSurface == null) return;
        View content = android.os.Build.VERSION.SDK_INT >= 31 ? inboxDockContent : null;
        if (liveDockBlur != null && liveDockBlur.samples(content)) return;
        if (liveDockBlur != null) tabDock.removeView(liveDockBlur);
        liveDockBlur = null;
        if (content == null) return;
        liveDockBlur = new DockGlassBackdrop(this, content);
        liveDockBlur.setBackground(shape(Color.TRANSPARENT, 34));
        liveDockBlur.setClipToOutline(true);
        liveDockBlur.setAlpha(dockBlurAlpha(dockTransparency()));
        tabDock.addView(liveDockBlur, 0, new FrameLayout.LayoutParams(-1, -1));
    }

    private void addDockOrnaments(FrameLayout dock, boolean innerLane) {
        if (scene == FestivalCalendar.CHRISTMAS) {
            View sleigh = new SeasonalDockBorder(this, true, true);
            sleigh.setElevation(dp(10));
            root.addView(sleigh, new FrameLayout.LayoutParams(contentWidth(592, 0), dp(100),
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL));
        } else if (scene == FestivalCalendar.DIWALI) {
            dock.addView(new SeasonalDockBorder(this, false, true), new FrameLayout.LayoutParams(-1, -1));
        } else if (scene == FestivalCalendar.BHOGI) {
            FrameLayout.LayoutParams fireSize = new FrameLayout.LayoutParams(dp(45), dp(30),
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
            fireSize.bottomMargin = -dp(6);
            dock.addView(new BhogiFire(this, true), fireSize);
        }
        if (WorldThemes.includes(scene) && scene != WorldThemes.MANGA) {
            var size = new FrameLayout.LayoutParams(-1, dp(24), Gravity.BOTTOM);
            size.setMargins(dp(18), 0, dp(18), dp(3));
            View ornament = switch (scene) {
                case WorldThemes.JAPANESE_SHRINE -> new ShrineScene.Dock(this, true);
                case WorldThemes.OLD_LONDON -> new LondonScene.Dock(this, true);
                default -> new WorldThemes.Dock(this, scene, true);
            };
            dock.addView(ornament, size);
        }
        if (NewFestival.includes(scene) && scene != NewFestival.UGADI) {
            View ornament = new FestivalScenes.Dock(this, scene, true);
            FrameLayout.LayoutParams size = new FrameLayout.LayoutParams(contentWidth(580, 44), dp(43),
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
            if (innerLane) {
                size.width = -1;
                size.height = dp(26);
                size.bottomMargin = dp(3);
                size.leftMargin = dp(20);
                size.rightMargin = dp(20);
                dock.addView(ornament, size);
            } else {
                size.bottomMargin = dp(77);
                root.addView(ornament, size);
            }
        }
    }

    private void updateDockSelection(int previous) {
        if (dockButtons == null) return;
        for (int index : new int[]{previous, tab}) {
            LinearLayout item = (LinearLayout) dockButtons.getChildAt(index);
            boolean selected = index == tab;
            int tint = selected ? color("#231127") : ink;
            item.setSelected(selected);
            item.removeViewAt(0);
            item.addView(decoratedGlyph(dockSymbol(index), tint), 0,
                new LinearLayout.LayoutParams(dp(27), dp(27)));
            TextView title = (TextView) item.getChildAt(1);
            title.setTextColor(tint);
            title.setTypeface(face, selected ? Typeface.BOLD : Typeface.NORMAL);
        }
        positionDockSelection(true);
    }

    private void positionDockSelection(boolean animate) {
        DockPill lens = dockSelectionPill;
        View target = dockButtons.getChildAt(tab);
        int inset = dp(2);
        if (target.getWidth() <= inset * 2) return;
        float endLeft = target.getLeft() + inset;
        float endRight = target.getRight() - inset;
        float startLeft = lens.leftEdge;
        float startRight = lens.rightEdge;
        cancelDockGlide();
        if (!animate || !dockMotion() || startRight <= startLeft ||
            (startLeft == endLeft && startRight == endRight)) {
            lens.setEdges(endLeft, endRight);
            return;
        }

        boolean rightward = endLeft + endRight >= startLeft + startRight;
        dockGlide = ValueAnimator.ofFloat(0f, 1f);
        dockGlide.setDuration(180);
        dockGlide.setInterpolator(new android.view.animation.LinearInterpolator());
        dockGlide.addUpdateListener(animation -> {
            float time = animation.getAnimatedFraction();
            float leading = dockEdgeProgress(time / .78f);
            float trailing = dockEdgeProgress((time - .22f) / .78f);
            float left = startLeft + (endLeft - startLeft) * (rightward ? trailing : leading);
            float right = startRight + (endRight - startRight) * (rightward ? leading : trailing);
            lens.setEdges(left, right);
        });
        dockGlide.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(android.animation.Animator animation) {
                lens.setEdges(endLeft, endRight);
                dockGlide = null;
            }
        });
        dockGlide.start();
    }

    private void cancelDockGlide() {
        if (dockGlide != null) {
            dockGlide.removeAllListeners();
            dockGlide.removeAllUpdateListeners();
            dockGlide.cancel();
            dockGlide = null;
        }
    }

    private static float dockEdgeProgress(float time) {
        float progress = Math.max(0f, Math.min(1f, time));
        return progress * progress * (3f - 2f * progress);
    }

    private void navigate(int destination) {
        if (tab == destination) return;
        pendingStartupThread = null;
        boolean reuseTabs = tabContentHost != null && !locked && selectedChat < 0 && !searching && !selectionActive();
        hideKeyboard();
        selectedThreads.clear();
        selecting = false;
        int previous = tab;
        tab = destination;
        if (reuseTabs) {
            updateDockSelection(previous);
            replaceTabPage();
        } else render();
    }

    private void compose() {
        if (startupStoragePending) {
            toast("Loading conversations…");
            return;
        }
        LinearLayout content = sheet("New conversation");
        EditText name = glassInput("Name or number");
        name.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_FLAG_AUTO_COMPLETE);
        name.setTypeface(face);
        content.addView(name, new LinearLayout.LayoutParams(-1, dp(50)));
        LinearLayout results = column();
        content.addView(results, new LinearLayout.LayoutParams(-1, -2));
        showSheet(content);
        watch(name, value -> findRecipients(results, value, true, false));
        findRecipients(results, "", true, false);
        name.requestFocus();
        glassDialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE |
            WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
        name.post(() -> getSystemService(android.view.inputmethod.InputMethodManager.class)
            .showSoftInput(name, android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT));
    }

    private void findRecipients(LinearLayout target, String input, boolean composeSheet, boolean hasConversations) {
        cancelRecipientSearch();
        target.removeAllViews();
        String needle = input.trim();
        if (checkSelfPermission(READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) {
            actionTile(target, "Search saved contacts", "Allow contact access for live matches", () -> {
                contactsPermissionResult = () -> {
                    if (target.isAttachedToWindow()) findRecipients(target, input, composeSheet, hasConversations);
                };
                requestPermissions(new String[]{READ_CONTACTS}, CONTACTS_PERMISSION);
            });
            recipientFallback(target, needle, composeSheet, hasConversations, false);
            return;
        }
        if (needle.isEmpty()) {
            if (composeSheet) actionTile(target, "Choose contact", null, () -> {
                glassDialog.dismiss();
                chooseContact();
            });
            return;
        }

        android.os.CancellationSignal signal = new android.os.CancellationSignal();
        contactSignal = signal;
        queuedContactSearch = () -> contactWorker.execute(() -> {
            java.util.List<Recipient> matches = queryRecipients(needle, signal);
            contactHandler.post(() -> {
                if (signal.isCanceled() || !target.isAttachedToWindow()) return;
                if (!matches.isEmpty()) {
                    section(target, "Saved contacts");
                    for (Recipient result : matches) recipientRow(target, result, composeSheet);
                }
                recipientFallback(target, needle, composeSheet, hasConversations, !matches.isEmpty());
            });
        });
        contactHandler.postDelayed(queuedContactSearch, 130);
    }

    private void cancelRecipientSearch() {
        if (queuedContactSearch != null) contactHandler.removeCallbacks(queuedContactSearch);
        if (contactSignal != null) contactSignal.cancel();
    }

    @Override protected void onDestroy() {
        cancelRecipientSearch();
        contactHandler.removeCallbacks(saveStartupInbox);
        contactWorker.shutdownNow();
        mmsWorker.shutdownNow();
        smsWorker.shutdownNow();
        if (observingSms) getContentResolver().unregisterContentObserver(smsChanges);
        if (idleAnimationPage != null) idleAnimationPage.removeCallbacks(cacheIdleAnimationPage);
        super.onDestroy();
    }

    private java.util.List<Recipient> queryRecipients(String input, android.os.CancellationSignal signal) {
        java.util.List<Recipient> results = new java.util.ArrayList<>();
        java.util.Set<String> seen = new java.util.HashSet<>();
        var phones = android.provider.ContactsContract.CommonDataKinds.Phone.CONTENT_FILTER_URI;
        String nameColumn = android.provider.ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME;
        String numberColumn = android.provider.ContactsContract.CommonDataKinds.Phone.NUMBER;
        Uri uri = phones.buildUpon().appendPath(input).build();
        try (android.database.Cursor cursor = getContentResolver().query(uri, new String[]{nameColumn, numberColumn},
            null, null, nameColumn + " COLLATE LOCALIZED ASC", signal)) {
            while (cursor != null && results.size() < 16 && cursor.moveToNext()) {
                String name = cursor.getString(0);
                String number = cursor.getString(1);
                String normalized = normalizePhone(number);
                if (normalized.isEmpty()) continue;
                if (name == null || name.trim().isEmpty()) name = number;
                if (seen.add(name + "\n" + normalized)) results.add(new Recipient(name, number));
            }
        } catch (android.os.OperationCanceledException | SecurityException ignored) {
            return java.util.Collections.emptyList();
        }
        return results;
    }

    private void recipientRow(LinearLayout target, Recipient result, boolean composeSheet) {
        LinearLayout row = row();
        row.setBackground(glass(18, false));
        LinearLayout details = column();
        details.setPadding(dp(12), dp(7), dp(5), dp(7));
        details.addView(label(result.name(), 16, ink, true));
        details.addView(label(result.number(), 13, muted, false));
        row.addView(details, new LinearLayout.LayoutParams(0, -2, 1));
        click(details, () -> {
            if (composeSheet) glassDialog.dismiss();
            openRecipient(result.name(), result.number());
        });
        row.addView(iconButton("send", "Send SMS to " + result.name(), () -> openSmsComposer(result.number())));
        LinearLayout.LayoutParams placement = new LinearLayout.LayoutParams(-1, -2);
        placement.bottomMargin = dp(5);
        target.addView(row, placement);
    }

    private void recipientFallback(LinearLayout target, String needle, boolean composeSheet,
                                   boolean hasConversations, boolean hasContacts) {
        if (needle.isEmpty()) return;
        String number = phoneNumber(needle);
        if (!number.isEmpty()) {
            if (hasContacts) return;
            actionTile(target, "Send SMS to " + needle, null, () -> openSmsComposer(number));
            if (!hasRecipientNumber(number)) actionTile(target, "New chat", needle, () -> {
                if (composeSheet) glassDialog.dismiss();
                openRecipient(needle, number);
            });
        } else if (!hasConversations && !hasContacts) {
            if (!composeSheet) section(target, "No matching name, number, or message");
            actionTile(target, "New chat", "Add a number to send an SMS", () -> {
                if (composeSheet) glassDialog.dismiss();
                openRecipient(needle, "");
            });
        }
    }

    private boolean hasRecipientNumber(String number) {
        for (int index = 0; index < conversations.length(); index++) {
            JSONObject chat = conversations.optJSONObject(index);
            if (!deleted(chat) && number.equals(normalizePhone(chat.optString("number")))) return true;
        }
        return false;
    }

    private static String normalizePhone(String value) {
        return value == null ? "" : android.telephony.PhoneNumberUtils.normalizeNumber(value);
    }

    private static String phoneNumber(String value) {
        if (!value.matches("\\+?[0-9() .-]+")) return "";
        String normalized = normalizePhone(value);
        return normalized.matches("\\+?[0-9]{3,20}") ? normalized : "";
    }

    private void openSmsComposer(String number) {
        if (!NativeSms.allowed(this)) {
            openSmsComposer(number, "");
            return;
        }
        if (glassDialog != null && glassDialog.isShowing()) glassDialog.dismiss();
        JSONObject current = selectedChat < 0 ? null : conversations.optJSONObject(selectedChat);
        if (current == null || !normalizePhone(number).equals(normalizePhone(current.optString("number")))) {
            openRecipient(number, number);
        }
        focusComposer();
    }

    private void focusComposer() {
        View field = root.findViewById(android.R.id.edit);
        if (field == null) return;
        field.requestFocus();
        field.post(() -> getSystemService(android.view.inputmethod.InputMethodManager.class)
            .showSoftInput(field, android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT));
    }

    private void openSmsComposer(String number, String text) {
        String address = normalizePhone(number);
        if (address.isEmpty()) return;
        if (NativeMms.isDefault(this)) { requestSmsSetupPermissions(); return; }
        Intent intent = new Intent(Intent.ACTION_SENDTO, Uri.fromParts("smsto", address, null));
        if (!text.isEmpty()) intent.putExtra("sms_body", text);
        try {
            startActivity(intent);
        } catch (android.content.ActivityNotFoundException unavailable) {
            toast("No SMS app is available on this phone");
        }
    }

    private void sendSms(JSONObject chat, String body) {
        if (pendingSms != null) {
            toast("A message is still sending");
            return;
        }
        String number = phoneNumber(chat.optString("number"));
        if (number.isEmpty()) {
            toast("Enter a valid mobile number");
            return;
        }
        int subscription = chat.optInt("subscription", android.telephony.SubscriptionManager.getDefaultSmsSubscriptionId());
        try {
            NativeSms.Queued queued = NativeSms.send(this, number, body, subscription);
            pendingSms = new PendingSms(queued.id(), number, body, "", queued.timestamp());
            pendingSmsRowId = queued.rowId();
            watchSendTimeout(pendingSms);
            draftText = "";
            EditText input = root.findViewById(android.R.id.edit);
            if (input != null) input.setText("");
            showPendingSms(chat);
            scrollConversationToEnd();
            loadDeviceSms();
        } catch (SecurityException | IllegalArgumentException | IllegalStateException | UnsupportedOperationException error) {
            toast("SMS sending is unavailable");
        }
    }

    private void sendMms(JSONObject chat, String caption) {
        if (pendingSms != null) { toast("A message is still sending"); return; }
        String number = phoneNumber(chat.optString("number"));
        if (number.isEmpty()) { mobileNumberOptions(chat); return; }
        if (!NativeSms.allowed(this)) { requestSmsSetupPermissions(); return; }
        String token = java.util.UUID.randomUUID().toString();
        pendingSms = new PendingSms(token, number, caption, attachment, System.currentTimeMillis());
        pendingSmsRowId = 0;
        watchSendTimeout(pendingSms);
        int sub = chat.optInt("subscription", android.telephony.SubscriptionManager.getDefaultSmsSubscriptionId());
        NativeMms.send(this, token, number, caption, new File(getFilesDir(), attachment), sub);
        toast("Sending MMS…");
    }

    private void watchSendTimeout(PendingSms send) {
        long limit = send.photo().isEmpty() ? 120_000 : 300_000;
        long delay = Math.max(0, send.startedAt() + limit - System.currentTimeMillis());
        new android.os.Handler(getMainLooper()).postDelayed(() -> {
            if (isDestroyed() || pendingSms != send) return;
            updateSendResult(sendResults, send.id());
            if (pendingSms != send) return;
            pendingSms = null;
            pendingSmsRowId = 0;
            loadDeviceSms();
            if (hasWindowFocus()) toast("No send confirmation received");
        }, delay);
    }

    private void updateSendResult(SharedPreferences settings, String id) {
        if (pendingSms == null || !pendingSms.id().equals(id)) return;
        String result = settings.getString(id, "");
        if (result.isEmpty()) return;
        PendingSms sent = pendingSms;
        pendingSms = null;
        pendingSmsRowId = 0;
        settings.edit().remove(id).apply();
        if (!"sent".equals(result)) { loadDeviceSms(); return; }
        boolean photoSent = !sent.photo().isEmpty();
        if (photoSent && sent.photo().equals(attachment)) attachment = "";
        if (photoSent) removeFile(sent.photo());
        JSONObject chat = selectedChat < 0 ? null : conversations.optJSONObject(selectedChat);
        if (photoSent && chat != null && sent.number().equals(normalizePhone(chat.optString("number"))) &&
            draftText.trim().equals(sent.body())) {
            draftText = "";
            EditText composer = root.findViewById(android.R.id.edit);
            if (composer != null) composer.setText("");
        }
        if (photoSent) render();
        loadDeviceSms();
    }

    private void openRecipient(String name, String number) {
        String normalized = normalizePhone(number);
        for (int index : orderedThreads()) {
            JSONObject chat = conversations.optJSONObject(index);
            if (deleted(chat)) continue;
            String saved = normalizePhone(chat.optString("number"));
            if ((!normalized.isEmpty() && saved.equals(normalized)) ||
                (normalized.isEmpty() && chat.optString("name").equalsIgnoreCase(name))) {
                openChat(index);
                return;
            }
        }
        addChat(name, "", "", "SMS", 0);
        JSONObject chat = conversations.optJSONObject(conversations.length() - 1);
        if (!number.isEmpty()) put(chat, "number", number);
        put(chat, "activity", System.currentTimeMillis());
        openChat(conversations.length() - 1);
    }

    private boolean isPrivate(JSONObject chat) {
        return PrivateSenders.contains(this, senderOf(chat));
    }

    private boolean privateAccess(JSONObject chat) {
        return BlockedSenders.key(senderOf(chat)).equals(unlockedPrivateSender);
    }

    private void authenticatePrivate(Runnable onSuccess) {
        int methods = android.hardware.biometrics.BiometricManager.Authenticators.BIOMETRIC_STRONG |
            android.hardware.biometrics.BiometricManager.Authenticators.DEVICE_CREDENTIAL;
        var manager = getSystemService(android.hardware.biometrics.BiometricManager.class);
        if (manager.canAuthenticate(methods) != android.hardware.biometrics.BiometricManager.BIOMETRIC_SUCCESS) {
            toast("Set up a screen lock in Android Settings first");
            return;
        }
        if (authenticating) return;
        authenticating = true;
        new android.hardware.biometrics.BiometricPrompt.Builder(this)
            .setTitle("Private conversations").setAllowedAuthenticators(methods).build()
            .authenticate(new android.os.CancellationSignal(), getMainExecutor(),
                new android.hardware.biometrics.BiometricPrompt.AuthenticationCallback() {
                    @Override public void onAuthenticationSucceeded(
                            android.hardware.biometrics.BiometricPrompt.AuthenticationResult result) {
                        authenticating = false;
                        if (!locked && !isFinishing()) onSuccess.run();
                    }

                    @Override public void onAuthenticationError(int code, CharSequence message) {
                        authenticating = false;
                    }
                });
    }

    private void showPrivateConversations() {
        LinearLayout content = sheet("Private conversations");
        if (!PrivateSenders.available(this)) {
            section(content, "Private conversation settings are unavailable. Pixel SMS has kept the encrypted data.");
            showSheet(content);
            return;
        }
        boolean found = false;
        for (int index : orderedThreads()) {
            JSONObject chat = conversations.optJSONObject(index);
            if (deleted(chat) || !isPrivate(chat)) continue;
            found = true;
            String sender = BlockedSenders.key(senderOf(chat));
            actionTile(content, senderDisplayName(chat), null, () -> {
                glassDialog.dismiss();
                openPrivateSender(sender);
            });
        }
        if (!found) section(content, "No private conversations");
        privateFolderShowing = true;
        updateScreenPrivacy();
        showSheet(content);
        glassDialog.setOnDismissListener(dialog -> {
            privateFolderShowing = false;
            updateScreenPrivacy();
        });
    }

    private void openPrivateSender(String sender) {
        for (int index : orderedThreads()) {
            JSONObject chat = conversations.optJSONObject(index);
            if (!deleted(chat) && isPrivate(chat) && BlockedSenders.key(senderOf(chat)).equals(sender)) {
                unlockedPrivateSender = sender;
                openChat(index);
                return;
            }
        }
    }

    private void openChat(int index) {
        JSONObject chat = conversations.optJSONObject(index);
        if (chat == null) return;
        if (isPrivate(chat) && !privateAccess(chat)) {
            String sender = BlockedSenders.key(senderOf(chat));
            authenticatePrivate(() -> openPrivateSender(sender));
            return;
        }
        hideKeyboard();
        if (selectedChat < 0) inboxReturnAnchor = rememberInboxPosition(index);
        selectedChat = index;
        openingConversation = true;
        draftText = "";
        attachment = "";
        markRead(conversations.optJSONObject(index));
        save();
        render();
    }

    private void conversation() {
        JSONObject chat = conversations.optJSONObject(selectedChat);
        LinearLayout header = row();
        header.setPadding(dp(6), 0, dp(8), 0);
        View back = iconButton("back", "Back", this::back);
        header.addView(back, new LinearLayout.LayoutParams(dp(40), dp(40)));
        LinearLayout identity = column();
        identity.setPadding(dp(8), 0, dp(3), 0);
        TextView name = label(senderDisplayName(chat), 18, ink, true);
        name.setSingleLine();
        name.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout senderLine = row();
        senderLine.addView(name, new LinearLayout.LayoutParams(-2, -2, 1));
        addPixelIdentity(senderLine, chat);
        identity.addView(senderLine, new LinearLayout.LayoutParams(-2, -2));
        String number = chat.optString("number").trim();
        String senderHeader = chat.optString("rawAddress");
        TextView mobile = label(number.isEmpty() ? (deviceChat(chat) ? senderHeader : "Add mobile number") : number,
            12, muted, false);
        mobile.setSingleLine();
        mobile.setEllipsize(android.text.TextUtils.TruncateAt.END);
        identity.addView(mobile);
        if (!deviceChat(chat)) click(identity, () -> {
            JSONObject current = conversations.optJSONObject(selectedChat);
            if (current != null && !deviceChat(current)) mobileNumberOptions(current);
        });
        header.addView(identity, new LinearLayout.LayoutParams(0, -2, 1));
        header.setBackground(glass(24, false));
        header.addView(simButton(chat));
        header.addView(iconButton("more", "Conversation options", () -> {
            JSONObject current = conversations.optJSONObject(selectedChat);
            if (current != null) conversationOptions(current);
        }));
        page.addView(header, new LinearLayout.LayoutParams(-1, dp(62)));

        FrameLayout canvas = new FrameLayout(this);
        page.addView(canvas, new LinearLayout.LayoutParams(-1, 0, 1));
        FrameLayout wallpaperLayer = new FrameLayout(this);
        wallpaperLayer.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        FrameLayout.LayoutParams wallpaperBounds = new FrameLayout.LayoutParams(-1, -1);
        wallpaperBounds.topMargin = dp(62);
        root.addView(wallpaperLayer, 0, wallpaperBounds);
        String wallpaper = chat.optString("photo");
        Landscape backdrop;
        int storedWallpaper = conversationWallpaper(chat);
        int artwork = storedWallpaper < 0 ? scene : storedWallpaper;
        boolean appPhoto = !classicTheme() && wallpaper.isEmpty() && storedWallpaper < 0 && currentAppWallpaper() != null;
        boolean themeArtwork = wallpaper.isEmpty() && !appPhoto;
        if (classicTheme() && wallpaper.isEmpty() && storedWallpaper < 0) {
            backdrop = null;
        } else if (wallpaper.isEmpty()) {
            backdrop = storedWallpaper < 0 ? attachSharedWallpaper(wallpaperLayer)
                : addLandscape(wallpaperLayer, artwork, !classicTheme() && motion());
        } else {
            backdrop = null;
            ImageView photo = new ImageView(this);
            photo.setScaleType(ImageView.ScaleType.CENTER_CROP);
            photo.setImageURI(Uri.fromFile(new File(getFilesDir(), wallpaper)));
            wallpaperLayer.addView(photo, new FrameLayout.LayoutParams(-1, -1));
        }
        View scrim = new View(this);
        scrim.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        scrim.setBackground(wallpaperFade(
            dark && artwork == WorldThemes.MANGA && themeArtwork
                ? new int[]{255, 206, 182, 182, 197, 225, 255}
                : dark && themeArtwork && NewFestival.customArt(artwork)
                ? new int[]{255, 126, 70, 61, 88, 165, 218}
                : !dark && themeArtwork && SeasonalThemes.includes(artwork)
                    ? new int[]{255, 224, 215, 210, 173, 235, 255}
                    : dark ? new int[]{255, 125, 0, 0, 116, 242, 255} : new int[]{255, 83, 0, 0, 78, 218, 255},
            new float[]{0, .06f, .19f, .53f, .76f, .96f, 1}));
        wallpaperLayer.addView(scrim, new FrameLayout.LayoutParams(-1, -1));
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        if (backdrop != null) scroll.setOnTouchListener((view, event) -> {
            if (event.getActionMasked() == android.view.MotionEvent.ACTION_DOWN) backdrop.pulse(event.getX(), event.getY());
            return false;
        });
        canvas.addView(scroll, new FrameLayout.LayoutParams(-1, -1));
        TextView scrollDate = timestampLabel("", 12, !dark);
        scrollDate.setVisibility(View.INVISIBLE);
        scrollDate.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        FrameLayout.LayoutParams scrollDatePosition = new FrameLayout.LayoutParams(-2, -2,
            Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        scrollDatePosition.topMargin = dp(8);
        canvas.addView(scrollDate, scrollDatePosition);
        Runnable hideScrollDate = () -> scrollDate.setVisibility(View.INVISIBLE);
        LinearLayout bubbles = column();
        bubbles.setGravity(Gravity.BOTTOM);
        bubbles.setPadding(dp(13), dp(18), dp(13), dp(12));
        scroll.addView(bubbles);
        conversationScroll = scroll;
        conversationBubbles = bubbles;
        drawConversationMessages(chat);
        scroll.setOnScrollChangeListener((view, x, y, oldX, oldY) -> {
            translateVisible();
            if (y != oldY && !pinConversationTail) {
                showConversationScrollDate(scroll, scrollDate, hideScrollDate);
            }
        });
        scroll.addOnLayoutChangeListener((view, l, t, r, b, ol, ot, or, ob) -> scroll.post(this::translateVisible));
        bubbles.addOnLayoutChangeListener((view, l, t, r, b, oldL, oldT, oldR, oldB) -> {
            if (pinConversationTail) scrollConversationToEnd();
        });
        scrollConversationToEnd();

        LinearLayout composer = row();
        composer.setPadding(dp(8), dp(5), dp(5), dp(5));
        composer.setBackground(glass(34, false));
        composer.setElevation(classicTheme() ? 0 : dp(6));
        EditText draft = glassInput("Write a message");
        draft.setId(android.R.id.edit);
        draft.setSaveEnabled(!isPrivate(chat));
        draft.setText(draftText);
        watch(draft, value -> draftText = value);
        draft.setTextSize(15);
        draft.setSingleLine(false);
        draft.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE
            | android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        draft.setTypeface(face);
        draft.setMaxLines(4);
        draft.setPadding(dp(15), dp(8), dp(15), dp(8));
        draft.setBackgroundTintList(null);
        draft.setBackground(shape(panel, 24));
        View photoButton = iconButton("image", attachment.isEmpty() ? "Attach photo" : "Remove attached photo", () -> {
            if (pendingSms != null && !pendingSms.photo().isEmpty()) { toast("The photo is still sending"); return; }
            if (attachment.isEmpty()) pick(PICK_IMAGE, "image/*");
            else {
                new File(getFilesDir(), attachment).delete();
                attachment = "";
                render();
            }
        });
        if (!deviceChat(chat) || !chat.optString("number").isEmpty()) composer.addView(photoButton);
        if (!attachment.isEmpty()) draft.setHint("Photo attached · Add caption");
        composer.addView(draft, new LinearLayout.LayoutParams(0, -2, 1));
        Runnable sendDraft = () -> {
            JSONObject recipient = conversations.optJSONObject(selectedChat);
            if (recipient == null) return;
            String body = draft.getText().toString().trim();
            if (!attachment.isEmpty()) {
                sendMms(recipient, body);
                return;
            }
            if (!recipient.optString("number").isEmpty()) {
                if (!body.isEmpty()) {
                    if (NativeSms.allowed(this)) sendSms(recipient, body);
                    else openSmsComposer(recipient.optString("number"), body);
                } else focusComposer();
                return;
            }
            if (deviceChat(recipient)) toast("This sender does not accept replies");
            else mobileNumberOptions(recipient);
        };
        draft.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_SEND);
        draft.setOnEditorActionListener((view, action, event) -> {
            if (action != android.view.inputmethod.EditorInfo.IME_ACTION_SEND) return false;
            sendDraft.run();
            return true;
        });
        View send = festivalButton("send", "Send message", true, sendDraft);
        send.setOnLongClickListener(view -> {
            scheduleSms(chat, draft);
            return true;
        });
        LinearLayout.LayoutParams sendParams = new LinearLayout.LayoutParams(dp(46), dp(46));
        sendParams.leftMargin = dp(8);
        composer.addView(send, sendParams);
        FrameLayout.LayoutParams composerSize = new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM);
        composerSize.setMargins(dp(10), 0, dp(10), dp(10));
        canvas.addView(composer, composerSize);
        if (openingConversation && motion()) {
            enter(bubbles, 9, 210);
            enter(composer, 13, 230);
        }
        openingConversation = false;
        composer.addOnLayoutChangeListener((view, l, t, r, b, oldL, oldT, oldR, oldB) -> {
            FrameLayout.LayoutParams viewport = (FrameLayout.LayoutParams) scroll.getLayoutParams();
            int bottom = view.getHeight() + dp(10);
            if (viewport.bottomMargin != bottom) {
                boolean follow = pinConversationTail || nearConversationEnd();
                viewport.bottomMargin = bottom;
                scroll.setLayoutParams(viewport);
                if (follow) scrollConversationToEnd();
            }
        });
        scroll.addOnLayoutChangeListener((view, l, t, r, b, oldL, oldT, oldR, oldB) -> {
            if (pinConversationTail || b - t < oldB - oldT &&
                bubbles.getHeight() - (oldB - oldT) - scroll.getScrollY() <= dp(24)) {
                scrollConversationToEnd();
            }
        });
    }

    private Landscape addLandscape(FrameLayout container, int style, boolean animate) {
        boolean separateParticles = animate && (style == FestivalCalendar.DIWALI || SeasonalThemes.includes(style) ||
            WorldThemes.includes(style) && style != WorldThemes.JAPANESE_SHRINE && style != WorldThemes.OLD_LONDON);
        if (separateParticles) {
            Landscape staticScene = new Landscape(this, style, !dark, false, wideWindow(), false, background == Color.BLACK);
            if (style == FestivalCalendar.DIWALI) staticScene.setLayerType(View.LAYER_TYPE_HARDWARE, null);
            container.addView(staticScene, new FrameLayout.LayoutParams(-1, -1));
        }
        Landscape landscape = new Landscape(this, style, !dark, animate, wideWindow(), separateParticles, background == Color.BLACK);
        container.addView(landscape, new FrameLayout.LayoutParams(-1, -1));
        return landscape;
    }

    private void searchConversation(JSONObject chat) {
        LinearLayout content = sheet("Search in conversation");
        EditText query = glassInput("Search messages");
        content.addView(query, new LinearLayout.LayoutParams(-1, dp(48)));
        LinearLayout results = column();
        content.addView(results);
        watch(query, text -> {
            results.removeAllViews();
            String needle = text.trim().toLowerCase(Locale.ROOT);
            if (needle.isEmpty()) return;
            JSONArray messages = chat.optJSONArray("messages");
            int matches = 0;
            for (int i = messages.length() - 1; i >= 0; i--) {
                JSONObject message = messages.optJSONObject(i);
                if (deleted(message) || !message.optString("body").toLowerCase(Locale.ROOT).contains(needle)) continue;
                if (++matches > 50) continue;
                TextView result = label(message.optString("body"), 15, ink, false);
                result.setMaxLines(3);
                result.setEllipsize(android.text.TextUtils.TruncateAt.END);
                result.setPadding(dp(12), dp(10), dp(12), dp(10));
                result.setBackground(glass(14, false));
                LinearLayout.LayoutParams size = new LinearLayout.LayoutParams(-1, -2);
                size.topMargin = dp(6);
                results.addView(result, size);
                Object tag = message.has("smsId") ? Long.valueOf(message.optLong("smsId")) : message;
                click(result, () -> {
                    glassDialog.dismiss();
                    if (conversationBubbles == null || conversationScroll == null) return;
                    View target = conversationBubbles.findViewWithTag(tag);
                    if (target == null) { toast("This message is no longer available"); return; }
                    pinConversationTail = false;
                    conversationScroll.smoothScrollTo(0, Math.max(0, target.getTop() - dp(10)));
                });
            }
            if (matches == 0) section(results, "No matching messages");
            else if (matches > 50) section(results, "Showing the newest 50 matches");
        });
        showSheet(content);
    }

    private void drawConversationMessages(JSONObject chat) {
        translationRows.clear();
        LinearLayout bubbles = conversationBubbles;
        bubbles.removeAllViews();
        conversationDayHeaders.clear();
        JSONArray messages = chat.optJSONArray("messages");
        if (festival >= 0 && messages.length() > 0) {
            TextView date = label(festivalName(scene), 11, ink, true);
            date.setGravity(Gravity.CENTER);
            date.setBackground(glass(30, false));
            date.setPadding(dp(12), dp(5), dp(12), dp(5));
            LinearLayout.LayoutParams dateParams = new LinearLayout.LayoutParams(-2, -2);
            dateParams.gravity = Gravity.CENTER_HORIZONTAL;
            dateParams.bottomMargin = dp(9);
            bubbles.addView(date, dateParams);
        }
        java.time.ZoneId zone = java.time.ZoneId.systemDefault();
        java.time.LocalDate today = java.time.LocalDate.now(zone);
        java.time.LocalDate previousDay = null;
        for (int i = 0; i < messages.length(); i++) {
            JSONObject item = messages.optJSONObject(i);
            if (deleted(item)) continue;
            long received = item.optLong("receivedAt");
            if (received > 0) {
                var day = java.time.Instant.ofEpochMilli(received).atZone(zone).toLocalDate();
                if (!day.equals(previousDay)) {
                    addConversationDay(bubbles, day, today);
                    previousDay = day;
                }
            }
            addBubble(bubbles, item);
        }
        showPendingSms(chat);
        if (conversationScroll != null) conversationScroll.post(this::translateVisible);
    }

    private record ConversationDay(String label) {}

    private void addConversationDay(LinearLayout bubbles, java.time.LocalDate day, java.time.LocalDate today) {
        String text = day.equals(today) ? ui("Today") : day.equals(today.minusDays(1)) ? ui("Yesterday")
            : day.format(java.time.format.DateTimeFormatter.ofLocalizedDate(java.time.format.FormatStyle.MEDIUM));
        TextView date = timestampLabel(text, 12, !dark);
        date.setTag(new ConversationDay(text));
        LinearLayout.LayoutParams size = new LinearLayout.LayoutParams(-2, -2);
        size.gravity = Gravity.CENTER_HORIZONTAL;
        size.topMargin = dp(12);
        size.bottomMargin = dp(3);
        bubbles.addView(date, size);
        conversationDayHeaders.add(date);
    }

    private void showConversationScrollDate(ScrollView scroll, TextView date, Runnable hide) {
        // Find the current group without walking every message during a fling.
        int top = scroll.getScrollY();
        int first = 0;
        int end = conversationDayHeaders.size();
        while (first < end) {
            int middle = (first + end) / 2;
            if (conversationDayHeaders.get(middle).getBottom() <= top) first = middle + 1;
            else end = middle;
        }
        date.removeCallbacks(hide);
        if (first == 0 || (first < conversationDayHeaders.size() &&
            conversationDayHeaders.get(first).getTop() <= top + dp(20))) {
            date.setVisibility(View.INVISIBLE);
            return;
        }
        date.setText(conversationDayHeaders.get(first - 1).getText());
        date.setVisibility(View.VISIBLE);
        date.postDelayed(hide, 850);
    }

    private void showPendingSms(JSONObject chat) {
        if (conversationBubbles == null || pendingSms == null || !pendingSms.photo().isEmpty() ||
            !android.telephony.PhoneNumberUtils.compare(chat.optString("number"), pendingSms.number())) return;
        JSONArray messages = chat.optJSONArray("messages");
        for (int i = messages.length() - 1; i >= 0; i--) {
            JSONObject item = messages.optJSONObject(i);
            if (pendingSmsRowId > 0 && item.optLong("smsId") == pendingSmsRowId) return;
            if (pendingSmsRowId == 0 && item.optBoolean("outgoing") &&
                item.optLong("receivedAt") >= pendingSms.startedAt() && pendingSms.body().equals(item.optString("body"))) return;
        }
        String time = java.text.DateFormat.getTimeInstance(java.text.DateFormat.SHORT)
            .format(new java.util.Date(pendingSms.startedAt()));
        JSONObject preview = message(pendingSms.body(), time, true);
        put(preview, "sendStatus", "Sending…");
        View bubble = addBubble(conversationBubbles, preview);
        bubble.setOnLongClickListener(null);
        bubble.setLongClickable(false);
    }

    private boolean nearConversationEnd() {
        return conversationBubbles.getHeight() - conversationScroll.getHeight() -
            conversationScroll.getScrollY() <= dp(24);
    }

    private record ScrollAnchor(Object message, int offset, int scrollY) {}

    private ScrollAnchor rememberConversationPosition() {
        int scrollY = conversationScroll.getScrollY();
        for (int i = 0; i < conversationBubbles.getChildCount(); i++) {
            View item = conversationBubbles.getChildAt(i);
            if (item.getTag() != null && item.getBottom() > scrollY) {
                return new ScrollAnchor(item.getTag(), item.getTop() - scrollY, scrollY);
            }
        }
        return new ScrollAnchor(null, 0, scrollY);
    }

    private void restoreConversationPosition(ScrollAnchor anchor) {
        ScrollView viewport = conversationScroll;
        var observer = viewport.getViewTreeObserver();
        observer.addOnPreDrawListener(new android.view.ViewTreeObserver.OnPreDrawListener() {
            @Override public boolean onPreDraw() {
                if (observer.isAlive()) observer.removeOnPreDrawListener(this);
                if (viewport != conversationScroll || pinConversationTail) return true;
                View item = anchor.message() == null ? null : conversationBubbles.findViewWithTag(anchor.message());
                viewport.scrollTo(0, item == null ? anchor.scrollY() : item.getTop() - anchor.offset());
                return true;
            }
        });
    }

    private void scrollConversationToEnd() {
        ScrollView scroll = conversationScroll;
        if (scroll == null) return;
        pinConversationTail = true;
        scroll.post(() -> {
            if (scroll != conversationScroll) return;
            if (scroll.isLayoutRequested() || conversationBubbles.isLayoutRequested()) return;
            scroll.scrollTo(0, Math.max(0, conversationBubbles.getHeight() - scroll.getHeight()));
            pinConversationTail = false;
        });
    }

    private boolean hasTransport(JSONObject chat, boolean mms) {
        if (!deviceChat(chat)) return (mms ? "MMS" : "SMS").equals(chat.optString("transport"));
        JSONArray messages = chat.optJSONArray("messages");
        for (int i = 0; i < messages.length(); i++) {
            JSONObject message = messages.optJSONObject(i);
            if (!deleted(message) && message.has("mmsId") == mms) return true;
        }
        return false;
    }

    private void playMmsMedia(Uri uri) {
        LinearLayout content = sheet("MMS attachment");
        android.widget.VideoView player = new android.widget.VideoView(this);
        android.widget.MediaController controller = new android.widget.MediaController(this);
        controller.setAnchorView(player);
        player.setMediaController(controller);
        player.setOnErrorListener((view, what, extra) -> { toast("Could not play this attachment"); return true; });
        content.addView(player, new LinearLayout.LayoutParams(-1, dp(240)));
        showSheet(content);
        glassDialog.setOnDismissListener(dialog -> player.stopPlayback());
        player.setVideoURI(uri);
        player.start();
    }

    private View addBubble(LinearLayout bubbles, JSONObject message) {
        boolean outgoing = message.optBoolean("outgoing");
        LinearLayout bubble = column();
        bubble.setTag(message.has("smsId") ? Long.valueOf(message.optLong("smsId")) : message);
        bubble.setPadding(dp(14), dp(9), dp(14), dp(6));
        GradientDrawable bubblePaper = glass(22, outgoing);
        if (!classicTheme() && scene == WorldThemes.MANGA) {
            float corner = dp(12);
            float tip = dp(2);
            bubblePaper.setCornerRadii(new float[]{corner, corner, corner, corner,
                outgoing ? tip : corner, outgoing ? tip : corner,
                outgoing ? corner : tip, outgoing ? corner : tip});
        }
        bubble.setBackground(bubblePaper);
        int bubbleInk = outgoing ? color(scene == WorldThemes.MANGA ? "#171717" : "#1E1023") : ink;
        TextView body = label(message.optString("body"), 16, bubbleInk, false);
        body.setMaxWidth(dp(Math.max(104, Math.min(wideWindow() ? 460 : 258,
            getResources().getConfiguration().screenWidthDp - 62))));
        int imageWidth = dp(Math.max(80, Math.min(wideWindow() ? 300 : 206,
            getResources().getConfiguration().screenWidthDp - 62)));
        int imageHeight = Math.round(imageWidth * .71f);
        String image = message.optString("image");
        if (!image.isEmpty()) {
            ImageView photo = new ImageView(this);
            photo.setContentDescription("Attached photo");
            photo.setScaleType(ImageView.ScaleType.CENTER_CROP);
            photo.setImageURI(Uri.fromFile(new File(getFilesDir(), image)));
            bubble.addView(photo, new LinearLayout.LayoutParams(imageWidth, imageHeight));
        }
        JSONArray media = message.optJSONArray("media");
        if (media != null) for (int i = 0; i < media.length(); i++) {
            JSONObject part = media.optJSONObject(i);
            if (part == null) continue;
            Uri uri = Uri.parse(part.optString("uri"));
            String type = part.optString("type");
            if (type.startsWith("image/")) {
                ImageView photo = new ImageView(this);
                photo.setContentDescription("MMS photo");
                photo.setScaleType(ImageView.ScaleType.CENTER_CROP);
                try {
                    photo.setImageBitmap(android.graphics.ImageDecoder.decodeBitmap(
                        android.graphics.ImageDecoder.createSource(getContentResolver(), uri),
                        (decoder, info, source) -> {
                            int largest = Math.max(info.getSize().getWidth(), info.getSize().getHeight());
                            decoder.setTargetSampleSize(Math.max(1, (largest + 639) / 640));
                        }));
                } catch (java.io.IOException | RuntimeException error) {
                    photo.setContentDescription("Photo unavailable");
                }
                bubble.addView(photo, new LinearLayout.LayoutParams(imageWidth, imageHeight));
            } else {
                TextView play = label(type.startsWith("video/") ? "Play video" : "Play audio", 14, bubbleInk, true);
                click(play, () -> playMmsMedia(uri));
                bubble.addView(play);
            }
        }
        if (!outgoing && SpamDetection.enabled(this)) {
            String reason = SpamDetection.reason(senderOf(conversations.optJSONObject(selectedChat)), message.optString("body"));
            if (!reason.isEmpty()) {
                TextView warning = label("Pixel Shield · " + reason, 12, bubbleInk, true);
                warning.setMaxWidth(body.getMaxWidth());
                bubble.addView(warning);
            }
        }
        bubble.addView(body);
        if (!message.optString("body").isBlank()) addInlineTranslation(bubble, message.optString("body"), bubbleInk, outgoing, body.getMaxWidth());
        var tokens = MessageTokens.extract(message.optString("body"), otp(message));
        if (message.has("mmsDownloadSender") && !deleted(message) && NativeMms.isDefault(this)) {
            TextView download = label("Download MMS", 14, bubbleInk, true);
            click(download, () -> {
                NativeMms.retry(this, message.optLong("mmsId"), message.optString("mmsDownloadSender"));
                toast("Downloading MMS…");
            });
            bubble.addView(download);
        }
        String stamp = messageTime(message);
        String status = message.optString("sendStatus");
        if (!status.isEmpty()) stamp = status + " · " + stamp;
        if (festival >= 0) stamp = (NewFestival.includes(scene) ? NewFestival.art(scene).mark() : FESTIVAL_MARKS[festival]) + "  " + stamp;
        String timestamp = stamp;
        TextView time = timestampLabel((message.optBoolean("starred") ? "★  " : "") + timestamp, 10, outgoing || !dark);
        time.setGravity(Gravity.RIGHT);
        bubble.addView(time);
        LinearLayout.LayoutParams placement = new LinearLayout.LayoutParams(-2, -2);
        placement.gravity = outgoing ? Gravity.RIGHT : Gravity.LEFT;
        placement.topMargin = dp(8);
        bubbles.addView(bubble, placement);
        bubble.setOnLongClickListener(view -> {
            String otp = otp(message);
            String copy = otp.isEmpty() ? "Copy text" : "Copy OTP";
            String star = message.optBoolean("starred") ? "Unstar message" : "Star message";
            var choices = new java.util.ArrayList<>(java.util.List.of(copy, star, "Delete message", "Translate with Google"));
            if (!otp.isEmpty()) choices.add(1, "Copy text");
            if (indiaIdentity && !outgoing) choices.add("Report spam or fraud");
            String[] actions = choices.toArray(new String[0]);
            menu("Message actions", actions, -1, choice -> {
                switch (actions[choice]) {
                    case "Copy OTP" -> copyText(otp, true);
                    case "Copy text" -> copyText(message.optString("body"), !otp.isEmpty());
                    case "Report spam or fraud" -> reportMessage(senderOf(conversations.optJSONObject(selectedChat)), message);
                    case "Translate with Google" -> {
                        glassDialog.dismiss();
                        translateMessage(message.optString("body"));
                    }
                    case "Star message", "Unstar message" -> {
                        JSONObject chat = conversations.optJSONObject(selectedChat);
                        if (chat == null) return;
                        setStarred(chat, message, !message.optBoolean("starred"));
                        time.setText((message.optBoolean("starred") ? "★  " : "") + timestamp);
                    }
                    case "Delete message" -> {
                        JSONObject chat = conversations.optJSONObject(selectedChat);
                        if (chat == null) return;
                        setMessageDeleted(chat, message, System.currentTimeMillis());
                        chat.remove("preview");
                        save();
                        render();
                    }
                }
            });
            return true;
        });
        if (!tokens.isEmpty()) attachInlineTokenCopy(body, bubble, tokens, bubbleInk);
        return bubble;
    }

    private void setStarred(JSONObject chat, JSONObject message, boolean starred) {
        put(message, "starred", starred);
        if (!deviceChat(chat)) {
            save();
            return;
        }
        JSONObject flags = flagsFor(chat);
        JSONObject stars = flags.optJSONObject("stars");
        if (stars == null) {
            stars = new JSONObject();
            put(flags, "stars", stars);
        }
        String id = message.optString("smsId");
        if (starred) put(stars, id, true);
        else stars.remove(id);
        persistDeviceFlags();
    }

    private void starredMessages() {
        record Star(int thread, JSONObject message) {}
        java.util.List<Star> starred = new java.util.ArrayList<>();
        for (int index = 0; index < conversations.length(); index++) {
            JSONObject chat = conversations.optJSONObject(index);
            if (deleted(chat) || isPrivate(chat) || isBlocked(chat) || isSuspectedSpam(chat)) continue;
            JSONArray messages = chat.optJSONArray("messages");
            for (int i = 0; i < messages.length(); i++) {
                JSONObject message = messages.optJSONObject(i);
                if (message.optBoolean("starred") && !deleted(message)) starred.add(new Star(index, message));
            }
        }
        starred.sort(java.util.Comparator.comparingLong((Star entry) -> entry.message().optLong("receivedAt")).reversed());
        LinearLayout content = sheet("Starred messages");
        if (starred.isEmpty()) section(content, "No starred messages");
        for (Star entry : starred) {
            JSONObject chat = conversations.optJSONObject(entry.thread());
            JSONObject message = entry.message();
            String body = message.optString("body");
            String preview = body.isBlank() ? "Message" : body.length() > 140 ? body.substring(0, 140) + "…" : body;
            actionTile(content, senderDisplayName(chat), preview, () -> {
                glassDialog.dismiss();
                openChat(entry.thread());
                if (conversationScroll == null || conversationBubbles == null) return;
                Object tag = message.has("smsId") ? Long.valueOf(message.optLong("smsId")) : message;
                View target = conversationBubbles.findViewWithTag(tag);
                if (target == null) return;
                ScrollView scroll = conversationScroll;
                pinConversationTail = false;
                scroll.post(() -> scroll.scrollTo(0, Math.max(0, target.getTop() - dp(10))));
            });
        }
        showSheet(content);
    }

    private void attachInlineTokenCopy(TextView body, View bubble,
            java.util.List<MessageTokens.Token> tokens, int ink) {
        var styled = new android.text.SpannableString(body.getText());
        int padding = dp(5);
        for (MessageTokens.Token token : tokens) {
            int start = token.start();
            while (start < token.end()) {
                int count = body.getPaint().breakText(styled, start, token.end(), true,
                    body.getMaxWidth() - 2 * padding - 1, null);
                int end = start + Math.max(count, 1);
                if (end < token.end() && Character.isLowSurrogate(styled.charAt(end))) end++;
                styled.setSpan(new InlineTokenHighlight(padding, ink, token), start, end,
                    android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                start = end;
            }
        }
        body.setText(styled);
        class TokenTouch implements View.OnTouchListener {
            private MessageTokens.Token pressed;

            @Override public boolean onTouch(View view, android.view.MotionEvent event) {
                if (event.getActionMasked() == android.view.MotionEvent.ACTION_DOWN) {
                    pressed = null;
                    android.text.Layout layout = body.getLayout();
                    if (layout != null) {
                        float x = event.getX() - body.getTotalPaddingLeft() + body.getScrollX();
                        float y = event.getY() - body.getTotalPaddingTop() + body.getScrollY();
                        var path = new android.graphics.Path();
                        var bounds = new android.graphics.RectF();
                        int line = layout.getLineForVertical((int) y);
                        for (var span : styled.getSpans(layout.getLineStart(line), layout.getLineEnd(line),
                                InlineTokenHighlight.class)) {
                            layout.getSelectionPath(styled.getSpanStart(span), styled.getSpanEnd(span), path);
                            path.computeBounds(bounds, true);
                            if (bounds.contains(x, y)) {
                                pressed = span.token;
                                break;
                            }
                        }
                    }
                } else if (event.getActionMasked() == android.view.MotionEvent.ACTION_CANCEL) {
                    pressed = null;
                }
                return false;
            }

            private boolean copyOrOpenMenu() {
                if (pressed == null) return bubble.performLongClick();
                copyText(pressed.value(), pressed.sensitive());
                return true;
            }

            private void checkLink() {
                if (pressed != null && !pressed.sensitive() &&
                        android.util.Patterns.WEB_URL.matcher(pressed.value()).matches()) {
                    showLinkSafety(pressed.value());
                }
                pressed = null;
            }
        }
        TokenTouch touch = new TokenTouch();
        body.setOnTouchListener(touch);
        body.setOnClickListener(view -> touch.checkLink());
        body.setOnLongClickListener(view -> touch.copyOrOpenMenu());
    }

    private void showLinkSafety(String value) {
        LinkSafety.Result result = LinkSafety.inspect(value);
        android.app.AlertDialog.Builder dialog = new android.app.AlertDialog.Builder(this)
            .setTitle("Check link")
            .setNeutralButton("Copy link", (ignored, button) -> copyText(value, false))
            .setNegativeButton("Cancel", null);
        if (result == null) {
            dialog.setMessage("Pixel SMS could not verify the address format. Check the original message before using this link.");
        } else {
            String details = result.warnings().isEmpty() ? "Check that you recognize this domain before opening."
                : android.text.TextUtils.join("\n\n", result.warnings());
            dialog.setMessage(result.domain() + "\n\n" + details)
                .setPositiveButton("Open in browser", (ignored, button) -> openTraiResource(result.destination().toASCIIString()));
        }
        dialog.show();
    }

    private void enter(View view, int distance, int duration) {
        view.setAlpha(.65f);
        view.setTranslationY(dp(distance));
        view.animate().translationY(0).alpha(1).setDuration(duration)
            .setInterpolator(new android.view.animation.PathInterpolator(.2f, .7f, .1f, 1f)).start();
    }

    private View selectionBadge() {
        TextView badge = pill("✓", true);
        badge.setTextSize(21);
        return badge;
    }

    private boolean selectionActive() {
        return selecting || !selectedThreads.isEmpty();
    }

    private void renderKeepingThreadScroll() {
        int position = threadList != null && threadList.getParent() instanceof ScrollView old ? old.getScrollY() : 0;
        render();
        restoreInboxPosition(new ScrollAnchor(null, 0, position));
    }

    private ScrollAnchor rememberInboxPosition(int openedIndex) {
        if (threadList == null || !(threadList.getParent() instanceof ScrollView scroll)) return null;
        int position = scroll.getScrollY();
        if (position == 0) return null;
        for (int i = 0; i < threadList.getChildCount(); i++) {
            View child = threadList.getChildAt(i);
            if (child.getTag() instanceof InboxRow row && row.index() == openedIndex &&
                child.getBottom() > position && child.getTop() < position + scroll.getHeight()) {
                return new ScrollAnchor(row.stableKey(), child.getTop() - position, position);
            }
        }
        return new ScrollAnchor(null, 0, position);
    }

    private void restoreInboxPosition(ScrollAnchor anchor) {
        LinearLayout list = threadList;
        if (anchor != null && anchor.scrollY() > 0 && list != null && list.getParent() instanceof ScrollView current) {
            current.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
                @Override public void onLayoutChange(View view, int l, int t, int r, int b,
                                                     int oldL, int oldT, int oldR, int oldB) {
                    current.removeOnLayoutChangeListener(this);
                    int position = anchor.scrollY();
                    if (anchor.message() != null) {
                        for (int i = 0; i < list.getChildCount(); i++) {
                            View child = list.getChildAt(i);
                            if (child.getTag() instanceof InboxRow row && anchor.message().equals(row.stableKey())) {
                                position = child.getTop() - anchor.offset();
                                break;
                            }
                        }
                    }
                    current.scrollTo(0, position);
                }
            });
        }
    }

    private void exitSelection() {
        selecting = false;
        selectedThreads.clear();
        renderKeepingThreadScroll();
    }

    private void selectThread(int index) {
        boolean active = selectionActive();
        if (!selectedThreads.add(index)) selectedThreads.remove(index);
        if (active && selectionActive() && selectionCountLabel != null) {
            selectionCountLabel.setText(selectedThreads.size() + " selected");
            updateSelectedRow(index);
        } else renderKeepingThreadScroll();
    }

    private void updateSelectedRow(int index) {
        if (threadList == null) return;
        for (int i = 0; i < threadList.getChildCount(); i++) {
            View child = threadList.getChildAt(i);
            if (!(child instanceof LinearLayout line) || !(line.getTag() instanceof InboxRow item)
                    || item.index() != index) continue;
            boolean selected = selectedThreads.contains(index);
            line.setBackground(selected ? glass(17, false) : null);
            line.removeViewAt(0);
            line.addView(selected ? selectionBadge() : avatar(item.name(), index), 0,
                new LinearLayout.LayoutParams(dp(47), dp(47)));
            line.setTag(new InboxRow(index, item.stableKey(), item.name(), item.snippet(), item.time(),
                item.unread(), item.pinned(), item.favorite(), selected));
            // The rows are current; invalidate the list snapshot for the next provider refresh.
            threadList.setTag(null);
            return;
        }
    }

    private void selectionActions() {
        if (selectedThreads.isEmpty()) { toast("Select a conversation first"); return; }
        LinearLayout content = sheet("Selected conversations");
        actionTile(content, "Mark as read", null, () -> applyConversationSelection(this::markRead));
        addSelectedFlagActions(content, "archived", "Archive", "Unarchive");
        addSelectedFlagActions(content, "pinned", "Pin", "Unpin");
        addSelectedFlagActions(content, "favorite", "Add to favorites", "Remove from favorites");
        actionTile(content, "Move to recently deleted", null, () -> {
            long now = System.currentTimeMillis();
            applyConversationSelection(chat -> putThreadFlag(chat, "deletedAt", now));
        });
        showSheet(content);
    }

    private void addSelectedFlagActions(LinearLayout content, String key, String enableLabel, String disableLabel) {
        boolean enabled = false;
        boolean disabled = false;
        for (int index : selectedThreads) {
            JSONObject chat = conversations.optJSONObject(index);
            if (chat == null || deleted(chat)) continue;
            if (chat.optBoolean(key)) enabled = true;
            else disabled = true;
        }
        if (disabled) actionTile(content, enableLabel, null,
            () -> applyConversationSelection(chat -> putThreadFlag(chat, key, true)));
        if (enabled) actionTile(content, disableLabel, null,
            () -> applyConversationSelection(chat -> putThreadFlag(chat, key, false)));
    }

    private void applyConversationSelection(java.util.function.Consumer<JSONObject> action) {
        for (int index : selectedThreads) {
            JSONObject chat = conversations.optJSONObject(index);
            if (chat != null && !deleted(chat)) action.accept(chat);
        }
        save();
        glassDialog.dismiss();
        exitSelection();
    }

    private void conversationOptions(JSONObject chat) {
        LinearLayout content = sheet("Conversation options");
        content.setTag(LOCALIZED_ACTIONS);
        actionTile(content, "Search in conversation", null, () -> {
            glassDialog.dismiss();
            searchConversation(chat);
        });
        if (!senderOf(chat).isBlank()) {
            boolean privateChat = isPrivate(chat);
            actionTile(content, privateChat ? "Remove from Private" : "Move to Private", null, () -> {
                glassDialog.dismiss();
                String sender = senderOf(chat);
                Runnable change = () -> {
                    if (!PrivateSenders.set(this, sender, !privateChat)) {
                        toast("Private conversation settings could not be saved");
                        return;
                    }
                    if (!privateChat) {
                        SmsNotifications.cancel(this, sender);
                        back();
                    } else {
                        unlockedPrivateSender = null;
                        render();
                    }
                };
                if (privateChat) change.run();
                else authenticatePrivate(change);
            });
        }
        actionTile(content, "Conversation wallpaper", "Choose a photo or theme", () -> {
            glassDialog.dismiss();
            wallpapers();
        });
        boolean archived = chat.optBoolean("archived");
        actionTile(content, archived ? "Unarchive" : "Archive", null,
            () -> changeConversationFlag(chat, "archived", !archived));
        String sender = senderOf(chat);
        if (isSuspectedSpam(chat)) actionTile(content, "Not spam", "Trust this sender", () -> {
            SpamDetection.trust(this, sender);
            glassDialog.dismiss();
            back();
        });
        if (!sender.isBlank()) {
            actionTile(content, "Conversation notifications", "Mute or change previews",
                () -> replaceIdentitySheet(() -> conversationNotifications(sender)));
            boolean blocked = BlockedSenders.contains(this, sender);
            actionTile(content, blocked ? "Unblock sender" : "Block sender", null, () -> {
                glassDialog.dismiss();
                new android.app.AlertDialog.Builder(this).setTitle(blocked ? "Unblock sender?" : "Block sender?")
                    .setMessage(blocked ? "New messages will appear normally." :
                        "Messages from this sender go to Spam & blocked and won't notify you in Pixel SMS.")
                    .setNegativeButton("Cancel", null)
                    .setPositiveButton(blocked ? "Unblock" : "Block", (dialog, which) -> {
                        BlockedSenders.set(this, sender, !blocked);
                        if (!blocked) SmsNotifications.cancel(this, sender);
                        back();
                    }).show();
            });
        }
        boolean pinned = chat.optBoolean("pinned");
        String pinAction = pinned ? "Unpin conversation" : "Pin conversation";
        actionTile(content, pinAction, null, () -> changeConversationFlag(chat, "pinned", !pinned));
        boolean favorite = chat.optBoolean("favorite");
        String favoriteAction = favorite ? "Remove from favorites" : "Add to favorites";
        actionTile(content, favoriteAction, null, () -> changeConversationFlag(chat, "favorite", !favorite));
        if (!deviceChat(chat)) {
            actionTile(content, "Mark as unread", null, () -> {
                put(chat, "unread", 1);
                save();
                glassDialog.dismiss();
                back();
            });
        }
        String number = chat.optString("number");
        if (!number.isEmpty()) actionTile(content, "Schedule SMS", "Choose when to send the draft", () -> {
            EditText draft = root.findViewById(android.R.id.edit);
            glassDialog.dismiss();
            if (draft != null) scheduleSms(chat, draft);
        });
        if (!number.isEmpty()) actionTile(content, "Send SMS", null, () -> {
            glassDialog.dismiss();
            openSmsComposer(number);
        });
        else if (!deviceChat(chat)) actionTile(content, "Add mobile number", null, () -> {
            glassDialog.dismiss();
            mobileNumberOptions(chat);
        });
        actionTile(content, "Move to recently deleted", null, () -> {
            putThreadFlag(chat, "deletedAt", System.currentTimeMillis());
            save();
            glassDialog.dismiss();
            back();
        });
        showSheet(content);
    }

    private void changeConversationFlag(JSONObject chat, String key, boolean value) {
        putThreadFlag(chat, key, value);
        save();
        glassDialog.dismiss();
        render();
    }

    private static boolean deleted(JSONObject item) { return item.optLong("deletedAt") > 0; }

    private static String otp(JSONObject message) {
        return message.optBoolean("outgoing") ? "" : OtpCodes.find(message.optString("body"));
    }

    private boolean hasOtp(JSONObject chat) {
        JSONArray messages = chat.optJSONArray("messages");
        for (int i = 0; i < messages.length(); i++) {
            JSONObject item = messages.optJSONObject(i);
            if (!deleted(item) && !otp(item).isEmpty()) return true;
        }
        return false;
    }

    private void copyText(String value, boolean sensitive) {
        SmsNotifications.copy(this, value, sensitive);
    }

    private void cleanUp(boolean canCompact) {
        if (startupStoragePending) return;
        long now = System.currentTimeMillis();
        boolean auto = prefs.getBoolean("otpCleanup", false);
        boolean changed = false;
        for (int i = conversations.length() - 1; i >= 0; i--) {
            JSONObject chat = conversations.optJSONObject(i);
            if (deviceChat(chat)) {
                if (auto && !deleted(chat)) moveExpiredCarrierOtps(chat, now);
                continue;
            }
            if (canCompact && deleted(chat) && now - chat.optLong("deletedAt") >= 30 * DAY) {
                removeFile(chat.optString("photo"));
                JSONArray messages = chat.optJSONArray("messages");
                for (int j = 0; j < messages.length(); j++) removeFile(messages.optJSONObject(j).optString("image"));
                conversations.remove(i);
                changed = true;
                continue;
            }
            JSONArray messages = chat.optJSONArray("messages");
            for (int j = messages.length() - 1; j >= 0; j--) {
                JSONObject item = messages.optJSONObject(j);
                long deletedAt = item.optLong("deletedAt");
                if (deletedAt > 0 && now - deletedAt >= 30 * DAY) {
                    removeFile(item.optString("image"));
                    messages.remove(j);
                    changed = true;
                } else if (deletedAt == 0 && !deleted(chat) && !item.optBoolean("outgoing") &&
                    !OtpCodes.findForExpiry(item.optString("body")).isEmpty()) {
                    if (!item.has("receivedAt")) {
                        put(item, "receivedAt", now);
                        changed = true;
                    } else if (auto && !item.optBoolean("keepOtp") && now - item.optLong("receivedAt") >= DAY) {
                        put(item, "deletedAt", now);
                        chat.remove("preview");
                        changed = true;
                    }
                }
            }
        }
        if (changed) save();
        if (observingSms && smsForeground) {
            collectCarrierTrash(now);
            scheduleTrashDeadline(now);
        }
    }

    private void moveExpiredCarrierOtps(JSONObject chat, long now) {
        JSONArray messages = chat.optJSONArray("messages");
        JSONObject flags = deviceState.optJSONObject(chat.optString("threadKey"));
        JSONObject kept = flags == null ? null : flags.optJSONObject("keptOtps");
        JSONObject removed = flags == null ? null : flags.optJSONObject("messages");
        int archived = 0;
        for (int i = 0; i < messages.length(); i++) {
            JSONObject item = messages.optJSONObject(i);
            long received = item.optLong("receivedAt");
            String id = item.optString("smsId");
            if (item.optLong("smsId") <= 0 || deleted(item) || received <= 0 ||
                kept != null && kept.optBoolean(id) || otp(item).isEmpty()) continue;
            String body = item.optString("body");
            // Delivery/handover codes may be needed days later. Keep the full SMS even after
            // a delivery confirmation; it can contain an invoice or tracking information.
            boolean eligible = !OtpCodes.isDeliveryCode(body) && now - received >= DAY;
            if (!eligible) continue;
            if (removed == null) {
                removed = new JSONObject();
                put(flagsFor(chat), "messages", removed);
            }
            put(item, "deletedAt", now);
            put(removed, id, now);
            archived++;
            if (item.optBoolean("providerUnread")) put(chat, "unread", Math.max(0, chat.optInt("unread") - 1));
        }
        if (archived > 0) persistDeviceFlags();
    }

    private void checkTrashDeadline() {
        if (!observingSms || isDestroyed()) return;
        loadDeviceSms();
    }

    private void scheduleTrashDeadline(long now) {
        contactHandler.removeCallbacks(checkTrashAfterDelay);
        long next = retryCarrierTrashAt > now ? retryCarrierTrashAt : Long.MAX_VALUE;
        boolean otpAuto = prefs.getBoolean("otpCleanup", false);
        for (int i = 0; i < conversations.length(); i++) {
            JSONObject chat = conversations.optJSONObject(i);
            long deletedAt = chat.optLong("deletedAt");
            if (deletedAt > 0 && deletedAt != DISCARDED && deletedAt <= Long.MAX_VALUE - CarrierTrash.RETENTION &&
                deletedAt + CarrierTrash.RETENTION > now) next = Math.min(next, deletedAt + CarrierTrash.RETENTION);
            JSONArray messages = chat.optJSONArray("messages");
            JSONObject flags = deviceChat(chat) ? deviceState.optJSONObject(chat.optString("threadKey")) : null;
            JSONObject kept = flags == null ? null : flags.optJSONObject("keptOtps");
            for (int j = 0; j < messages.length(); j++) {
                JSONObject item = messages.optJSONObject(j);
                long removed = item.optLong("deletedAt");
                if (removed > 0 && removed != DISCARDED && removed <= Long.MAX_VALUE - CarrierTrash.RETENTION &&
                    removed + CarrierTrash.RETENTION > now) next = Math.min(next, removed + CarrierTrash.RETENTION);
                long received = item.optLong("receivedAt");
                if (otpAuto && !deleted(chat) && removed == 0 && received > 0 && received + DAY > now &&
                    !item.optBoolean("keepOtp") && (kept == null || !kept.optBoolean(item.optString("smsId"))) &&
                    !otp(item).isEmpty() && !OtpCodes.isDeliveryCode(item.optString("body"))) {
                    next = Math.min(next, received + DAY);
                }
            }
        }
        if (observingSms && next != Long.MAX_VALUE) contactHandler.postDelayed(checkTrashAfterDelay, Math.max(50, next - now));
    }

    private void collectCarrierTrash(long now) {
        if (purgingCarrierTrash || now < retryCarrierTrashAt || smsWorker.isShutdown() || !NativeMms.isDefault(this)) return;
        var requests = CarrierTrash.pending(deviceState, now);
        if (requests.isEmpty()) return;
        purgingCarrierTrash = true;
        var context = getApplicationContext();
        smsWorker.execute(() -> {
            var done = new java.util.ArrayList<CarrierTrash.Purge>();
            for (CarrierTrash.Purge request : requests) {
                if (!NativeMms.isDefault(context)) break;
                try {
                    request.delete(context.getContentResolver());
                    done.add(request);
                } catch (RuntimeException unavailable) {
                    android.util.Log.w("PixelSms", "Carrier trash could not be purged", unavailable);
                }
            }
            runOnUiThread(() -> {
                purgingCarrierTrash = false;
                if (done.size() != requests.size()) retryCarrierTrashAt = System.currentTimeMillis() + 60_000;
                if (isDestroyed()) return;
                for (CarrierTrash.Purge request : done) CarrierTrash.finish(deviceState, request);
                if (!done.isEmpty()) {
                    persistDeviceFlags();
                    loadDeviceSms();
                }
                scheduleTrashDeadline(System.currentTimeMillis());
            });
        });
    }

    private void removeFile(String name) {
        if (!name.isEmpty()) new File(getFilesDir(), name).delete();
    }

    private static final long DISCARDED = Long.MAX_VALUE;

    private record TrashEntry(JSONObject chat, JSONObject message) {
        long deletedAt() {
            return (message == null ? chat : message).optLong("deletedAt");
        }

        String key() {
            String thread = deviceChat(chat) ? "sms:" + chat.optString("threadKey") :
                "local:" + System.identityHashCode(chat);
            if (message == null) return thread;
            String id = deviceChat(chat) ? message.optString("smsId") :
                Integer.toString(System.identityHashCode(message));
            return thread + "/" + id;
        }
    }

    private static boolean inTrash(JSONObject item, long cutoff) {
        long stamp = item.optLong("deletedAt");
        return stamp > cutoff && stamp != DISCARDED;
    }

    private java.util.List<TrashEntry> trashEntries() {
        long cutoff = System.currentTimeMillis() - 30 * DAY;
        var entries = new java.util.ArrayList<TrashEntry>();
        for (int i = 0; i < conversations.length(); i++) {
            JSONObject chat = conversations.optJSONObject(i);
            if (isPrivate(chat)) continue;
            if (deleted(chat) && !inTrash(chat, cutoff)) continue;
            if (inTrash(chat, cutoff)) entries.add(new TrashEntry(chat, null));
            JSONArray messages = chat.optJSONArray("messages");
            for (int j = 0; j < messages.length(); j++) {
                JSONObject message = messages.optJSONObject(j);
                if (inTrash(message, cutoff)) entries.add(new TrashEntry(chat, message));
            }
        }
        return entries;
    }

    private void recentlyDeleted() {
        showTrash(new java.util.LinkedHashSet<>());
    }

    private void showTrash(java.util.Set<String> selection) {
        boolean embedded = trashTabActive();
        cleanUp(false);
        if (glassDialog != null && glassDialog.isShowing()) glassDialog.dismiss();
        java.util.List<TrashEntry> entries = trashEntries();
        entries.sort(java.util.Comparator.comparingLong(TrashEntry::deletedAt).reversed());
        selection.retainAll(entries.stream().map(TrashEntry::key).collect(java.util.stream.Collectors.toSet()));
        LinearLayout content = sheet("Recently deleted");
        LinearLayout heading = (LinearLayout) content.getChildAt(0);
        if (embedded) heading.removeViewAt(1);
        TextView title = (TextView) heading.getChildAt(0);
        LinearLayout actions = column();
        content.addView(actions);
        ScrollView scroll = new ScrollView(this);
        scroll.setId(android.R.id.list);
        scroll.setFillViewport(true);
        LinearLayout items = column();
        scroll.addView(items);
        content.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        var rowUpdates = new java.util.ArrayList<Runnable>();
        Runnable update = () -> {
            title.setText(selection.isEmpty() ? "Recently deleted" : selection.size() + " selected");
            actions.removeAllViews();
            if (!selection.isEmpty()) {
                actionTile(actions, "Restore selected", null, () -> applyTrash(java.util.Set.copyOf(selection), true));
                actionTile(actions, "Delete selected", null, () -> {
                    var snapshot = new java.util.LinkedHashSet<>(selection);
                    int offset = scroll.getScrollY();
                    confirmDiscard(snapshot, () -> {
                        showTrash(snapshot);
                        ScrollView restored = embedded ? page.findViewById(android.R.id.list)
                            : glassDialog.findViewById(android.R.id.list);
                        if (restored != null) restored.post(() -> restored.scrollTo(0, offset));
                    });
                });
                actionTile(actions, "Clear selection", null, () -> {
                    selection.clear();
                    showTrash(selection);
                });
            } else if (!entries.isEmpty()) {
                TextView hint = label("Tap the arrow to read here. Touch and hold to select.", 13, muted, false);
                hint.setPadding(dp(8), 0, dp(8), dp(10));
                actions.addView(hint);
                actionTile(actions, "Delete all", null, () -> {
                    var keys = entries.stream().map(TrashEntry::key).collect(java.util.stream.Collectors.toSet());
                    confirmDiscard(keys, this::recentlyDeleted);
                });
            }
            for (Runnable repaint : rowUpdates) repaint.run();
        };
        for (TrashEntry entry : entries) {
            JSONObject message = entry.message();
            String key = entry.key();
            LinearLayout line = row();
            line.setPadding(dp(12), dp(10), dp(12), dp(10));
            LinearLayout copy = column();
            copy.addView(label(entry.chat().optString("name"), 16, ink, true));
            TextView detail = label(message == null ? "Deleted conversation" :
                message.optString("body", "Photo"), 13, muted, false);
            detail.setMaxLines(2);
            detail.setEllipsize(android.text.TextUtils.TruncateAt.END);
            copy.addView(detail);
            line.addView(copy, new LinearLayout.LayoutParams(0, -2, 1));
            View badge = selectionBadge();
            badge.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            line.addView(badge, new LinearLayout.LayoutParams(dp(29), dp(29)));
            LinearLayout card = column();
            card.addView(line, new LinearLayout.LayoutParams(-1, -2));
            LinearLayout inline = column();
            inline.setPadding(dp(10), 0, dp(10), dp(8));
            inline.setVisibility(View.GONE);
            card.addView(inline, new LinearLayout.LayoutParams(-1, -2));
            View arrow = new Glyph(this, "down", ink);
            arrow.setContentDescription("Expand deleted item");
            line.addView(arrow, new LinearLayout.LayoutParams(dp(40), dp(44)));
            click(arrow, () -> {
                boolean expand = inline.getVisibility() != View.VISIBLE;
                if (expand && inline.getChildCount() == 0) populateTrashPreview(inline, entry);
                inline.setVisibility(expand ? View.VISIBLE : View.GONE);
                arrow.setRotation(expand ? 180 : 0);
                arrow.setContentDescription(expand ? "Collapse deleted item" : "Expand deleted item");
                if (expand && motion()) enter(inline, 3, 150);
            });
            rowUpdates.add(() -> {
                boolean active = selection.contains(key);
                line.setSelected(active);
                card.setBackground(glass(16, active));
                badge.setVisibility(active ? View.VISIBLE : View.GONE);
                arrow.setVisibility(selection.isEmpty() ? View.VISIBLE : View.GONE);
            });
            Runnable select = () -> {
                if (!selection.add(key)) selection.remove(key);
                update.run();
            };
            click(line, () -> {
                if (selection.isEmpty()) showTrashPreview(entry);
                else select.run();
            });
            line.setOnLongClickListener(view -> { select.run(); return true; });
            LinearLayout.LayoutParams spacing = new LinearLayout.LayoutParams(-1, -2);
            spacing.bottomMargin = dp(6);
            items.addView(card, spacing);
        }
        if (entries.isEmpty()) items.addView(label("No recently deleted conversations or messages", 14, muted, false));
        update.run();
        if (embedded) {
            page.removeAllViews();
            LinearLayout.LayoutParams viewport = new LinearLayout.LayoutParams(-1, -1);
            viewport.bottomMargin = dp(82);
            page.addView(content, viewport);
        } else {
            showSheet(content, true);
        }
    }

    private void showTrashPreview(TrashEntry entry) {
        if (glassDialog != null && glassDialog.isShowing()) glassDialog.dismiss();
        JSONObject message = entry.message();
        LinearLayout content = sheet(message == null ? "Deleted conversation" : "Deleted message");
        section(content, entry.chat().optString("name"));
        actionTile(content, "Restore", null, () -> applyTrash(java.util.Collections.singleton(entry.key()), true));
        actionTile(content, "Delete permanently", null, () ->
            confirmDiscard(java.util.Collections.singleton(entry.key()), () -> showTrashPreview(entry)));
        actionTile(content, "Back to recently deleted", null, this::recentlyDeleted);
        LinearLayout preview = column();
        populateTrashPreview(preview, entry);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(preview);
        content.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        showSheet(content, true);
    }

    private void populateTrashPreview(LinearLayout preview, TrashEntry entry) {
        JSONObject message = entry.message();
        if (message == null) {
            JSONArray messages = entry.chat().optJSONArray("messages");
            for (int i = 0; i < messages.length(); i++) {
                JSONObject item = messages.optJSONObject(i);
                if (!deleted(item)) addTrashPreviewText(preview, item);
            }
            if (preview.getChildCount() == 0) {
                long cutoff = System.currentTimeMillis() - 30 * DAY;
                for (int i = 0; i < messages.length(); i++) {
                    JSONObject item = messages.optJSONObject(i);
                    if (inTrash(item, cutoff)) addTrashPreviewText(preview, item);
                }
            }
        } else addTrashPreviewText(preview, message);
        if (preview.getChildCount() == 0) {
            TextView empty = label("No message content available", 14, muted, false);
            empty.setPadding(dp(7), dp(5), dp(7), dp(5));
            preview.addView(empty);
        }
    }

    private void addTrashPreviewText(LinearLayout content, JSONObject message) {
        String image = message.optString("image");
        if (!image.isEmpty()) {
            ImageView preview = new ImageView(this);
            preview.setScaleType(ImageView.ScaleType.FIT_CENTER);
            preview.setImageURI(Uri.fromFile(new File(getFilesDir(), image)));
            content.addView(preview, new LinearLayout.LayoutParams(-1, dp(155)));
        }
        String body = message.optString("body");
        if (body.isBlank() && image.isEmpty()) {
            JSONArray media = message.optJSONArray("media");
            body = media != null && media.length() > 0 ? "MMS attachment" : "No message text available";
        }
        if (!body.isBlank()) {
            TextView text = label(body, 15, ink, false);
            text.setPadding(dp(7), dp(5), dp(7), dp(4));
            content.addView(text);
        }
        content.addView(label(messageTime(message), 11, muted, false));
        String original = message.optString("body");
        if (!original.isBlank()) addTrashTranslation(content, original);
    }

    private void addTrashTranslation(LinearLayout content, String original) {
        LinearLayout panel = column();
        panel.setPadding(dp(7), dp(7), dp(7), dp(6));
        TextView action = pill("Translate with Google", false);
        action.setTextSize(12);
        action.setPadding(dp(12), 0, dp(12), 0);
        panel.addView(action, new LinearLayout.LayoutParams(-2, dp(40)));
        TextView heading = label("Translation", 12, muted, true);
        heading.setVisibility(View.GONE);
        heading.setPadding(0, 0, 0, dp(4));
        panel.addView(heading);
        TextView text = label("", 14, ink, false);
        text.setVisibility(View.GONE);
        panel.addView(text);
        ImageView credit = translationCredit(dark);
        credit.setVisibility(View.GONE);
        panel.addView(credit, new LinearLayout.LayoutParams(dp(120), -2));
        content.addView(panel);
        Runnable translate = () -> {
            action.setEnabled(false);
            action.setText("Translating…");
            MessageTranslation.translate(original, translationTarget(), result -> {
                boolean success = result.text() != null;
                text.setText(success ? result.text() : result.status());
                text.setVisibility(View.VISIBLE);
                credit.setVisibility(success ? View.VISIBLE : View.GONE);
                heading.setVisibility(success ? View.VISIBLE : View.GONE);
                action.setVisibility(success ? View.GONE : View.VISIBLE);
                action.setText("Translate with Google");
                action.setEnabled(!success);
            });
        };
        click(action, translate);
        if (prefs.getBoolean(AUTO_TRANSLATE, false)) panel.post(translate);
    }

    private void confirmDiscard(java.util.Set<String> selection, Runnable cancel) {
        if (glassDialog != null && glassDialog.isShowing()) glassDialog.dismiss();
        LinearLayout content = sheet(selection.size() == 1 ? "Permanently delete this item?" : "Permanently delete selected items?");
        content.addView(label(NativeMms.isDefault(this) ?
            "Selected SMS and MMS will also be removed from Android’s message history." :
            "Selected carrier messages will be removed when Pixel SMS becomes the default messaging app.",
            14, muted, false));
        actionTile(content, "Delete permanently", null, () -> applyTrash(selection, false));
        actionTile(content, "Cancel", null, cancel);
        showSheet(content);
        glassDialog.setOnCancelListener(dialog -> cancel.run());
    }

    private void applyTrash(java.util.Set<String> selection, boolean restore) {
        int changed = 0;
        for (TrashEntry entry : trashEntries()) {
            if (!selection.contains(entry.key())) continue;
            if (!restore && entry.message() != null && selection.contains(new TrashEntry(entry.chat(), null).key())) continue;
            changed++;
            JSONObject chat = entry.chat();
            JSONObject message = entry.message();
            if (restore) {
                if (message == null) putThreadFlag(chat, "deletedAt", 0);
                else {
                    if (deleted(chat)) {
                        long stamp = chat.optLong("deletedAt");
                        JSONArray messages = chat.optJSONArray("messages");
                        for (int j = 0; j < messages.length(); j++) {
                            JSONObject sibling = messages.optJSONObject(j);
                            if (sibling != message && !deleted(sibling)) setMessageDeleted(chat, sibling, stamp);
                        }
                        putThreadFlag(chat, "deletedAt", 0);
                    }
                    setMessageDeleted(chat, message, 0);
                    if (!deviceChat(chat) && !otp(message).isEmpty()) put(message, "keepOtp", true);
                }
            } else discardTrashEntry(chat, message);
        }
        save();
        glassDialog.dismiss();
        render();
        if (changed == 0) toast("These items are no longer in Recently deleted");
        else toast(changed == 1 ? (restore ? "Item restored" : "Item deleted") :
            changed + (restore ? " items restored" : " items deleted"));
        if (!trashTabActive()) recentlyDeleted();
    }

    private void discardTrashEntry(JSONObject chat, JSONObject message) {
        if (deviceChat(chat)) {
            JSONObject flags = flagsFor(chat);
            if (message == null) {
                put(flags, "purgeThrough", Math.max(flags.optLong("purgeThrough"), chat.optLong("deletedAt")));
                putThreadFlag(chat, "deletedAt", DISCARDED);
            } else {
                JSONObject pending = flags.optJSONObject("purgeMessages");
                if (pending == null) {
                    pending = new JSONObject();
                    put(flags, "purgeMessages", pending);
                }
                put(pending, message.optString("smsId"), true);
                setMessageDeleted(chat, message, DISCARDED);
            }
            return;
        }
        JSONArray messages = chat.optJSONArray("messages");
        if (message != null) {
            removeFile(message.optString("image"));
            removeLocalItem(messages, message);
            return;
        }
        removeFile(chat.optString("photo"));
        for (int i = 0; i < messages.length(); i++) removeFile(messages.optJSONObject(i).optString("image"));
        removeLocalItem(conversations, chat);
    }

    private static void removeLocalItem(JSONArray items, JSONObject entry) {
        for (int i = 0; i < items.length(); i++) {
            if (items.optJSONObject(i) == entry) {
                items.remove(i);
                return;
            }
        }
    }

    private View simButton(JSONObject chat) {
        String permission = android.Manifest.permission.READ_PHONE_STATE;
        if (checkSelfPermission(permission) != PackageManager.PERMISSION_GRANTED) {
            return iconButton("sim", "Show carrier SIMs", () -> requestPermissions(new String[]{permission}, SIM_PERMISSION));
        }
        java.util.List<android.telephony.SubscriptionInfo> sims;
        try {
            android.telephony.SubscriptionManager manager = getSystemService(android.telephony.SubscriptionManager.class);
            sims = manager == null ? null : manager.getActiveSubscriptionInfoList();
        } catch (SecurityException | UnsupportedOperationException error) {
            sims = null;
        }
        if (sims == null || sims.isEmpty()) {
            View noSim = new View(this);
            noSim.setLayoutParams(new LinearLayout.LayoutParams(0, 0));
            return noSim;
        }
        java.util.List<android.telephony.SubscriptionInfo> active = sims;
        int preferred = chat.optInt("subscription", android.telephony.SubscriptionManager.getDefaultSmsSubscriptionId());
        int current = 0;
        for (int i = 0; i < active.size(); i++) {
            if (active.get(i).getSubscriptionId() == preferred) current = i;
        }
        int next = (current + 1) % active.size();
        android.telephony.SubscriptionInfo info = active.get(current);
        CharSequence carrier = info.getCarrierName();
        if (carrier == null || carrier.length() == 0) carrier = info.getDisplayName();
        LinearLayout badge = column();
        badge.setGravity(Gravity.CENTER);
        badge.setBackground(glass(14, false));
        badge.setLayoutParams(new LinearLayout.LayoutParams(dp(76), dp(48)));
        int tint = info.getIconTint();
        if (tint == 0) tint = accent;
        badge.addView(new Glyph(this, "sim", tint), new LinearLayout.LayoutParams(dp(22), dp(22)));
        TextView label = label(carrier == null || carrier.length() == 0 ? "Carrier" : carrier.toString(), 10, ink, true);
        label.setSingleLine();
        label.setEllipsize(android.text.TextUtils.TruncateAt.END);
        label.setGravity(Gravity.CENTER);
        badge.addView(label, new LinearLayout.LayoutParams(-1, -2));
        badge.setContentDescription(active.size() > 1 ? label.getText() + ", switch carrier" : label.getText());
        if (active.size() > 1) click(badge, () -> {
            JSONObject selected = conversations.optJSONObject(selectedChat);
            if (selected == null) return;
            putThreadFlag(selected, "subscription", active.get(next).getSubscriptionId());
            save();
            LinearLayout header = (LinearLayout) badge.getParent();
            int position = header.indexOfChild(badge);
            header.removeViewAt(position);
            header.addView(simButton(selected), position);
        });
        return badge;
    }

    private int setupPermissionStep = -1;

    private void showSmsSetup() {
        if (locked || isFinishing() || prefs.getBoolean("smsSetupSeen", false)) return;
        prefs.edit().putBoolean("smsSetupSeen", true).apply();
        LinearLayout content = sheet("Set up Pixel SMS");
        content.addView(label("Choose Pixel SMS as your default messaging app. Next, Android will ask separately for any missing access to SMS, contacts, phone and SIM details, and notifications. Internet access for optional translation packs is granted at install time.",
            14, muted, false));
        actionTile(content, "Continue", null, () -> {
            glassDialog.dismiss();
            setupPermissionStep = 0;
            requestDefaultSms();
        });
        actionTile(content, "Later", null, () -> glassDialog.dismiss());
        showSheet(content);
    }

    private void requestDefaultSms() {
        if (NativeMms.isDefault(this)) { requestSmsSetupPermissions(); return; }
        android.app.role.RoleManager roles = getSystemService(android.app.role.RoleManager.class);
        if (roles == null || !roles.isRoleAvailable(android.app.role.RoleManager.ROLE_SMS)) {
            toast("Default SMS is unavailable on this device");
            if (setupPermissionStep >= 0) requestSmsSetupPermissions();
            return;
        }
        startActivityForResult(roles.createRequestRoleIntent(android.app.role.RoleManager.ROLE_SMS), DEFAULT_SMS_ROLE);
    }

    private void requestSmsSetupPermissions() {
        boolean setup = setupPermissionStep >= 0;
        if (!setup && !NativeMms.isDefault(this)) return;
        while (setupPermissionStep < 4) {
            int step = setup ? setupPermissionStep++ : 0;
            String[] permissions = switch (step) {
                case 0 -> NativeMms.isDefault(this)
                    ? new String[]{READ_SMS, android.Manifest.permission.SEND_SMS, android.Manifest.permission.RECEIVE_SMS}
                    : new String[0];
                case 1 -> new String[]{READ_CONTACTS};
                case 2 -> new String[0]; // Keep the onboarding step index compatible. SIM selection asks on demand.
                default -> android.os.Build.VERSION.SDK_INT >= 33
                    ? new String[]{android.Manifest.permission.POST_NOTIFICATIONS} : new String[0];
            };
            var missing = new java.util.ArrayList<String>();
            for (String permission : permissions) {
                if (checkSelfPermission(permission) != PackageManager.PERMISSION_GRANTED) missing.add(permission);
            }
            if (!missing.isEmpty()) {
                requestPermissions(missing.toArray(new String[0]), SMS_SETUP_PERMISSION);
                return;
            }
            if (!setup) return;
        }
        setupPermissionStep = -1;
        connectDeviceSms();
        render();
    }

    private void scheduleSms(JSONObject chat, EditText draft) {
        String number = chat.optString("number");
        String body = draft.getText().toString().trim();
        if (!attachment.isEmpty()) { toast("Scheduling supports text SMS only"); return; }
        if (number.isEmpty() || body.isEmpty()) { toast("Enter a number and message first"); return; }
        if (!NativeSms.allowed(this) || !NativeMms.isDefault(this)) {
            toast("Set Pixel SMS as your default messaging app to schedule texts");
            return;
        }
        hideKeyboard();
        int sim = chat.optInt("subscription", android.telephony.SubscriptionManager.getDefaultSmsSubscriptionId());
        showSchedulePicker(when -> {
            if (!ScheduledSms.add(this, number, body, sim, when)) { toast("Could not schedule SMS"); return; }
            glassDialog.dismiss();
            if (draft.getText().toString().trim().equals(body)) draft.setText("");
            toast("SMS scheduled. Android may delay delivery.");
        });
    }

    private void showSchedulePicker(java.util.function.LongConsumer onSchedule) {
        showSchedulePicker(0, onSchedule);
    }

    private void showSchedulePicker(long previous, java.util.function.LongConsumer onSchedule) {
        var zone = java.time.ZoneId.systemDefault();
        var today = java.time.LocalDate.now(zone);
        var initial = previous > System.currentTimeMillis()
            ? java.time.Instant.ofEpochMilli(previous).atZone(zone).toLocalDateTime()
            : java.time.LocalDateTime.now(zone).plusMinutes(5).withSecond(0).withNano(0);
        var selected = new java.time.LocalDate[]{initial.toLocalDate()};
        var month = new java.time.YearMonth[]{java.time.YearMonth.from(selected[0])};
        boolean use24Hour = android.text.format.DateFormat.is24HourFormat(this);
        var afternoon = new boolean[]{initial.getHour() >= 12};
        LinearLayout content = sheet("Schedule SMS");

        LinearLayout calendar = column();
        calendar.setPadding(dp(8), dp(4), dp(8), dp(8));
        calendar.setBackground(glass(22, false));
        content.addView(calendar, new LinearLayout.LayoutParams(-1, -2));
        drawScheduleCalendar(calendar, today, month, selected);

        section(content, "Time");
        LinearLayout time = row();
        time.setPadding(0, 0, 0, dp(12));
        int hour = initial.getHour();
        EditText hours = scheduleTimeField("Hour", use24Hour ? hour : (hour + 11) % 12 + 1);
        EditText minutes = scheduleTimeField("Minute", initial.getMinute());
        time.addView(hours, new LinearLayout.LayoutParams(dp(60), dp(48)));
        TextView colon = label(":", 24, ink, true);
        colon.setGravity(Gravity.CENTER);
        time.addView(colon, new LinearLayout.LayoutParams(dp(20), -2));
        time.addView(minutes, new LinearLayout.LayoutParams(dp(60), dp(48)));
        if (!use24Hour) {
            TextView meridiem = pill(afternoon[0] ? "PM" : "AM", true);
            meridiem.setGravity(Gravity.CENTER);
            meridiem.setContentDescription(afternoon[0] ? "PM. Tap to switch to AM" : "AM. Tap to switch to PM");
            LinearLayout.LayoutParams size = new LinearLayout.LayoutParams(dp(60), dp(46));
            size.leftMargin = dp(12);
            time.addView(meridiem, size);
            click(meridiem, () -> {
                afternoon[0] = !afternoon[0];
                meridiem.setText(afternoon[0] ? "PM" : "AM");
                meridiem.setContentDescription(afternoon[0] ? "PM. Tap to switch to AM" : "AM. Tap to switch to PM");
            });
        }
        content.addView(time, new LinearLayout.LayoutParams(-1, -2));

        TextView confirm = pill("Schedule message", true);
        confirm.setGravity(Gravity.CENTER);
        content.addView(confirm, new LinearLayout.LayoutParams(-1, dp(48)));
        click(confirm, () -> {
            int enteredHour = scheduleNumber(hours), enteredMinute = scheduleNumber(minutes);
            if (enteredHour < (use24Hour ? 0 : 1) || enteredHour > (use24Hour ? 23 : 12)) {
                hours.setError(use24Hour ? "Enter an hour from 00 to 23" : "Enter an hour from 1 to 12");
                hours.requestFocus();
                return;
            }
            if (enteredMinute < 0 || enteredMinute > 59) {
                minutes.setError("Enter minutes from 00 to 59");
                minutes.requestFocus();
                return;
            }
            int hourOfDay = use24Hour ? enteredHour : enteredHour % 12 + (afternoon[0] ? 12 : 0);
            var local = selected[0].atTime(hourOfDay, enteredMinute);
            var target = local.atZone(zone);
            if (!local.equals(target.toLocalDateTime())) { toast("That time is skipped by a clock change"); return; }
            long when = target.toInstant().toEpochMilli();
            if (when <= System.currentTimeMillis() && zone.getRules().getValidOffsets(local).size() > 1) {
                when = target.withLaterOffsetAtOverlap().toInstant().toEpochMilli();
            }
            if (when <= System.currentTimeMillis()) { toast("Choose a time in the future"); return; }
            onSchedule.accept(when);
        });
        showSheet(content);
    }

    private void drawScheduleCalendar(LinearLayout calendar, java.time.LocalDate today,
                                      java.time.YearMonth[] month, java.time.LocalDate[] selected) {
        calendar.removeAllViews();
        LinearLayout monthBar = row();
        View previous = iconButton("back", "Previous month", () -> {
            month[0] = month[0].minusMonths(1);
            drawScheduleCalendar(calendar, today, month, selected);
        });
        previous.setEnabled(month[0].isAfter(java.time.YearMonth.from(today)));
        previous.setAlpha(previous.isEnabled() ? 1 : .38f);
        monthBar.addView(previous);
        TextView heading = label(month[0].format(java.time.format.DateTimeFormatter.ofPattern("MMMM yyyy")), 16, ink, true);
        heading.setGravity(Gravity.CENTER);
        monthBar.addView(heading, new LinearLayout.LayoutParams(0, -2, 1));
        View next = iconButton("back", "Next month", () -> {
            month[0] = month[0].plusMonths(1);
            drawScheduleCalendar(calendar, today, month, selected);
        });
        next.setScaleX(-1);
        monthBar.addView(next);
        calendar.addView(monthBar, new LinearLayout.LayoutParams(-1, dp(45)));

        Locale locale = Locale.getDefault();
        var firstDay = java.time.temporal.WeekFields.of(locale).getFirstDayOfWeek();
        int offset = Math.floorMod(month[0].atDay(1).getDayOfWeek().getValue() - firstDay.getValue(), 7);
        LinearLayout weekdays = row();
        for (int i = 0; i < 7; i++) {
            TextView header = label(firstDay.plus(i).getDisplayName(java.time.format.TextStyle.NARROW_STANDALONE, locale),
                11, muted, true);
            header.setGravity(Gravity.CENTER);
            weekdays.addView(header, new LinearLayout.LayoutParams(0, dp(23), 1));
        }
        calendar.addView(weekdays);
        var dateLabel = java.time.format.DateTimeFormatter.ofLocalizedDate(java.time.format.FormatStyle.FULL);
        int days = month[0].lengthOfMonth();
        for (int week = 0; week < (offset + days + 6) / 7; week++) {
            LinearLayout line = row();
            for (int i = 0; i < 7; i++) {
                int day = week * 7 + i - offset + 1;
                LinearLayout.LayoutParams size = new LinearLayout.LayoutParams(0, dp(38), 1);
                size.setMargins(dp(2), dp(2), dp(2), dp(2));
                if (day < 1 || day > days) {
                    line.addView(new View(this), size);
                    continue;
                }
                var date = month[0].atDay(day);
                boolean active = date.equals(selected[0]);
                TextView button = pill(String.format(locale, "%d", day), active);
                button.setGravity(Gravity.CENTER);
                button.setContentDescription(date.format(dateLabel));
                button.setSelected(active);
                if (date.isBefore(today)) {
                    button.setEnabled(false);
                    button.setAlpha(.35f);
                } else click(button, () -> {
                    selected[0] = date;
                    drawScheduleCalendar(calendar, today, month, selected);
                });
                line.addView(button, size);
            }
            calendar.addView(line);
        }
    }

    private EditText scheduleTimeField(String description, int value) {
        EditText field = glassInput(description);
        field.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        field.setTypeface(face);
        field.setGravity(Gravity.CENTER);
        field.setPadding(0, 0, 0, 0);
        field.setTextSize(20);
        field.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(2)});
        field.setContentDescription(description);
        field.setSelectAllOnFocus(true);
        field.setText(String.format(Locale.getDefault(), "%02d", value));
        return field;
    }

    private static int scheduleNumber(EditText field) {
        try { return Integer.parseInt(field.getText().toString().trim()); }
        catch (NumberFormatException invalid) { return -1; }
    }

    private void scheduledMessages() {
        LinearLayout content = sheet("Scheduled SMS");
        var queue = ScheduledSms.snapshot(this);
        var entries = queue.entries();
        if (queue.unavailable()) section(content, "Some scheduled texts are unreadable. Pixel SMS has kept the encrypted records.");
        else if (entries.stream().noneMatch(entry -> !PrivateSenders.contains(this, entry.number()))) section(content, "No scheduled texts");
        for (ScheduledSms.Entry entry : entries) {
            if (PrivateSenders.contains(this, entry.number())) continue;
            String time = java.text.DateFormat.getDateTimeInstance().format(new java.util.Date(entry.when()));
            actionTile(content, entry.number(), (entry.failed() ? "Could not send" : time) + " · " + entry.body(), () -> {
                glassDialog.dismiss();
                editScheduledMessage(entry);
            });
        }
        showSheet(content);
    }

    private void editScheduledMessage(ScheduledSms.Entry entry) {
        LinearLayout content = sheet("Edit scheduled SMS");
        EditText recipient = glassInput("Name or phone number");
        recipient.setInputType(android.text.InputType.TYPE_CLASS_PHONE);
        recipient.setText(entry.number());
        content.addView(recipient, new LinearLayout.LayoutParams(-1, dp(48)));
        EditText body = glassInput("Text message");
        body.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        body.setSingleLine(false);
        body.setText(entry.body());
        content.addView(body, new LinearLayout.LayoutParams(-1, dp(86)));
        actionTile(content, "Save changes", null, () -> {
            String number = phoneNumber(recipient.getText().toString());
            String message = body.getText().toString();
            if (number.isEmpty()) { recipient.setError("Enter a valid mobile number"); return; }
            if (message.trim().isEmpty()) { body.setError("Enter a message"); return; }
            glassDialog.dismiss();
            showSchedulePicker(entry.when(), when -> {
                if (!ScheduledSms.update(this, entry.id(), number, message, when)) {
                    toast("Could not update the scheduled SMS");
                    return;
                }
                glassDialog.dismiss();
                scheduledMessages();
            });
        });
        actionTile(content, "Cancel scheduled SMS", null, () ->
                new android.app.AlertDialog.Builder(this).setTitle(entry.failed() ? "Remove failed SMS?" : "Cancel scheduled SMS?")
                    .setNegativeButton("Keep", null).setPositiveButton("Remove", (dialog, which) -> {
                        ScheduledSms.cancel(this, entry.id());
                        glassDialog.dismiss();
                        scheduledMessages();
                    }).show());
        showSheet(content);
    }

    @Override public void onRequestPermissionsResult(int request, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(request, permissions, results);
        if (request == SMS_SETUP_PERMISSION) {
            if (setupPermissionStep >= 0) {
                root.post(this::requestSmsSetupPermissions);
                return;
            }
            connectDeviceSms();
            render();
            return;
        }
        if (request == CONTACTS_PERMISSION) {
            Runnable update = contactsPermissionResult;
            contactsPermissionResult = null;
            if (results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED) {
                connectDeviceSms();
                if (update != null) update.run();
            }
            return;
        }
        if (results.length == 0 || results[0] != PackageManager.PERMISSION_GRANTED) return;
        if (request == SIM_PERMISSION) render();
    }

    private void mobileNumberOptions(JSONObject chat) {
        LinearLayout content = sheet("Mobile number");
        EditText number = glassInput("Enter mobile number");
        number.setInputType(android.text.InputType.TYPE_CLASS_PHONE);
        number.setText(chat.optString("number"));
        content.addView(number, new LinearLayout.LayoutParams(-1, dp(50)));
        actionTile(content, "Save number", null, () -> {
            String value = number.getText().toString().trim();
            if (!value.matches("[+0-9() .-]+") || value.replaceAll("[^0-9]", "").length() < 5) {
                number.setError("Enter a mobile number");
                return;
            }
            put(chat, "number", value);
            save();
            glassDialog.dismiss();
            render();
        });
        actionTile(content, "Choose contact", null, () -> {
            glassDialog.dismiss();
            chooseContact();
        });
        if (!chat.optString("number").isEmpty()) {
            actionTile(content, "Remove number", null, () -> {
                chat.remove("number");
                save();
                glassDialog.dismiss();
                render();
            });
        }
        showSheet(content);
    }

    private void chooseContact() {
        Intent intent = new Intent(Intent.ACTION_PICK, android.provider.ContactsContract.CommonDataKinds.Phone.CONTENT_URI);
        try {
            picking = true;
            startActivityForResult(intent, PICK_CONTACT);
        } catch (android.content.ActivityNotFoundException error) {
            picking = false;
            toast("Contacts picker is unavailable");
        }
    }

    private void openPickedContact(Uri uri) {
        String[] columns = {android.provider.ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
            android.provider.ContactsContract.CommonDataKinds.Phone.NUMBER};
        try (android.database.Cursor contact = getContentResolver().query(uri, columns, null, null, null)) {
            if (contact == null || !contact.moveToFirst()) return;
            String number = contact.getString(1);
            if (number == null || number.isEmpty()) return;
            if (selectedChat >= 0) {
                JSONObject chat = conversations.optJSONObject(selectedChat);
                put(chat, "number", number);
                save();
                render();
                return;
            }
            String normalized = android.telephony.PhoneNumberUtils.normalizeNumber(number);
            for (int i = 0; i < conversations.length(); i++) {
                JSONObject chat = conversations.optJSONObject(i);
                if (!deleted(chat) && normalized.equals(android.telephony.PhoneNumberUtils.normalizeNumber(chat.optString("number")))) {
                    if (contact.getString(0) != null && !contact.getString(0).isEmpty()) put(chat, "name", contact.getString(0));
                    openChat(i);
                    return;
                }
            }
            String name = contact.getString(0);
            addChat(name == null || name.isEmpty() ? number : name, "", "", "Preview", 0);
            JSONObject chat = conversations.optJSONObject(conversations.length() - 1);
            put(chat, "number", number);
            put(chat, "activity", System.currentTimeMillis());
            openChat(conversations.length() - 1);
        } catch (SecurityException error) { toast("Could not read the selected contact"); }
    }

    private static final String AUTO_TRANSLATE = "autoMessageTranslation";
    private static final String TRANSLATION_TARGET = "messageTranslationTarget";
    private record TranslationRow(View bubble, LinearLayout panel, TextView text, String original) {}
    private final java.util.List<TranslationRow> translationRows = new java.util.ArrayList<>();
    private final android.util.LruCache<String, MessageTranslation.Result> translated = new android.util.LruCache<>(80);
    private boolean translationRunning;
    private int translationRevision;

    private String translationTarget() {
        String appLanguage = prefs.getString(AppLanguage.KEY, "");
        String fallback = appLanguage.isBlank() ? Locale.getDefault().getLanguage() : appLanguage;
        if (com.google.mlkit.nl.translate.TranslateLanguage.fromLanguageTag(fallback) == null) fallback = "en";
        return prefs.getString(TRANSLATION_TARGET, fallback);
    }

    private ImageView translationCredit(boolean darkSurface) {
        ImageView credit = new ImageView(this);
        credit.setImageResource(darkSurface ? R.drawable.translation_credit_white : R.drawable.translation_credit_color);
        credit.setAdjustViewBounds(true);
        credit.setContentDescription("Powered by Google Translate");
        return credit;
    }

    private void addInlineTranslation(LinearLayout bubble, String original, int color, boolean outgoing, int width) {
        if (!prefs.getBoolean(AUTO_TRANSLATE, false)) return;
        LinearLayout panel = column();
        panel.setPadding(0, dp(7), 0, dp(4));
        panel.addView(label("Translation", 11, color, true));
        TextView text = label("", 15, color, false);
        text.setMaxWidth(width);
        panel.addView(text);
        panel.addView(translationCredit(dark && !outgoing), new LinearLayout.LayoutParams(dp(120), -2));
        panel.setVisibility(View.GONE);
        bubble.addView(panel);
        TranslationRow row = new TranslationRow(bubble, panel, text, original);
        translationRows.add(row);
        showInlineTranslation(row, translated.get(original));
    }

    private void showInlineTranslation(TranslationRow row, MessageTranslation.Result result) {
        if (result == null || result.text() == null || result.text().equals(row.original())) return;
        row.text().setText(result.text());
        row.panel().setVisibility(View.VISIBLE);
    }

    private void translateVisible() {
        ScrollView scroll = conversationScroll;
        if (translationRunning || scroll == null || !scroll.isShown() || scroll.getHeight() == 0) return;
        for (TranslationRow row : translationRows) {
            if (row.bubble().getBottom() <= scroll.getScrollY() ||
                row.bubble().getTop() >= scroll.getScrollY() + scroll.getHeight() ||
                translated.get(row.original()) != null) continue;
            translationRunning = true;
            int revision = translationRevision;
            MessageTranslation.translate(row.original(), translationTarget(), result -> {
                translationRunning = false;
                if (revision == translationRevision) {
                    translated.put(row.original(), result);
                    boolean atEnd = conversationScroll != null && !conversationScroll.canScrollVertically(1);
                    for (TranslationRow visible : translationRows) {
                        if (visible.original().equals(row.original())) showInlineTranslation(visible, result);
                    }
                    if (atEnd && result.text() != null) scrollConversationToEnd();
                }
                if (conversationScroll != null) conversationScroll.post(this::translateVisible);
            });
            return;
        }
    }

    private void translateMessage(String text) {
        if (text.isBlank()) { toast("No text to translate"); return; }
        LinearLayout content = sheet("Translate with Google");
        section(content, languageName(translationTarget()));
        TextView result = label("Translating on this device…", 17, ink, false);
        result.setTextIsSelectable(true);
        content.addView(result);
        ImageView credit = translationCredit(dark);
        credit.setVisibility(View.GONE);
        content.addView(credit, new LinearLayout.LayoutParams(dp(142), -2));
        section(content, "Original message");
        TextView original = label(text, 15, muted, false);
        original.setTextIsSelectable(true);
        content.addView(original);
        showSheet(content);
        Dialog dialog = glassDialog;
        MessageTranslation.translate(text, translationTarget(), outcome -> {
            if (!dialog.isShowing()) return;
            result.setText(outcome.text() == null ? outcome.status() : outcome.text());
            if (outcome.text() != null) credit.setVisibility(View.VISIBLE);
            else {
                actionTile(content, "Translation packs", null, () -> replaceIdentitySheet(this::translationPacks));
                actionTile(content, "Use device translator", null, () -> replaceIdentitySheet(() -> translateUsingDevice(text)));
            }
        });
    }

    private void translateUsingDevice(String text) {
        if (text.isBlank()) { toast("No text to translate"); return; }
        try {
            var translator = getPackageManager().getApplicationInfo("com.coloros.translate", 0);
            int systemFlags = android.content.pm.ApplicationInfo.FLAG_SYSTEM |
                android.content.pm.ApplicationInfo.FLAG_UPDATED_SYSTEM_APP;
            Intent process = new Intent(Intent.ACTION_PROCESS_TEXT).setType("text/plain")
                .setPackage(translator.packageName).putExtra(Intent.EXTRA_PROCESS_TEXT, text)
                .putExtra(Intent.EXTRA_PROCESS_TEXT_READONLY, true);
            if (process.resolveActivity(getPackageManager()) != null) {
                startActivity((translator.flags & systemFlags) != 0 ? process :
                    Intent.createChooser(process, "Translate message"));
                return;
            }
        } catch (PackageManager.NameNotFoundException | android.content.ActivityNotFoundException | SecurityException unavailable) {
            // Other devices can offer translation through their text selection menu.
        }
        LinearLayout content = sheet("Translate message");
        aboutFeature(content, "Device translation", "Select the message text and choose Translate if your device offers it.");
        TextView message = label(text, 16, ink, false);
        message.setTextIsSelectable(true);
        content.addView(message, new LinearLayout.LayoutParams(-1, -2));
        showSheet(content);
    }

    private int conversationWallpaper(JSONObject chat) {
        int style = chat.optInt("wallpaper", -1);
        return style > SeasonalThemes.WINTER && style != LunarNewYear.SCENE && !WorldThemes.includes(style) ? 1 : style;
    }

    private void wallpapers() {
        JSONObject chat = conversations.optJSONObject(selectedChat);
        LinearLayout content = sheet("Conversation wallpaper");
        content.setTag(LOCALIZED_ACTIONS);
        java.util.function.IntConsumer chooseWallpaper = style -> {
            setChatWallpaper(chat, style, "");
            glassDialog.dismiss();
            render();
        };
        cards(content, WALLPAPERS, 0, conversationWallpaper(chat), chooseWallpaper);
        actionTile(content, classicTheme() ? "Remove wallpaper" : "Follow app theme",
            classicTheme() ? "Use the solid background" : "Use the active theme’s wallpaper", () -> {
            setChatWallpaper(chat, -1, "");
            glassDialog.dismiss();
            render();
        });
        actionTile(content, "Choose a photo", "Set a wallpaper for this conversation", () -> {
            glassDialog.dismiss();
            pick(PICK_WALLPAPER, "image/*");
        });
        showSheet(content);
    }

    private void setChatWallpaper(JSONObject chat, int wallpaper, String photo) {
        String previous = chat.optString("photo");
        putThreadFlag(chat, "wallpaper", wallpaper);
        putThreadFlag(chat, "photo", photo);
        save();
        if (!previous.equals(photo)) removeFile(previous);
    }

    private static String festivalName(int scene) {
        return NewFestival.customArt(scene) ? NewFestival.art(scene).name() : FESTIVALS[scene - 3];
    }

    private int themeCategory;
    private static final String[] THEME_CATEGORIES = {
        "All", "Featured", "Seasonal", "Festivals", "World", "Scenic", "Personalize"
    };

    private void themes() {
        heading("Themes", null);
        // Keep navigation reachable while the artwork gallery scrolls.
        HorizontalScrollView categories = new HorizontalScrollView(this);
        categories.setHorizontalScrollBarEnabled(false);
        categories.setFillViewport(true);
        categories.setPadding(dp(18), 0, dp(18), dp(8));
        LinearLayout chips = row();
        categories.addView(chips, new HorizontalScrollView.LayoutParams(-2, -2));
        page.addView(categories, new LinearLayout.LayoutParams(-1, -2));
        View activeChip = null;
        for (int index : new int[]{0, 6, 1, 2, 3, 4, 5}) {
            final int category = index;
            boolean active = index == themeCategory;
            TextView chip = label(ui(THEME_CATEGORIES[index]), 13, ink, active);
            chip.setGravity(Gravity.CENTER);
            chip.setMinHeight(dp(48));
            chip.setPadding(dp(15), dp(7), dp(15), dp(7));
            GradientDrawable surface = shape(panel, 18);
            surface.setStroke(dp(active ? 2 : 1), active ? accent : alpha(muted, 75));
            chip.setBackground(surface);
            chip.setSelected(active);
            chip.setContentDescription(ui(THEME_CATEGORIES[index]));
            LinearLayout.LayoutParams position = new LinearLayout.LayoutParams(-2, -2);
            position.rightMargin = dp(7);
            chips.addView(chip, position);
            if (active) activeChip = chip;
            click(chip, () -> {
                if (themeCategory == category) return;
                themeCategory = category;
                render();
            });
        }
        if (activeChip != null) {
            View chosen = activeChip;
            categories.post(() -> {
                if (chosen.getRight() > categories.getWidth() - dp(30))
                    categories.scrollTo(Math.max(0, chosen.getLeft() - dp(12)), 0);
            });
        }

        LinearLayout content = scrollBody();
        ((ScrollView) content.getParent()).setId(android.R.id.list);
        activeThemePreview(content);
        boolean all = themeCategory == 0;
        if (themeCategory == 6) themeOptions(content);

        int selected = classicTheme() || appWallpaper().isFile() &&
            prefs.getBoolean(APP_WALLPAPER_ENABLED, true) ? -1 : scene;
        if (all || themeCategory == 1) {
            section(content, "Featured themes");
            galleryCards(content, WALLPAPERS, 0, selected, this::applyTheme);
        }
        if (all || themeCategory == 2) {
            section(content, "Seasonal themes");
            int count = SeasonalThemes.WINTER - SeasonalThemes.FIRST + 1;
            String[] seasons = new String[count];
            for (int offset = 0; offset < count; offset++)
                seasons[offset] = SeasonalThemes.art(SeasonalThemes.FIRST + offset).name();
            galleryCards(content, seasons, SeasonalThemes.FIRST, selected, this::applyTheme);
        }
        if (all || themeCategory == 3) festivalGallery(content, selected);
        if (all || themeCategory == 4) {
            section(content, "International festivals");
            galleryCards(content, new String[]{LunarNewYear.ART.name(), WorldThemes.art(WorldThemes.YI_PENG).name(),
                WorldThemes.art(WorldThemes.MID_AUTUMN).name()},
                new int[]{LunarNewYear.SCENE, WorldThemes.YI_PENG, WorldThemes.MID_AUTUMN}, selected, this::applyTheme);
        }
        if (all || themeCategory == 5) {
            section(content, "Scenic themes");
            galleryCards(content, new String[]{WorldThemes.art(WorldThemes.JAPANESE_SHRINE).name(),
                WorldThemes.art(WorldThemes.OLD_LONDON).name(), WorldThemes.art(WorldThemes.MANGA).name()},
                WorldThemes.JAPANESE_SHRINE, selected, this::applyTheme);
        }
        if (all) themeOptions(content);
    }

    private void festivalGallery(LinearLayout content, int selected) {
        section(content, "Festival themes");
        int harvest = scene == FestivalCalendar.BHOGI || scene == FestivalCalendar.KANUMA ? scene : FestivalCalendar.SANKRANTHI;
        int navaratri = scene >= NewFestival.NAVARATRI && NewFestival.includes(scene) ? scene : NewFestival.NAVARATRI;
        galleryCards(content, new String[]{"Diwali", "Christmas", "Halloween", "Holi", "Ugadi",
            "Ganesh Chaturthi", "Onam", "Sankranthi days", "Navaratri · Nine days"},
            new int[]{FestivalCalendar.DIWALI, FestivalCalendar.CHRISTMAS, FestivalCalendar.HALLOWEEN,
                NewFestival.HOLI, NewFestival.UGADI, NewFestival.GANESH, NewFestival.ONAM, harvest, navaratri},
            selected, style -> {
                if (style == harvest) sankranthiThemes();
                else if (style == navaratri) navaratriThemes();
                else applyTheme(style);
            });
    }

    private void themeOptions(LinearLayout content) {
        section(content, "Theme options");
        LinearLayout options = column();
        // These options wrap naturally for large font sizes rather than enforcing a fixed row height.
        options.setTag(LOCALIZED_ACTIONS);
        content.addView(options, new LinearLayout.LayoutParams(-1, -2));
        String[] modes = {"System", "Light", "Dark", "AMOLED"};
        actionTile(options, "Appearance", modes[prefs.getInt("mode", 2)], () -> appearance(modes));
        actionTile(options, "Classic", classicTheme() ? "On · Still theme" :
            "Still theme", () -> toggle("classicTheme", false));
        actionTile(options, "App wallpaper", appWallpaper().isFile()
            ? prefs.getBoolean(APP_WALLPAPER_ENABLED, true) ? "Photo in use" : "Saved photo"
            : "Choose a photo", this::appWallpaperSettings);
        actionTile(options, "Colors", "Palettes and custom accent", this::themeColors);
        actionTile(options, "Material You", prefs.getBoolean("dynamic", false)
            ? "Using your system wallpaper colors" : "Match your system wallpaper", () -> {
                prefs.edit().remove(WALLPAPER_ACCENT).apply();
                toggle("dynamic", false);
            });
        actionTile(options, "Automatic Themes", "Festivals, seasons, region and motion", this::automaticThemes);
        actionTile(options, "Community theme", "Import a theme pack or accent file", () -> pick(PICK_THEME, "*/*"));
        if (!classicTheme() && (festival >= 0 || scene == LunarNewYear.SCENE ||
            WorldThemes.includes(scene) && scene != WorldThemes.MANGA)) {
            actionTile(options, "End festival theme", "Return to your featured theme", () ->
                applyTheme(FestivalReceiver.featuredScene(prefs)));
        }
    }

    private void galleryCards(LinearLayout content, String[] names, int offset, int selected,
                              java.util.function.IntConsumer action) {
        int[] styles = new int[names.length];
        for (int index = 0; index < styles.length; index++) styles[index] = offset + index;
        galleryCards(content, names, styles, selected, action);
    }

    private void galleryCards(LinearLayout content, String[] names, int[] styles, int selected,
                              java.util.function.IntConsumer action) {
        // Two broad previews are more recognizable on phones than three narrow cards.
        // Keep the caption outside the art for reliable contrast in every appearance.
        final int columns = getResources().getConfiguration().screenWidthDp >= 600 &&
            getResources().getConfiguration().fontScale <= 1.3f ? 3 : 2;
        for (int first = 0; first < names.length; first += columns) {
            LinearLayout galleryRow = row();
            galleryRow.setGravity(Gravity.TOP);
            for (int column = 0; column < columns; column++) {
                int index = first + column;
                if (index >= names.length) {
                    galleryRow.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1));
                    continue;
                }
                final int style = styles[index];
                boolean active = style == selected;
                LinearLayout card = column();
                GradientDrawable edge = shape(panel, 21);
                edge.setStroke(dp(active ? 2 : 1), active ? accent : alpha(muted, 55));
                card.setBackground(edge);
                card.setPadding(dp(3), dp(3), dp(3), dp(8));
                FrameLayout art = new FrameLayout(this);
                art.setBackground(shape(panel, 17));
                art.setClipToOutline(true);
                art.addView(new Landscape(this, style, !dark, false, false, false,
                    background == Color.BLACK), new FrameLayout.LayoutParams(-1, -1));
                art.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                if (active) {
                    TextView mark = label("✓", 16, ink, true);
                    mark.setGravity(Gravity.CENTER);
                    mark.setBackground(shape(panel, 20));
                    FrameLayout.LayoutParams badge = new FrameLayout.LayoutParams(dp(30), dp(30), Gravity.TOP | Gravity.RIGHT);
                    badge.setMargins(0, dp(7), dp(7), 0);
                    art.addView(mark, badge);
                }
                card.addView(art, new LinearLayout.LayoutParams(-1, dp(100)));
                TextView name = label(ui(names[index]) + (active ? " ✓" : ""), 13, ink, true);
                name.setGravity(Gravity.CENTER);
                name.setPadding(dp(6), dp(8), dp(6), dp(2));
                card.addView(name, new LinearLayout.LayoutParams(-1, -2));
                card.setSelected(active);
                card.setContentDescription(ui(names[index]));
                LinearLayout.LayoutParams size = new LinearLayout.LayoutParams(0, -2, 1);
                size.setMargins(dp(4), 0, dp(4), dp(9));
                galleryRow.addView(card, size);
                click(card, () -> action.accept(style));
            }
            content.addView(galleryRow, new LinearLayout.LayoutParams(-1, -2));
        }
    }

    private void sankranthiThemes() {
        LinearLayout content = sheet("Sankranthi days");
        cards(content, new String[]{"Bhogi", "Sankranthi", "Kanuma"},
            new int[]{FestivalCalendar.BHOGI, FestivalCalendar.SANKRANTHI, FestivalCalendar.KANUMA},
            scene, style -> {
                glassDialog.dismiss();
                applyTheme(style);
            });
        showSheet(content);
    }

    private void themeColors() {
        LinearLayout content = sheet("Colors");
        for (int start = 0; start < COLORS.length; start += 5) {
            LinearLayout swatches = row();
            for (int index = start; index < start + 5; index++) {
                int value = index;
                LinearLayout choice = column();
                choice.setGravity(Gravity.CENTER);
                TextView swatch = label(!prefs.getBoolean("dynamic", false) &&
                    prefs.getInt("palette", 0) == index && !prefs.contains("accent") ? "✓" : "", 19, Color.WHITE, true);
                swatch.setGravity(Gravity.CENTER);
                int tint = color(COLORS[index]);
                swatch.setBackground(gradient(tint, mix(tint, color("#21113A"), .45f), 40));
                choice.addView(swatch, new LinearLayout.LayoutParams(dp(38), dp(38)));
                TextView name = label(PALETTES[index], 11, muted, false);
                name.setGravity(Gravity.CENTER);
                choice.addView(name);
                swatches.addView(choice, new LinearLayout.LayoutParams(0, dp(68), 1));
                click(choice, () -> {
                    prefs.edit().putInt("palette", value).remove("accent").remove(WALLPAPER_ACCENT)
                        .putBoolean("dynamic", false).apply();
                    glassDialog.dismiss();
                    render();
                });
            }
            content.addView(swatches);
        }
        actionTile(content, "Custom accent", "Choose a hex color", () -> {
            glassDialog.dismiss();
            customColor();
        });
        showSheet(content);
    }

    private void automaticThemes() {
        LinearLayout content = sheet("Automatic Themes");
        content.setTag(LOCALIZED_ACTIONS);
        actionTile(content, "Automatic festivals", enabled("autoFestival", true), () -> changeAutomatic("autoFestival", true));
        actionTile(content, "Automatic seasons", enabled("autoSeason", false), () -> changeAutomatic("autoSeason", false));
        actionTile(content, "Animated theme effects", enabled("animation", true), () -> changeAutomatic("animation", true));
        int current = prefs.getInt("seasonRegion", 0);
        actionTile(content, "Seasonal region", SeasonalThemes.REGIONS[current], () -> {
            glassDialog.dismiss();
            menu("Seasonal region", SeasonalThemes.REGIONS, current, region -> {
                prefs.edit().putInt("seasonRegion", region).apply();
                updateLauncherIcon();
                render();
                automaticThemes();
            });
        });
        if (prefs.contains("festivalOverrideDay")) actionTile(content, "Resume automatic themes", null, () -> {
            glassDialog.dismiss();
            prefs.edit().remove("festivalOverrideDay").apply();
            updateLauncherIcon();
            render();
            automaticThemes();
        });
        showSheet(content);
    }

    private void changeAutomatic(String key, boolean fallback) {
        glassDialog.dismiss();
        prefs.edit().putBoolean(key, !prefs.getBoolean(key, fallback)).apply();
        updateLauncherIcon();
        render();
        automaticThemes();
    }

    private void navaratriThemes() {
        LinearLayout content = sheet("Navaratri · Nine days");
        for (int day = 0; day < 9; day += 3) {
            String[] names = new String[3];
            for (int offset = 0; offset < 3; offset++) {
                names[offset] = (day + offset + 1) + " · " +
                    NewFestival.art(NewFestival.NAVARATRI + day + offset).name();
            }
            cards(content, names, NewFestival.NAVARATRI + day, scene, style -> {
                glassDialog.dismiss();
                applyTheme(style);
            });
        }
        showSheet(content);
    }

    private void activeThemePreview(LinearLayout content) {
        FrameLayout preview = new FrameLayout(this);
        preview.setBackground(shape(panel, 24));
        preview.setClipToOutline(true);
        boolean customWallpaper = !classicTheme() && addAppWallpaper(preview);
        if (!classicTheme() && !customWallpaper) {
            Landscape liveArtwork = addLandscape(preview, scene, motion());
            if (scene == WorldThemes.JAPANESE_SHRINE) liveArtwork.enableShrinePreview();
        }

        View shade = new View(this);
        shade.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{Color.TRANSPARENT, color("#E3171021")}));
        if (!classicTheme()) preview.addView(shade, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout caption = column();
        caption.setPadding(dp(16), 0, dp(16), dp(14));
        String captionText = SeasonalThemes.includes(scene) ? SeasonalThemes.INDIC_NAMES[scene - SeasonalThemes.FIRST]
            : festival >= 0 && scene >= NewFestival.NAVARATRI ? NewFestival.navaratriCaption(scene) : "Active theme";
        caption.addView(label(ui(classicTheme() ? "Active theme" : captionText), 12,
            classicTheme() ? ink : Color.WHITE, false));
        String label = scene < WALLPAPERS.length ? WALLPAPERS[scene] : festivalName(scene);
        if (customWallpaper) label = "Custom wallpaper";
        caption.addView(label(ui(classicTheme() ? "Classic" : label), 23,
            classicTheme() ? ink : Color.WHITE, true));
        preview.addView(caption, new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM));
        content.addView(preview, new LinearLayout.LayoutParams(-1, dp(144)));
    }

    private void applyTheme(int style) {
        ScrollView themeScroll = tab == 2 ? page.findViewById(android.R.id.list) : null;
        int scrollPosition = themeScroll == null ? 0 : themeScroll.getScrollY();
        SharedPreferences.Editor editor = prefs.edit().putInt("scene", style)
            .putBoolean("classicTheme", false)
            .putBoolean(APP_WALLPAPER_ENABLED, false)
            .putString("festivalOverrideDay", java.time.LocalDate.now().toString());
        if (style < 3) {
            editor.putInt("featuredScene", style).putString("accent", THEME_ACCENTS[style])
                .putBoolean("dynamic", false);
        }
        editor.apply();
        updateLauncherIcon();
        render();
        if (themeScroll != null && scrollPosition > 0) {
            ScrollView updated = page.findViewById(android.R.id.list);
            if (updated != null) {
                updated.getViewTreeObserver().addOnPreDrawListener(new android.view.ViewTreeObserver.OnPreDrawListener() {
                    @Override public boolean onPreDraw() {
                        updated.getViewTreeObserver().removeOnPreDrawListener(this);
                        updated.scrollTo(0, scrollPosition);
                        return true;
                    }
                });
            }
        }
    }

    private void cards(LinearLayout content, String[] names, int offset, int selected,
                       java.util.function.IntConsumer action) {
        int[] styles = new int[names.length];
        for (int i = 0; i < styles.length; i++) styles[i] = offset + i;
        cards(content, names, styles, selected, action);
    }

    private void cards(LinearLayout content, String[] names, int[] styles, int selected,
                       java.util.function.IntConsumer action) {
        LinearLayout cards = row();
        for (int i = 0; i < names.length; i++) {
            int style = styles[i];
            FrameLayout card = new FrameLayout(this);
            card.setBackground(shape(panel, 19));
            card.setClipToOutline(true);
            card.addView(new Landscape(this, style, !dark, false, false, false,
                background == Color.BLACK), new FrameLayout.LayoutParams(-1, -1));
            if ("Navaratri · Nine days".equals(names[i])) {
                FrameLayout.LayoutParams seal = new FrameLayout.LayoutParams(dp(36), dp(36), Gravity.CENTER);
                seal.bottomMargin = dp(20);
                card.addView(artworkIcon(NewFestival.art(style).icon()), seal);
            }
            TextView name = label(ui(names[i]) + (style == selected ? " ✓" : ""), 11,
                dark ? Color.WHITE : color((NewFestival.customArt(style) ? NewFestival.art(style).ink() : LIGHT_INKS[style])), true);
            name.setGravity(Gravity.CENTER);
            name.setBackgroundColor(dark ? color("#DF170E29") : alpha(color((NewFestival.customArt(style) ? NewFestival.art(style).paper() : LIGHT_PAPERS[style])), 245));
            card.addView(name, new FrameLayout.LayoutParams(-1, dp(31), Gravity.BOTTOM));
            LinearLayout.LayoutParams size = new LinearLayout.LayoutParams(0, dp(126), 1);
            if (i > 0) size.leftMargin = dp(7);
            cards.addView(card, size);
            card.setSelected(style == selected);
            click(card, () -> action.accept(style));
        }
        content.addView(cards);
    }

    private void conversationNotifications(String sender) {
        SharedPreferences options = SmsNotifications.conversationOptions(this);
        String mutedKey = SmsNotifications.optionKey(sender, "muted");
        String previewKey = SmsNotifications.optionKey(sender, "preview");
        String snoozeKey = SmsNotifications.optionKey(sender, "snoozedUntil");
        boolean muted = options.getBoolean(mutedKey, false);
        LinearLayout content = sheet("Conversation notifications");
        actionTile(content, muted ? "Unmute conversation" : "Mute conversation", null, () -> {
            options.edit().putBoolean(mutedKey, !muted).apply();
            if (!muted) SmsNotifications.cancel(this, sender);
            replaceIdentitySheet(() -> conversationNotifications(sender));
        });
        long snoozedUntil = options.getLong(snoozeKey, 0);
        if (snoozedUntil > System.currentTimeMillis()) {
            String until = java.text.DateFormat.getDateTimeInstance(java.text.DateFormat.SHORT,
                java.text.DateFormat.SHORT).format(new java.util.Date(snoozedUntil));
            actionTile(content, "End snooze", "Snoozed until " + until, () -> {
                options.edit().remove(snoozeKey).apply();
                replaceIdentitySheet(() -> conversationNotifications(sender));
            });
        } else {
            actionTile(content, "Snooze notifications", "Resume alerts automatically", () ->
                replaceIdentitySheet(() -> choose("Snooze notifications",
                    new String[]{"30 minutes", "1 hour", "8 hours", "1 day"}, -1, selection -> {
                        long[] durationMinutes = {30, 60, 480, 1440};
                        options.edit().putLong(snoozeKey, System.currentTimeMillis() +
                            durationMinutes[selection] * 60_000).apply();
                        SmsNotifications.cancel(this, sender);
                    })));
        }
        String[] previews = SmsNotifications.PREVIEW_OPTIONS;
        int preview = Math.max(0, Math.min(previews.length - 1, options.getInt(previewKey, 0)));
        actionTile(content, "Notification previews", previews[preview], () ->
            replaceIdentitySheet(() -> choose("Notification previews", previews, preview, selection -> {
                options.edit().putInt(previewKey, selection).apply();
                SmsNotifications.cancel(this, sender);
            })));
        showSheet(content);
    }

    private void smsBackup() {
        LinearLayout content = sheet("SMS backup and restore");
        section(content, "Backups include sent and received SMS, including private conversations.");
        actionTile(content, "Export encrypted SMS", "Protect a backup with a passphrase", () -> {
            if (checkSelfPermission(android.Manifest.permission.READ_SMS) != PackageManager.PERMISSION_GRANTED) {
                toast("Allow SMS access to export your message history");
                return;
            }
            glassDialog.dismiss();
            launchFilePicker(EXPORT_ENCRYPTED_SMS, new Intent(Intent.ACTION_CREATE_DOCUMENT)
                .addCategory(Intent.CATEGORY_OPENABLE).setType("application/octet-stream")
                .putExtra(Intent.EXTRA_TITLE, "Pixel-SMS-" + java.time.LocalDate.now() + ".pxsms"));
        });
        actionTile(content, "Export SMS", "Save a local JSON backup", () -> {
            if (checkSelfPermission(android.Manifest.permission.READ_SMS) != PackageManager.PERMISSION_GRANTED) {
                toast("Allow SMS access to export your message history");
                return;
            }
            glassDialog.dismiss();
            launchFilePicker(EXPORT_SMS, new Intent(Intent.ACTION_CREATE_DOCUMENT)
                .addCategory(Intent.CATEGORY_OPENABLE).setType("application/json")
                .putExtra(Intent.EXTRA_TITLE, "Pixel-SMS-" + java.time.LocalDate.now() + ".json"));
        });
        actionTile(content, "Restore encrypted SMS", "Open a passphrase-protected backup", () -> {
            if (!NativeMms.isDefault(this)) {
                toast("Set Pixel SMS as your default messaging app to restore SMS");
                return;
            }
            glassDialog.dismiss();
            pick(IMPORT_ENCRYPTED_SMS, "*/*");
        });
        actionTile(content, "Restore SMS", "Add missing SMS from a backup", () -> {
            if (!NativeMms.isDefault(this)) {
                toast("Set Pixel SMS as your default messaging app to restore SMS");
                return;
            }
            glassDialog.dismiss();
            pick(IMPORT_SMS, "application/json");
        });
        showSheet(content);
    }

    private void requestBackupPassphrase(Uri file, boolean restore) {
        int inputType = android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD;
        LinearLayout fields = new LinearLayout(this);
        fields.setOrientation(LinearLayout.VERTICAL);
        fields.setPadding(dp(24), 0, dp(24), 0);
        android.widget.EditText password = new android.widget.EditText(this);
        password.setInputType(inputType);
        password.setHint("Backup passphrase");
        password.setSaveEnabled(false);
        fields.addView(password);
        android.widget.EditText confirmation = new android.widget.EditText(this);
        if (!restore) {
            confirmation.setInputType(inputType);
            confirmation.setHint("Confirm passphrase");
            confirmation.setSaveEnabled(false);
            fields.addView(confirmation);
        }
        android.app.AlertDialog dialog = new android.app.AlertDialog.Builder(this)
            .setTitle(restore ? "Restore encrypted SMS" : "Protect your SMS backup")
            .setMessage(restore ? "Enter the passphrase to add missing SMS to this phone."
                : "Use at least 12 characters. Keep your passphrase somewhere safe. It cannot be recovered.")
            .setView(fields).setNegativeButton("Cancel", null)
            .setPositiveButton(restore ? "Restore" : "Export", null).create();
        dialog.setOnDismissListener(ignored -> {
            password.getText().clear();
            confirmation.getText().clear();
        });
        dialog.show();
        dialog.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        dialog.getButton(android.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> {
            android.text.Editable value = password.getText();
            if (value.length() < (restore ? 1 : 12)) {
                password.setError(restore ? "Enter your passphrase" : "Use at least 12 characters");
                return;
            }
            if (!restore && !android.text.TextUtils.equals(value, confirmation.getText())) {
                confirmation.setError("Passphrases do not match");
                return;
            }
            char[] passphrase = new char[value.length()];
            value.getChars(0, value.length(), passphrase, 0);
            dialog.dismiss();
            runSmsBackup(file, restore, passphrase);
        });
    }

    private void runSmsBackup(Uri file, boolean restore, char[] passphrase) {
        toast(restore ? "Restoring SMS…" : "Exporting SMS…");
        smsWorker.execute(() -> {
            String status;
            try {
                if (restore && !NativeMms.isDefault(this)) throw new SecurityException("SMS role required");
                int count = restore ? SmsBackup.restoreSms(getContentResolver(), file, passphrase)
                    : SmsBackup.exportSms(getContentResolver(), file, passphrase);
                status = (restore ? "SMS restored: " : "SMS exported: ") + count;
            } catch (Exception error) {
                status = restore ? (passphrase == null ? "Restore could not finish. Check the backup file."
                    : "Restore could not finish. Check the passphrase and backup file.")
                    : "Export could not finish. Create a new backup.";
            } finally {
                if (passphrase != null) java.util.Arrays.fill(passphrase, (char) 0);
            }
            String result = status;
            runOnUiThread(() -> {
                if (isDestroyed()) return;
                toast(result);
                if (restore) loadDeviceSms();
            });
        });
    }

    private void settings() {
        heading("Settings", null);
        LinearLayout content = scrollBody();
        if (!localConversationStorageAvailable || !carrierStateStorageAvailable || !PrivateSenders.available(this)) {
            section(content, "Some encrypted app data is unavailable. This can happen after a downgrade or when Android loses the encryption key. Pixel SMS has kept that data. Carrier messages are stored by Android.");
        }
        content.setTag(SETTINGS_GRID);
        String[] modes = {"System", "Light", "Dark", "AMOLED"};
        actionTile(content, "Appearance", modes[prefs.getInt("mode", 2)], () -> appearance(modes));
        actionTile(content, "App themes", themesEnabled() ? "On" : "Off · Classic",
            () -> toggle("themesEnabled", true));
        actionTile(content, "Fonts", prefs.getString("font", "System"), this::fontPicker);
        actionTile(content, "App icon", ICON_NAMES[activeIcon()], this::iconPicker);
        actionTile(content, "App lock", enabled("lock", false), this::appLockSettings);
        actionTile(content, "Pixel Shield", "Spam detection and blocked senders", this::pixelShieldSettings);
        if (indiaIdentity) actionTile(content, "SMS Security & TRAI India", "Pixel Identity and sender headers", this::pixelIdentitySettings);
        if (singaporeIdentity) actionTile(content, "Singapore Sender ID Registry", "gov.sg and SMS safety", this::singaporeSenderGuide);
        actionTile(content, "App language", selectedAppLanguage(), this::appLanguage);
        actionTile(content, "Scheduled SMS", "View or cancel scheduled texts", this::scheduledMessages);
        actionTile(content, "SMS backup and restore", "Export or restore carrier texts", this::smsBackup);
        actionTile(content, "Recently deleted", "Restore within 30 days", this::recentlyDeleted);
        actionTile(content, "About Pixel SMS", "Pixel SMS for Android", this::about);

        actionTile(content, "Quick Settings", "One-tap controls", this::quickSettings);
    }

    private String ui(String text) {
        return AppLanguage.text(languageColumn, text);
    }

    private void appPermissions() {
        LinearLayout content = sheet("App permissions");
        permissionDetails(content, "SMS and MMS",
            "Read SMS loads your carrier conversations, message text, sender numbers, timestamps, and read status. " +
            "Send SMS sends your texts and scheduled messages through your carrier. Receive SMS, MMS and WAP Push " +
            "deliver incoming texts and carrier multimedia alerts. When Pixel SMS is your default SMS app, Android " +
            "also lets it update your message history, for example when you mark a conversation as read or delete a message.");
        permissionDetails(content, "Contacts",
            "Read Contacts matches sender numbers to saved names and contact photos. It also lets you search " +
            "your address book in New conversation, show contact details in notifications, and recognize saved senders in spam filtering.");
        permissionDetails(content, "Phone and SIM information",
            "Read Phone State identifies active SIMs and their carrier names. Pixel SMS uses this to show your " +
            "SIM choices and send through the SIM you select.");
        permissionDetails(content, "Notifications",
            "Displays incoming messages and offers actions such as Reply, Mark as read, and Copy OTP. " +
            "Android 13 and later ask for notification permission. You can control message previews and notification access in Android settings.");
        permissionDetails(content, "Biometric unlock",
            "App lock can ask Android to authenticate you with your fingerprint or another supported biometric. " +
            "Android handles the scan and gives Pixel SMS the authentication result.");
        permissionDetails(content, "Internet and network status",
            "Android grants internet access at install time. Pixel SMS uses it for optional translation pack downloads over Wi-Fi. " +
            "With the packs installed, message translation runs on your device.");
        permissionDetails(content, "External apps and links",
            "When you choose Translate, Pixel SMS can hand the selected message text to your device translator. " +
            "External website links open in your browser.");
        permissionDetails(content, "After a restart",
            "Android tells Pixel SMS when your phone finishes restarting so the app can reschedule pending SMS and refresh festival themes.");
        permissionDetails(content, "Photos and files you select",
            "Android’s file picker gives Pixel SMS access to the individual photo, font, or theme file you choose, " +
            "for example when attaching a photo or setting a conversation wallpaper.");
        actionTile(content, "Open Android app settings", null, () -> startActivity(new Intent(
            android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", getPackageName(), null))));
        showSheet(content);
    }

    private void permissionDetails(LinearLayout content, String title, String description) {
        section(content, title);
        TextView body = label(ui(description), 14, ink, false);
        body.setPadding(dp(7), dp(2), dp(7), dp(8));
        content.addView(body);
    }

    private String selectedAppLanguage() {
        String code = prefs.getString(AppLanguage.KEY, "");
        for (int i = 0; i < AppLanguage.CODES.length; i++) {
            if (code.equals(AppLanguage.CODES[i])) return AppLanguage.NAMES[i];
        }
        return "Device language";
    }

    private static String languageName(String code) {
        return Locale.forLanguageTag(code).getDisplayLanguage();
    }

    private java.util.List<String> translationLanguages() {
        var codes = new java.util.ArrayList<>(com.google.mlkit.nl.translate.TranslateLanguage.getAllLanguages());
        codes.sort(java.util.Comparator.comparing(MainActivity::languageName, java.text.Collator.getInstance()));
        return codes;
    }

    private void appLanguage() {
        LinearLayout content = sheet("App language");
        actionTile(content, "Interface language", selectedAppLanguage(), () -> replaceIdentitySheet(this::interfaceLanguage));
        section(content, "Message translation");
        content.addView(label("Choose a target language and turn on the packs you need. English is included. Other source and target languages need their own packs.", 14, muted, false));
        actionTile(content, "Translate messages to", languageName(translationTarget()), () -> replaceIdentitySheet(this::chooseTranslationTarget));
        actionTile(content, "Translation packs", "Download or remove over Wi-Fi", () -> replaceIdentitySheet(this::translationPacks));
        quickSettingTile(content, "Translate with Google automatically", AUTO_TRANSLATE, false);
        content.addView(label("When enabled, translated text appears below the original in open conversations. You can also touch and hold one message to translate it.", 14, muted, false));
        actionTile(content, "Translation information", "Powered by Google Translate", () -> replaceIdentitySheet(this::translationInformation));
        showSheet(content);
    }

    private void chooseTranslationTarget() {
        LinearLayout content = sheet("Translate messages to");
        for (String code : translationLanguages()) {
            actionTile(content, languageName(code), code.equals(translationTarget()) ? "Selected" : null, () -> {
                prefs.edit().putString(TRANSLATION_TARGET, code).apply();
                clearTranslationResults();
                replaceIdentitySheet(this::appLanguage);
            });
        }
        showSheet(content);
    }

    private void clearTranslationResults() {
        translationRevision++;
        translated.evictAll();
        for (TranslationRow row : translationRows) row.panel().setVisibility(View.GONE);
        if (conversationScroll != null) conversationScroll.post(this::translateVisible);
    }

    private void translationPacks() {
        LinearLayout content = sheet("Translation packs");
        content.addView(label("Turn a language on to download it over Wi-Fi. Turn it off to remove the pack.", 14, muted, false));
        ScrollView scroll = new ScrollView(this);
        LinearLayout entries = column();
        scroll.addView(entries, new ScrollView.LayoutParams(-1, -2));
        content.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        showSheet(content, true);
        refreshTranslationPacks(scroll, entries, glassDialog);
    }

    private void refreshTranslationPacks(ScrollView scroll, LinearLayout entries, Dialog dialog) {
        MessageTranslation.installed(packs -> {
            if (!dialog.isShowing()) return;
            int offset = scroll.getScrollY();
            entries.removeAllViews();
            if (packs == null) {
                actionTile(entries, "Retry", null, () -> refreshTranslationPacks(scroll, entries, dialog));
                return;
            }
            for (String code : translationLanguages()) {
                String name = languageName(code);
                boolean builtIn = "en".equals(code);
                android.widget.Switch toggle = new android.widget.Switch(this);
                toggle.setText(builtIn ? name + " · Included" : name);
                toggle.setTextColor(ink);
                toggle.setPadding(dp(12), dp(6), dp(12), dp(6));
                toggle.setMinHeight(dp(48));
                toggle.setBackground(glass(15, false));
                toggle.setChecked(packs.contains(code));
                toggle.setEnabled(!builtIn && !MessageTranslation.changing(code));
                LinearLayout.LayoutParams size = new LinearLayout.LayoutParams(-1, -2);
                size.bottomMargin = dp(5);
                entries.addView(toggle, size);
                toggle.setOnCheckedChangeListener((button, checked) -> {
                    toggle.setEnabled(false);
                    toggle.setText(name + (checked ? " · Downloading…" : " · Removing…"));
                    MessageTranslation.setPack(code, checked, success -> {
                        if (success) clearTranslationResults();
                        else toast(checked ? "Download failed. Check Wi-Fi and try again." : "Could not remove the language pack");
                        refreshTranslationPacks(scroll, entries, dialog);
                    });
                });
            }
            scroll.post(() -> scroll.scrollTo(0, offset));
        });
    }

    private void translationInformation() {
        LinearLayout content = sheet("Translation information");
        content.addView(label("Pixel SMS uses Google Translate on-device models for message translation. Wi-Fi is used to download language packs. The downloaded packs process messages on the phone.", 14, ink, false));
        content.addView(label("THIS SERVICE MAY CONTAIN TRANSLATIONS POWERED BY GOOGLE. GOOGLE DISCLAIMS ALL WARRANTIES RELATED TO THE TRANSLATIONS, EXPRESS OR IMPLIED, INCLUDING ANY WARRANTIES OF ACCURACY, RELIABILITY, AND ANY IMPLIED WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT.", 13, muted, false));
        actionTile(content, "Google Translation documentation", null, () -> openTraiResource("https://docs.cloud.google.com/translate"));
        showSheet(content);
    }

    private void interfaceLanguage() {
        LinearLayout content = sheet("Interface language");
        content.setTag(LOCALIZED_ACTIONS);
        String current = prefs.getString(AppLanguage.KEY, "");
        for (int i = 0; i < AppLanguage.CODES.length; i++) {
            String code = AppLanguage.CODES[i];
            actionTile(content, AppLanguage.NAMES[i], current.equals(code) ? "✓" : null, () -> {
                prefs.edit().putString(AppLanguage.KEY, code).apply();
                clearTranslationResults();
                glassDialog.dismiss();
                render();
            });
        }
        showSheet(content);
    }

    private String senderDisplayName(JSONObject chat) {
        if (indiaIdentity && deviceChat(chat) && prefs.getBoolean(PixelIdentity.ENABLED, true) &&
                prefs.getBoolean(PixelIdentity.BUSINESS_NAMES, true)) {
            PixelIdentity.Business business = PixelIdentity.business(PixelIdentity.parse(chat.optString("rawAddress")));
            if (business != null) return business.name();
        }
        return chat.optString("name");
    }

    private void addPixelIdentity(LinearLayout row, JSONObject chat) {
        if (chat == null || !deviceChat(chat) || !prefs.getBoolean(PixelIdentity.ENABLED, true)) return;
        String sender = chat.optString("rawAddress");
        boolean governmentSg = singaporeIdentity && PixelIdentity.singaporeGovernmentSender(sender);
        PixelIdentity.Header header = indiaIdentity ? PixelIdentity.parse(sender) : null;
        if (header == null && !governmentSg) return;
        PixelIdentity.Category category = header != null && prefs.getBoolean(PixelIdentity.CATEGORIES, true) ? header.category() : null;
        int tone = androidx.core.graphics.ColorUtils.blendARGB(ink, category == null ? accent : category.color, .35f);
        View badge = new View(this) {
            private final android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);

            @Override protected void onDraw(android.graphics.Canvas canvas) {
                super.onDraw(canvas);
                float x = dp(11);
                float y = getHeight() / 2f;
                paint.setColor(tone);
                paint.setStrokeWidth(dp(2));
                paint.setStrokeCap(android.graphics.Paint.Cap.ROUND);
                canvas.drawLine(x - dp(4), y, x - dp(1), y + dp(3), paint);
                canvas.drawLine(x - dp(1), y + dp(3), x + dp(5), y - dp(3), paint);
            }
        };
        GradientDrawable bubble = glass(12, false);
        bubble.setStroke(dp(1), alpha(tone, 160));
        badge.setBackground(new android.graphics.drawable.InsetDrawable(bubble, dp(1), dp(2), dp(11), dp(2)));
        badge.setContentDescription(governmentSg ? "Recognized Singapore government sender ID" :
            "Recognized Indian SMS header" + (category == null ? "" : ", " + ui(category.label)));
        LinearLayout.LayoutParams placement = new LinearLayout.LayoutParams(dp(32), dp(24));
        placement.leftMargin = dp(3);
        row.addView(badge, placement);
        click(badge, () -> {
            if (governmentSg) singaporeSenderGuide();
            else pixelIdentityDetails(header);
        });
    }

    private void singaporeSenderGuide() {
        LinearLayout content = sheet("Singapore Sender ID Registry");
        aboutFeature(content, "gov.sg", "Singapore’s published government SMS sender ID. Pixel SMS compares the displayed sender ID on your device.");
        aboutFeature(content, "Check the message", "Consult the official guide to check the sender, agency name and message footer.");
        actionTile(content, "Official gov.sg SMS guide", null, () -> openTraiResource(PixelIdentity.SINGAPORE_GUIDE));
        showSheet(content);
    }

    private void pixelIdentityDetails(PixelIdentity.Header header) {
        LinearLayout content = sheet("Pixel Identity");
        aboutFeature(content, "Indian SMS header recognized", "Pixel Identity recognized the header format. Check sender registration in TRAI’s portal.");
        PixelIdentity.Business business = prefs.getBoolean(PixelIdentity.BUSINESS_NAMES, true) ? PixelIdentity.business(header) : null;
        if (business != null) aboutFeature(content, "Organization", business.name());
        aboutFeature(content, "Sender header", header.original());
        aboutFeature(content, "Header ID", header.id());
        if (prefs.getBoolean(PixelIdentity.CATEGORIES, true)) {
            aboutFeature(content, "Message category", header.category() == null ? "No category suffix" : header.category().label);
        }
        aboutFeature(content, "Originating telecom operator", header.operator());
        aboutFeature(content, "Originating service area", header.area());
        aboutFeature(content, "Detection method", "On-device header parsing");
        aboutFeature(content, "Message safety", "A registered sender identity does not guarantee that a message or link is safe.");
        actionTile(content, "Learn more about TRAI", null, () -> replaceIdentitySheet(this::traiHeaderGuide));
        actionTile(content, "Open Header Information Portal", null, () -> openTraiResource(PixelIdentity.PORTAL));
        if (business != null) actionTile(content, "View sender ID source", null, () -> openTraiResource(business.source()));
        showSheet(content);
    }

    private void pixelShieldSettings() {
        LinearLayout content = sheet("Pixel Shield");
        content.setTag(LOCALIZED_ACTIONS);
        quickSettingTile(content, "Automatic spam detection", SpamDetection.ENABLED, SpamDetection.DEFAULT_ENABLED);
        actionTile(content, "Spam", "Review suspected spam",
            () -> openOrganizedInbox(OrganizedInbox.SPAM));
        actionTile(content, "Muted keywords", "Silence alerts that contain your words or phrases", this::editMutedKeywords);
        actionTile(content, "Sender blocking rules", "Block prefixes or unsaved numbers", this::senderBlockingRules);
        if (indiaIdentity) actionTile(content, "Report spam or fraud", null, () -> reportMessage("", null));
        actionTile(content, "Blocked", "Manage blocked senders",
            () -> openOrganizedInbox(OrganizedInbox.BLOCKED));
        showSheet(content);
    }

    private void senderBlockingRules() {
        replaceIdentitySheet(() -> {
            LinearLayout content = sheet("Sender blocking rules");
            section(content, "Matching messages go to Spam & blocked. Unknown-number blocking uses Contacts access.");
            quickSettingTile(content, "Block unknown numbers", BlockedSenders.UNKNOWN, false);
            EditText prefixes = new EditText(this);
            prefixes.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE);
            prefixes.setHint("One sender prefix per line");
            prefixes.setMinLines(3);
            prefixes.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(1_000)});
            prefixes.setText(prefs.getString(BlockedSenders.PREFIXES, ""));
            content.addView(prefixes);
            actionTile(content, "Save sender prefixes", null, () -> {
                String value = prefixes.getText().toString().trim();
                for (String rule : value.split("\\R")) {
                    if (!rule.isBlank() && !rule.trim().matches("[+A-Za-z0-9][A-Za-z0-9 .+\\-]{1,19}")) {
                        prefixes.setError("Enter sender prefixes of 2 to 20 letters or digits");
                        return;
                    }
                }
                prefs.edit().putString(BlockedSenders.PREFIXES, value).apply();
                refreshThreadList(false);
                replaceIdentitySheet(this::pixelShieldSettings);
            });
            showSheet(content);
        });
    }

    private void reportMessage(String sender, JSONObject message) {
        replaceIdentitySheet(() -> {
            LinearLayout content = sheet("Report spam or fraud");
            actionTile(content, "Sanchar Saathi · Chakshu", "Report a suspicious communication",
                () -> openTraiResource("https://sancharsaathi.gov.in/"));
            actionTile(content, "National Cyber Crime Reporting Portal", "Report cybercrime or financial fraud",
                () -> openTraiResource("https://cybercrime.gov.in/"));
            actionTile(content, "Open 1930 in Phone", "Financial cyber fraud helpline", () -> {
                try {
                    startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:1930")));
                } catch (android.content.ActivityNotFoundException unavailable) {
                    toast("No phone app available");
                }
            });
            if (message != null && !sender.isBlank() && message.optLong("receivedAt") > 0 && !message.has("mmsId")) {
                actionTile(content, "Draft spam report to 1909", "Review the SMS before sending", () -> {
                    String date = new java.text.SimpleDateFormat("dd/MM/yy", java.util.Locale.ROOT)
                        .format(new java.util.Date(message.optLong("receivedAt")));
                    String body = message.optString("body") + ", " + sender + ", " + date;
                    glassDialog.dismiss();
                    handleLaunch(new Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:1909")).putExtra("sms_body", body));
                });
            }
            showSheet(content);
        });
    }

    private void editMutedKeywords() {
        String current;
        try {
            current = MutedKeywords.get(this);
        } catch (IllegalStateException unavailable) {
            toast("Muted keywords could not be loaded");
            return;
        }
        replaceIdentitySheet(() -> {
            LinearLayout content = sheet("Muted keywords");
            section(content, "Enter one word or phrase per line. Matching messages still appear in your inbox.");
            EditText input = new EditText(this);
            input.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE);
            input.setFilters(new android.text.InputFilter[]{
                new android.text.InputFilter.LengthFilter(MutedKeywords.MAX_LENGTH)});
            input.setMinLines(4);
            input.setHint("Words or phrases");
            input.setText(current);
            content.addView(input);
            actionTile(content, "Save muted keywords", null, () -> {
                if (MutedKeywords.set(this, input.getText().toString())) {
                    replaceIdentitySheet(this::pixelShieldSettings);
                } else {
                    toast("Muted keywords could not be saved");
                }
            });
            showSheet(content);
        });
    }

    private void pixelIdentitySettings() {
        LinearLayout content = sheet("SMS Security & TRAI India");
        content.setTag(LOCALIZED_ACTIONS);
        aboutFeature(content, "Pixel Identity", "Know who’s messaging you. Read Indian SMS header details on your phone.");
        quickSettingTile(content, "Enable Pixel Identity", PixelIdentity.ENABLED, true);
        quickSettingTile(content, "Show message categories", PixelIdentity.CATEGORIES, true);
        quickSettingTile(content, "Recognize business names", PixelIdentity.BUSINESS_NAMES, true);
        actionTile(content, "Understanding TRAI headers", "Learn how Indian SMS identification works", () -> replaceIdentitySheet(this::traiHeaderGuide));
        actionTile(content, "Sender identity database", "Version, source and availability", () -> replaceIdentitySheet(this::pixelIdentityDatabase));
        actionTile(content, "Check for database updates", "Open the live TRAI directory", () -> openTraiResource(PixelIdentity.PORTAL));
        actionTile(content, "Privacy and security", null, () -> replaceIdentitySheet(this::pixelIdentityPrivacy));
        actionTile(content, "Official TRAI resources", null, () -> replaceIdentitySheet(this::traiResources));
        showSheet(content);
    }

    private void traiHeaderGuide() {
        LinearLayout content = sheet("Understanding TRAI headers");
        LinearLayout example = column();
        example.setPadding(dp(16), dp(12), dp(16), dp(14));
        example.setBackground(glass(22, false));
        example.addView(label("Example sender header", 13, muted, false));
        TextView sample = label("AD-ABCDEF-T", 24, ink, true);
        sample.setPadding(0, dp(4), 0, dp(8));
        example.addView(sample);
        traiGuideRow(example, "A", "Originating operator", "Airtel in this example.", accent);
        traiGuideRow(example, "D", "Originating service area", "Delhi in this example.", accent);
        traiGuideRow(example, "ABCDEF", "Sender ID", "Use this part to look up the organization in TRAI’s directory.", accent);
        traiGuideRow(example, "-T", "Category suffix", "This example is transactional. Some headers have no suffix.", accent);
        content.addView(example, new LinearLayout.LayoutParams(-1, -2));
        TextView categories = label("Message categories", 18, ink, true);
        categories.setPadding(0, dp(18), 0, dp(4));
        content.addView(categories);
        for (PixelIdentity.Category category : PixelIdentity.Category.values()) {
            LinearLayout card = column();
            card.setPadding(dp(12), dp(4), dp(12), dp(4));
            card.setBackground(glass(16, false));
            traiGuideRow(card, "-" + category.suffix, category.label, category.description, category.color);
            LinearLayout.LayoutParams placement = new LinearLayout.LayoutParams(-1, -2);
            placement.topMargin = dp(6);
            content.addView(card, placement);
        }
        aboutFeature(content, "Check the sender", "Registration can help you identify the organization. Check links and requests independently.");
        actionTile(content, "Official TRAI resources", null, () -> replaceIdentitySheet(this::traiResources));
        showSheet(content);
    }

    private void traiGuideRow(LinearLayout parent, String code, String title, String description, int tone) {
        LinearLayout entry = row();
        entry.setPadding(0, dp(6), 0, dp(6));
        TextView symbol = label(code, 13, androidx.core.graphics.ColorUtils.blendARGB(ink, tone, .35f), true);
        symbol.setGravity(Gravity.CENTER);
        symbol.setBackground(glass(11, false));
        entry.addView(symbol, new LinearLayout.LayoutParams(dp(64), dp(34)));
        LinearLayout text = column();
        text.setPadding(dp(10), 0, 0, 0);
        text.addView(label(title, 15, ink, true));
        text.addView(label(description, 13, muted, false));
        entry.addView(text, new LinearLayout.LayoutParams(0, -2, 1));
        parent.addView(entry, new LinearLayout.LayoutParams(-1, -2));
    }

    private void pixelIdentityDatabase() {
        LinearLayout content = sheet("Sender identity database");
        aboutFeature(content, "Built-in sender names", "HDFC Bank, Kotak Mahindra Bank, Paytm and TRAI");
        aboutFeature(content, "Source", "Published sender IDs. Each match links to its source.");
        aboutFeature(content, "TRAI directory", "Full directory available through the official portal.");
        actionTile(content, "Open Header Information Portal", null, () -> openTraiResource(PixelIdentity.PORTAL));
        showSheet(content);
    }

    private void pixelIdentityPrivacy() {
        LinearLayout content = sheet("Privacy and security");
        aboutFeature(content, "On-device recognition", "Pixel Identity reads the SMS sender header locally. It sends no headers or message content and uses no analytics.");
        aboutFeature(content, "Official resources", "Links open in your browser. Pixel SMS does not fill in your sender header or message.");
        aboutFeature(content, "Sender identity and scams", "Header information and scam warnings serve different purposes. Check suspicious links through a source you already trust.");
        showSheet(content);
    }

    private void traiResources() {
        LinearLayout content = sheet("Official TRAI resources");
        actionTile(content, "TRAI India", null, () -> openTraiResource(PixelIdentity.TRAI));
        actionTile(content, "Header Information Portal", null, () -> openTraiResource(PixelIdentity.PORTAL));
        actionTile(content, "Registered SMS headers database", null, () -> openTraiResource(PixelIdentity.DIRECTORY));
        actionTile(content, "Report spam and unwanted messages", null, () -> openTraiResource(PixelIdentity.REPORT));
        showSheet(content);
    }

    private void replaceIdentitySheet(Runnable open) {
        glassDialog.dismiss();
        open.run();
    }

    private void openTraiResource(String url) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (android.content.ActivityNotFoundException unavailable) {
            toast("No browser available");
        }
    }

    private void quickSettings() {
        LinearLayout content = sheet("Quick Settings");
        content.setTag(QUICK_SETTINGS_GRID);
        quickSettingTile(content, "Full background", "fullBackground", true);
        quickSettingTile(content, "Liquid glass dock", "liquidGlassDock", false);
        quickSettingTile(content, "Animations", "animation", true);
        quickSettingTile(content, "Haptic feedback", "haptics", true);
        quickSettingTile(content, "Screen privacy", "secure", false);
        quickSettingTile(content, "Regular OTP auto-delete after 24 hours", "otpCleanup", false);
        actionTile(content, "Customization", "Dock glass, transparency and animations",
            () -> replaceIdentitySheet(this::customization));
        content.addView(label(ui("Delivery and pickup codes stay in your conversations until you delete them."),
            13, muted, false));
        showSheet(content);
    }

    private CharSequence quickStatus(boolean on) {
        android.text.SpannableString text = new android.text.SpannableString(on ? "ON" : "OFF");
        int tint = color(on ? (dark ? "#79E3A1" : "#176B38") : (dark ? "#FF9296" : "#A4232B"));
        text.setSpan(new android.text.style.ForegroundColorSpan(tint), 0, 1,
            android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return text;
    }

    private void customization() {
        LinearLayout content = sheet("Customization");
        content.setTag(SETTINGS_GRID);
        LinearLayout glassTile = actionTile(content, "Liquid glass dock", "OFF", null);
        LinearLayout motionTile = actionTile(content, "Dock animations", "OFF", null);
        LinearLayout transparencyHeader = row();
        transparencyHeader.setGravity(Gravity.CENTER_VERTICAL);
        TextView value = label("", 14, ink, true);
        transparencyHeader.addView(value, new LinearLayout.LayoutParams(0, -2, 1));
        android.widget.SeekBar slider = dockTransparencySlider();
        slider.setMax(100);
        slider.setProgress(dockTransparency());
        View reset = iconButton("restore", ui("Reset dock transparency"), () -> {
            slider.setProgress(DEFAULT_DOCK_TRANSPARENCY);
            saveDockTransparency(DEFAULT_DOCK_TRANSPARENCY);
        });
        transparencyHeader.addView(reset, new LinearLayout.LayoutParams(dp(48), dp(48)));
        content.addView(transparencyHeader, new LinearLayout.LayoutParams(-1, -2));
        content.addView(slider, new LinearLayout.LayoutParams(-1, dp(48)));

        FrameLayout preview = new FrameLayout(this);
        preview.setBackground(shape(background, 20));
        preview.setClipToOutline(true);
        if (!classicTheme() && !addAppWallpaper(preview)) addLandscape(preview, scene, false);
        LinearLayout sample = row();
        sample.setGravity(Gravity.CENTER_VERTICAL);
        FrameLayout.LayoutParams sampleSize = new FrameLayout.LayoutParams(-1, dp(54), Gravity.BOTTOM);
        sampleSize.setMargins(dp(10), 0, dp(10), dp(10));
        preview.addView(sample, sampleSize);
        for (int i = 0; i < SYMBOLS.length; i++) {
            FrameLayout cell = new FrameLayout(this);
            View icon = decoratedGlyph(i == 2 && !themesEnabled() ? "trash" : SYMBOLS[i], ink);
            icon.setBackground(shape(panel, 12));
            icon.setPadding(dp(5), dp(5), dp(5), dp(5));
            cell.addView(icon, new FrameLayout.LayoutParams(dp(31), dp(31), Gravity.CENTER));
            sample.addView(cell, new LinearLayout.LayoutParams(0, -1, 1));
        }
        content.addView(preview, new LinearLayout.LayoutParams(-1, dp(116)));
        GradientDrawable previewGlass = translucentDock();
        Runnable updatePreview = () -> {
            boolean enabled = glassDockEnabled();
            slider.setEnabled(enabled);
            setDockTileState(glassTile, enabled);
            setDockTileState(motionTile, prefs.getBoolean(DOCK_ANIMATIONS, true));
            value.setText(ui("Dock transparency") + " · " + slider.getProgress() + "%");
            sample.setBackground(enabled ? previewGlass : glass(36, false));
        };
        updatePreview.run();
        click(glassTile, () -> {
            prefs.edit().putBoolean("liquidGlassDock", !prefs.getBoolean("liquidGlassDock", false)).apply();
            updatePreview.run();
            renderKeepingThreadScroll();
        });
        click(motionTile, () -> {
            boolean enabled = !prefs.getBoolean(DOCK_ANIMATIONS, true);
            prefs.edit().putBoolean(DOCK_ANIMATIONS, enabled).apply();
            setDockTileState(motionTile, enabled);
            renderKeepingThreadScroll();
        });
        slider.setOnSeekBarChangeListener(new android.widget.SeekBar.OnSeekBarChangeListener() {
            private boolean dragging;

            @Override public void onProgressChanged(android.widget.SeekBar bar, int progress, boolean fromUser) {
                bar.invalidate();
                value.setText(ui("Dock transparency") + " · " + progress + "%");
                previewGlass.setColors(dockColors(progress));
                if (liveDockSurface != null) liveDockSurface.setColors(dockColors(progress));
                if (liveDockBlur != null) liveDockBlur.setAlpha(dockBlurAlpha(progress));
                if (fromUser && !dragging) saveDockTransparency(progress);
            }

            @Override public void onStartTrackingTouch(android.widget.SeekBar bar) { dragging = true; }

            @Override public void onStopTrackingTouch(android.widget.SeekBar bar) {
                dragging = false;
                saveDockTransparency(bar.getProgress());
            }
        });
        showSheet(content);
    }

    private void setDockTileState(LinearLayout tile, boolean enabled) {
        tile.setActivated(enabled);
        ((TextView) tile.getChildAt(tile.getChildCount() - 1)).setText(quickStatus(enabled));
    }

    @android.annotation.SuppressLint("AppCompatCustomView") // This activity uses the platform theme.
    private android.widget.SeekBar dockTransparencySlider() {
        android.widget.SeekBar slider = new android.widget.SeekBar(this) {
            private final android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);

            @Override protected synchronized void onDraw(android.graphics.Canvas canvas) {
                float left = getPaddingLeft();
                float right = getWidth() - getPaddingRight();
                float y = getHeight() / 2f;
                float position = left + (right - left) * getProgress() / getMax();
                canvas.save();
                if (getLayoutDirection() == View.LAYOUT_DIRECTION_RTL) {
                    canvas.scale(-1f, 1f, getWidth() / 2f, y);
                }
                int gap = dp(8);
                drawTrack(canvas, left, position - gap, y, getCurrentTextTint(), dp(10));
                drawTrack(canvas, position + gap, right, y, alpha(muted, isEnabled() ? 96 : 45), dp(10));
                if (right - position > dp(16)) {
                    paint.setColor(alpha(ink, isEnabled() ? 160 : 70));
                    canvas.drawCircle(right - dp(4), y, dp(2), paint);
                }
                paint.setColor(getCurrentTextTint());
                float halfWidth = dp(isPressed() ? 2 : 3);
                canvas.drawRoundRect(position - halfWidth, y - dp(14), position + halfWidth, y + dp(14),
                    halfWidth, halfWidth, paint);
                canvas.restore();
            }

            private int getCurrentTextTint() {
                return isEnabled() ? mix(accent, ink, .30f) : alpha(muted, 95);
            }

            private void drawTrack(android.graphics.Canvas canvas, float left, float right,
                                   float y, int tint, int height) {
                if (right <= left) return;
                paint.setColor(tint);
                float radius = Math.min(height / 2f, (right - left) / 2f);
                canvas.drawRoundRect(left, y - height / 2f, right, y + height / 2f, radius, radius, paint);
            }
        };
        slider.setThumb(null);
        slider.setProgressDrawable(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
        slider.setPadding(dp(10), 0, dp(10), 0);
        slider.setContentDescription(ui("Dock transparency"));
        return slider;
    }

    private void quickSettingTile(LinearLayout content, String title, String key, boolean fallback) {
        LinearLayout tile = actionTile(content, title, enabled(key, fallback), null);
        TextView status = (TextView) tile.getChildAt(tile.getChildCount() - 1);
        tile.setActivated(prefs.getBoolean(key, fallback));
        boolean quick = content.getTag() == QUICK_SETTINGS_GRID;
        if (quick) status.setText(quickStatus(prefs.getBoolean(key, fallback)));
        click(tile, () -> {
            boolean on = !prefs.getBoolean(key, fallback);
            prefs.edit().putBoolean(key, on).apply();
            tile.setActivated(on);
            status.setText(quick ? quickStatus(on) : ui(enabled(key, fallback)));
            if ("liquidGlassDock".equals(key)) renderKeepingThreadScroll();
            if ("secure".equals(key)) {
                updateScreenPrivacy();
                android.view.Window window = glassDialog.getWindow();
                if (on || prefs.getBoolean("lock", false)) window.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
                else window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
            }
            if ("otpCleanup".equals(key) && on) cleanUp(false);
            if (SpamDetection.ENABLED.equals(key) || BlockedSenders.UNKNOWN.equals(key)) refreshThreadList(false);
            if ("fullBackground".equals(key) && updateWallpaperMode != null) updateWallpaperMode.run();
        });
    }

    private void appearance(String[] modes) {
        LinearLayout content = sheet("Appearance");
        String[] details = classicTheme()
            ? new String[]{"Follow Android", "Light solid colors", "Dark solid colors", "True-black surfaces"}
            : new String[]{"Follow Android", "Soft daylight with a bright mountain",
                "Deep tones with a moonlit mountain", "True-black surfaces with a dimmer mountain"};
        int current = prefs.getInt("mode", 2);
        for (int i = 0; i < modes.length; i++) {
            int mode = i;
            View tile = actionTile(content, modes[i], details[i] + (i == current ? "  ✓" : ""), null);
            click(tile, () -> changeAppearance(mode, tile));
        }
        showSheet(content);
    }

    private void changeAppearance(int mode, View source) {
        int[] origin = new int[2];
        source.getLocationOnScreen(origin);
        origin[0] += source.getWidth() / 2;
        origin[1] += source.getHeight() / 2;
        glassDialog.dismiss();
        if (mode == prefs.getInt("mode", 2)) return;
        cancelAppearanceWipe();
        android.graphics.Bitmap before = captureAppearance();
        prefs.edit().putInt("mode", mode).apply();
        if (android.os.Build.VERSION.SDK_INT >= 31) syncStartupNightMode(mode);
        render();
        if (before == null) return;
        FrameLayout host = root;
        int[] offset = new int[2];
        // The new content view may not have been measured yet.
        if (host.getWidth() == 0) {
            root.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
                @Override public void onLayoutChange(View view, int l, int t, int r, int b, int oldL, int oldT, int oldR, int oldB) {
                    host.removeOnLayoutChangeListener(this);
                    if (host != root || !host.isShown() || !motion()) return;
                    host.getLocationOnScreen(offset);
                    startAppearanceWipe(host, before, origin[0] - offset[0], origin[1] - offset[1]);
                }
            });
        } else {
            host.getLocationOnScreen(offset);
            startAppearanceWipe(host, before, origin[0] - offset[0], origin[1] - offset[1]);
        }
    }

    private android.graphics.Bitmap captureAppearance() {
        int width = root.getWidth(), height = root.getHeight();
        if (!motion() || width <= 0 || height <= 0 ||
            getSystemService(android.app.ActivityManager.class).isLowRamDevice()) return null;
        float scale = Math.min(1f, 800f / Math.max(width, height));
        var snapshot = android.graphics.Bitmap.createBitmap(Math.max(1, Math.round(width * scale)),
            Math.max(1, Math.round(height * scale)), android.graphics.Bitmap.Config.ARGB_8888);
        var canvas = new android.graphics.Canvas(snapshot);
        canvas.scale(scale, scale);
        try {
            root.draw(canvas);
            return snapshot;
        } catch (IllegalArgumentException unavailable) {
            snapshot.recycle();
            return null;
        }
    }

    private void startAppearanceWipe(FrameLayout host, android.graphics.Bitmap snapshot, int x, int y) {
        AppearanceWipe wipe = new AppearanceWipe(host, snapshot, x, y);
        wipe.layout(0, 0, host.getWidth(), host.getHeight());
        host.getOverlay().add(wipe);
        appearanceWipe = ValueAnimator.ofFloat(0f, 1f);
        appearanceWipe.setDuration(310);
        appearanceWipe.setInterpolator(new android.view.animation.DecelerateInterpolator());
        appearanceWipe.addUpdateListener(animation -> wipe.reveal(animation.getAnimatedFraction()));
        appearanceWipe.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(android.animation.Animator animation) {
                host.getOverlay().remove(wipe);
                if (appearanceWipe == animation) appearanceWipe = null;
            }
        });
        appearanceWipe.start();
    }

    private void cancelAppearanceWipe() {
        if (appearanceWipe != null) appearanceWipe.cancel();
    }

    @Override public void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        if (prefs.getInt("mode", 2) == 0 && dark !=
            ((configuration.uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES)) {
            renderKeepingThreadScroll();
        }
    }

    private void syncStartupNightMode(int mode) {
        if (android.os.Build.VERSION.SDK_INT < 31) return;
        int nightMode = switch (mode) {
            case 0 -> android.app.UiModeManager.MODE_NIGHT_AUTO;
            case 1 -> android.app.UiModeManager.MODE_NIGHT_NO;
            default -> android.app.UiModeManager.MODE_NIGHT_YES;
        };
        getSystemService(android.app.UiModeManager.class).setApplicationNightMode(nightMode);
        prefs.edit().putBoolean("startupNightModeSynced", true).apply();
    }

    private Typeface bundledFace(BuiltInFont font) {
        Typeface cached = bundledFaces.get(font.name());
        if (cached != null) return cached;
        try {
            Typeface loaded = Typeface.createFromAsset(getAssets(), "fonts/" + font.file());
            bundledFaces.put(font.name(), loaded);
            return loaded;
        } catch (RuntimeException unavailable) {
            return Typeface.DEFAULT;
        }
    }

    private void fontPicker() {
        LinearLayout content = sheet("Fonts");
        String selected = prefs.getString("font", "System");
        for (String name : new String[]{"System", "Serif", "Mono"}) {
            actionTile(content, name, name.equals(selected) ? "Selected" : null, () -> selectFont(name));
        }
        for (BuiltInFont font : BUILT_IN_FONTS) {
            LinearLayout tile = actionTile(content, font.name(),
                font.name().equals(selected) ? font.description() + " ✓" : font.description(), () -> selectFont(font.name()));
            Typeface sample = bundledFace(font);
            ((TextView) tile.getChildAt(1)).setTypeface(sample, Typeface.BOLD);
            ((TextView) tile.getChildAt(2)).setTypeface(sample);
        }
        actionTile(content, "Custom", "Import a font file", () -> {
            glassDialog.dismiss();
            pick(PICK_FONT, "*/*");
        });
        actionTile(content, "Keyboard languages", "Enable Telugu typing in your keyboard", () -> {
            try { startActivity(new Intent(android.provider.Settings.ACTION_INPUT_METHOD_SUBTYPE_SETTINGS)); }
            catch (android.content.ActivityNotFoundException error) { toast("Open your keyboard’s language settings"); }
        });
        showSheet(content);
    }

    private void selectFont(String name) {
        prefs.edit().putString("font", name).apply();
        glassDialog.dismiss();
        render();
    }

    private void fontLicenses() {
        glassDialog.dismiss();
        LinearLayout content = sheet("Font licenses");
        for (BuiltInFont font : BUILT_IN_FONTS) {
            actionTile(content, font.name(), "SIL Open Font License 1.1", () -> {
                glassDialog.dismiss();
                LinearLayout notice = sheet(font.name());
                try (InputStream input = getAssets().open("licenses/" + font.notice())) {
                    String text = new String(readFile(input, 16_384), java.nio.charset.StandardCharsets.UTF_8);
                    notice.addView(label(text, 13, ink, false), new LinearLayout.LayoutParams(-1, -2));
                } catch (java.io.IOException error) {
                    section(notice, "License notice unavailable");
                }
                showSheet(notice);
            });
        }
        showSheet(content);
    }

    private void about() {
        LinearLayout content = sheet("About Pixel SMS");
        aboutFeature(content, "Messages",
            "Send and receive carrier SMS and photo MMS. Set Pixel SMS as your default messaging app for full carrier features.");
        aboutFeature(content, "Scheduled SMS",
            "Hold Send or use the conversation menu to pick a date and time. View or cancel queued texts in Settings. Android may delay delivery.");
        aboutFeature(content, "Inbox tools",
            "Search by name, number, or message. Filter, pin, favorite, and archive chats. Hold a conversation to select several. Restore items from Recently deleted for up to 30 days.");
        aboutFeature(content, "Notifications and verification codes",
            "Copy OTPs from a notification or chat. With OTP cleanup on, delivery access codes stay in the inbox until a matching delivery confirmation arrives.");
        aboutFeature(content, "Spam and privacy",
            "Block senders or enable on-device detection from Spam & blocked. App Lock uses Android credentials or biometrics. Screen privacy limits screenshots.");
        aboutFeature(content, "Make it yours",
            "Choose Light, Dark, or AMOLED. Try animated featured, festival, and seasonal themes, Material You colors, custom palettes, fonts, icons, and conversation wallpapers.");
        actionTile(content, "App permissions", "What Pixel SMS accesses and why", () -> replaceIdentitySheet(this::appPermissions));
        actionTile(content, "Privacy policy", "How Pixel SMS handles your data", this::privacyPolicy);
        actionTile(content, "Translation information", "Powered by Google Translate", () -> replaceIdentitySheet(this::translationInformation));
        actionTile(content, "Font licenses", "Credits and license text", this::fontLicenses);
        showSheet(content);
    }

    private void privacyPolicy() {
        LinearLayout content = sheet("Privacy policy");
        aboutFeature(content, "Messages and contacts",
            "Pixel SMS reads phone numbers, carrier SMS and MMS, and contact names and photos when you grant Android permissions. It uses them to show your conversations, match senders, search messages, generate notifications, and send replies. When you send a message, your mobile carrier delivers its contents and recipient information to the people you choose.");
        aboutFeature(content, "Data on your device",
            "Pixel SMS uses Android's message storage and saves app settings, scheduled messages, and inbox preferences locally. The app has no Pixel SMS account, advertising, analytics, or developer-operated messaging server. Optional App Lock uses Android's device authentication. Pixel SMS does not receive your biometric data.");
        aboutFeature(content, "Retention and deletion",
            "Recently deleted items can be restored in Pixel SMS for up to 30 days. You can cancel queued texts from Scheduled SMS. Clearing app storage removes app-specific data. Android's carrier message history can remain on the device and can be managed through your default SMS app.");
        aboutFeature(content, "Privacy questions",
            "Contact the Pixel SMS developer through github.com/orisakume/pixel-sms/issues. Please leave message contents, phone numbers, and other personal information out of public posts.");
        showSheet(content);
    }

    private void aboutFeature(LinearLayout content, String title, String description) {
        section(content, title);
        TextView details = label(description, 14, ink, false);
        details.setPadding(0, 0, 0, dp(5));
        content.addView(details, new LinearLayout.LayoutParams(-1, -2));
    }

    private int activeIcon() {
        return FestivalReceiver.icon(prefs, FestivalReceiver.scene(prefs, java.time.LocalDate.now()));
    }

    private void iconPicker() {
        LinearLayout content = sheet("Icons");
        int override = prefs.getInt("iconOverride", -1);
        actionTile(content, "Follow theme", override == -1 ? "Selected" : "Match the active theme", () -> setIcon(-1));
        for (int i = 0; i < ICON_NAMES.length; i++) {
            if (i == 9) section(content, "Festival collection");
            if (i == SeasonalThemes.FIRST_ICON) section(content, "Seasonal collection");
            int icon = i;
            actionTile(content, ICON_NAMES[i], override == i ? "Selected" : null, () -> setIcon(icon));
        }
        showSheet(content);
    }

    private void setIcon(int icon) {
        prefs.edit().putInt("iconOverride", icon).apply();
        updateLauncherIcon();
        glassDialog.dismiss();
        render();
    }

    private void updateLauncherIcon() {
        if (!contactWorker.isShutdown()) {
            contactWorker.execute(() -> FestivalReceiver.refresh(getApplicationContext(), prefs));
        }
    }

    private void lockedPage() {
        page.setGravity(Gravity.CENTER);
        TextView open = pill("Unlock Pixel SMS", true);
        open.setGravity(Gravity.CENTER);
        page.addView(open, new LinearLayout.LayoutParams(dp(180), dp(48)));
        unlockRetry = open;
        open.setVisibility(automaticUnlockPromptShown && !authenticating ? View.VISIBLE : View.INVISIBLE);
        click(open, this::unlockApp);
    }

    private void showUnlockRetry() {
        authenticating = false;
        if (locked && unlockRetry != null) unlockRetry.setVisibility(View.VISIBLE);
    }

    private void appLockSettings() {
        LinearLayout content = sheet("App lock");
        boolean enabled = prefs.getBoolean("lock", false);
        actionTile(content, "PIN, pattern or password", "Use your Android screen lock", () -> configureAppLock(false));
        actionTile(content, "Fingerprint", "Use enrolled biometrics or screen lock", () -> configureAppLock(true));
        if (enabled) actionTile(content, "Lock after leaving the app", APP_LOCK_DELAYS[appLockDelay()], () ->
            menu("Lock after leaving the app", APP_LOCK_DELAYS, appLockDelay(), choice -> {
                prefs.edit().putInt("appLockDelay", choice).apply();
                replaceIdentitySheet(this::appLockSettings);
            }));
        if (enabled) actionTile(content, "Turn off app lock", null, () -> {
            prefs.edit().putBoolean("lock", false).apply();
            UnlockAttempts.reset(prefs);
            glassDialog.dismiss();
            render();
        });
        showSheet(content);
    }

    private void configureAppLock(boolean biometric) {
        if (!getSystemService(KeyguardManager.class).isDeviceSecure()) {
            startActivity(new Intent(android.provider.Settings.ACTION_SECURITY_SETTINGS));
            return;
        }
        if (biometric && getSystemService(android.hardware.biometrics.BiometricManager.class).canAuthenticate(
                android.hardware.biometrics.BiometricManager.Authenticators.BIOMETRIC_STRONG)
                != android.hardware.biometrics.BiometricManager.BIOMETRIC_SUCCESS) {
            toast("Enroll a fingerprint in Android security settings first");
            startActivity(new Intent(android.provider.Settings.ACTION_SECURITY_SETTINGS));
            return;
        }
        prefs.edit().putBoolean("lock", true).putBoolean("lockBiometric", biometric).apply();
        glassDialog.dismiss();
        render();
        toast("App Lock is on. It locks when you leave Pixel SMS.");
    }

    private void unlockApp() {
        if (authenticating) return;
        long remaining = UnlockAttempts.remaining(prefs, System.currentTimeMillis());
        if (remaining > 0) {
            showUnlockCooldown(remaining);
            return;
        }
        if (unlockRetry != null) unlockRetry.setVisibility(View.INVISIBLE);
        if (prefs.getBoolean("lockBiometric", false)) {
            int methods = android.hardware.biometrics.BiometricManager.Authenticators.BIOMETRIC_STRONG |
                android.hardware.biometrics.BiometricManager.Authenticators.DEVICE_CREDENTIAL;
            if (getSystemService(android.hardware.biometrics.BiometricManager.class).canAuthenticate(methods)
                    == android.hardware.biometrics.BiometricManager.BIOMETRIC_SUCCESS) {
                authenticating = true;
                var promptCancellation = new android.os.CancellationSignal();
                new android.hardware.biometrics.BiometricPrompt.Builder(this)
                    .setTitle("Unlock Pixel SMS").setAllowedAuthenticators(methods).build()
                    .authenticate(promptCancellation, getMainExecutor(),
                        new android.hardware.biometrics.BiometricPrompt.AuthenticationCallback() {
                            @Override public void onAuthenticationSucceeded(
                                    android.hardware.biometrics.BiometricPrompt.AuthenticationResult result) {
                                finishAppUnlock();
                            }
                            @Override public void onAuthenticationError(int code, CharSequence message) {
                                showUnlockRetry();
                            }
                            @Override public void onAuthenticationFailed() {
                                long delay = UnlockAttempts.failure(prefs, System.currentTimeMillis());
                                if (delay > 0) {
                                    promptCancellation.cancel();
                                    showUnlockCooldown(delay);
                                }
                            }
                        });
                return;
            }
        }
        Intent verify = getSystemService(KeyguardManager.class)
            .createConfirmDeviceCredentialIntent("Unlock Pixel SMS", "Confirm your device screen lock");
        if (verify == null) { showUnlockRetry(); toast("Device screen lock is unavailable"); return; }
        authenticating = true;
        startActivityForResult(verify, UNLOCK);
    }

    private void finishAppUnlock() {
        authenticating = false;
        UnlockAttempts.reset(prefs);
        locked = false;
        if (!openNotifiedConversation()) render();
        openExternalComposer();
    }

    private void showUnlockCooldown(long delay) {
        showUnlockRetry();
        toast("Try unlocking again in " + ((delay + 999) / 1000) + " seconds");
    }

    private void customColor() {
        LinearLayout content = sheet("Custom accent");
        EditText hex = glassInput("#B95BF2");
        content.addView(hex, new LinearLayout.LayoutParams(-1, dp(50)));
        actionTile(content, "Apply color", "Use a six-digit hex color", () -> {
            String value = hex.getText().toString().trim();
            if (!validColor(value)) { hex.setError("Use a six-digit hex color"); return; }
            prefs.edit().putString("accent", value).remove(WALLPAPER_ACCENT).putBoolean("dynamic", false).apply();
            glassDialog.dismiss();
            render();
        });
        showSheet(content);
    }

    private static boolean validColor(String value) { return value.matches("#[0-9a-fA-F]{6}"); }

    private File appWallpaper() {
        return new File(getFilesDir(), APP_WALLPAPER);
    }

    private android.graphics.Bitmap currentAppWallpaper() {
        if (!prefs.getBoolean(APP_WALLPAPER_ENABLED, true)) return null;
        if (customAppWallpaper == null && appWallpaper().isFile()) {
            customAppWallpaper = android.graphics.BitmapFactory.decodeFile(appWallpaper().getPath());
        }
        return customAppWallpaper;
    }

    private Landscape attachSharedWallpaper(FrameLayout host) {
        if (classicTheme()) return null;
        WallpaperStyle style = new WallpaperStyle(scene, dark, background == Color.BLACK, wideWindow(),
            motion(), currentAppWallpaper());
        if (!style.equals(sharedWallpaperStyle)) {
            sharedWallpaperStyle = style;
            sharedWallpaperArt = new FrameLayout(this);
            sharedWallpaperArt.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
            if (style.photo() == null) {
                sharedWallpaperArt.addView(new Landscape(this, style.scene(), !style.dark(), style.motion(),
                    style.wide(), false, style.amoled()), new FrameLayout.LayoutParams(-1, -1));
            } else addWallpaperPhoto(sharedWallpaperArt, style.photo());
        }
        if (sharedWallpaperArt.getParent() instanceof ViewGroup previous) previous.removeView(sharedWallpaperArt);
        host.addView(sharedWallpaperArt, new FrameLayout.LayoutParams(-1, -1));
        return sharedWallpaperArt.getChildAt(0) instanceof Landscape landscape ? landscape : null;
    }

    private boolean addAppWallpaper(FrameLayout host) {
        android.graphics.Bitmap photo = currentAppWallpaper();
        if (photo == null) return false;
        addWallpaperPhoto(host, photo);
        return true;
    }

    private void addWallpaperPhoto(FrameLayout host, android.graphics.Bitmap photo) {
        ImageView image = new ImageView(this);
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        image.setImageBitmap(photo);
        host.addView(image, new FrameLayout.LayoutParams(-1, -1));
    }

    private void appWallpaperSettings() {
        LinearLayout content = sheet("Custom app wallpaper");
        content.addView(label(ui("Use a photo across the app. Individual chat wallpapers take priority."),
            14, ink, false));
        boolean hasPhoto = appWallpaper().isFile();
        actionTile(content, hasPhoto ? "Replace photo" : "Choose a photo", null, () -> {
            glassDialog.dismiss();
            pick(PICK_APP_WALLPAPER, "image/*");
        });
        if (hasPhoto) {
            boolean enabled = prefs.getBoolean(APP_WALLPAPER_ENABLED, true);
            actionTile(content, enabled ? "Use theme wallpaper" : "Use saved photo", null, () -> {
                prefs.edit().putBoolean(APP_WALLPAPER_ENABLED, !enabled).apply();
                glassDialog.dismiss();
                renderKeepingThreadScroll();
            });
        }
        showSheet(content);
    }

    private void saveAppWallpaper(byte[] bytes) throws java.io.IOException {
        android.graphics.Bitmap wallpaper = android.graphics.ImageDecoder.decodeBitmap(
            android.graphics.ImageDecoder.createSource(java.nio.ByteBuffer.wrap(bytes)), (decoder, info, source) -> {
                int width = info.getSize().getWidth();
                int height = info.getSize().getHeight();
                if ((long) width * height > 40_000_000) throw new IllegalArgumentException("Photo is too large");
                float scale = Math.min(1f, 1600f / Math.max(width, height));
                decoder.setTargetSize(Math.max(1, Math.round(width * scale)), Math.max(1, Math.round(height * scale)));
                decoder.setAllocator(android.graphics.ImageDecoder.ALLOCATOR_SOFTWARE);
            });
        java.nio.file.Path staged = Files.createTempFile(getFilesDir().toPath(), "wallpaper-", ".webp");
        try {
            try (java.io.OutputStream output = Files.newOutputStream(staged)) {
                if (!wallpaper.compress(android.graphics.Bitmap.CompressFormat.WEBP_LOSSY, 90, output)) {
                    throw new java.io.IOException("Could not save wallpaper");
                }
            }
            Files.move(staged, appWallpaper().toPath(), java.nio.file.StandardCopyOption.ATOMIC_MOVE,
                java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            customAppWallpaper = wallpaper;
        } finally {
            Files.deleteIfExists(staged);
        }
    }

    private void pick(int request, String mime) {
        Intent picker = new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType(mime);
        launchFilePicker(request, picker);
    }

    private void launchFilePicker(int request, Intent picker) {
        try {
            picking = true;
            startActivityForResult(picker, request);
        } catch (android.content.ActivityNotFoundException error) {
            picking = false;
            toast("File picker is unavailable");
        }
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request == DEFAULT_SMS_ROLE) {
            if (result == RESULT_OK) connectDeviceSms();
            if (result == RESULT_OK || setupPermissionStep >= 0) requestSmsSetupPermissions();
            return;
        }
        if (request == UNLOCK) {
            authenticating = false;
            if (result == RESULT_OK) finishAppUnlock();
            else showUnlockRetry();
            return;
        }
        picking = false;
        if (result != RESULT_OK || data == null || data.getData() == null || locked) return;
        if (request == PICK_CONTACT) { openPickedContact(data.getData()); return; }
        if (request == EXPORT_ENCRYPTED_SMS || request == IMPORT_ENCRYPTED_SMS) {
            requestBackupPassphrase(data.getData(), request == IMPORT_ENCRYPTED_SMS);
            return;
        }
        if (request == EXPORT_SMS) {
            runSmsBackup(data.getData(), false, null);
            return;
        }
        if (request == IMPORT_SMS) {
            new android.app.AlertDialog.Builder(this).setTitle("Restore SMS?")
                .setMessage("Add missing messages to your phone's SMS history. Private conversation settings are not part of the backup.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Restore", (dialog, which) -> runSmsBackup(data.getData(), true, null)).show();
            return;
        }
        try (InputStream input = getContentResolver().openInputStream(data.getData())) {
            int limit = request == PICK_THEME ? 4_000_000 : 12_000_000;
            byte[] bytes = readFile(input, limit);
            if (bytes.length == 0 || bytes.length > limit) throw new IllegalArgumentException("Invalid file size");
            if (request == PICK_THEME) {
                importTheme(bytes);
            } else if (request == PICK_FONT) {
                File staged = new File(getFilesDir(), "font-import");
                Files.write(staged.toPath(), bytes);
                try {
                    Typeface.createFromFile(staged);
                    Files.move(staged.toPath(), new File(getFilesDir(), "font").toPath(),
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                    prefs.edit().putString("font", "Custom").apply();
                } finally { staged.delete(); }
            } else if (request == PICK_APP_WALLPAPER) {
                saveAppWallpaper(bytes);
                prefs.edit().putBoolean(APP_WALLPAPER_ENABLED, true).remove(WALLPAPER_ACCENT).apply();
            } else if ((request == PICK_WALLPAPER || request == PICK_IMAGE) && selectedChat >= 0) {
                android.graphics.BitmapFactory.Options options = new android.graphics.BitmapFactory.Options();
                options.inJustDecodeBounds = true;
                android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.length, options);
                if (options.outWidth < 1 || options.outHeight < 1 ||
                    (long) options.outWidth * options.outHeight > 25_000_000) {
                    throw new IllegalArgumentException("Invalid photo");
                }
                String name = (request == PICK_IMAGE ? "photo-" : "wallpaper-") + java.util.UUID.randomUUID();
                Files.write(new File(getFilesDir(), name).toPath(), bytes);
                if (request == PICK_IMAGE) attachment = name;
                else {
                    JSONObject chat = conversations.optJSONObject(selectedChat);
                    setChatWallpaper(chat, -1, name);
                }
            }
            render();
        } catch (Exception error) { toast("Could not import this file"); }
    }

    private void importTheme(byte[] bytes) throws java.io.IOException, JSONException {
        JSONObject theme = new JSONObject(new String(bytes, java.nio.charset.StandardCharsets.UTF_8));
        String accent = theme.getString("accent");
        if (!validColor(accent)) throw new IllegalArgumentException("Invalid accent");
        SharedPreferences.Editor appearance = prefs.edit();
        if (theme.has("wallpaper")) {
            byte[] wallpaper = android.util.Base64.decode(theme.getString("wallpaper"), android.util.Base64.DEFAULT);
            saveAppWallpaper(wallpaper);
            appearance.putInt("mode", 2).putInt("scene", 1).putInt("featuredScene", 1)
                .putBoolean(APP_WALLPAPER_ENABLED, true)
                .putString(WALLPAPER_ACCENT, accent)
                .putBoolean("autoFestival", false).putBoolean("autoSeason", false)
                .putBoolean("fullBackground", true);
        } else {
            appearance.putString("accent", accent).remove(WALLPAPER_ACCENT).putBoolean("dynamic", false);
        }
        appearance.apply();
    }

    private void migrateDoomsdayAccent() {
        // The first Doomsday pack stored its known accent as a global preference.
        if (!prefs.contains(WALLPAPER_ACCENT) && "#5DCF8A".equals(prefs.getString("accent", ""))
            && appWallpaper().isFile()) {
            prefs.edit().putString(WALLPAPER_ACCENT, "#5DCF8A")
                .putString("accent", THEME_ACCENTS[FestivalReceiver.featuredScene(prefs)]).apply();
        }
    }

    static byte[] readFile(InputStream input, int limit) throws java.io.IOException {
        try (java.io.ByteArrayOutputStream output = new java.io.ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int count;
            while ((count = input.read(buffer)) != -1) {
                if (output.size() + count > limit) throw new java.io.IOException("File exceeds size limit");
                output.write(buffer, 0, count);
            }
            return output.toByteArray();
        }
    }

    private void choose(String title, String[] options, int selected, java.util.function.IntConsumer change) {
        menu(title, options, selected, change);
    }

    private void menu(String title, String[] options, int selected, java.util.function.IntConsumer change) {
        LinearLayout content = sheet(title);
        content.setTag(LOCALIZED_ACTIONS);
        for (int index = 0; index < options.length; index++) {
            int value = index;
            actionTile(content, options[index], index == selected ? "Selected" : null, () -> {
                glassDialog.dismiss();
                change.accept(value);
            });
        }
        showSheet(content);
    }

    private LinearLayout sheet(String title) {
        LinearLayout content = column();
        content.setPadding(dp(14), dp(8), dp(14), dp(10));
        content.setFocusableInTouchMode(true);
        LinearLayout heading = row();
        TextView text = label(ui(title), 22, ink, true);
        text.setPadding(dp(7), 0, 0, 0);
        heading.addView(text, new LinearLayout.LayoutParams(0, -2, 1));
        heading.addView(iconButton("close", "Close options", () -> glassDialog.dismiss()));
        content.addView(heading, new LinearLayout.LayoutParams(-1, dp(55)));
        return content;
    }

    private void showSheet(LinearLayout content) {
        showSheet(content, false);
    }

    private void showSheet(LinearLayout content, boolean fixedHeader) {
        glassDialog = new Dialog(this);
        View surface;
        if (fixedHeader) surface = content;
        else {
            ScrollView sheetScroll = new ScrollView(this) {
            @Override protected void onMeasure(int width, int height) {
                int limit = (int) (getWindowManager().getCurrentWindowMetrics().getBounds().height() * .82f);
                if (View.MeasureSpec.getMode(height) != View.MeasureSpec.UNSPECIFIED) {
                    limit = Math.min(limit, View.MeasureSpec.getSize(height));
                }
                    super.onMeasure(width, View.MeasureSpec.makeMeasureSpec(limit, View.MeasureSpec.AT_MOST));
                }
            };
            sheetScroll.setVerticalScrollBarEnabled(false);
            sheetScroll.addView(content);
            surface = sheetScroll;
        }
        surface.setBackground(glass(32, false));
        surface.setClipToOutline(true);
        glassDialog.setContentView(surface);
        glassDialog.setCanceledOnTouchOutside(true);
        android.view.Window window = glassDialog.getWindow();
        if (prefs.getBoolean("secure", false) || prefs.getBoolean("lock", false) ||
                privateFolderShowing || unlockedPrivateSender != null) {
            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        }
        window.setBackgroundDrawableResource(android.R.color.transparent);
        window.setDimAmount(.40f);
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE |
            WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
        glassDialog.show();
        android.graphics.Rect bounds = getWindowManager().getCurrentWindowMetrics().getBounds();
        window.setLayout(Math.min(Math.max(dp(120), bounds.width() - dp(24)), dp(wideWindow() ? 560 : 470)),
            fixedHeader ? (int) (bounds.height() * .82f) : -2);
        window.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        WindowManager.LayoutParams params = window.getAttributes();
        params.y = dp(12);
        window.setAttributes(params);
        if (motion()) {
            surface.setTranslationY(dp(42));
            surface.setAlpha(.35f);
            surface.animate().translationY(0).alpha(1).setDuration(250)
                .setInterpolator(new android.view.animation.DecelerateInterpolator()).start();
        }
        content.requestFocus();
    }

    private void heading(String title, String subtitle) {
        LinearLayout wrap = column();
        wrap.setPadding(dp(22), dp(11), dp(22), dp(12));
        wrap.addView(label(ui(title), 28, ink, true));
        if (subtitle != null) wrap.addView(label(subtitle, 13, muted, false));
        page.addView(wrap);
    }

    private LinearLayout scrollBody() {
        ScrollView scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout.LayoutParams viewport = new LinearLayout.LayoutParams(-1, 0, 1);
        int dockTop = dockHeight() + 9;
        if (festivalDockMotion()) {
            if (scene == FestivalCalendar.CHRISTMAS) dockTop = Math.max(dockTop, 100);
            if (NewFestival.includes(scene) && scene != NewFestival.UGADI && !festivalDockHasBottomLane()) {
                dockTop = Math.max(dockTop, 120);
            }
        }
        viewport.bottomMargin = dp(dockTop + 6);
        page.addView(scroll, viewport);
        LinearLayout body = column();
        body.setPadding(dp(18), dp(3), dp(18), dp(10));
        scroll.addView(body);
        return body;
    }

    private int dockHeight() {
        return festivalDockHasBottomLane() ? 87 : 66;
    }

    private void section(LinearLayout content, String title) {
        TextView text = label(ui(title), 18, ink, true);
        text.setPadding(0, dp(15), 0, dp(9));
        content.addView(text);
    }

    private LinearLayout actionTile(LinearLayout content, String title, String detail, Runnable action) {
        View last = content.getChildCount() == 0 ? null : content.getChildAt(content.getChildCount() - 1);
        LinearLayout tiles;
        if (last instanceof LinearLayout previous && last.getTag() == ACTION_GRID_ROW
                && previous.getChildCount() == 1) {
            tiles = previous;
        } else {
            tiles = row();
            tiles.setGravity(Gravity.TOP);
            tiles.setWeightSum(2);
            tiles.setTag(ACTION_GRID_ROW);
            tiles.setPadding(0, dp(5), 0, dp(4));
            content.addView(tiles, new LinearLayout.LayoutParams(-1, -2));
        }
        LinearLayout tile = column();
        tile.setGravity(Gravity.CENTER_HORIZONTAL);
        boolean settingsTile = content.getTag() == SETTINGS_GRID || content.getTag() == QUICK_SETTINGS_GRID ||
            tab == 3 && selectedChat < 0 && !locked;
        tile.setPadding(dp(7), dp(settingsTile ? 7 : 10), dp(7), dp(settingsTile ? 7 : 9));
        tile.setMinimumHeight(dp(86));
        boolean selected = "Selected".equals(detail) || detail != null && detail.endsWith("✓");
        tile.setSelected(selected);
        tile.setBackground(glass(21, selected));
        LinearLayout.LayoutParams position = new LinearLayout.LayoutParams(0, settingsTile ? dp(104) : -2, 1);
        position.leftMargin = dp(3);
        position.rightMargin = dp(3);
        tiles.addView(tile, position);

        String icon = actionIcon(title);
        View art;
        int iconIndex = java.util.Arrays.asList(ICON_NAMES).indexOf(title);
        int artwork = iconIndex >= 0 ? ICONS[iconIndex] : 0;
        boolean previewIcon = artwork == 0 && ActionIcons.resource(title) != 0;
        int tileArt = classicTheme() || artwork != 0 ? 0 : TileIcons.forTitle(title);
        if (artwork != 0) art = artworkIcon(artwork);
        else if (previewIcon) {
            art = ActionIcons.create(this, title, ink, accent, dark, prefs.getInt("mode", 2) == 3, selected);
        } else if (tileArt != 0) {
            ImageView image = new ImageView(this);
            image.setScaleType(ImageView.ScaleType.FIT_CENTER);
            image.setImageResource(tileArt);
            art = image;
        }
        else if ("shield".equals(icon)) art = new Glyph(this, icon, color(dark ? "#FF898C" : "#A7222F"));
        else art = decoratedGlyph(icon, selected ? color("#231127") : ink);
        art.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        int artSize = dp(previewIcon || tileArt != 0 ? 37 : artwork == 0 ? 29 : settingsTile ? 38 : 54);
        tile.addView(art, new LinearLayout.LayoutParams(artSize, artSize));
        tile.setOnTouchListener((view, event) -> {
            int type = event.getActionMasked();
            if (type == android.view.MotionEvent.ACTION_DOWN && view.isClickable() && motion()) {
                art.animate().scaleX(.87f).scaleY(.87f).rotation(-5f).setDuration(85).start();
            } else if (type == android.view.MotionEvent.ACTION_UP || type == android.view.MotionEvent.ACTION_CANCEL) {
                if (art.getScaleX() != 1f || art.getRotation() != 0f || motion()) {
                    art.animate().scaleX(1f).scaleY(1f).rotation(0f).setDuration(145).start();
                }
            }
            return false;
        });
        boolean localized = settingsTile || content.getTag() == LOCALIZED_ACTIONS;
        TextView name = label(localized ? ui(title) : title, 14, selected ? color("#231127") : ink, true);
        if ("SMS Security & TRAI India".equals(title)) name.setTextColor(color(dark ? "#FF898C" : "#A7222F"));
        name.setGravity(Gravity.CENTER);
        name.setPadding(0, dp(4), 0, 0);
        if (settingsTile) {
            name.setMaxLines(2);
            name.setEllipsize(android.text.TextUtils.TruncateAt.END);
        }
        tile.addView(name, new LinearLayout.LayoutParams(-1, -2));
        if (detail != null) {
            TextView state = label(localized ? ui(detail) : detail, 11, selected ? color("#453044") : muted, false);
            state.setGravity(Gravity.CENTER);
            if (settingsTile) {
                state.setMaxLines(2);
                state.setEllipsize(android.text.TextUtils.TruncateAt.END);
            }
            tile.addView(state, new LinearLayout.LayoutParams(-1, -2));
        }
        if (action != null) click(tile, action);
        return tile;
    }

    private static String actionIcon(String title) {
        return switch (title) {
            case "Search messages" -> "search";
            case "New conversation", "Open conversation" -> "compose";
            case "Themes", "End festival theme" -> "grid";
            case "Settings", "System" -> "settings";
            case "Liquid glass dock" -> "grid";
            case "Appearance", "Light", "Material You" -> "sun";
            case "App themes" -> "grid";
            case "Colors", "Classic", "Automatic Themes" -> "sparkle";
            case "Community theme", "Recognize business names", "Sender blocking rules" -> "people";
            case "App language", "Interface language", "Translate messages to", "Show message categories" -> "chat";
            case "Translation information", "Understanding TRAI headers", "Official TRAI resources" -> "info";
            case "Pixel Shield", "Automatic spam detection", "Privacy and security", "Enable Pixel Identity" -> "shield";
            case "Muted keywords" -> "filter";
            case "SMS backup and restore", "Restore SMS", "Restore encrypted SMS", "Translation packs" -> "restore";
            case "Export SMS", "Export encrypted SMS" -> "folder";
            case "OTP auto-delete after 24 hours", "Scheduled SMS" -> "time";
            case "Fingerprint", "PIN, pattern or password", "Private conversations" -> "lock";
            case "Dark", "AMOLED" -> "moon";
            case "Fonts", "Serif", "Mono", "Custom" -> "font";
            case "App icon", "Conversation wallpaper", "Choose a photo", "Follow app theme", "Full background" -> "image";
            case "Animations" -> "sparkle";
            case "Haptic feedback" -> "vibrate";
            case "Screen privacy", "App lock", "App permissions", "Open Android app settings" -> "lock";
            case "About Pixel SMS" -> "info";
            case "Customization" -> "settings";
            case "Dock animations" -> "sparkle";
            case "App wallpaper", "Custom app wallpaper", "Replace photo", "Use theme wallpaper" -> "image";
            case "SMS Security & TRAI India", "Spam" -> "shield";
            case "Blocked" -> "lock";
            case "Filter conversations", "Category", "Personal", "OTP", "Updates" -> "filter";
            case "Unread", "Mark as unread", "SMS", "MMS", "Internet" -> "chat";
            case "Copy text", "Copy OTP" -> "copy";
            case "Recently deleted", "Delete message", "Move to recently deleted", "Delete permanently", "Delete selected" -> "trash";
            case "Pin", "Unpin", "Pin conversation", "Unpin conversation" -> "pin";
            case "Add to favorites", "Remove from favorites" -> "favorite";
            case "Restore", "Restore selected" -> "restore";
            case "Clear selection" -> "close";
            case "Back to recently deleted" -> "back";
            case "Choose contact" -> "people";
            case "Mark as read" -> "chat";
            case "Custom accent", "Apply color" -> "sun";
            case "Mark all as read" -> "check";
            case "Select conversations" -> "grid";
            case "Archived", "Archive", "Unarchive" -> "folder";
            case "Spam & blocked", "Block sender", "Unblock sender" -> "lock";
            case "Scheduled messages" -> "time";
            default -> "grid";
        };
    }

    private TextView pill(String text, boolean active) {
        TextView view = label(ui(text), 13, ink, active);
        view.setGravity(Gravity.CENTER);
        styleChip(view, active);
        return view;
    }

    private void styleChip(TextView view, boolean active) {
        view.setTextColor(active ? color("#231127") : ink);
        view.setBackground(glass(27, active));
        view.setSelected(active);
    }

    private View iconButton(String icon, String description, Runnable action) {
        return festivalButton(icon, description, false, action);
    }

    private View festivalButton(String icon, String description, boolean active, Runnable action) {
        FrameLayout button = new FrameLayout(this);
        button.setLayoutParams(new LinearLayout.LayoutParams(dp(46), dp(46)));
        button.setBackground(glass(active ? 24 : 23, active));
        button.setContentDescription(ui(description));
        int size = active ? dp(33) : dp(30);
        button.addView(decoratedGlyph(icon, active ? color("#231127") : ink),
            new FrameLayout.LayoutParams(size, size, Gravity.CENTER));
        click(button, action);
        return button;
    }

    private View decoratedGlyph(String icon, int tint) {
        if (classicTheme()) return new Glyph(this, icon, tint);
        if (scene == WorldThemes.MANGA) {
            String artwork = switch (icon) {
                case "chat" -> "manga_chat";
                case "grid" -> "manga_grid";
                default -> icon;
            };
            int tone = Math.round(Color.luminance(tint) * 255);
            return new Glyph(this, artwork, Color.rgb(tone, tone, tone), true);
        }
        if (scene == WorldThemes.OLD_LONDON && !icon.equals("back") && !icon.equals("close")) {
            String londonIcon = switch (icon) {
                case "chat" -> "london_post";
                case "people" -> "london_bus";
                case "grid" -> "london_eye";
                case "settings" -> "london_clock";
                case "search" -> "london_search";
                case "compose" -> "london_quill";
                default -> icon;
            };
            return new Glyph(this, londonIcon, tint);
        }
        if (scene == WorldThemes.JAPANESE_SHRINE) {
            View shrineIcon = ShrineScene.icon(this, icon, tint);
            if (shrineIcon != null) return shrineIcon;
            if (!icon.equals("back") && !icon.equals("close")) {
                FrameLayout decorated = new FrameLayout(this);
                decorated.addView(new Glyph(this, icon, tint), new FrameLayout.LayoutParams(-1, -1));
                decorated.addView(ShrineScene.icon(this, "sakura", tint),
                    new FrameLayout.LayoutParams(dp(11), dp(11), Gravity.TOP | Gravity.RIGHT));
                return decorated;
            }
        }
        if (icon.equals("search") && (NewFestival.includes(scene) || SeasonalThemes.includes(scene))) {
            return new FestivalScenes.Search(this, scene, motion());
        }
        if (scene == FestivalCalendar.CHRISTMAS && icon.equals("chat")) return new Glyph(this, icon, tint);
        if (scene == FestivalCalendar.CHRISTMAS && icon.equals("people")) return new FestivalGlyph(this, 1, "snowman");
        if (icon.equals("search") && (scene == FestivalCalendar.CHRISTMAS || scene == FestivalCalendar.DIWALI)) {
            ImageView glass = new ImageView(this);
            glass.setImageResource(scene == FestivalCalendar.CHRISTMAS ? R.drawable.christmas_search_glass :
                R.drawable.diwali_search_glass);
            return glass;
        }
        if (scene == FestivalCalendar.DIWALI && icon.equals("people")) return artworkIcon(R.drawable.people_diwali);
        if (festival < 0 && !SeasonalThemes.includes(scene) || icon.equals("back") || icon.equals("close")) return new Glyph(this, icon, tint);
        if (scene == FestivalCalendar.HALLOWEEN && icon.equals("people")) return new FestivalGlyph(this, festival, icon);
        FrameLayout wrap = new FrameLayout(this);
        Glyph glyph = new Glyph(this, icon, tint);
        FrameLayout.LayoutParams glyphSize = new FrameLayout.LayoutParams(dp(22), dp(22), Gravity.LEFT | Gravity.BOTTOM);
        wrap.addView(glyph, glyphSize);
        View decoration = NewFestival.customArt(scene)
            ? new FestivalScenes.Mark(this, scene, NewFestival.includes(scene) && motion())
            : new FestivalGlyph(this, festival, icon);
        wrap.addView(decoration, new FrameLayout.LayoutParams(dp(15), dp(15), Gravity.TOP | Gravity.RIGHT));
        return wrap;
    }

    @android.annotation.SuppressLint("AppCompatCustomView") // This activity uses the platform theme.
    private ImageView artworkIcon(int resource) {
        float zoom;
        if (resource == R.drawable.people_diwali) zoom = 1.40f;
        else if (resource == R.drawable.art_christmas || resource == R.drawable.art_diwali) zoom = 1.25f;
        else if (resource == R.drawable.art_sakura || resource == R.drawable.art_sankranthi ||
            resource == R.drawable.art_kanuma) zoom = 1.13f;
        else zoom = 1f;
        ImageView icon = new ImageView(this) {
            @Override protected void onSizeChanged(int w, int h, int oldW, int oldH) {
                super.onSizeChanged(w, h, oldW, oldH);
                android.graphics.drawable.Drawable image = getDrawable();
                if (image == null || w <= 0 || h <= 0) return;
                float width = image.getIntrinsicWidth(), height = image.getIntrinsicHeight();
                if (width <= 0 || height <= 0) return;
                float scale = Math.max(w / width, h / height) * zoom;
                android.graphics.Matrix matrix = new android.graphics.Matrix();
                matrix.setScale(scale, scale);
                matrix.postTranslate((w - width * scale) / 2, (h - height * scale) / 2);
                setImageMatrix(matrix);
            }
        };
        icon.setScaleType(ImageView.ScaleType.MATRIX);
        icon.setBackground(shape(panel, 9));
        icon.setClipToOutline(true);
        icon.setImageResource(resource);
        return icon;
    }

    private boolean motion() {
        return prefs.getBoolean("animation", true) && ValueAnimator.areAnimatorsEnabled()
            && !getSystemService(android.os.PowerManager.class).isPowerSaveMode();
    }

    private TextView label(String value, float size, int color, boolean bold) {
        TextView label = containsEmojiSequence(value) ? new androidx.emoji2.widget.EmojiTextView(this) : new TextView(this);
        label.setText(value);
        label.setTextSize(size);
        label.setTextColor(color);
        label.setTypeface(face, bold ? Typeface.BOLD : Typeface.NORMAL);
        return label;
    }

    private static boolean containsEmojiSequence(String value) {
        for (int i = 0; i < value.length(); i++) {
            char character = value.charAt(i);
            if (Character.isSurrogate(character) || character == '\ufe0f' || character == '\u20e3') return true;
        }
        return false;
    }

    private EditText input(String hint) {
        EditText field = new androidx.emoji2.widget.EmojiEditText(this);
        field.setSingleLine();
        field.setHint(ui(hint));
        field.setTextColor(ink);
        field.setHintTextColor(muted);
        field.setTypeface(face);
        field.setBackgroundTintList(android.content.res.ColorStateList.valueOf(accent));
        return field;
    }

    private TextView timestampLabel(String value, int size, boolean lightSurface) {
        TextView time = label(value, size, lightSurface ? color("#201926") : Color.WHITE, true);
        time.setShadowLayer(dp(1.5f), 0, dp(.5f), lightSurface ? 0xb3ffffff : 0xe6000000);
        return time;
    }

    private EditText glassInput(String hint) {
        EditText field = input(hint);
        field.setBackgroundTintList(null);
        field.setBackground(glass(25, false));
        field.setPadding(dp(13), 0, dp(13), 0);
        field.setTextSize(15);
        return field;
    }

    private void watch(EditText input, java.util.function.Consumer<String> changed) {
        input.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence text, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence text, int start, int before, int count) {
                changed.accept(text.toString());
            }
            @Override public void afterTextChanged(Editable text) {}
        });
    }

    private LinearLayout column() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        return layout;
    }

    private LinearLayout row() {
        LinearLayout layout = new LinearLayout(this);
        layout.setGravity(Gravity.CENTER_VERTICAL);
        return layout;
    }

    private void click(View view, Runnable action) {
        view.setFocusable(true);
        view.setForeground(new android.graphics.drawable.RippleDrawable(
            android.content.res.ColorStateList.valueOf(alpha(accent, 74)), null, shape(Color.WHITE, 23)));
        view.setOnClickListener(clicked -> {
            if (prefs.getBoolean("haptics", true)) clicked.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            action.run();
        });
    }

    private void toggle(String key, boolean fallback) {
        prefs.edit().putBoolean(key, !prefs.getBoolean(key, fallback)).apply();
        render();
    }

    private String enabled(String key, boolean fallback) { return prefs.getBoolean(key, fallback) ? "On" : "Off"; }

    private void toast(String text) { Toast.makeText(this, ui(text), Toast.LENGTH_SHORT).show(); }

    @android.annotation.SuppressLint("GestureBackNavigation")
    @Override public void onBackPressed() { back(); }

    private void back() {
        if (!locked && selectionActive()) {
            exitSelection();
        } else if (!locked && (selectedChat >= 0 || tab != 0)) {
            hideKeyboard();
            if (selectedChat >= 0) {
                selectedChat = -1;
                unlockedPrivateSender = null;
                draftText = "";
                if (!attachment.isEmpty()) new File(getFilesDir(), attachment).delete();
                attachment = "";
                render();
                restoreInboxPosition(inboxReturnAnchor);
                inboxReturnAnchor = null;
            } else navigate(0);
        } else if (!locked && searching) closeSearch();
        else if (!isTaskRoot() || !moveTaskToBack(false)) finish();
    }

    private boolean wideWindow() {
        return getResources().getConfiguration().screenWidthDp >= 600;
    }

    private int contentWidth(int maximumDp, int gutterDp) {
        if (!wideWindow()) return ViewGroup.LayoutParams.MATCH_PARENT;
        return dp(Math.min(maximumDp, getResources().getConfiguration().screenWidthDp - gutterDp));
    }

    private int dp(float value) { return Math.round(value * getResources().getDisplayMetrics().density); }
    static int color(String value) { return Color.parseColor(value); }

    static int themeAccent(android.content.Context context, SharedPreferences prefs, int scene, boolean dark) {
        String wallpaperAccent = prefs.getString(WALLPAPER_ACCENT, "");
        if (prefs.getBoolean(APP_WALLPAPER_ENABLED, true) && validColor(wallpaperAccent)) {
            return color(wallpaperAccent);
        }
        if (NewFestival.customArt(scene)) return color(NewFestival.art(scene).accent());
        if (scene >= FestivalCalendar.DIWALI && scene <= FestivalCalendar.HALLOWEEN) return color(THEME_ACCENTS[scene]);
        if (prefs.getBoolean("dynamic", false) && android.os.Build.VERSION.SDK_INT >= 31) {
            return context.getColor(dark ? android.R.color.system_accent1_200 : android.R.color.system_accent1_700);
        }
        return color(prefs.getString("accent", COLORS[prefs.getInt("palette", 0)]));
    }

    static int launcherArtwork(int index) {
        return index >= 0 && index < ICONS.length ? ICONS[index] : ICONS[0];
    }

    private static int mix(int a, int b, float f) {
        return Color.rgb(Math.round(Color.red(a) * (1 - f) + Color.red(b) * f),
            Math.round(Color.green(a) * (1 - f) + Color.green(b) * f),
            Math.round(Color.blue(a) * (1 - f) + Color.blue(b) * f));
    }

    private static int alpha(int tint, int opacity) {
        return (tint & 0xffffff) | (opacity << 24);
    }

    private boolean glassDockEnabled() {
        return !classicTheme() && prefs.getBoolean("liquidGlassDock", false);
    }

    private boolean classicTheme() {
        return !themesEnabled() || prefs.getBoolean("classicTheme", false);
    }

    private boolean themesEnabled() {
        return prefs.getBoolean("themesEnabled", true);
    }

    private boolean trashTabActive() {
        return tab == 2 && selectedChat < 0 && !themesEnabled();
    }

    private int dockTransparency() {
        return Math.max(0, Math.min(100, prefs.getInt(DOCK_TRANSPARENCY, DEFAULT_DOCK_TRANSPARENCY)));
    }

    private void saveDockTransparency(int progress) {
        prefs.edit().putInt(DOCK_TRANSPARENCY, progress).apply();
    }

    private float dockBlurAlpha(int transparency) {
        return .75f * (1f - transparency / 100f);
    }

    private int[] dockColors(int transparency) {
        int opacity = Math.round(255 * (1f - transparency / 100f));
        return new int[]{alpha(mix(panel, Color.WHITE, dark ? .23f : .72f), opacity),
            alpha(mix(panel, background, .32f), opacity)};
    }

    private GradientDrawable translucentDock() {
        GradientDrawable surface = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            dockColors(dockTransparency()));
        surface.setCornerRadius(dp(36));
        surface.setStroke(Math.max(1, dp(1)), alpha(dark ? bright : Color.WHITE, dark ? 104 : 230));
        return surface;
    }

    private GradientDrawable glass(int radius, boolean highlighted) {
        if (classicTheme()) {
            GradientDrawable surface = shape(highlighted ? color("#D6E7FF") : panel, radius);
            surface.setStroke(dp(1), mix(panel, muted, .35f));
            return surface;
        }
        if (scene == WorldThemes.MANGA) {
            int fill = highlighted ? color("#E1E1E1") : panel;
            GradientDrawable paper = shape(fill, Math.min(radius, 12));
            paper.setStroke(dp(1), highlighted || !dark ? color("#242424") : color("#858585"));
            return paper;
        }
        int top = highlighted ? mix(bright, Color.WHITE, .42f) : mix(panel, Color.WHITE, dark ? .17f : .70f);
        int bottom = highlighted ? bright : mix(panel, background, .36f);
        GradientDrawable glass = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[]{alpha(top, highlighted ? 255 : 243), alpha(bottom, highlighted ? 255 : dark ? 236 : 247)});
        glass.setCornerRadius(dp(radius));
        glass.setStroke(dp(1), alpha(highlighted ? Color.WHITE : mix(panel, accent, .48f), highlighted ? 190 : 110));
        return glass;
    }

    private GradientDrawable shape(int tint, int radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setCornerRadius(dp(radius));
        shape.setColor(tint);
        return shape;
    }

    private GradientDrawable gradient(int top, int bottom, int radius) {
        GradientDrawable shape = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{top, bottom});
        shape.setCornerRadius(dp(radius));
        return shape;
    }
}
