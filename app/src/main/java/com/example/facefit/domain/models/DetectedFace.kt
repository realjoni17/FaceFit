package com.example.facefit.domain.models

import android.graphics.PointF
import android.graphics.RectF

data class DetectedFace(
    val boundingBox: RectF,
    val leftEye: PointF?,
    val rightEye: PointF?,
    val noseTip: PointF?,
    val mouthLeft: PointF?,
    val mouthRight: PointF?,
    val leftCheek: PointF?,
    val rightCheek: PointF?,
    val headEulerAngleZ: Float = 0f,  // rotation (roll)
    val headEulerAngleY: Float = 0f,  // rotation (yaw)
    val trackingId: Int? = null
)
