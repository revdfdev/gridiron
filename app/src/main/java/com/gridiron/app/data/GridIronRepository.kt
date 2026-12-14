package com.gridiron.app.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class GridIronRepository private constructor(context: Context) {
    private val storage = SharedPrefsStateStorage(context)
    private val store = ModeStateStore(storage)
    private val lock = Any()

    private val _state = MutableStateFlow(store.currentState())
    val state: StateFlow<GridIronState> = _state.asStateFlow()

    fun currentState(): GridIronState = synchronized(lock) {
        val loaded = store.currentState()
        _state.value = loaded
        loaded
    }

    fun setPin(newPin: String, currentPin: String? = null): Boolean = synchronized(lock) {
        val ok = store.setPin(newPin, currentPin)
        if (ok) {
            _state.value = store.currentState()
        }
        ok
    }

    fun verifyPin(pin: String): Boolean = synchronized(lock) {
        store.verifyPin(pin)
    }

    fun switchMode(
        targetMode: PhoneMode,
        pin: String? = null,
        biometricVerified: Boolean = false,
    ): ModeSwitchResult = synchronized(lock) {
        val result = store.switchMode(targetMode, pin, biometricVerified)
        if (result == ModeSwitchResult.Success) {
            _state.value = store.currentState()
        }
        result
    }

    fun updateKidsRules(
        pin: String?,
        biometricVerified: Boolean = false,
        transform: (KidsRuleConfig) -> KidsRuleConfig,
    ): Boolean = synchronized(lock) {
        val ok = store.updateKidsRules(pin, biometricVerified, transform)
        if (ok) {
            _state.value = store.currentState()
        }
        ok
    }

    fun updateBusyRules(transform: (BusyRuleConfig) -> BusyRuleConfig) = synchronized(lock) {
        _state.value = store.updateBusyRules(transform)
    }

    fun updateHardcoreRules(transform: (HardcoreRuleConfig) -> HardcoreRuleConfig) = synchronized(lock) {
        _state.value = store.updateHardcoreRules(transform)
    }

    fun setTheme(themeId: String) = synchronized(lock) {
        _state.value = store.setTheme(themeId)
    }

    fun expireHardcoreIfDue(nowMs: Long = System.currentTimeMillis()): GridIronState = synchronized(lock) {
        val current = store.currentState()
        val endsAt = current.hardcoreLockEndsAtMs
        if (current.activeMode == PhoneMode.HARDCORE && endsAt != null && nowMs >= endsAt) {
            store.switchMode(PhoneMode.NORMAL)
        }
        val latest = store.currentState()
        _state.value = latest
        latest
    }

    companion object {
        @Volatile
        private var instance: GridIronRepository? = null

        fun getInstance(context: Context): GridIronRepository =
            instance ?: synchronized(this) {
                instance ?: GridIronRepository(context.applicationContext).also { instance = it }
            }
    }
}
