package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.theme.LowestPriceGreen
import com.example.ui.theme.UgashopOrange
import com.example.ui.theme.UgashopPeach

@Composable
fun MtnMomoIcon(
    modifier: Modifier = Modifier,
    size: Dp = 28.dp,
) {
    Surface(
        shape = RoundedCornerShape(7.dp),
        color = Color(0xFFFFCB05),
        border = BorderStroke(1.dp, Color(0xFF003B5C).copy(alpha = 0.25f)),
        modifier = modifier
            .size(size)
            .testTag("mtn_momo_brand_icon"),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = this.size.width
                val h = this.size.height
                drawOval(
                    color = Color(0xFF003B5C),
                    topLeft = Offset(w * 0.08f, h * 0.22f),
                    size = Size(w * 0.84f, h * 0.56f),
                    style = Stroke(width = w * 0.08f),
                )
            }
            Text(
                text = "MTN",
                fontSize = (size.value * 0.30f).sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFF003B5C),
                letterSpacing = (-0.4).sp,
            )
        }
    }
}

@Composable
fun AirtelMoneyIcon(
    modifier: Modifier = Modifier,
    size: Dp = 28.dp,
) {
    Surface(
        shape = RoundedCornerShape(7.dp),
        color = Color(0xFFED1C24),
        modifier = modifier
            .size(size)
            .testTag("airtel_money_brand_icon"),
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding((size.value * 0.14f).dp),
        ) {
            val w = this.size.width
            val h = this.size.height
            // Airtel signature curved loop wave
            val wave = Path().apply {
                moveTo(w * 0.18f, h * 0.78f)
                cubicTo(
                    w * 0.10f, h * 0.35f,
                    w * 0.62f, h * 0.06f,
                    w * 0.84f, h * 0.34f,
                )
                cubicTo(
                    w * 0.96f, h * 0.50f,
                    w * 0.74f, h * 0.84f,
                    w * 0.48f, h * 0.76f,
                )
                cubicTo(
                    w * 0.32f, h * 0.71f,
                    w * 0.38f, h * 0.44f,
                    w * 0.62f, h * 0.46f,
                )
            }
            drawPath(
                path = wave,
                color = Color.White,
                style = Stroke(
                    width = w * 0.15f,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                ),
            )
        }
    }
}

@Composable
fun ShopAvatarBadge(
    shopName: String,
    avatarUri: String?,
    isVerified: Boolean,
    size: Dp = 46.dp,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.size(size)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(UgashopPeach)
                .border(1.dp, UgashopOrange.copy(alpha = 0.25f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.Storefront,
                contentDescription = shopName,
                tint = UgashopOrange,
                modifier = Modifier.size(size * 0.52f),
            )
            if (!avatarUri.isNullOrBlank()) {
                AsyncImage(
                    model = avatarUri,
                    contentDescription = "$shopName photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape),
                )
            }
        }
        if (isVerified) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(size * 0.34f)
                    .clip(CircleShape)
                    .background(Color.White)
                    .padding(1.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "Verified Shop",
                    tint = LowestPriceGreen,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}
