package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.ui.UgashopApp
import com.example.ui.theme.UgashopTheme
import com.example.util.LocationDealNotifier
import com.google.firebase.FirebaseApp

class MainActivity : ComponentActivity() {

    private var notificationProductId by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (FirebaseApp.getApps(this).isEmpty()) {
            runCatching { FirebaseApp.initializeApp(this) }
        }
        notificationProductId = intent?.getStringExtra(LocationDealNotifier.EXTRA_PRODUCT_ID)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT,
            ),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT,
            ),
        )
        setContent {
            UgashopTheme {
                UgashopApp(
                    notificationProductId = notificationProductId,
                    onConsumeNotificationProduct = { notificationProductId = null },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val productId = intent.getStringExtra(LocationDealNotifier.EXTRA_PRODUCT_ID)
        if (!productId.isNullOrBlank()) {
            notificationProductId = productId
        }
    }
}
