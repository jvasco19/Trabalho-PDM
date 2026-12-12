package com.example.sobrazero.data.repository

import com.example.sobrazero.data.model.User
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

/** Contas de utilizador guardadas no Firebase Authentication */
class AuthRepository {

    private val auth = FirebaseAuth.getInstance()

    // Utilizador com sessao iniciada, ou null se ninguem entrou
    fun currentUser(): User? {
        val firebaseUser = auth.currentUser
        if (firebaseUser == null) {
            return null
        }
        val name = firebaseUser.displayName ?: ""
        val email = firebaseUser.email ?: ""
        return User(firebaseUser.uid, name, email)
    }

    suspend fun register(name: String, email: String, password: String): AuthStatus {
        try {
            val result = auth.createUserWithEmailAndPassword(email.trim(), password).await()

            val user = result.user
            if (user != null) {
                val profile = UserProfileChangeRequest.Builder()
                    .setDisplayName(name.trim())
                    .build()
                user.updateProfile(profile).await()
            }
            return AuthStatus.SUCCESS
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return toStatus(e)
        }
    }

    suspend fun login(email: String, password: String): AuthStatus {
        try {
            auth.signInWithEmailAndPassword(email.trim(), password).await()
            return AuthStatus.SUCCESS
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return toStatus(e)
        }
    }

    suspend fun sendPasswordReset(email: String): AuthStatus {
        try {
            auth.sendPasswordResetEmail(email.trim()).await()
            return AuthStatus.SUCCESS
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return toStatus(e)
        }
    }

    suspend fun changeName(name: String): AuthStatus {
        val user = auth.currentUser
        if (user == null) {
            return AuthStatus.ERROR
        }
        try {
            val profile = UserProfileChangeRequest.Builder()
                .setDisplayName(name.trim())
                .build()
            user.updateProfile(profile).await()
            return AuthStatus.SUCCESS
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return toStatus(e)
        }
    }

    suspend fun changePassword(currentPassword: String, newPassword: String): AuthStatus {
        val user = auth.currentUser
        if (user == null) {
            return AuthStatus.ERROR
        }
        val email = user.email
        if (email == null) {
            return AuthStatus.ERROR
        }
        try {
            val credential = EmailAuthProvider.getCredential(email, currentPassword)
            user.reauthenticate(credential).await()
            user.updatePassword(newPassword).await()
            return AuthStatus.SUCCESS
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return toStatus(e)
        }
    }

    fun logout() {
        auth.signOut()
    }

    // Converte o erro do Firebase num AuthStatus
    private fun toStatus(e: Exception): AuthStatus {
        if (e is FirebaseNetworkException) {
            return AuthStatus.NO_CONNECTION
        }
        if (e is FirebaseAuthWeakPasswordException) {
            return AuthStatus.WEAK_PASSWORD
        }
        if (e is FirebaseAuthUserCollisionException) {
            return AuthStatus.EMAIL_IN_USE
        }
        if (e is FirebaseAuthInvalidCredentialsException) {
            if (e.errorCode == "ERROR_INVALID_EMAIL") {
                return AuthStatus.INVALID_EMAIL
            }
            return AuthStatus.WRONG_CREDENTIALS
        }
        if (e is FirebaseAuthInvalidUserException) {
            return AuthStatus.WRONG_CREDENTIALS
        }
        return AuthStatus.ERROR
    }
}

/** Resultado de criar conta ou entrar */
enum class AuthStatus {
    SUCCESS,
    INVALID_EMAIL,
    WEAK_PASSWORD,
    EMAIL_IN_USE,
    WRONG_CREDENTIALS,
    NO_CONNECTION,
    ERROR
}