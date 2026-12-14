package com.gridiron.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ModeStateStoreTest {
    @Test
    fun requiresPinBeforeEnteringKidsMode() {
        val store = ModeStateStore(InMemoryStateStorage())

        val result = store.switchMode(PhoneMode.KIDS)

        assertEquals(ModeSwitchResult.PinRequiredToSetUpKids, result)
        assertEquals(PhoneMode.NORMAL, store.currentState().activeMode)
    }

    @Test
    fun requiresValidPinToExitKidsModeAndEditKidsRules() {
        var now = 1_000L
        val store = ModeStateStore(InMemoryStateStorage(), clockMs = { now })
        assertTrue(store.setPin("4321"))
        assertEquals(ModeSwitchResult.Success, store.switchMode(PhoneMode.KIDS))

        assertEquals(ModeSwitchResult.InvalidPin, store.switchMode(PhoneMode.NORMAL, pin = "0000"))
        assertFalse(store.updateKidsRules(pin = "0000") { it.copy(sessionDurationMinutes = 10) })
        assertEquals(PhoneMode.KIDS, store.currentState().activeMode)

        assertTrue(store.updateKidsRules(pin = "4321") { it.copy(sessionDurationMinutes = 15) })
        assertEquals(ModeSwitchResult.Success, store.switchMode(PhoneMode.NORMAL, pin = "4321"))
        assertEquals(PhoneMode.NORMAL, store.currentState().activeMode)
        assertNull(store.currentState().kidsSessionEndsAtMs)
    }

    @Test
    fun hardcoreModeStaysLockedUntilTimerExpires() {
        var now = 10_000L
        val store = ModeStateStore(InMemoryStateStorage(), clockMs = { now })
        store.updateHardcoreRules { it.copy(lockDurationMinutes = 10) }

        assertEquals(ModeSwitchResult.Success, store.switchMode(PhoneMode.HARDCORE))
        val locked = store.switchMode(PhoneMode.NORMAL)
        assertTrue(locked is ModeSwitchResult.HardcoreLocked)

        now += 10 * 60_000L
        assertEquals(ModeSwitchResult.Success, store.switchMode(PhoneMode.NORMAL))
    }

    @Test
    fun biometricVerifiedAllowsExitingAndEditingKidsMode() {
        val store = ModeStateStore(InMemoryStateStorage())
        assertTrue(store.setPin("4321"))
        assertEquals(ModeSwitchResult.Success, store.switchMode(PhoneMode.KIDS))

        assertTrue(store.updateKidsRules(pin = null, biometricVerified = true) { it.copy(sessionDurationMinutes = 25) })
        assertEquals(25, store.currentState().kidsRules.sessionDurationMinutes)

        assertEquals(ModeSwitchResult.Success, store.switchMode(PhoneMode.NORMAL, biometricVerified = true))
        assertEquals(PhoneMode.NORMAL, store.currentState().activeMode)
    }
}
