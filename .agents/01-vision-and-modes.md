# GridIron Vision & Modes

GridIron is an offline Android phone mode manager designed for families sharing Android phones. Adults switch freely between everyday use and focus modes, while children under 16 get a silent, non-childish controlled session that keeps the normal phone launcher and normal apps.

## Design Principles

1. **No "Kids Mode" look:** Kids use the standard home screen and standard apps (such as YouTube). Blocked actions bounce back silently instead of showing childish launchers or obvious blocker banners.
2. **100% Offline:** Zero `INTERNET` permission, no accounts, no telemetry, no remote servers.
3. **Parent Authority:** Exiting Kids Mode or editing Kids rules while active requires the Parent PIN (salted SHA-256) or Biometric verification.

## The Four Modes

### 1. Normal Mode
- All app blockers, content guards, Do Not Disturb, and grayscale are turned off.
- Switching back to Normal restores any previous DND or grayscale state that GridIron modified.

### 2. Kids Mode (Under-16 Controlled Session)
- **App Control:** Blocklist or Allowlist mode. Defaults to blocking Play Store (`com.android.vending`), Android Settings (`com.android.settings`), Package Installer, and Permission Controller silently via `GLOBAL_ACTION_HOME`.
- **Content Control (YouTube):** Toggleable silent `GLOBAL_ACTION_BACK` guards for YouTube Settings, Account / Incognito menu, Shorts, Comments, and Search.
- **Content Control (Browsers):** Blocks Incognito / Private tabs and parent-defined blocked domains or keywords via URL-bar and screen-text inspection.
- **Session Timer:** Optional duration (`Until PIN`, `15m`, `30m`, `60m`, `120m`). When time expires, `GuardLockActivity` locks access until the Parent PIN or fingerprint is entered.

### 3. Busy / Office Mode
- Blocks distracting apps (social media, short-video apps), YouTube Shorts, and distraction keywords with a calm focus block screen.
- Optional Do Not Disturb (`INTERRUPTION_FILTER_NONE`) toggle for uninterrupted work.

### 4. Hardcore Mode
- Strict distraction blocking + **Full Grayscale** (`Settings.Secure` daltonizer monochromacy via `WRITE_SECURE_SETTINGS`) + **Notification Disabling / DND** + strict timer lock (cannot exit until the timer finishes).
