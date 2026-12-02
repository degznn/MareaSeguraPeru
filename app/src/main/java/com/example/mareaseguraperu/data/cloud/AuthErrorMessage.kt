package com.example.mareaseguraperu.data.cloud

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthException

/**
 * Traduce los errores de Firebase Authentication a mensajes en español para el formulario.
 */
object AuthErrorMessage {
    const val INVALID_CREDENTIALS = "Correo o contraseña incorrectos."
    const val EMAIL_IN_USE = "Ya existe una cuenta con ese correo. Inicia sesión o recupera tu contraseña."
    const val INVALID_EMAIL = "El correo no tiene un formato válido."
    const val WEAK_PASSWORD = "La contraseña es muy débil. Usa al menos 6 caracteres."
    const val TOO_MANY_REQUESTS = "Demasiados intentos. Espera unos minutos y vuelve a intentarlo."
    const val USER_DISABLED = "Esta cuenta está desactivada."
    const val NETWORK = "Sin conexión. Revisa tu internet y vuelve a intentarlo."
    const val NOT_ENABLED = "Este método de inicio de sesión no está activado en Firebase."
    const val OTHER_PROVIDER = "Ese correo ya tiene una cuenta con otro método. Ingresa como lo hiciste la primera vez."
    const val GENERIC = "No se pudo completar la operación. Inténtalo de nuevo."

    fun fromCode(code: String?): String = when (code) {
        "ERROR_INVALID_CREDENTIAL", "ERROR_WRONG_PASSWORD", "ERROR_USER_NOT_FOUND" -> INVALID_CREDENTIALS
        "ERROR_EMAIL_ALREADY_IN_USE" -> EMAIL_IN_USE
        "ERROR_INVALID_EMAIL" -> INVALID_EMAIL
        "ERROR_WEAK_PASSWORD" -> WEAK_PASSWORD
        "ERROR_TOO_MANY_REQUESTS" -> TOO_MANY_REQUESTS
        "ERROR_USER_DISABLED" -> USER_DISABLED
        "ERROR_OPERATION_NOT_ALLOWED" -> NOT_ENABLED
        "ERROR_ACCOUNT_EXISTS_WITH_DIFFERENT_CREDENTIAL" -> OTHER_PROVIDER
        else -> GENERIC
    }

    fun from(error: Throwable): String = when (error) {
        is FirebaseAuthException -> fromCode(error.errorCode)
        is FirebaseNetworkException -> NETWORK
        is FirebaseTooManyRequestsException -> TOO_MANY_REQUESTS
        else -> GENERIC
    }
}
