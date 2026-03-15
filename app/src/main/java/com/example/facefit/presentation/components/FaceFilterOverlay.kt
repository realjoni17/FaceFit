package com.example.facefit.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.facefit.domain.models.AnchorPoint
import com.example.facefit.domain.models.DetectedFace
import com.example.facefit.domain.models.FaceFilter
import com.example.facefit.domain.models.FilterCatalog

@Composable
fun FaceFilterOverlay(
    faces: List<DetectedFace>,
    filter: FaceFilter,
    imageWidth: Int,
    imageHeight: Int,
    isFrontCamera: Boolean,
    modifier: Modifier = Modifier
) {
    if (filter.id == FilterCatalog.NONE.id || faces.isEmpty()) return

    Canvas(modifier = modifier) {
        val canvasW = size.width
        val canvasH = size.height

        // Scale factors from ML Kit image coords → canvas coords
        val scaleX = canvasW / imageWidth.toFloat()
        val scaleY = canvasH / imageHeight.toFloat()

        faces.forEach { face ->
            drawFaceFilter(face, filter, scaleX, scaleY, isFrontCamera, canvasW)
        }
    }
}

private fun DrawScope.drawFaceFilter(
    face: DetectedFace,
    filter: FaceFilter,
    scaleX: Float,
    scaleY: Float,
    isFrontCamera: Boolean,
    canvasWidth: Float
) {
    val box = face.boundingBox
    val faceLeft   = box.left * scaleX
    val faceTop    = box.top * scaleY
    val faceRight  = box.right * scaleX
    val faceBottom = box.bottom * scaleY
    val faceWidth  = faceRight - faceLeft
    val faceHeight = faceBottom - faceTop
    val faceCenterX = if (isFrontCamera) canvasWidth - (faceLeft + faceWidth / 2f)
    else faceLeft + faceWidth / 2f
    val faceCenterY = faceTop + faceHeight / 2f

    val asset = filter.overlayAsset
    val overlayWidth = faceWidth * asset.scaleMultiplier
    val overlayHeight = overlayWidth

    val anchorY = when (asset.anchorPoint) {
        AnchorPoint.FOREHEAD -> faceTop + faceHeight * 0.15f
        AnchorPoint.EYES     -> faceTop + faceHeight * 0.38f
        AnchorPoint.NOSE     -> faceTop + faceHeight * 0.55f
        AnchorPoint.MOUTH    -> faceTop + faceHeight * 0.75f
        AnchorPoint.FULL_FACE -> faceCenterY
    } + faceHeight * asset.yOffsetFactor

    val rotation = face.headEulerAngleZ

    rotate(degrees = -rotation, pivot = Offset(faceCenterX, faceCenterY)) {
        when (filter.id) {
            "rose_crown"   -> drawRoseCrown(faceCenterX, anchorY, overlayWidth, overlayHeight)
            "cat_ears"     -> drawCatEars(faceCenterX, anchorY, overlayWidth, overlayHeight)
            "dog_ears"     -> drawDogEars(faceCenterX, anchorY, overlayWidth, overlayHeight)
            "glasses"      -> drawGlasses(faceCenterX, anchorY, overlayWidth, faceWidth, filter)
            "heart_glasses"-> drawHeartGlasses(faceCenterX, anchorY, overlayWidth, faceWidth)
            "rainbow"      -> drawRainbow(faceCenterX, anchorY, overlayWidth)
            "star_mask"    -> drawStarMask(faceCenterX, faceCenterY, faceWidth, faceHeight)
        }
    }
}

// ──────────────────────────────────────────────────────────────────────────────
// Filter drawing functions
// ──────────────────────────────────────────────────────────────────────────────

