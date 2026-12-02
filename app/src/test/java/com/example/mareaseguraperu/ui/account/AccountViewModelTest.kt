package com.example.mareaseguraperu.ui.account

import android.app.Application
import com.example.mareaseguraperu.domain.model.AccountFieldError
import com.example.mareaseguraperu.domain.repository.AuthCancelledException
import com.example.mareaseguraperu.domain.repository.AuthException
import com.example.mareaseguraperu.ui.marine.FakeAuthRepository
import com.example.mareaseguraperu.ui.marine.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class AccountViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val authRepository = FakeAuthRepository()
    private val viewModel = AccountViewModel(Application(), authRepository)

    @Test
    fun `con datos invalidos muestra los errores y no llama a Firebase`() {
        viewModel.onEmailChange("rosa@mar")
        viewModel.onPasswordChange("123")

        viewModel.submit()

        val state = viewModel.uiState.value
        assertEquals(AccountFieldError.EMAIL_INVALID.message, state.emailError)
        assertEquals(AccountFieldError.PASSWORD_TOO_SHORT.message, state.passwordError)
        assertNull(authRepository.account.value)
        assertFalse(state.completed)
    }

    @Test
    fun `ingresar con datos validos inicia sesion y termina`() {
        viewModel.onEmailChange(" rosa@mar.pe ")
        viewModel.onPasswordChange("olas2026")

        viewModel.submit()

        assertEquals("rosa@mar.pe", authRepository.account.value?.email)
        assertTrue(viewModel.uiState.value.completed)
        assertEquals("", viewModel.uiState.value.password)
    }

    @Test
    fun `crear cuenta pide nombre y que las contrasenas coincidan`() {
        viewModel.setMode(AccountMode.SIGN_UP)
        viewModel.onEmailChange("luis@mar.pe")
        viewModel.onPasswordChange("olas2026")
        viewModel.onConfirmationChange("olas2025")

        viewModel.submit()

        assertEquals(AccountFieldError.NAME_EMPTY.message, viewModel.uiState.value.nameError)
        assertEquals(AccountFieldError.PASSWORDS_DIFFERENT.message, viewModel.uiState.value.confirmationError)
        assertNull(authRepository.account.value)
    }

    @Test
    fun `crear cuenta guarda el nombre`() {
        viewModel.setMode(AccountMode.SIGN_UP)
        viewModel.onNameChange(" Luis ")
        viewModel.onEmailChange("luis@mar.pe")
        viewModel.onPasswordChange("olas2026")
        viewModel.onConfirmationChange("olas2026")

        viewModel.submit()

        assertEquals("Luis", authRepository.account.value?.displayName)
        assertTrue(viewModel.uiState.value.completed)
    }

    @Test
    fun `muestra el mensaje del error de Firebase`() {
        authRepository.failure = "Correo o contraseña incorrectos."
        viewModel.onEmailChange("rosa@mar.pe")
        viewModel.onPasswordChange("olas2026")

        viewModel.submit()

        assertEquals("Correo o contraseña incorrectos.", viewModel.uiState.value.errorMessage)
        assertFalse(viewModel.uiState.value.isBusy)
        assertFalse(viewModel.uiState.value.completed)
    }

    @Test
    fun `cambiar de modo conserva el correo y limpia lo demas`() {
        viewModel.onEmailChange("rosa@mar.pe")
        viewModel.onPasswordChange("123")
        viewModel.submit()

        viewModel.setMode(AccountMode.SIGN_UP)

        val state = viewModel.uiState.value
        assertEquals("rosa@mar.pe", state.email)
        assertEquals("", state.password)
        assertNull(state.passwordError)
    }

    @Test
    fun `recuperar contrasena envia el correo y lo confirma`() {
        viewModel.onEmailChange("rosa@mar.pe")

        viewModel.sendPasswordReset()

        assertEquals(listOf("rosa@mar.pe"), authRepository.resetEmails)
        assertTrue(viewModel.uiState.value.infoMessage!!.contains("rosa@mar.pe"))
    }

    @Test
    fun `recuperar contrasena sin correo pide escribirlo`() {
        viewModel.sendPasswordReset()

        assertEquals(AccountFieldError.EMAIL_EMPTY.message, viewModel.uiState.value.emailError)
        assertTrue(authRepository.resetEmails.isEmpty())
    }

    @Test
    fun `ingresar con Google usa el token del selector`() {
        viewModel.signInWithGoogle { "token-de-google" }

        assertEquals("token-de-google", authRepository.googleTokens.single())
        assertTrue(viewModel.uiState.value.completed)
    }

    @Test
    fun `cerrar el selector de Google no muestra error`() {
        viewModel.signInWithGoogle { throw AuthCancelledException() }

        val state = viewModel.uiState.value
        assertNull(state.errorMessage)
        assertFalse(state.isBusy)
        assertFalse(state.completed)
    }

    @Test
    fun `sin cuenta de Google en el telefono se explica el problema`() {
        viewModel.signInWithGoogle { throw AuthException("No hay ninguna cuenta de Google en este teléfono.") }

        assertEquals("No hay ninguna cuenta de Google en este teléfono.", viewModel.uiState.value.errorMessage)
        assertTrue(authRepository.googleTokens.isEmpty())
    }
}
