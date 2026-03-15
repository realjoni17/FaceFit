package com.example.facefit.domain.models


import androidx.compose.ui.graphics.Color


object FilterCatalog {

    val NONE = FaceFilter(
        id = "none",
        name = "None",
        emoji = "🚫",
        category = FilterCategory.NONE,
        overlayAsset = FilterAsset()
    )

    val ROSE_CROWN = FaceFilter(
        id = "rose_crown",
        name = "Rose Crown",
        emoji = "🌹",
        category = FilterCategory.CROWN,
        overlayAsset = FilterAsset(
            painter = FilterPainter.CANVAS,
            anchorPoint = AnchorPoint.FOREHEAD,
            scaleMultiplier = 1.4f,
            yOffsetFactor = -0.6f
        )
    )

    val CAT_EARS = FaceFilter(
        id = "cat_ears",
        name = "Cat Ears",
        emoji = "🐱",
        category = FilterCategory.ANIMAL_EARS,
        overlayAsset = FilterAsset(
            painter = FilterPainter.CANVAS,
            anchorPoint = AnchorPoint.FOREHEAD,
            scaleMultiplier = 1.2f,
            yOffsetFactor = -0.5f
        )
    )

    val DOG_EARS = FaceFilter(
        id = "dog_ears",
        name = "Dog Ears",
        emoji = "🐶",
        category = FilterCategory.ANIMAL_EARS,
        overlayAsset = FilterAsset(
            painter = FilterPainter.CANVAS,
            anchorPoint = AnchorPoint.FOREHEAD,
            scaleMultiplier = 1.3f,
            yOffsetFactor = -0.5f
        )
    )

    val GLASSES = FaceFilter(
        id = "glasses",
        name = "Cool Glasses",
        emoji = "😎",
        category = FilterCategory.GLASSES,
        overlayAsset = FilterAsset(
            painter = FilterPainter.CANVAS,
            anchorPoint = AnchorPoint.EYES,
            scaleMultiplier = 1.1f,
            yOffsetFactor = 0f
        )
    )

    val HEART_GLASSES = FaceFilter(
        id = "heart_glasses",
        name = "Heart Glasses",
        emoji = "🥰",
        category = FilterCategory.GLASSES,
        overlayAsset = FilterAsset(
            painter = FilterPainter.CANVAS,
            anchorPoint = AnchorPoint.EYES,
            scaleMultiplier = 1.0f,
            yOffsetFactor = 0f,
            tint = Color(0xFFFF69B4)
        )
    )

    val RAINBOW = FaceFilter(
        id = "rainbow",
        name = "Rainbow",
        emoji = "🌈",
        category = FilterCategory.DECORATION,
        overlayAsset = FilterAsset(
            painter = FilterPainter.CANVAS,
            anchorPoint = AnchorPoint.FOREHEAD,
            scaleMultiplier = 1.5f,
            yOffsetFactor = -0.7f
        )
    )

    val STAR_MASK = FaceFilter(
        id = "star_mask",
        name = "Star Mask",
        emoji = "⭐",
        category = FilterCategory.MASK,
        overlayAsset = FilterAsset(
            painter = FilterPainter.CANVAS,
            anchorPoint = AnchorPoint.FULL_FACE,
            scaleMultiplier = 1.0f,
            yOffsetFactor = 0f
        )
    )

    val all: List<FaceFilter> = listOf(
        NONE,
        ROSE_CROWN,
        CAT_EARS,
        DOG_EARS,
        GLASSES,
        HEART_GLASSES,
        RAINBOW,
        STAR_MASK
    )
}
