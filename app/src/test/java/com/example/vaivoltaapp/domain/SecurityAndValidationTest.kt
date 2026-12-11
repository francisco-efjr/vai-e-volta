package com.example.vaivoltaapp.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SecurityAndValidationTest {
    @Test fun `hash confere so com a senha certa`() {
        val salt = PasswordHasher.newSalt()
        val hash = PasswordHasher.hash("segredo123", salt)
        assertTrue(PasswordHasher.verify("segredo123", salt, hash))
        assertFalse(PasswordHasher.verify("segredo124", salt, hash))
        assertFalse(hash.contains("segredo123"))
    }

    @Test fun `mesmo texto com sal diferente gera hash diferente`() {
        assertNotEquals(PasswordHasher.hash("abc12345", PasswordHasher.newSalt()), PasswordHasher.hash("abc12345", PasswordHasher.newSalt()))
    }

    @Test fun `senha precisa de 8 caracteres com letra e numero`() {
        assertTrue(Validators.password("vaievolta123"))
        assertFalse(Validators.password("curta1"))
        assertFalse(Validators.password("semnumeros"))
        assertFalse(Validators.password("12345678"))
    }

    @Test fun `email e telefone`() {
        assertTrue(Validators.email(" a@b.co "))
        assertFalse(Validators.email("a@b"))
        assertFalse(Validators.email("a b@c.com"))
        assertTrue(Validators.phone("(81) 99999-0001"))
        assertTrue(Validators.phone("8133334444"))
        assertFalse(Validators.phone("99999-0001"))
        assertEquals(true, Validators.phone("+55 81 99999 0001".drop(3)))
    }
}
