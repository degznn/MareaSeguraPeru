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
 * El usuario cerró el selector de cuentas: no es un error que haya que mostrar.
 */
class AuthCancelledException : Exception("Inicio de sesión cancelado")

/**
 * Inicio de sesión opcional: sin cuenta la app funciona igual y guarda los datos por instalación.
 */
interface AuthRepository {
    /** Cuenta actual o null si se usa la app sin cuenta. */
    val account: StateFlow<UserAccount?>

    suspend fun signIn(email: String, password: String)

    suspend fun signUp(name: String, email: String, password: String)

    /** Ingresa con el token de Google; si es la primera vez, Firebase crea la cuenta con el nombre de Google. */
    suspend fun signInWithGoogle(idToken: String)

    suspend fun sendPasswordReset(email: String)

    fun signOut()
}
