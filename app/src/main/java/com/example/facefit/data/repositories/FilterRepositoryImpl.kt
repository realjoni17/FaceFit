package com.example.facefit.data.repositories

import com.example.facefit.domain.models.FaceFilter
import com.example.facefit.domain.models.FilterCatalog
import com.example.facefit.domain.repositories.FilterRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class FilterRepositoryImpl(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) : FilterRepository{



    override fun getAllFilters(): List<FaceFilter> =  FilterCatalog.all

    override suspend fun saveUserFilterPreference(filterId: String) {
        val uid = auth.currentUser?.uid ?: return
        try {
            firestore.collection("users")
                .document(uid)
                .update("lastFilter", filterId)
                .await()
        } catch (_: Exception) { /* no-op */ }
    }

    override suspend fun getUserFilterPreference(): String? {
        val uid = auth.currentUser?.uid ?: return null
        return try {
            val doc = firestore.collection("users").document(uid).get().await()
            doc.getString("lastFilter")
        } catch (_: Exception) { null }
    }

    override suspend fun saveCaptureRecord(filterId: String, filePath: String) {
        val uid = auth.currentUser?.uid ?: return
        try {
            val data = mapOf(
                "filterId" to filterId,
                "filePath" to filePath,
                "timestamp" to System.currentTimeMillis()
            )
            firestore.collection("users")
                .document(uid)
                .collection("captures")
                .add(data)
                .await()
        } catch (_: Exception) { /* no-op */ }
    }
    }
