# GridIron Architecture

## Overview

GridIron is a single-module Android application (`com.gridiron.app`, Kotlin, Jetpack Compose, Material 3, `minSdk = 30`, `targetSdk = 35`).

```
ui/ (MainActivity, MainScreen, MainViewModel, GuardLockActivity, GridIronTheme)
  │
  ▼
data/ (GridIronRepository, ModeStateStore, SharedPrefsStateStorage, PinHasher, ModeModels)
  ▲
  │
guard/ (GridIronAccessibilityService, GuardDecisionEngine, SystemEffectsController, GridIronTileService)
```

## Components

- **`data/ModeModels.kt`**: Immutable state (`GridIronState`, `PhoneMode`, `KidsRuleConfig`, `BusyRuleConfig`, `HardcoreRuleConfig`, `YoutubeGuardConfig`, `WebGuardConfig`).
- **`data/PinHasher.kt`**: Salted SHA-256 PIN hashing (`16`-byte `SecureRandom` salt) and constant-time comparison (`MessageDigest.isEqual`).
- **`data/ModeStateStore.kt`**: Pure-Kotlin state machine enforcing:
  - Parent PIN required before entering Kids Mode (`PinRequiredToSetUpKids`).
  - Parent PIN or `biometricVerified` required to exit Kids Mode or edit Kids rules while active.
  - Hardcore lock enforcement until `hardcoreLockEndsAtMs`.
- **`data/GridIronRepository.kt`**: Thread-safe singleton backed by `SharedPrefsStateStorage` exposing `StateFlow<GridIronState>` and `expireHardcoreIfDue()`.
- **`guard/GuardDecisionEngine.kt`**: Pure-Kotlin policy evaluator mapping `(GridIronState, ScreenSnapshot, nowMs)` to `Allow`, `SilentHome`, `SilentBack`, `SessionExpired`, or `BlockOverlay`.
- **`guard/GridIronAccessibilityService.kt`**:
  - Fast inline check on `TYPE_WINDOW_STATE_CHANGED` for app-level blocking.
  - Background coroutine worker fed by `Channel.CONFLATED` (`AccessibilityEvent.obtain` + guaranteed `recycle()`) for bounded node traversal (`MAX_NODES_VISITED = 200`, `MAX_TREE_DEPTH = 16`).
  - 10-second periodic timer enforcer for Kids session expiry and Hardcore auto-unlock.
  - 650ms global action debounce.
- **`guard/SystemEffectsController.kt`**: Applies/restores `NotificationManager` DND (`INTERRUPTION_FILTER_NONE`) and `Settings.Secure` daltonizer grayscale (`accessibility_display_daltonizer_enabled` / `accessibility_display_daltonizer = 0`), restoring only when GridIron enabled them.
- **`guard/GridIronTileService.kt`**: Quick Settings tile (`TileServiceCompat`) showing active mode and opening the PIN gate when Kids Mode is active.
