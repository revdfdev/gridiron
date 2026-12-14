# GridIron Roadmap & Register

## Completed & Verified (Unit Tests + Lint + Debug Build + Device Launch)
- [x] Project scaffold (`com.gridiron.app`, Kotlin + Jetpack Compose, minSdk 30, targetSdk 35).
- [x] 4-mode state machine (`NORMAL`, `KIDS`, `BUSY`, `HARDCORE`) with salted SHA-256 Parent PIN (`PinHasherTest`, `ModeStateStoreTest`).
- [x] Pure `GuardDecisionEngine` with unit tests (`GuardDecisionEngineTest`).
- [x] `GridIronAccessibilityService` with `Channel.CONFLATED` background node worker, action debounce, and 10s timer enforcer.
- [x] `SystemEffectsController` for DND (`ACCESS_NOTIFICATION_POLICY`) and native Grayscale (`WRITE_SECURE_SETTINGS`).
- [x] `GridIronTileService` Quick Settings tile.
- [x] Biometric (`BiometricPrompt`) + PIN parent unlock in `MainActivity` / `MainScreen`.
- [x] `Cyan Night` / `Cyan Daylight` Material 3 theme (`GridIronTheme.kt`).

## Next To Build / Verify
1. **On-Device Detection Tuning (OnePlus Nord / Android 12+):**
   - Verify YouTube Settings, Account/Incognito, Shorts, Comments, and Search selectors against the installed YouTube app version.
   - Verify Chrome / Samsung Internet URL bar IDs and Incognito indicators.
   - Verify Quick Settings Settings-gear blocking while in Kids Mode.
2. **Optional Shizuku Integration (Hardcore / Busy + Self-Heal):**
   - Add `dev.rikka.shizuku:api` & `provider` for:
     - Accessibility service self-heal if killed in Kids Mode (without greying out launcher icons).
     - On-device `WRITE_SECURE_SETTINGS` grant without a PC ADB connection.
     - Optional `cmd package suspend` for Busy / Hardcore modes (never in Kids Mode, to keep icons normal).
3. **Offline Usage & Block Counter:**
   - Local Room or DataStore counter recording daily app usage and blocked attempts (Play Store, Settings, Shorts) for parent review.
4. **Auto-Schedules:**
   - Time-window schedules to auto-enable Busy / Office (work hours) or Kids / Hardcore (bedtime).
5. **Release Build Verification:**
   - Configure signing/ProGuard rules and verify `./gradlew assembleRelease` on device.
