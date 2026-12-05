package com.zyro.core.common.security

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VaultPinCryptoTest {

    @Test
    fun hashesAndVerifiesSaltedVaultPin() {
        val salt1 = VaultPinCrypto.generateSaltHex()
        val salt2 = VaultPinCrypto.generateSaltHex()
        assertNotEquals(salt1, salt2)

        val hash = VaultPinCrypto.hashPin("4291", salt1)
        assertTrue(VaultPinCrypto.verifyPin("4291", hash, salt1))
        assertFalse(VaultPinCrypto.verifyPin("1234", hash, salt1))
        assertFalse(VaultPinCrypto.verifyPin("4291", hash, salt2))
        assertFalse(VaultPinCrypto.verifyPin("", hash, salt1))
    }
}
