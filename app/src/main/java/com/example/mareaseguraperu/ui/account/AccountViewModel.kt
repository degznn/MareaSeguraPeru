package com.example.mareaseguraperu.ui.account

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mareaseguraperu.MareaSeguraApplication
import com.example.mareaseguraperu.domain.model.AccountValidation
import com.example.mareaseguraperu.domain.repository.AuthCancelledException
import com.example.mareaseguraperu.domain.repository.AuthException
import com.example.mareaseguraperu.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AccountMode { SIGN_IN, SIGN_UP }

data class AccountUiState(
    val mode: AccountMode = AccountMode.SIGN_IN,
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val confirmation: String = "",
    val nameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmationError: String? = null,
    val isBusy: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
    /** true cuando la sesión quedó iniciada y la pantalla puede cerrarse. */
    val completed: Boolean = false,
)

/**
 * Formulario de inicio de sesión y registro. Valida en el equipo antes de llamar a Firebase.
 */
class AccountViewModel @JvmOverloads constructor(
    application: Application,
    private val authRepository: AuthRepository = (application as MareaSeguraApplication).container.authRepository,
) : AndroidViewModel(application) {
    private val _uiState = MutableStateFlow(AccountUiState())
    val uiState: StateFlow<AccountUiState> = _uiState.asStateFlow()

    /** Cambia entre ingresar y crear cuenta conservando el correo escrito. */
    fun setMode(mode: AccountMode) {
        _uiState.update { AccountUiState(mode = mode, email = it.email) }
    }

    fun onNameChange(value: String) = _uiState.update { it.copy(name = value, nameError = null, errorMessage = null) }

    fun onEmailChange(value: String) =
        _uiState.update { it.copy(email = value, emailError = null, errorMessage = null, infoMessage = null) }

    fun onPasswordChange(value: String) = _uiState.update { it.copy(password = value, passwordError = null, errorMessage = null) }

    fun onConfirmationChange(value: String) =
        _uiState.update { it.copy(confirmation = value, confirmationError = null, errorMessage = null) }

    fun submit() {
        val state = _uiState.value
        if (state.isBusy) return
        val signUp = state.mode == AccountMode.SIGN_UP
        val checked = state.copy(
            nameError = if (signUp) AccountValidation.name(state.name)?.message else null,
            emailError = AccountValidation.email(state.email)?.message,
            passwordError = AccountValidation.password(state.password)?.message,
            confirmationError = if (signUp) AccountValidation.passwordConfirmation(state.password, state.confirmation)?.message else null,
            errorMessage = null,
            infoMessage = null,
        )
        if (listOf(checked.nameError, checked.emailError, checked.passwordError, checked.confirmationError).any { it != null }) {
            _uiState.value = checked
            return
        }
        _uiState.value = checked.copy(isBusy = true)
        viewModelScope.launch {
            runCatching {
                if (signUp) {
                    authRepository.signUp(state.name.trim(), state.email.trim(), state.password)
                } else {
                    authRepository.signIn(state.email.trim(), state.password)
                }
            }
                .onSuccess { _uiState.update { it.copy(isBusy = false, completed = true, password = "", confirmation = "") } }
                .onFailure { error -> _uiState.update { it.copy(isBusy = false, errorMessage = messageFor(error)) } }
        }
    }

    /**
     * Ingresa con Google. [requestIdToken] abre el selector de cuentas del sistema; si el usuario lo cierra,
     * el formulario vuelve a su estado sin mostrar error.
     */
    fun signInWithGoogle(requestIdToken: suspend () -> String) {
        if (_uiState.value.isBusy) return
        _uiState.update { it.copy(isBusy = true, errorMessage = null, infoMessage = null) }
        viewModelScope.launch {
            runCatching { authRepository.signInWithGoogle(requestIdToken()) }
                .onSuccess { _uiState.update { it.copy(isBusy = false, completed = true, password = "", confirmation = "") } }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(isBusy = false, errorMessage = if (error is AuthCancelledException) null else messageFor(error))
                    }
                }
        }
    }

    /** Envía el correo de Firebase para elegir una contraseña nueva. */
    fun sendPasswordReset() {
        val state = _uiState.value
        if (state.isBusy) return
        val emailError = AccountValidation.email(state.email)?.message
        if (emailError != null) {
            _uiState.update { it.copy(emailError = emailError, infoMessage = null) }
            return
        }
        _uiState.update { it.copy(isBusy = true, errorMessage = null, infoMessage = null) }
        viewModelScope.launch {
            runCatching { authRepository.sendPasswordReset(state.email.trim()) }
                .onSuccess {
                    _uiState.update {
                        it.copy(isBusy = false, infoMessage = "Te enviamos un correo a ${state.email.trim()} para crear una contraseña nueva.")
                    }
                }
                .onFailure { error -> _uiState.update { it.copy(isBusy = false, errorMessage = messageFor(error)) } }
        }
    }

    private fun messageFor(error: Throwable): String =
        (error as? AuthException)?.message ?: "No se pudo completar la operación. Inténtalo de nuevo."
}
