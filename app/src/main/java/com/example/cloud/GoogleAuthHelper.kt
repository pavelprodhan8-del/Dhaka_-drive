package com.example.cloud

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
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
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

object GoogleAuthHelper {

    suspend fun attemptAutoSignIn(context: Context): Result<Unit> {
        val activity = context.findActivity() ?: return Result.failure(IllegalStateException("Missing Activity"))
        val webClientId = context.getString(R.string.default_web_client_id)
        val credentialManager = CredentialManager.create(activity)

        // 1. Silent auto-login for previously authorized Gmail (zero clicks, no password)
        val authorizedOnlyOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(true)
            .setServerClientId(webClientId)
            .setAutoSelectEnabled(true)
            .build()
        val firstRes = trySignInWithOption(credentialManager, activity, authorizedOnlyOption)
        if (firstRes.isSuccess) return firstRes

        // 2. If no prior grant exists, auto-open One-Tap sheet listing device Gmail accounts (no password)
        if (firstRes.exceptionOrNull() is NoCredentialException) {
            val allGmailOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .setAutoSelectEnabled(true)
                .build()
            return trySignInWithOption(credentialManager, activity, allGmailOption)
        }
        return firstRes
    }

    private suspend fun trySignInWithOption(
        credentialManager: CredentialManager,
        activity: Activity,
        option: GetGoogleIdOption,
    ): Result<Unit> {
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(option)
            .build()
        return try {
            val result = credentialManager.getCredential(request = request, context = activity)
            val cred = result.credential
            if (cred is CustomCredential && cred.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleToken = GoogleIdTokenCredential.createFrom(cred.data)
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(googleToken.idToken, null)).await()
                Result.success(Unit)
            } else {
                Result.failure(IllegalStateException("Unsupported credential"))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: NoCredentialException) {
            Result.failure(e)
        } catch (_: GetCredentialCancellationException) {
            Result.failure(Exception("Sign-in cancelled"))
        } catch (e: GetCredentialException) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signInWithGoogleButton(context: Context): Result<Unit> {
        val activity = context.findActivity() ?: return Result.failure(IllegalStateException("Missing Activity"))
        val webClientId = context.getString(R.string.default_web_client_id)
        val credentialManager = CredentialManager.create(activity)
        val signInOption = GetSignInWithGoogleOption.Builder(webClientId).build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(signInOption)
            .build()
        return try {
            val result = credentialManager.getCredential(request = request, context = activity)
            val cred = result.credential
            if (cred is CustomCredential && cred.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleToken = GoogleIdTokenCredential.createFrom(cred.data)
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(googleToken.idToken, null)).await()
                Result.success(Unit)
            } else {
                Result.failure(IllegalStateException("Google Sign-In returned unexpected credential type"))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: GetCredentialCancellationException) {
            val raw = e.message?.trim().orEmpty().ifBlank { "empty reason" }
            Result.failure(
                Exception("Google Sign-In stopped ($raw). If you tapped a Gmail account, verify APK SHA-1 matches Firebase."),
            )
        } catch (e: GetCredentialException) {
            val raw = e.message.orEmpty()
            val isConfigIssue = raw.contains("28444") ||
                raw.contains("developer", ignoreCase = true) ||
                raw.contains("10") ||
                raw.contains("reauth", ignoreCase = true) ||
                raw.contains("16")
            val msg = if (isConfigIssue) {
                "Google Sign-In configuration mismatch ($raw). Check Firebase SHA-1 matches this APK."
            } else {
                raw.ifBlank { "Google Sign-In failed (${e.javaClass.simpleName})" }
            }
            Result.failure(Exception(msg))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Sign-in failed"))
        }
    }

    fun currentDriverNameFromAuth(): String? = try {
        val user = Firebase.auth.currentUser
        user?.displayName?.trim()?.takeIf { it.isNotEmpty() }
            ?: user?.email?.substringBefore("@")?.trim()?.takeIf { it.isNotEmpty() }
    } catch (_: Exception) {
        null
    }

    fun currentUserEmail(): String? = try {
        Firebase.auth.currentUser?.email
    } catch (_: Exception) {
        null
    }

    fun isVerifiedAdmin(): Boolean = try {
        val user = Firebase.auth.currentUser
        user != null && user.email == "pavelprodhan8@gmail.com" && user.isEmailVerified
    } catch (_: Exception) {
        false
    }

    suspend fun signOutSafely(context: Context) {
        withContext(NonCancellable) {
            try {
                Firebase.auth.signOut()
            } catch (_: Exception) {
            }
            try {
                val credentialManager = CredentialManager.create(context)
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (_: Exception) {
            }
        }
    }
}
