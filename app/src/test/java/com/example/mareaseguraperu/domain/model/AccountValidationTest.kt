package com.example.mareaseguraperu.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AccountValidationTest {
    @Test
    fun `acepta un correo valido aunque tenga espacios alrededor`() {
        assertNull(AccountValidation.email("  pescador@mollendo.pe "))
    }

    @Test
    fun `rechaza correos vacios o mal escritos`() {
        assertEquals(AccountFieldError.EMAIL_EMPTY, AccountValidation.email("   "))
        assertEquals(AccountFieldError.EMAIL_INVALID, AccountValidation.email("pescador.mollendo.pe"))
        assertEquals(AccountFieldError.EMAIL_INVALID, AccountValidation.email("pescador@mollendo"))
        assertEquals(AccountFieldError.EMAIL_INVALID, AccountValidation.email("pes cador@mollendo.pe"))
    }

    @Test
    fun `la contrasena necesita al menos seis caracteres`() {
        assertEquals(AccountFieldError.PASSWORD_EMPTY, AccountValidation.password(""))
        assertEquals(AccountFieldError.PASSWORD_TOO_SHORT, AccountValidation.password("12345"))
        assertNull(AccountValidation.password("123456"))
    }

    @Test
    fun `la confirmacion debe coincidir con la contrasena`() {
        assertNull(AccountValidation.passwordConfirmation("olas2026", "olas2026"))
        assertEquals(AccountFieldError.PASSWORDS_DIFFERENT, AccountValidation.passwordConfirmation("olas2026", "olas2025"))
    }

    @Test
    fun `el nombre no puede estar vacio ni ser demasiado largo`() {
        assertEquals(AccountFieldError.NAME_EMPTY, AccountValidation.name("  "))
        assertEquals(AccountFieldError.NAME_TOO_LONG, AccountValidation.name("a".repeat(AccountValidation.MAX_NAME_LENGTH + 1)))
        assertNull(AccountValidation.name(" Rosa "))
    }
}
