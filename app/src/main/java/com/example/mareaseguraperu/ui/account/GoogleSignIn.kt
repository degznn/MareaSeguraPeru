package com.example.mareaseguraperu.ui.account

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.mareaseguraperu.R
import com.example.mareaseguraperu.domain.repository.AuthCancelledException
import com.example.mareaseguraperu.domain.repository.AuthException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential

/**
 * Abre el selector de cuentas de Google del sistema (Credential Manager) y devuelve el token para Firebase.
 * El id de cliente web lo genera el plugin de Google Services a partir de google-services.json.
 */
object GoogleSignIn {
    const val NO_ACCOUNT = "No hay ninguna cuenta de Google en este teléfono. Agrégala en los ajustes del sistema."
    const val FAILED = "No se pudo iniciar sesión con Google. Inténtalo de nuevo."

    suspend fun requestIdToken(context: Context): String {
        val option = GetSignInWithGoogleOption.Builder(context.getString(R.string.default_web_client_id)).build()
        val request = GetCredentialRequest.Builder().addCredentialOption(option).build()
        val credential = try {
            CredentialManager.create(context).getCredential(context, request).credential
        } catch (error: GetCredentialCancellationException) {
            throw AuthCancelledException()
        } catch (error: NoCredentialException) {
            throw AuthException(NO_ACCOUNT, error)
        } catch (error: GetCredentialException) {
            throw AuthException(FAILED, error)
        }
        if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
            return GoogleIdTokenCredential.createFrom(credential.data).idToken
        }
        throw AuthException(FAILED)
    }
}
