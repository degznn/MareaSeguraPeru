package com.example.mareaseguraperu.data.cloud

import org.junit.Assert.assertEquals
import org.junit.Test

class AuthErrorMessageTest {
    @Test
    fun `correo o contrasena incorrectos dan el mismo mensaje`() {
        // Mismo texto para no revelar si el correo tiene cuenta.
        listOf("ERROR_INVALID_CREDENTIAL", "ERROR_WRONG_PASSWORD", "ERROR_USER_NOT_FOUND").forEach { code ->
            assertEquals(AuthErrorMessage.INVALID_CREDENTIALS, AuthErrorMessage.fromCode(code))
        }
    }

    @Test
    fun `explica los errores de registro`() {
        assertEquals(AuthErrorMessage.EMAIL_IN_USE, AuthErrorMessage.fromCode("ERROR_EMAIL_ALREADY_IN_USE"))
        assertEquals(AuthErrorMessage.WEAK_PASSWORD, AuthErrorMessage.fromCode("ERROR_WEAK_PASSWORD"))
        assertEquals(AuthErrorMessage.INVALID_EMAIL, AuthErrorMessage.fromCode("ERROR_INVALID_EMAIL"))
    }

    @Test
    fun `avisa si el metodo no esta activado en la consola`() {
        assertEquals(AuthErrorMessage.NOT_ENABLED, AuthErrorMessage.fromCode("ERROR_OPERATION_NOT_ALLOWED"))
    }

    @Test
    fun `un codigo desconocido usa el mensaje general`() {
        assertEquals(AuthErrorMessage.GENERIC, AuthErrorMessage.fromCode("ERROR_NUEVO"))
        assertEquals(AuthErrorMessage.GENERIC, AuthErrorMessage.fromCode(null))
        assertEquals(AuthErrorMessage.GENERIC, AuthErrorMessage.from(IllegalStateException()))
    }

    @Test
    fun `avisa si el correo ya se registro con otro metodo`() {
        assertEquals(AuthErrorMessage.OTHER_PROVIDER, AuthErrorMessage.fromCode("ERROR_ACCOUNT_EXISTS_WITH_DIFFERENT_CREDENTIAL"))
    }
}
