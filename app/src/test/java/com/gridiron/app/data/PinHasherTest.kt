package com.gridiron.app.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PinHasherTest {
    @Test
    fun hashesAndVerifiesValidPin() {
        val hash1 = PinHasher.hash("1234")
        val hash2 = PinHasher.hash("1234")

        assertNotEquals(hash1, hash2)
        assertTrue(PinHasher.verify("1234", hash1))
        assertTrue(PinHasher.verify("1234", hash2))
        assertFalse(PinHasher.verify("9999", hash1))
    }

    @Test
    fun rejectsInvalidPinFormatsAndMalformedHashes() {
        assertFalse(PinHasher.isValidPinFormat("123"))
        assertFalse(PinHasher.isValidPinFormat("123456789"))
        assertFalse(PinHasher.isValidPinFormat("12ab"))
        assertFalse(PinHasher.verify("1234", null))
        assertFalse(PinHasher.verify("1234", "bad-hash"))
        assertFalse(PinHasher.verify("1234", "notbase64:notbase64"))
    }
}
