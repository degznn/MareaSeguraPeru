package com.example.mareaseguraperu.domain.model

/**
 * Problemas que se pueden detectar en el formulario de cuenta antes de llamar al servidor.
 */
enum class AccountFieldError(val message: String) {
    EMAIL_EMPTY("Escribe tu correo."),
    EMAIL_INVALID("El correo no tiene un formato válido."),
    PASSWORD_EMPTY("Escribe tu contraseña."),
    PASSWORD_TOO_SHORT("La contraseña debe tener al menos ${AccountValidation.MIN_PASSWORD_LENGTH} caracteres."),
    PASSWORDS_DIFFERENT("Las contraseñas no coinciden."),
    NAME_EMPTY("Escribe tu nombre."),
    NAME_TOO_LONG("El nombre puede tener hasta ${AccountValidation.MAX_NAME_LENGTH} caracteres."),
}

/**
 * Reglas del formulario de inicio de sesión y registro. Firebase exige contraseñas de 6 caracteres o más.
 */
object AccountValidation {
    const val MIN_PASSWORD_LENGTH = 6
    const val MAX_NAME_LENGTH = 40

    private val emailPattern = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")

    fun email(value: String): AccountFieldError? {
        val email = value.trim()
        return when {
            email.isEmpty() -> AccountFieldError.EMAIL_EMPTY
            !emailPattern.matches(email) -> AccountFieldError.EMAIL_INVALID
            else -> null
        }
    }

    fun password(value: String): AccountFieldError? = when {
        value.isEmpty() -> AccountFieldError.PASSWORD_EMPTY
        value.length < MIN_PASSWORD_LENGTH -> AccountFieldError.PASSWORD_TOO_SHORT
        else -> null
    }

    fun passwordConfirmation(password: String, confirmation: String): AccountFieldError? =
        if (password != confirmation) AccountFieldError.PASSWORDS_DIFFERENT else null

    fun name(value: String): AccountFieldError? {
        val name = value.trim()
        return when {
            name.isEmpty() -> AccountFieldError.NAME_EMPTY
            name.length > MAX_NAME_LENGTH -> AccountFieldError.NAME_TOO_LONG
            else -> null
        }
    }
}
