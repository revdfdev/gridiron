package com.gridiron.app.data

sealed interface ModeSwitchResult {
    data object Success : ModeSwitchResult
    data object PinRequiredToSetUpKids : ModeSwitchResult
    data object InvalidPin : ModeSwitchResult
    data class HardcoreLocked(val endsAtMs: Long) : ModeSwitchResult
}

interface StateStorage {
    fun loadState(): GridIronState
    fun saveState(state: GridIronState)
    fun loadPinHash(): String?
    fun savePinHash(hash: String)
}

class InMemoryStateStorage(
    initialState: GridIronState = GridIronState(),
    private var pinHash: String? = null,
) : StateStorage {
    private var state: GridIronState = initialState.copy(hasPin = pinHash != null)

    override fun loadState(): GridIronState = state
    override fun saveState(state: GridIronState) {
        this.state = state
    }

    override fun loadPinHash(): String? = pinHash
    override fun savePinHash(hash: String) {
        pinHash = hash
    }
}

class ModeStateStore(
    private val storage: StateStorage,
    private val clockMs: () -> Long = System::currentTimeMillis,
) {
    fun currentState(): GridIronState = storage.loadState()

    fun setPin(newPin: String, currentPin: String? = null): Boolean {
        if (!PinHasher.isValidPinFormat(newPin)) return false
        val existingHash = storage.loadPinHash()
        if (existingHash != null && !PinHasher.verify(currentPin.orEmpty(), existingHash)) {
            return false
        }
        storage.savePinHash(PinHasher.hash(newPin))
        val updated = storage.loadState().copy(hasPin = true)
        storage.saveState(updated)
        return true
    }

    fun verifyPin(pin: String): Boolean = PinHasher.verify(pin, storage.loadPinHash())

    fun switchMode(targetMode: PhoneMode, pin: String? = null, biometricVerified: Boolean = false): ModeSwitchResult {
        val current = storage.loadState()
        val now = clockMs()

        if (targetMode == current.activeMode) {
            return ModeSwitchResult.Success
        }

        if (current.activeMode == PhoneMode.KIDS && !biometricVerified && !verifyPin(pin.orEmpty())) {
            return ModeSwitchResult.InvalidPin
        }

        if (current.activeMode == PhoneMode.HARDCORE) {
            val lockEnds = current.hardcoreLockEndsAtMs
            if (lockEnds != null && now < lockEnds) {
                return ModeSwitchResult.HardcoreLocked(lockEnds)
            }
        }

        if (targetMode == PhoneMode.KIDS && storage.loadPinHash() == null) {
            return ModeSwitchResult.PinRequiredToSetUpKids
        }

        val nextKidsEnd = if (targetMode == PhoneMode.KIDS && current.kidsRules.sessionDurationMinutes > 0) {
            now + current.kidsRules.sessionDurationMinutes * 60_000L
        } else {
            null
        }

        val nextHardcoreEnd = if (targetMode == PhoneMode.HARDCORE && current.hardcoreRules.lockDurationMinutes > 0) {
            now + current.hardcoreRules.lockDurationMinutes * 60_000L
        } else {
            null
        }

        storage.saveState(
            current.copy(
                activeMode = targetMode,
                kidsSessionEndsAtMs = nextKidsEnd,
                hardcoreLockEndsAtMs = nextHardcoreEnd,
            )
        )
        return ModeSwitchResult.Success
    }

    fun updateKidsRules(
        pin: String?,
        biometricVerified: Boolean = false,
        transform: (KidsRuleConfig) -> KidsRuleConfig,
    ): Boolean {
        val current = storage.loadState()
        if (current.activeMode == PhoneMode.KIDS && !biometricVerified && !verifyPin(pin.orEmpty())) {
            return false
        }
        val next = transform(current.kidsRules).let { rules ->
            rules.copy(
                webGuard = rules.webGuard.copy(
                    blockedKeywords = normalizeKeywords(rules.webGuard.blockedKeywords),
                ),
                sessionDurationMinutes = rules.sessionDurationMinutes.coerceAtLeast(0),
            )
        }
        storage.saveState(current.copy(kidsRules = next))
        return true
    }

    fun updateBusyRules(transform: (BusyRuleConfig) -> BusyRuleConfig): GridIronState {
        val current = storage.loadState()
        val next = transform(current.busyRules).let { rules ->
            rules.copy(blockedKeywords = normalizeKeywords(rules.blockedKeywords))
        }
        val updated = current.copy(busyRules = next)
        storage.saveState(updated)
        return updated
    }

    fun updateHardcoreRules(transform: (HardcoreRuleConfig) -> HardcoreRuleConfig): GridIronState {
        val current = storage.loadState()
        val next = transform(current.hardcoreRules).let { rules ->
            rules.copy(
                blockedKeywords = normalizeKeywords(rules.blockedKeywords),
                lockDurationMinutes = rules.lockDurationMinutes.coerceAtLeast(0),
            )
        }
        val updated = current.copy(hardcoreRules = next)
        storage.saveState(updated)
        return updated
    }

    fun setTheme(themeId: String): GridIronState {
        val updated = storage.loadState().copy(appThemeId = themeId)
        storage.saveState(updated)
        return updated
    }

    private fun normalizeKeywords(keywords: Set<String>): Set<String> =
        keywords.mapNotNull { it.trim().lowercase().takeIf(String::isNotEmpty) }.toSet()
}
