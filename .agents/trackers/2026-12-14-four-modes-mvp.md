# Four-Mode MVP & Kids Stealth Guard
Progress: tests 4/4 · review 1/1 · e2e 0/1 · staging 1/1        Active slice: 4

## Goal
Build GridIron, an offline four-mode Android controller (Normal, Kids, Busy / Office, Hardcore) with a silent Kids Mode (blocking Play Store, Settings, YouTube Settings/Account/Shorts, and browser Incognito/keywords without feeling like a Kids Mode launcher) behind a Parent PIN and Fingerprint lock.

## Boundary   (approved by the user; changes need a new approval)
Changes: New Android project in `gridiron/` (`com.gridiron.app`), `.vscode/`, `.agents/`, `AGENTS.md`, `README.md`.
Reaches: Android AccessibilityService, Quick Settings Tile, Notification Policy (DND), Secure Settings (Grayscale), BiometricPrompt.
Stays the same: Strictly offline (no `INTERNET` permission); normal phone launcher stays untouched.

## Traceability
| ID | Requirement | AC (one testable statement) | Tests | Review | E2E | Staging |
|----|-------------|-----------------------------|-------|--------|-----|---------|
| R1 | Parent PIN hashing & verification | `PinHasher` uses salted SHA-256 and rejects malformed/wrong PINs | `PinHasherTest` → pass | done | — | — |
| R2 | 4-mode state & lock rules | `ModeStateStore` blocks exiting/editing Kids without PIN/biometric and locks Hardcore until timer expires | `ModeStateStoreTest` → pass | done | — | — |
| R3 | Silent Kids app & content guard | `GuardDecisionEngine` returns `SilentHome` for Play Store/Settings and `SilentBack` for YouTube Settings/Account/Shorts & browser Incognito/keywords | `GuardDecisionEngineTest` → pass | done | — | — |
| R4 | DND, Grayscale, Biometric, Cyan theme | `./gradlew lint testDebugUnitTest assembleDebug` passes with 0 errors and installs on OnePlus Nord (`AC2001`) | `lint + unit + assembleDebug` → pass | done | — | `installDebug` on `AC2001` |

## Slices
1. Core data models, salted PIN hasher, and mode state machine → R1, R2
2. Pure guard decision engine and AccessibilityService background worker → R3
3. DND/grayscale controller, Quick Settings tile, Biometric unlock, and Cyan Night/Daylight UI → R4
4. `.vscode`, `.agents` docs, marketing `README.md`, and GitHub push → R4

## Next step
Verify YouTube Settings/Shorts and Chrome URL-bar detection live on `AC2001` with Accessibility Guard enabled.

## Decisions
- Pure-Kotlin `GuardDecisionEngine` and `ModeStateStore` with `StateStorage` interface: keeps unit tests fast on JVM without Robolectric; rejected coupling policy directly to Android `AccessibilityService`.
- `Cyan Night` / `Cyan Daylight` theme (`GridIronTheme`): matches `RootFiles` visual identity; rejected default Material3 purple.
- No `cmd package suspend` in Kids Mode: keeps launcher icons normal instead of greyed out.

## Risks
- YouTube or Chrome view IDs may vary by app version; mitigated by checking both `className` and `toolbarTitle` alongside view IDs, with live `AC2001` verification next.

## Defects
None open.

## Proposed scope
- Optional Shizuku integration (Accessibility self-heal, on-device `WRITE_SECURE_SETTINGS`, Busy/Hardcore package suspension).
- Offline usage & blocked-attempts counter.
- Time-window auto-schedules.
- Release build & ProGuard verification.
