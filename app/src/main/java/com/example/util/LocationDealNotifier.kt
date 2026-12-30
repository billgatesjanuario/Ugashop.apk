package com.example.util

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import coil.ImageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import com.example.MainActivity
import com.example.R
import com.example.model.Product
import kotlinx.coroutines.withTimeoutOrNull

object LocationDealNotifier {

    const val CHANNEL_ID = "ugashop_nearby_deals"
    const val EXTRA_PRODUCT_ID = "ugashop_product_id"

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    private fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Nearby Liked Deals",
                    NotificationManager.IMPORTANCE_HIGH,
                ).apply {
                    description = "Alerts when you arrive in a new town where items you liked are sold nearby."
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    @SuppressLint("MissingPermission")
    suspend fun showArrivalDealNotification(
        context: Context,
        product: Product,
        originCity: String,
        arrivedCity: String,
        distanceKm: Double,
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        ensureChannel(context)

        val distanceText = String.format("%.1f km", distanceKm.coerceAtLeast(0.1))
        val title = if (originCity.isNotBlank() && !originCity.equals(arrivedCity, ignoreCase = true)) {
            "Arrived in $arrivedCity • Liked item nearby!"
        } else {
            "Nearby match in $arrivedCity!"
        }
        val body = "${product.name} (${FormatUtils.formatUgx(product.priceUgx)}) is at ${product.shopName} in ${product.locationArea} — $distanceText away."

        val imageUrl = product.imageUrls.firstOrNull()
        val bitmap: Bitmap? = if (!imageUrl.isNullOrBlank()) {
            loadProductBitmap(context, imageUrl)
        } else {
            null
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_PRODUCT_ID, product.id)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            product.id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_ugashop)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        if (bitmap != null) {
            builder
                .setLargeIcon(bitmap)
                .setStyle(
                    NotificationCompat.BigPictureStyle()
                        .bigPicture(bitmap)
                        .bigLargeIcon(null as Bitmap?)
                        .setBigContentTitle(title)
                        .setSummaryText(body)
                )
        } else {
            // Words-only fallback when image cannot be fetched
            builder.setStyle(
                NotificationCompat.BigTextStyle()
                    .setBigContentTitle(title)
                    .bigText(body)
            )
        }

        return runCatching {
            NotificationManagerCompat.from(context).notify(product.id.hashCode(), builder.build())
            true
        }.getOrDefault(false)
    }

    private suspend fun loadProductBitmap(context: Context, imageUrl: String): Bitmap? {
        return withTimeoutOrNull(4_000L) {
            runCatching {
                val loader = ImageLoader(context)
                val request = ImageRequest.Builder(context)
                    .data(imageUrl)
                    .allowHardware(false)
                    .size(720, 420)
                    .build()
                val result = loader.execute(request)
                (result as? SuccessResult)?.drawable?.toBitmap()
            }.getOrNull()
        }
    }
}
