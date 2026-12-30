package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.model.Product
import java.text.NumberFormat
import java.util.Locale

object FormatUtils {
    private val ugxFormat: NumberFormat = NumberFormat.getNumberInstance(Locale.US)

    fun formatUgx(amount: Long): String {
        return "UGX ${ugxFormat.format(amount)}"
    }

    fun formatCompactUgx(amount: Long): String {
        return when {
            amount >= 1_000_000 -> {
                val m = amount / 1_000_000.0
                if (m % 1.0 == 0.0) "UGX ${m.toInt()}M" else String.format(Locale.US, "UGX %.1fM", m)
            }
            else -> formatUgx(amount)
        }
    }

    fun discountPercent(price: Long, oldPrice: Long?): Int? {
        if (oldPrice == null || oldPrice <= price) return null
        return (((oldPrice - price).toDouble() / oldPrice) * 100).toInt().coerceAtLeast(1)
    }

    fun formatPostedAgo(createdAtMillis: Long, referenceMillis: Long = System.currentTimeMillis()): String {
        val diff = (referenceMillis - createdAtMillis).coerceAtLeast(0L)
        val hours = diff / 3_600_000L
        return when {
            hours < 1L -> "Posted just now"
            hours < 24L -> "Posted ${hours}h ago"
            else -> {
                val days = (hours / 24L).coerceAtLeast(1L)
                if (days == 1L) "Posted 1 day ago" else "Posted $days days ago"
            }
        }
    }

    fun normalizeUgandanPhone(raw: String): String {
        val digits = raw.filter { it.isDigit() }
        return when {
            digits.startsWith("256") -> digits
            digits.startsWith("0") && digits.length >= 10 -> "256${digits.drop(1)}"
            digits.length == 9 -> "256$digits"
            else -> digits.ifEmpty { "256772410885" }
        }
    }

    fun openWhatsApp(context: Context, phoneNumber: String, message: String) {
        val cleanNumber = normalizeUgandanPhone(phoneNumber)
        val uri = Uri.parse("https://wa.me/$cleanNumber?text=${Uri.encode(message)}")
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(
                context,
                "WhatsApp chat ready for +$cleanNumber",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    fun callSeller(context: Context, phoneNumber: String) {
        val cleanNumber = "+${normalizeUgandanPhone(phoneNumber)}"
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleanNumber")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(
                context,
                "Seller phone: $cleanNumber",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    fun shareProduct(context: Context, product: Product) {
        val text = "Check out ${product.name} for ${formatUgx(product.priceUgx)} at ${product.shopName} (${product.locationArea}) on Ugashop!"
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        try {
            context.startActivity(Intent.createChooser(intent, "Share on Ugashop"))
        } catch (_: Exception) {
            Toast.makeText(context, text, Toast.LENGTH_SHORT).show()
        }
    }

    fun openShopOnMap(context: Context, product: Product) {
        val label = Uri.encode("${product.shopName}, ${product.locationArea}, ${product.city}")
        val geoUri = Uri.parse("geo:${product.latitude},${product.longitude}?q=${product.latitude},${product.longitude}($label)")
        val geoIntent = Intent(Intent.ACTION_VIEW, geoUri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(geoIntent)
        } catch (_: Exception) {
            val webUri = Uri.parse(
                "https://www.google.com/maps/search/?api=1&query=${product.latitude},${product.longitude}"
            )
            val webIntent = Intent(Intent.ACTION_VIEW, webUri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(webIntent)
            } catch (_: Exception) {
                Toast.makeText(
                    context,
                    "${product.shopName} • ${product.locationArea}, ${product.city}",
                    Toast.LENGTH_LONG,
                ).show()
            }
        }
    }
}
