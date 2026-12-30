package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.ui.theme.DangerRed
import com.example.ui.theme.LowestPriceBg
import com.example.ui.theme.LowestPriceGreen
import com.example.ui.theme.PlusJakartaSans
import com.example.ui.theme.UgashopBorder
import com.example.ui.theme.UgashopInk
import com.example.ui.theme.UgashopMuted
import com.example.ui.theme.UgashopOrange
import com.example.ui.theme.UgashopPeachSoft
import com.example.ui.theme.UgashopSurface
import com.example.util.GoogleAuthHelper
import com.google.firebase.auth.FirebaseUser

@Composable
fun AuthScreen(
    authNotice: String?,
    onAuthSuccess: (FirebaseUser?) -> Unit,
    onContinueAsGuest: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var isLoading by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .testTag("auth_screen"),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            val topWave = Path().apply {
                moveTo(w * 0.62f, 0f)
                cubicTo(w * 0.78f, h * 0.08f, w * 0.90f, h * 0.14f, w, h * 0.19f)
                lineTo(w, 0f)
                close()
            }
            drawPath(
                path = topWave,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFFACC15).copy(alpha = 0.28f),
                        UgashopOrange.copy(alpha = 0.65f),
                        Color(0xFFE11D24).copy(alpha = 0.75f),
                    ),
                    start = Offset(w * 0.62f, 0f),
                    end = Offset(w, h * 0.19f),
                ),
            )

            val bottomWave = Path().apply {
                moveTo(0f, h * 0.90f)
                cubicTo(w * 0.25f, h * 0.97f, w * 0.68f, h * 0.94f, w, h * 0.87f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(
                path = bottomWave,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color(0xFFE11D24).copy(alpha = 0.85f),
                        UgashopOrange.copy(alpha = 0.75f),
                        Color(0xFFFACC15).copy(alpha = 0.45f),
                    ),
                ),
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .testTag("auth_list"),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            item {
                Spacer(modifier = Modifier.height(16.dp))
                UgashopVectorBagLogo(modifier = Modifier.size(72.dp))
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = UgashopOrange, fontWeight = FontWeight.ExtraBold)) {
                            append("Uga")
                        }
                        withStyle(SpanStyle(color = UgashopInk, fontWeight = FontWeight.ExtraBold)) {
                            append("shop")
                        }
                    },
                    fontFamily = PlusJakartaSans,
                    fontSize = 30.sp,
                    letterSpacing = (-0.6).sp,
                )
                Text(
                    text = "M A R K E T P L A C E",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.sp),
                    color = UgashopMuted,
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Welcome to Ugashop",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = UgashopInk,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Sign in with Google to sync liked items across Ugandan towns and unlock nearby arrival deal alerts.",
                    style = MaterialTheme.typography.bodySmall,
                    color = UgashopMuted,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(18.dp))
            }

            if (!authNotice.isNullOrBlank()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = LowestPriceBg,
                        border = BorderStroke(1.dp, LowestPriceGreen.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = LowestPriceGreen,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = authNotice,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = LowestPriceGreen,
                            )
                        }
                    }
                }
            }

            if (!authError.isNullOrBlank()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFFEE2E2),
                        border = BorderStroke(1.dp, DangerRed),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ErrorOutline,
                                contentDescription = null,
                                tint = DangerRed,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = authError ?: "",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = DangerRed,
                            )
                        }
                    }
                }
            }

            // Feature highlights card
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = UgashopPeachSoft,
                    border = BorderStroke(1.dp, UgashopOrange.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        AuthFeatureRow(
                            icon = Icons.Filled.LocationOn,
                            title = "Travel-Aware Deal Alerts",
                            subtitle = "Like an item in Rubirizi, arrive in Kampala, and get alerts for the nearest shops selling it.",
                        )
                        AuthFeatureRow(
                            icon = Icons.Filled.NotificationsActive,
                            title = "Live Cloud Sync & Offline Likes",
                            subtitle = "Access your liked items even when offline; browse nearby shops whenever online.",
                        )
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }

            // Primary Google Sign-In Button
            item {
                Surface(
                    onClick = {
                        if (!isLoading) {
                            isLoading = true
                            authError = null
                            GoogleAuthHelper.onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                scope = scope,
                                onAuthSuccess = { user ->
                                    isLoading = false
                                    onAuthSuccess(user)
                                },
                                onAuthError = { msg ->
                                    isLoading = false
                                    authError = msg
                                },
                                onAuthCancelled = {
                                    isLoading = false
                                },
                            )
                        }
                    },
                    shape = RoundedCornerShape(50),
                    shadowElevation = 6.dp,
                    color = UgashopSurface,
                    border = BorderStroke(1.dp, UgashopBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("google_signin_button"),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFFE11D24), UgashopOrange, Color(0xFFFF8F3D))
                                )
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(24.dp),
                            )
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color.White,
                                    modifier = Modifier.size(30.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        GoogleGVectorIcon(modifier = Modifier.size(18.dp))
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Sign in with Google",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    HorizontalDivider(modifier = Modifier.weight(1f), color = UgashopBorder)
                    Text(
                        text = "or",
                        style = MaterialTheme.typography.bodySmall,
                        color = UgashopMuted,
                        modifier = Modifier.padding(horizontal = 12.dp),
                    )
                    HorizontalDivider(modifier = Modifier.weight(1f), color = UgashopBorder)
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedButton(
                    onClick = onContinueAsGuest,
                    enabled = !isLoading,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, UgashopBorder),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("continue_guest_button"),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = null,
                            tint = UgashopMuted,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = "Continue as Guest",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = UgashopInk,
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = UgashopMuted,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthFeatureRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = UgashopOrange,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(20.dp),
        )
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = UgashopInk,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = UgashopMuted,
            )
        }
    }
}

@Composable
private fun GoogleGVectorIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = w * 0.2f
        val inset = stroke / 2f
        val arcSize = Size(w - stroke, h - stroke)
        val tl = Offset(inset, inset)

        drawArc(Color(0xFFEA4335), startAngle = -145f, sweepAngle = 100f, useCenter = false, topLeft = tl, size = arcSize, style = Stroke(stroke, cap = StrokeCap.Butt))
        drawArc(Color(0xFFFBBC05), startAngle = 135f, sweepAngle = 80f, useCenter = false, topLeft = tl, size = arcSize, style = Stroke(stroke, cap = StrokeCap.Butt))
        drawArc(Color(0xFF34A853), startAngle = 45f, sweepAngle = 90f, useCenter = false, topLeft = tl, size = arcSize, style = Stroke(stroke, cap = StrokeCap.Butt))
        drawArc(Color(0xFF4285F4), startAngle = -45f, sweepAngle = 90f, useCenter = false, topLeft = tl, size = arcSize, style = Stroke(stroke, cap = StrokeCap.Butt))
        drawLine(
            color = Color(0xFF4285F4),
            start = Offset(w * 0.52f, h * 0.50f),
            end = Offset(w * 0.90f, h * 0.50f),
            strokeWidth = stroke * 0.95f,
            cap = StrokeCap.Round,
        )
    }
}
