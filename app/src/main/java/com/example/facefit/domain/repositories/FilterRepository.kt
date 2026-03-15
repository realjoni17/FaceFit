package com.example.facefit.domain.repositories

import com.example.facefit.domain.models.FaceFilter

interface FilterRepository {

    fun getAllFilters(): List<FaceFilter>

    suspend fun saveUserFilterPreference(filterId: String)

    suspend fun getUserFilterPreference(): String?

    suspend fun saveCaptureRecord(filterId: String, filePath: String)


}