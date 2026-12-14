# GridIron Product Specification

**GridIron** is an offline Android phone mode controller built for families who share their phones with under-16 children and want distinct focus profiles for adults.

## Core Problem

- Children using a parent's phone open **Google Play Store**, **Android Settings**, **YouTube Settings / Account / Shorts**, and unwanted websites, changing device/account settings or installing apps.
- Traditional "Kids Mode" launchers feel childish and obvious; kids under 16 immediately notice they are locked into a restricted shell.
- Adults also need quick work and deep-focus modes on the same phone without juggling multiple apps.

## Design Principles

1. **Invisible Kids Mode:** Keeps the standard home screen and normal apps (including regular YouTube). Restricted taps silently bounce back or home (`GLOBAL_ACTION_BACK` / `GLOBAL_ACTION_HOME`) with no childish launcher or obvious blocker popup.
2. **100% Offline & Private:** Zero `INTERNET` permission, no accounts, no analytics, no cloud sync.
3. **Parent Authority:** Exiting Kids Mode or changing Kids rules while active requires the **Parent PIN** (salted SHA-256) or **Fingerprint / Biometric** verification.

## The Four Modes

| Mode | Audience | Behavior |
|---|---|---|
| **Normal** | Adults | All blockers, DND, and grayscale off; restores previous DND/grayscale state. |
| **Kids** | Under-16 Children | Silent app control (Play Store, Settings, Package Installer, custom blocklist/allowlist) + YouTube guards (Settings, Account/Incognito, Shorts, Comments, Search) + Browser Incognito/keyword filter + optional session timer. |
| **Busy / Office** | Adults (Work) | Blocks distraction apps, Shorts, and keywords with a clean focus block screen; optional Do Not Disturb. |
| **Hardcore** | Adults (Deep Focus) | Strict distraction blocking + full screen grayscale + Do Not Disturb (`INTERRUPTION_FILTER_NONE`) + strict timer lock until expiry. |

## Planned Roadmap

1. **On-Device Detection Tuning:** Verify YouTube and Chrome/browser selectors on physical devices across Android 12–15.
2. **Optional Shizuku Support:** Accessibility self-heal, on-device `WRITE_SECURE_SETTINGS` grant without ADB, and package suspension (`cmd package suspend`) for Busy / Hardcore modes (never in Kids Mode, to keep launcher icons normal).
3. **Offline Usage & Block Counter:** Local per-app usage and blocked-attempt counts for parent review.
4. **Auto-Schedules:** Automatic time windows for Busy / Office, Kids, and Hardcore.
5. **Release Signing & Distribution:** R8 release build verification, GitHub Releases, and F-Droid/Obtainium metadata.
