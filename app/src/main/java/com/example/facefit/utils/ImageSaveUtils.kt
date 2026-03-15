package com.example.facefit.utils

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import com.example.facefit.domain.models.Result as util


class ImageSaveUtils @Inject constructor(
    private val context: Context
) {

    fun saveBitmapToGallery(bitmap: Bitmap, filterName: String): util<String> {
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val fileName = "FaceFit_${filterName}_$timestamp.jpg"

        return try {
            val outputStream: OutputStream
            val filePath: String

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val contentValues = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                    put(MediaStore.Images.Media.RELATIVE_PATH,
                        "${Environment.DIRECTORY_PICTURES}/FaceFitAR")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }

                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
                    ?: return util.Error(Exception("Failed to create media store entry"))

                outputStream = resolver.openOutputStream(uri)
                    ?: return util.Error(Exception("Failed to open output stream"))

                bitmap.compress(Bitmap.CompressFormat.JPEG, 95, outputStream)
                outputStream.close()

                contentValues.clear()
                contentValues.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, contentValues, null, null)

                filePath = uri.toString()
            } else {
                @Suppress("DEPRECATION")
                val dir = Environment.getExternalStoragePublicDirectory(
                    "${Environment.DIRECTORY_PICTURES}/FaceFitAR"
                )
                dir.mkdirs()
                val file = java.io.File(dir, fileName)
                outputStream = file.outputStream()
                bitmap.compress(Bitmap.CompressFormat.JPEG, 95, outputStream)
                outputStream.close()
                filePath = file.absolutePath
            }

             util.Success(filePath)
        } catch (e: Exception) {
            util.Error(e, "Failed to save photo: ${e.localizedMessage}")
        }
    }
}
