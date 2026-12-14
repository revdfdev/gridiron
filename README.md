# GridIron

**Four phone modes in one offline Android app: Normal, Kids, Busy / Office, and Hardcore.**

Hand your phone to your kids without a childish "Kids Mode" launcher. Keep your normal home screen and normal apps while GridIron silently blocks Play Store, Android Settings, YouTube Settings, Shorts, and browser Incognito behind your Parent PIN and fingerprint. Switch to Busy / Office or Hardcore when you need deep focus yourself.

100% offline: no `INTERNET` permission, no accounts, no ads, no analytics.

<p>
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/1.png" width="32%" alt="GridIron dashboard showing active mode banner, permission health chips, and four-mode switcher in Cyan Night theme">
</p>

## Four Modes, One Tap

| Mode                    | Made for           | What it does                                                                                                                                                                                                                                    |
| ----------------------- | ------------------ | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Normal**        | Everyday adult use | Turns off all blockers, Do Not Disturb, and grayscale, restoring your previous phone state.                                                                                                                                                     |
| **Kids**          | Under-16 children  | Keeps the normal launcher and normal apps while silently bouncing back from Play Store, Settings, Package Installer, YouTube Settings/Account/Shorts, and browser Incognito/keywords. Requires Parent PIN or fingerprint to exit or edit rules. |
| **Busy / Office** | Work & study       | Pauses distracting apps, Shorts, and keywords with optional Do Not Disturb.                                                                                                                                                                     |
| **Hardcore**      | Deep focus         | Strict distraction blocking, full-screen hardware grayscale, Do Not Disturb, and a timed lock until the session ends.                                                                                                                           |

## Why GridIron

- **No "Kids Mode" stigma:** Children under 16 hate feeling locked into a kiddie launcher. GridIron keeps your real home screen and real YouTube app intact and handles restricted taps silently.
- **App & Content Control together:** Block or allowlist installed apps, stop YouTube Settings, Account switching, Incognito, Shorts, Comments, or Search, and filter browser Incognito tabs and keywords.
- **Locked behind Parent PIN & Fingerprint:** Salted SHA-256 Parent PIN plus `BiometricPrompt` fingerprint unlock so kids cannot exit Kids Mode, turn off rules, or toggle it off from Quick Settings.
- **Hardcore focus tools:** Native Android daltonizer grayscale (`WRITE_SECURE_SETTINGS`) and Do Not Disturb (`ACCESS_NOTIFICATION_POLICY`) with automatic restoration when returning to Normal.
- **Quick Settings Tile:** Switch modes or jump straight to the Parent PIN prompt from your notification shade.
- **Cyan Night & Cyan Daylight UI:** Clean, high-contrast Material 3 interface that follows your system dark/light theme.

## Privacy and Safety

- **Zero network access:** The manifest declares no `INTERNET` permission. Nothing leaves your device.
- **Constant-time PIN verification:** Parent PINs are stored as salted SHA-256 hashes, never plaintext.
- **No cloud backups:** `android:allowBackup="false"` keeps rules and PINs out of cloud transfers.
- **Safe system restoration:** GridIron tracks whether it enabled DND or grayscale and restores your prior settings when switching back to Normal.

## Requirements & Setup

- **Android 11 (API 30) or later**
- Enable **GridIron Guard** in Android Accessibility settings.
- *(Optional, for Busy/Hardcore DND)* Tap **Grant Do Not Disturb access**.
- *(Optional, for Hardcore full grayscale)* Grant `WRITE_SECURE_SETTINGS` once via ADB:
  ```bash
  adb shell pm grant com.gridiron.app android.permission.WRITE_SECURE_SETTINGS
  ```

## Build from Source

```bash
./gradlew lint testDebugUnitTest assembleDebug
./gradlew installDebug
```

See [.agents/](.agents/) for architecture, product specs, trackers, and roadmap.