private fun DrawScope.drawRoseCrown(cx: Float, y: Float, w: Float, h: Float) {
    val rosePositions = listOf(-0.4f, -0.2f, 0f, 0.2f, 0.4f)
    val roseColors = listOf(
        Color(0xFFFF3366), Color(0xFFFF6699), Color(0xFFFF1744),
        Color(0xFFFF6699), Color(0xFFFF3366)
    )
    // Stem arc
    drawArc(
        color = Color(0xFF4CAF50),
        startAngle = 200f, sweepAngle = 140f,
        useCenter = false,
        topLeft = androidx.compose.ui.geometry.Offset(cx - w * 0.5f, y - h * 0.5f),
        size = androidx.compose.ui.geometry.Size(w, h * 0.3f),
        style = Stroke(width = 4f, cap = StrokeCap.Round)
    )
    // Roses
    rosePositions.forEachIndexed { i, xOff ->
        val rx = cx + xOff * w
        val ry = y + h * (0.01f + if (i == 2) 0.01f else 0f)
        val radius = w * 0.065f
        // Petals
        for (angle in 0 until 360 step 60) {
            val rad = Math.toRadians(angle.toDouble())
            drawCircle(
                color = roseColors[i].copy(alpha = 0.7f),
                radius = radius,
                center = Offset(rx + (radius * 0.8f * Math.cos(rad)).toFloat(),
                    ry + (radius * 0.8f * Math.sin(rad)).toFloat())
            )
        }
        drawCircle(color = roseColors[i], radius = radius * 0.6f, center = Offset(rx, ry))
        drawCircle(color = Color(0xFFFFD700), radius = radius * 0.2f, center = Offset(rx, ry))
    }
    // Leaves
    for (sign in listOf(-1f, 1f)) {
        val leafX = cx + sign * w * 0.25f
        val path = Path().apply {
            moveTo(leafX, y)
            cubicTo(leafX + sign * w * 0.15f, y - h * 0.12f,
                leafX + sign * w * 0.2f, y - h * 0.05f,
                leafX + sign * w * 0.08f, y)
            close()
        }
        drawPath(path, Color(0xFF4CAF50).copy(alpha = 0.85f))
    }
}

private fun DrawScope.drawCatEars(cx: Float, y: Float, w: Float, h: Float) {
    for (sign in listOf(-1f, 1f)) {
        val earCx = cx + sign * w * 0.28f
        val path = Path().apply {
            moveTo(earCx - w * 0.12f, y + h * 0.1f)
            lineTo(earCx, y - h * 0.5f)
            lineTo(earCx + w * 0.12f, y + h * 0.1f)
            close()
        }
        drawPath(path, Color(0xFFF48FB1))
        val innerPath = Path().apply {
            moveTo(earCx - w * 0.065f, y + h * 0.05f)
            lineTo(earCx, y - h * 0.35f)
            lineTo(earCx + w * 0.065f, y + h * 0.05f)
            close()
        }
        drawPath(innerPath, Color(0xFFFF80AB))
    }
}

private fun DrawScope.drawDogEars(cx: Float, y: Float, w: Float, h: Float) {
    for (sign in listOf(-1f, 1f)) {
        val earCx = cx + sign * w * 0.38f
        drawCircle(
            color = Color(0xFFBCAAA4),
            radius = w * 0.22f,
            center = Offset(earCx, y - h * 0.1f)
        )
        drawCircle(
            color = Color(0xFFA1887F),
            radius = w * 0.14f,
            center = Offset(earCx, y - h * 0.05f)
        )
    }
}

private fun DrawScope.drawGlasses(cx: Float, cy: Float, w: Float, faceW: Float, filter: FaceFilter) {
    val lensRadius = w * 0.21f
    val bridgeY = cy
    val lCx = cx - faceW * 0.18f
    val rCx = cx + faceW * 0.18f
    val frameColor = filter.overlayAsset.tint ?: Color(0xFF212121)
    val lensColor = Color(0xFF1565C0).copy(alpha = 0.35f)

    // Lenses
    drawCircle(lensColor, lensRadius, Offset(lCx, bridgeY))
    drawCircle(lensColor, lensRadius, Offset(rCx, bridgeY))
    // Frames
    drawCircle(frameColor, lensRadius, Offset(lCx, bridgeY), style = Stroke(width = 5f))
    drawCircle(frameColor, lensRadius, Offset(rCx, bridgeY), style = Stroke(width = 5f))
    // Bridge
    drawLine(frameColor, Offset(lCx + lensRadius, bridgeY), Offset(rCx - lensRadius, bridgeY), strokeWidth = 4f)
    // Arms
    drawLine(frameColor, Offset(lCx - lensRadius, bridgeY), Offset(lCx - lensRadius - faceW * 0.18f, bridgeY - 5f), strokeWidth = 4f)
    drawLine(frameColor, Offset(rCx + lensRadius, bridgeY), Offset(rCx + lensRadius + faceW * 0.18f, bridgeY - 5f), strokeWidth = 4f)
}

