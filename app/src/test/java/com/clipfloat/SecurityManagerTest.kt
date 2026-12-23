package com.clipfloat

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SecurityManagerTest {

    @Test
    fun saltedPasswordHashVerifiesCorrectlyAndRejectsWrongPassword() {
        val salt = SecurityManager.generateSalt()
        val hash = SecurityManager.hashPassword("clip1234", salt)

        assertTrue(SecurityManager.verifyPasswordHash("clip1234", salt, hash))
        assertFalse(SecurityManager.verifyPasswordHash("clip1235", salt, hash))
        assertFalse(SecurityManager.verifyPasswordHash("", salt, hash))
    }

    @Test
    fun differentSaltsProduceDifferentHashes() {
        val salt1 = SecurityManager.generateSalt()
        val salt2 = SecurityManager.generateSalt()
        val hash1 = SecurityManager.hashPassword("secret99", salt1)
        val hash2 = SecurityManager.hashPassword("secret99", salt2)

        assertFalse(hash1.contentEquals(hash2))
    }
}
