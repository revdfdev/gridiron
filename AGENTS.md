# gridiron

Offline Android phone mode controller with four modes: **Normal**, **Kids**, **Busy / Office**, and **Hardcore**.

## Owns
- Parent-PIN and Biometric-protected **Kids Mode** with silent app blocking (Play Store, Settings, Package Installer, custom apps) and in-app content guards (YouTube Settings/Account/Shorts, browser Incognito/keywords).
- Adult **Busy / Office** and **Hardcore** focus modes with Do Not Disturb and native Android grayscale (`WRITE_SECURE_SETTINGS`).
- Quick Settings tile (`GridIronTileService`) and Accessibility guard (`GridIronAccessibilityService`).

## Does not own
- Remote cloud sync or multi-device management (app is strictly offline with no `INTERNET` permission).

## Domain rules
- Exiting **Kids Mode** or modifying Kids rules while active requires Parent PIN or Biometric verification (`data/ModeStateStore.kt`).
- Exiting **Hardcore Mode** is blocked until `hardcoreLockEndsAtMs` expires (`data/ModeStateStore.kt`).
- Kids Mode app/content blocks must be silent (`SilentHome` / `SilentBack`) without showing a "Kids Mode" launcher (`guard/GuardDecisionEngine.kt`).
- Accessibility node tree traversal runs only on the background `Channel.CONFLATED` worker, never inline in `onAccessibilityEvent` (`guard/GridIronAccessibilityService.kt`).

## Commands
- `./gradlew lint testDebugUnitTest assembleDebug`
- `./gradlew installDebug`
