# GridIron Memory

- **2026-12-14 — BiometricPrompt host:** `MainActivity` must extend `FragmentActivity` (not `ComponentActivity`) for `androidx.biometric.BiometricPrompt` to attach cleanly.
- **2026-12-14 — Accessibility safety:** Never traverse `AccessibilityNodeInfo` inline in `onAccessibilityEvent`; copy events with `AccessibilityEvent.obtain`, send to a `Channel.CONFLATED` worker, and always `recycle()` in `finally` and `onUndeliveredElement`.
- **2026-12-14 — System effects restoration:** `SystemEffectsController` saves `managing_dnd` / `managing_grayscale` flags before altering system state so returning to `Normal` never overwrites the user's own manual DND or daltonizer settings.
- **2026-12-14 — Quick Settings Tile on API 34+:** Always use `TileServiceCompat.startActivityAndCollapse` with `PendingIntentActivityWrapper`; `startActivityAndCollapse(Intent)` is a lint error and throws `UnsupportedOperationException` on Android 14+.
- **2026-12-14 — Kids Mode stealth:** Keep launcher icons normal in Kids Mode (silent `GLOBAL_ACTION_HOME` / `GLOBAL_ACTION_BACK`) rather than greying them out with package suspension.
