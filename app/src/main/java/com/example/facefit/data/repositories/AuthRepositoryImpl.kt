package com.example.facefit.data.repositories

import com.example.facefit.domain.models.AuthState
import com.example.facefit.domain.models.User
import com.example.facefit.domain.repositories.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class AuthRepositoryImpl(
    private val auth : FirebaseAuth,
    private val firestore : FirebaseFirestore
) : AuthRepository {


    override val authState: Flow<AuthState> = callbackFlow {
        trySend(AuthState.Loading)
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            val fbUser = firebaseAuth.currentUser
            if (fbUser != null) {
                trySend(AuthState.Authenticated(
                    User(
                        uid = fbUser.uid,
                        email = fbUser.email?: "",
                        displayName = fbUser.displayName?: "",
                        photoUrl = fbUser.photoUrl?.toString()?: ""
                    )
                ))
            } else {
                trySend(AuthState.Unauthenticated)
            }
        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    override suspend fun signIn(
        email: String,
        password: String
    ): Result<User> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val fbUser = result.user!!
            Result.success(User(fbUser.uid, fbUser.email?: "", fbUser.displayName?: "", fbUser.photoUrl?.toString()?: ""))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }


    override suspend fun signUp(
        email: String,
        password: String,
        displayName: String
    ): Result<User> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val fbUser = result.user!!
            // Save user profile to Firestore
            val userData = mapOf(
                "uid" to fbUser.uid,
                "email" to email,
                "displayName" to displayName,
                "createdAt" to System.currentTimeMillis()
            )
            firestore.collection("users").document(fbUser.uid).set(userData).await()
            Result.success(User(fbUser.uid, email, displayName, null?: ""))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun signOut() {
        auth.signOut()
    }

    override fun getCurrentUser(): User? {
        return auth.currentUser?.let {
            User(it.uid, it.email?: "", it.displayName?: "", it.photoUrl?.toString()?: "")
        }
    }
}