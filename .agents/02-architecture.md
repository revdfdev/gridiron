# GridIron Architecture

## Package Layout (`com.gridiron.app`)

- `data/`
  - `ModeModels.kt`: `PhoneMode`, `AppFilterMode`, `KidsRuleConfig`, `BusyRuleConfig`, `HardcoreRuleConfig`, `GridIronState`, and default package/keyword sets.
  - `PinHasher.kt`: Salted SHA-256 PIN hashing and constant-time verification (`MessageDigest.isEqual`).
  - `ModeStateStore.kt`: Pure-Kotlin state machine enforcing PIN checks on Kids exit/edits and Hardcore timer locks.
  - `SharedPrefsStateStorage.kt`: `SharedPreferences` persistence implementation of `StateStorage`.
  - `GridIronRepository.kt`: Thread-safe singleton exposing `StateFlow<GridIronState>` and `expireHardcoreIfDue()`.
- `guard/`
  - `GuardDecisionEngine.kt`: Pure-Kotlin decision engine evaluating `ScreenSnapshot` against `GridIronState` (`Allow`, `SilentHome`, `SilentBack`, `SessionExpired`, `BlockOverlay`).
  - `GridIronAccessibilityService.kt`: Accessibility service host.
    - Performs fast inline package checks on `TYPE_WINDOW_STATE_CHANGED`.
    - Offloads window/node-tree traversal to a background coroutine worker fed by `Channel.CONFLATED` (always recycling `AccessibilityEvent` copies).
    - Bounds node traversal (`MAX_NODES_VISITED = 200`, `MAX_TREE_DEPTH = 16`) and debounces global actions (`650ms`).
    - Runs a 10-second periodic timer enforcer for Kids session expiry and Hardcore auto-unlock.
  - `SystemEffectsController.kt`: Applies and safely restores DND (`NotificationManager`) and native grayscale (`Settings.Secure` daltonizer) without clobbering user settings.
  - `GridIronTileService.kt`: Android Quick Settings tile (`TileServiceCompat`) for quick mode status and switching (opening the PIN gate if Kids Mode is active).
- `ui/`
  - `theme/GridIronTheme.kt`: `Cyan Night` (dark) and `Cyan Daylight` (light) Material 3 color schemes and shapes.
  - `main/MainActivity.kt`, `MainViewModel.kt`, `MainScreen.kt`: Mode dashboard, live countdown banner, permission health chips, Biometric + PIN unlock, and per-mode rule editors.
  - `guard/GuardLockActivity.kt`: Calm lock screen shown when a timed Kids session ends or Busy/Hardcore blocks an app.

## Invariants

1. Never traverse accessibility node trees directly on `onAccessibilityEvent`.
2. Never add `INTERNET` permission or external telemetry.
3. `GuardDecisionEngine` and `ModeStateStore` stay pure Kotlin with zero Android framework imports so unit tests run fast on JVM.
4. `SystemEffectsController` only restores DND or daltonizer settings if GridIron itself turned them on.