private fun DrawScope.drawHeartGlasses(cx: Float, cy: Float, w: Float, faceW: Float) {
    val lCx = cx - faceW * 0.18f
    val rCx = cx + faceW * 0.18f
    val frameColor = Color(0xFFFF1493)
    val lensColor = Color(0xFFFF69B4).copy(alpha = 0.4f)

    listOf(lCx, rCx).forEach { hcx ->
        val heartPath = Path().apply {
            val s = w * 0.15f
            moveTo(hcx, cy + s * 0.8f)
            cubicTo(hcx - s * 2, cy - s, hcx - s * 2, cy - s * 2f, hcx, cy - s * 0.5f)
            cubicTo(hcx + s * 2, cy - s * 2f, hcx + s * 2, cy - s, hcx, cy + s * 0.8f)
            close()
        }
        drawPath(heartPath, lensColor)
        drawPath(heartPath, frameColor, style = Stroke(width = 4f))
    }
    drawLine(frameColor, Offset(lCx + w * 0.15f, cy), Offset(rCx - w * 0.15f, cy), strokeWidth = 3f)
}

private fun DrawScope.drawRainbow(cx: Float, y: Float, w: Float) {
    val rainbowColors = listOf(
        Color(0xFFFF0000), Color(0xFFFF7F00), Color(0xFFFFFF00),
        Color(0xFF00FF00), Color(0xFF0000FF), Color(0xFF8B00FF)
    )
    rainbowColors.forEachIndexed { i, color ->
        val radius = w * (0.5f - i * 0.06f)
        drawArc(
            color = color.copy(alpha = 0.85f),
            startAngle = 180f, sweepAngle = 180f,
            useCenter = false,
            topLeft = androidx.compose.ui.geometry.Offset(cx - radius, y - radius * 0.5f),
            size = androidx.compose.ui.geometry.Size(radius * 2, radius),
            style = Stroke(width = w * 0.04f, cap = StrokeCap.Round)
        )
    }
}

private fun DrawScope.drawStarMask(cx: Float, cy: Float, fw: Float, fh: Float) {
    val starPositions = listOf(
        Offset(cx - fw * 0.3f, cy - fh * 0.3f),
        Offset(cx + fw * 0.35f, cy - fh * 0.25f),
        Offset(cx - fw * 0.4f, cy + fh * 0.1f),
        Offset(cx + fw * 0.38f, cy + fh * 0.15f),
        Offset(cx, cy - fh * 0.45f)
    )
    val sizes = listOf(0.08f, 0.07f, 0.06f, 0.07f, 0.09f)
    starPositions.forEachIndexed { i, pos ->
        drawStar(pos.x, pos.y, fw * sizes[i], Color(0xFFFFD700))
    }
}

private fun DrawScope.drawStar(cx: Float, cy: Float, radius: Float, color: Color) {
    val path = Path()
    val outerR = radius
    val innerR = radius * 0.4f
    for (i in 0 until 10) {
        val angle = Math.toRadians((i * 36 - 90).toDouble())
        val r = if (i % 2 == 0) outerR else innerR
        val x = cx + (r * Math.cos(angle)).toFloat()
        val y = cy + (r * Math.sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color)
    drawPath(path, Color(0xFFFFF9C4).copy(alpha = 0.6f), style = Stroke(width = 2f))
}
