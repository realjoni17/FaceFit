package com.example.facefit.utils


import android.graphics.PointF
import android.graphics.RectF
import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.example.facefit.domain.models.DetectedFace
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.Face
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import com.google.mlkit.vision.face.FaceLandmark
import com.google.mlkit.vision.face.FaceDetector as Detector



class FaceDetectionAnalyzer(
    private val onFacesDetected: (List<DetectedFace>, Int, Int) -> Unit
) : ImageAnalysis.Analyzer{

    private val options = FaceDetectorOptions.Builder()
        .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
        .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_ALL)
        .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_NONE)
        .setMinFaceSize(0.15f)
        .enableTracking()
        .build()

    private val detector : Detector = FaceDetection.getClient(options)

    @OptIn(ExperimentalGetImage::class)
    override fun analyze(image: ImageProxy) {
        val mediaImage = image.image ?: run {
            image.close()
            return
        }

        val image1 = InputImage.fromMediaImage(mediaImage,image.imageInfo.rotationDegrees)
        val width = image1.width
        val height = image1.height

        detector.process(image1)
            .addOnSuccessListener {  faces ->
                val detectedFace = faces.map { it.toDetectedFace() }
                onFacesDetected(detectedFace, width, height)
            }

            .addOnCompleteListener {
                image.close()
            }


    }


    private fun Face.toDetectedFace() : DetectedFace {
        val box = boundingBox
        return DetectedFace(
            boundingBox = RectF(
                box.left.toFloat(),
                box.top.toFloat(),
                box.right.toFloat(),
                box.bottom.toFloat()
            ),
            leftEye = getLandmark(FaceLandmark.LEFT_EYE)?.position,
            rightEye = getLandmark(FaceLandmark.RIGHT_EYE)?.position,
            noseTip =  getLandmark(FaceLandmark.NOSE_BASE)?.position,
            mouthLeft = getLandmark(FaceLandmark.MOUTH_LEFT)?.position,
            mouthRight = getLandmark(FaceLandmark.MOUTH_RIGHT)?.position,
            leftCheek = getLandmark(FaceLandmark.LEFT_CHEEK)?.position,
            rightCheek = getLandmark(FaceLandmark.RIGHT_CHEEK)?.position,
            headEulerAngleZ = headEulerAngleZ,
            headEulerAngleY = headEulerAngleY,
            trackingId = trackingId
        )
    }

    private fun com.google.mlkit.vision.common.PointF3D.toPointF() = PointF(x, y)
}