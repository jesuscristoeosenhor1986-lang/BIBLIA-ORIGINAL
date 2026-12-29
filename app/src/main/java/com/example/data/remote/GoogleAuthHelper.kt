package com.example.data.remote

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

sealed interface GoogleSignInResult {
    data class Success(val user: FirebaseUser) : GoogleSignInResult
    data object Cancelled : GoogleSignInResult
    data object NoSavedCredential : GoogleSignInResult
    data class Failure(val message: String) : GoogleSignInResult
}

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

class GoogleAuthHelper(private val appContext: Context) {

    private val credentialManager: CredentialManager = CredentialManager.create(appContext)

    private fun webClientId(): String = appContext.getString(R.string.default_web_client_id)

    suspend fun attemptAutoSignIn(activityContext: Context): GoogleSignInResult {
        val activity = activityContext.findActivity()
            ?: return GoogleSignInResult.NoSavedCredential
        return try {
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(true)
                .setServerClientId(webClientId())
                .setAutoSelectEnabled(true)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val response = credentialManager.getCredential(
                request = request,
                context = activity
            )
            exchangeCredentialWithFirebase(response.credential)
        } catch (e: CancellationException) {
            throw e
        } catch (_: NoCredentialException) {
            GoogleSignInResult.NoSavedCredential
        } catch (e: GetCredentialCancellationException) {
            Log.d(TAG, "Auto sign-in dismissed: ${e.message}")
            GoogleSignInResult.Cancelled
        } catch (e: GetCredentialException) {
            Log.d(TAG, "Auto sign-in unavailable: ${e.message}")
            GoogleSignInResult.NoSavedCredential
        } catch (e: Exception) {
            Log.w(TAG, "Unexpected auto sign-in error", e)
            GoogleSignInResult.NoSavedCredential
        }
    }

    suspend fun signInWithGoogleButton(activityContext: Context): GoogleSignInResult {
        val activity = activityContext.findActivity()
            ?: return GoogleSignInResult.Failure("Não foi possível abrir o seletor de conta Google.")
        return try {
            val signInOption = GetSignInWithGoogleOption.Builder(webClientId())
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(signInOption)
                .build()

            val response = credentialManager.getCredential(
                request = request,
                context = activity
            )
            exchangeCredentialWithFirebase(response.credential)
        } catch (e: CancellationException) {
            throw e
        } catch (e: GetCredentialCancellationException) {
            Log.i(TAG, "Google sign-in cancelled by user: ${e.message}")
            GoogleSignInResult.Cancelled
        } catch (e: GetCredentialException) {
            Log.e(TAG, "Credential Manager error during Google sign-in: type=${e.type}", e)
            GoogleSignInResult.Failure(
                "Não foi possível conectar com a conta Google (${e.type}). Verifique se há uma conta Google configurada no aparelho."
            )
        } catch (e: Exception) {
            Log.e(TAG, "Firebase Google sign-in error", e)
            GoogleSignInResult.Failure(
                "Falha ao autenticar com o Google: ${e.message ?: "tente novamente em instantes."}"
            )
        }
    }

    private suspend fun exchangeCredentialWithFirebase(
        credential: androidx.credentials.Credential
    ): GoogleSignInResult {
        if (credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
            val firebaseCredential = GoogleAuthProvider.getCredential(
                googleIdTokenCredential.idToken,
                null
            )
            val authResult = Firebase.auth.signInWithCredential(firebaseCredential).await()
            val user = authResult.user
                ?: return GoogleSignInResult.Failure("Sessão Google iniciada sem usuário válido.")
            return GoogleSignInResult.Success(user)
        }
        return GoogleSignInResult.Failure("Credencial retornada não é uma conta Google válida.")
    }

    suspend fun signOut() {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w(TAG, "Failed to clear credential state during sign-out", e)
            } finally {
                Firebase.auth.signOut()
            }
        }
    }

    companion object {
        private const val TAG = "GoogleAuthHelper"
    }
}
