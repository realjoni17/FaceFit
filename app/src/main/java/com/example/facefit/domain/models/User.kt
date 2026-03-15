package com.example.facefit.domain.models

import com.google.firebase.Timestamp

data class User(
    val uid: String = "",
    val email: String = "",
    val displayName: String = "",
    val photoUrl: String = "",
    val createdAt: Timestamp = Timestamp.now(),
    val capturedPhotos: Int = 0,
    val favoriteFilters: List<String> = emptyList()
) {
    // No-arg constructor for Firestore deserialization
    constructor() : this("", "", "", "")
}

data class CapturedPhoto(
    val id: String = "",
    val userId: String = "",
    val filterId: String = "",
    val filterName: String = "",
    val localPath: String = "",
    val capturedAt: Timestamp = Timestamp.now()
)
