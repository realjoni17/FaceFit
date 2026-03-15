package com.example.facefit.domain.models

data class FaceFilter(
    val id: String,
    val name: String,
    val emoji: String,           // Used in filter carousel preview
    val category: FilterCategory,
    val overlayAsset: FilterAsset
)

enum class FilterCategory {
    CROWN, ANIMAL_EARS, GLASSES, MASK, DECORATION, NONE
}

/**
 * Describes how a filter overlay should be drawn relative to detected facial landmarks.
 */
data class FilterAsset(
    val drawableRes: Int? = null,   // Optional: vector/bitmap drawable
    val painter: FilterPainter = FilterPainter.CANVAS,
    val anchorPoint: AnchorPoint = AnchorPoint.FOREHEAD,
    val scaleMultiplier: Float = 1.2f,
    val yOffsetFactor: Float = 0f,   // fraction of face height, negative = up
    val tint: androidx.compose.ui.graphics.Color? = null
)

enum class FilterPainter {
    CANVAS,    // Drawn via Canvas API in FaceOverlayCanvas
    DRAWABLE   // Loaded from drawable resource
}

enum class AnchorPoint {
    FOREHEAD,
    EYES,
    NOSE,
    MOUTH,
    FULL_FACE
}
