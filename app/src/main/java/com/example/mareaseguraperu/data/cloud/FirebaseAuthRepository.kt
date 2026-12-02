package com.example.mareaseguraperu.data.cloud

import com.example.mareaseguraperu.domain.repository.AuthException
import com.example.mareaseguraperu.domain.repository.AuthRepository
import com.example.mareaseguraperu.domain.repository.UserAccount
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Cuentas de Firebase Authentication con correo y contraseña o con Google. La sesión queda guardada en el equipo.
 */
class FirebaseAuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
) : AuthRepository {
    private val _account = MutableStateFlow(auth.currentUser?.toAccount())
    override val account: StateFlow<UserAccount?> = _account.asStateFlow()

    init {
        auth.addAuthStateListener { firebaseAuth -> _account.value = firebaseAuth.currentUser?.toAccount() }
    }

    override suspend fun signIn(email: String, password: String) {
        authCall { auth.signInWithEmailAndPassword(email.trim(), password).awaitResult() }
    }

    override suspend fun signUp(name: String, email: String, password: String) {
        authCall {
            val user = auth.createUserWithEmailAndPassword(email.trim(), password).awaitResult().user
                ?: throw AuthException(AuthErrorMessage.GENERIC)
            val profile = UserProfileChangeRequest.Builder().setDisplayName(name.trim()).build()
            user.updateProfile(profile).awaitResult()
            // El listener avisó antes de guardar el nombre: se publica de nuevo con el nombre ya puesto.
            _account.value = user.toAccount()
        }
    }

    override suspend fun signInWithGoogle(idToken: String) {
        authCall { auth.signInWithCredential(GoogleAuthProvider.getCredential(idToken, null)).awaitResult() }
    }

    override suspend fun sendPasswordReset(email: String) {
        authCall { auth.sendPasswordResetEmail(email.trim()).awaitResult() }
    }

    override fun signOut() {
        auth.signOut()
    }

    private suspend fun authCall(block: suspend () -> Unit) {
        try {
            block()
        } catch (error: AuthException) {
            throw error
        } catch (error: Exception) {
            throw AuthException(AuthErrorMessage.from(error), error)
        }
    }

    private fun FirebaseUser.toAccount() = UserAccount(uid = uid, email = email, displayName = displayName)
}
