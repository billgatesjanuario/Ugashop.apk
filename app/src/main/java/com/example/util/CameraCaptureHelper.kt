package com.example.util

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

object CameraCaptureHelper {

    fun hasCameraPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA,
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun createCameraOutputUri(context: Context, prefix: String): Uri? {
        return runCatching {
            val cameraDir = File(context.cacheDir, "camera").apply { mkdirs() }
            val photoFile = File(cameraDir, "${prefix}_${System.currentTimeMillis()}.jpg")
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                photoFile,
            )
        }.getOrNull()
    }

    /**
     * Copies a camera or Photo Picker image into permanent internal app storage
     * (re-encoding down if huge) so Coil and ML Kit always have reliable file access.
     */
    fun persistImageUri(context: Context, sourceUri: Uri, tag: String): String {
        return runCatching {
            val mediaDir = File(context.filesDir, "ugashop_media").apply { mkdirs() }
            val destFile = File(mediaDir, "${tag}_${System.currentTimeMillis()}.jpg")

            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                BitmapFactory.decodeStream(input, null, bounds)
            }

            if (bounds.outWidth > 0 && bounds.outHeight > 0) {
                var sample = 1
                val maxDim = maxOf(bounds.outWidth, bounds.outHeight)
                while (maxDim / sample > 1600) {
                    sample *= 2
                }
                val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
                val decoded = context.contentResolver.openInputStream(sourceUri)?.use { input ->
                    BitmapFactory.decodeStream(input, null, decodeOpts)
                }
                if (decoded != null) {
                    FileOutputStream(destFile).use { out ->
                        decoded.compress(Bitmap.CompressFormat.JPEG, 88, out)
                    }
                    decoded.recycle()
                    return Uri.fromFile(destFile).toString()
                }
            }

            // Direct stream copy fallback if bitmap decoding isn't needed or not applicable
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(destFile).use { out ->
                    input.copyTo(out)
                }
            }
            if (destFile.exists() && destFile.length() > 0L) {
                Uri.fromFile(destFile).toString()
            } else {
                sourceUri.toString()
            }
        }.getOrElse {
            sourceUri.toString()
        }
    }
}
