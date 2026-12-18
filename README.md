# Pixel SMS

Pixel SMS is an Android texting app for carrier SMS and photo MMS. Make your inbox your own with animated themes, a floating glass dock, and a different wallpaper for any conversation.

[Download Pixel SMS](https://github.com/orisakume/pixel-sms/releases) · [Browse the theme gallery](docs/THEMES.md)

![Pixel SMS inbox in dark and light mode, a conversation, and the theme picker](docs/Pixel-SMS-Interface-Overview.png)

## What you can do

- Send carrier texts and photo messages using your phone's SIM.
- Search by name or number, filter your inbox, and pin or favorite conversations.
- Preview and restore recently deleted messages and conversations.
- Copy verification codes from notifications and optionally clear old OTPs automatically.
- Choose Light, Dark, AMOLED, or System appearance, plus app icons and seasonal themes.
- Use the app on phones and tablets running Android 11 or later.

## Themes

Browse Purple Night, Mountain, Cherry Blossom, Diwali, Christmas, Sankranthi, Bhogi, Kanuma, and Halloween. Each has its own screenshot and animation clip in the [theme gallery](docs/THEMES.md). More [interface screenshots](docs/Interface/) show search, settings, and tablet layouts. The gallery uses fictional conversations and phone numbers.

## Build

Use JDK 17 or newer and Android SDK 37. Set `JAVA_HOME` and `ANDROID_HOME`, then run:

```powershell
.\gradlew.bat assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

The build produces one APK for all supported processor architectures. For Google Play, build an Android App Bundle with `gradlew bundleRelease`.

The launcher entry is **Pixel SMS**. The universal APK supports Android 11 and later and adapts to compact phones, landscape windows, and tablets. Material You system colors require Android 12 or later.

## Appearance and themes

Open **Settings → App language** to choose the interface language, select a message translation target, and manage optional Wi-Fi downloads. Pixel SMS uses Google Translate for on-device message translation. Each conversation keeps the original text visible. [Google Translation documentation](https://docs.cloud.google.com/translate)

Choose Light, Dark, AMOLED, or System in **Settings → Appearance**. A featured theme sets the app’s mountain scenery and default conversation wallpaper. Individual conversations can follow the app theme, use a featured wallpaper, or use an imported photo.

Enable **Themes → Theme options → Automatic festivals** to use the phone’s local date for Christmas, Halloween, and the bundled dates for Diwali, Bhogi, Sankranthi, Kanuma, Holi, Ugadi, Ganesh Chaturthi, Onam, and Sharad Navaratri. Manual theme selection takes precedence for the day. **End festival theme** returns to the featured theme. Under **Settings → App icon**, choose an icon independently or select **Follow theme**.

Christmas is December 25 and Halloween is October 31. The bundled calendar covers 2026 and 2027 for festivals with changing dates. Navaratri advances through nine art variants from the bundled start date. Regional observances can differ. Android may defer background launcher updates until the phone wakes, and the app checks immediately when opened.

- [Andhra Pradesh general holiday order for 2026](https://static2.india.gov.in/npiprod/uploads/andhra_pradesh_Holiday_2026_1_5936468adb.pdf)
- [Andhra Pradesh High Court holiday notification for 2027](https://aphc.gov.in/docs/notification_1795678100_0.pdf)

## Share a community accent on GitHub

Save the following as a JSON file and share it in a repository. Download the file and open **Themes → Community theme** to import it.

```json
{
  "accent": "#B95BF2"
}
```

## Conversation tools

Long-press an inbox conversation to start multi-select. The selection menu can mark conversations read, pin them, add them to Favorites, or move them to Recently deleted. Long-press a message to copy it or delete it individually. Recently deleted is available in the inbox menu and Settings. Tap to inspect an item, or long-press to select several for restoring or permanently removing from Pixel SMS. Items are restorable for 30 days. Pixel SMS removes expired carrier messages from Android’s message store when it holds the default messaging role. Android schedules periodic cleanup in the background.

The optional OTP cleanup moves contextual 4–8 digit codes in carrier SMS and local messages to Recently deleted after 24 hours. Pixel SMS checks the age on inbox refresh and uses periodic Android jobs while it is closed and holds the default messaging role. Restored codes stay in the conversation.

Search and New conversation can match names and numbers in the device address book after contact access is granted. An unsaved number can open the phone’s SMS composer without adding a contact. The contact picker is also available when assigning a number to an existing preview conversation. The SIM button uses Android’s active subscriptions when phone permission is granted. This selection is saved per conversation for the preview.

## SMS backup, notifications, and starred messages

- In **Settings → SMS backup and restore**, choose **Export encrypted SMS** to protect a backup with a passphrase, or **Export SMS** to save readable JSON. Encrypted backups use AES-256-GCM and PBKDF2-HMAC-SHA-256. Keep the passphrase to restore the file. Both formats contain sent and received SMS, including private conversations. Restore adds missing messages and requires the default SMS role. MMS attachments, drafts, and Pixel SMS preferences are outside this backup.
- In **Settings → App lock**, choose when to lock after leaving the app. App lock and Screen privacy protect the app preview in Android Recents.
- Tap a highlighted web address in a chat to see its domain and offline Pixel Shield warnings before opening it. Long-press to copy the address.
- Open **Conversation options → Conversation notifications** to mute a sender, show the sender without the message text in alerts, or hide notifications from the lock screen.
- Use **Snooze notifications** in the same menu to silence alerts for 30 minutes, 1 hour, 8 hours, or 1 day. Under **Settings → Pixel Shield → Muted keywords**, enter one phrase per line to silence matching alerts. Messages still arrive in the inbox.
- Pixel SMS encrypts its private-sender list, scheduled SMS, local conversations, and conversation metadata using a key stored in Android Keystore. Android manages the underlying carrier SMS and MMS history. Older Pixel SMS builds cannot read the new encrypted app data.
- Hold a message and choose **Star message**, then open **Inbox options → Starred messages** to find it again.

## Device SMS

Select **Show phone SMS** to display the latest 4,000 sent or received SMS records. Carrier MMS history appears in the same inbox. On first launch, Pixel SMS offers Android’s default messaging prompt and requests Contacts access. With Send SMS permission, the composer sends directly through Android’s carrier SMS service. Pins, favorites, and trash apply inside Pixel SMS. When it is the default app, Pixel SMS saves new incoming messages and updates carrier read status. The system SMS records stay available in your default messaging app. Inbox rows show a time for messages dated today and a date for older messages. Android controls SMS alerts under **App info → Notifications**. When Android delivers an incoming SMS to Pixel SMS, a normal alert offers Reply for numbered senders and Mark as read. Recognized verification codes offer Copy OTP and Mark as read. Android can restrict access to some OTP messages for apps outside the SMS role. Attach a photo to send it as carrier MMS with an optional caption. When Pixel SMS is the default app, it receives and downloads carrier MMS. Internet messaging remains open.

## Device QA


Pixel SMS requires Android 11 (API 30) or newer and targets Android 17 (API 37). The Android test APK includes a device runner for every theme, icon, and background combination, settings, search and filters, trash and conversation actions, notification fixtures, and a photo MMS codec round trip. Build it with `gradlew.bat assembleDebugAndroidTest` and run `adb shell am instrument -w -r com.pixelsms.app.test/com.pixelsms.app.PixelQaInstrumentation` with the app’s SMS and notification permissions granted. The standard run uses synthetic notification inputs and restores the app preferences it changes. A separate opt-in send mode takes an explicitly approved test recipient and verifies that Android reports success and the sent message appears in the conversation.

The carrier MMS PDU codec includes Apache-2.0 source from [AOSP Messaging](https://android.googlesource.com/platform/packages/apps/Messaging/+/de315b762312dd1a5d2bbd16e62ef2bd123f61e5/), with local Android collection and input-boundary adjustments. The APK includes the license text.

## License

Pixel SMS source code is available under the [Apache License 2.0](LICENSE). Existing third-party source notices are retained.

Atkinson Hyperlegible Next, Lexend, and Noto Sans Telugu are bundled as unmodified fonts under the SIL Open Font License 1.1. Their original copyright and license notices are included in [the APK license assets](app/src/main/assets/licenses/) and available under **Settings → About Pixel SMS → Font licenses**.
