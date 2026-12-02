package com.example.mareaseguraperu.domain.repository

import kotlinx.coroutines.flow.StateFlow

/**
 * Cuenta con la que se inició sesión. El uid identifica el perfil en la nube.
 */
data class UserAccount(
    val uid: String,
    val email: String?,
    val displayName: String?,
)

/**
 * Error de cuenta con un mensaje listo para mostrar al usuario.
 */
class AuthException(message: String, cause: Throwable? = null) : Exception(message, cause)

/**
 * Inicio de sesión opcional: sin cuenta la app funciona igual y guarda los datos por instalación.
 */
interface AuthRepository {
    /** Cuenta actual o null si se usa la app sin cuenta. */
    val account: StateFlow<UserAccount?>

    suspend fun signIn(email: String, password: String)

    suspend fun signUp(name: String, email: String, password: String)

    suspend fun sendPasswordReset(email: String)

    fun signOut()
}
