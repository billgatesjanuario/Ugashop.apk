package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.theme.UgashopOrange
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SplashScreen(
    modifier: Modifier = Modifier,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "ugashop_splash")

    // 0.8s (800ms) smooth bounce loop: 0 -> -40 -> 0
    val jumpFraction by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 800
                0f at 0 using FastOutSlowInEasing
                0f at 90 using FastOutSlowInEasing
                1f at 420 using FastOutSlowInEasing
                0f at 740 using FastOutSlowInEasing
                0f at 800
            },
            repeatMode = RepeatMode.Restart,
        ),
        label = "jump_fraction",
    )

    // Squash & stretch synced to the 800ms jump
    val scaleX by infiniteTransition.animateFloat(
        initialValue = 1.15f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 800
                1.15f at 0
                0.92f at 160
                1.00f at 420
                0.95f at 660
                1.15f at 760
                1.15f at 800
            },
            repeatMode = RepeatMode.Restart,
        ),
        label = "squash_x",
    )

    val scaleY by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 800
                0.85f at 0
                1.10f at 160
                1.00f at 420
                1.06f at 660
                0.85f at 760
                0.85f at 800
            },
            repeatMode = RepeatMode.Restart,
        ),
        label = "squash_y",
    )

    // Tilt left and right (-12 deg to +12 deg) across successive jumps (1.6s full cycle)
    val tiltDegrees by infiniteTransition.animateFloat(
        initialValue = -12f,
        targetValue = -12f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 1600
                0f at 0
                (-12f) at 400 using FastOutSlowInEasing
                0f at 800 using FastOutSlowInEasing
                12f at 1200 using FastOutSlowInEasing
                0f at 1600 using FastOutSlowInEasing
            },
            repeatMode = RepeatMode.Restart,
        ),
        label = "bag_tilt",
    )

    // Continuous circular rotation for black, yellow, red swirl & dots around the bag
    val swirlRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "swirl_rotation",
    )

    // Bottom loading dots pulse
    val dotPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "dot_phase",
    )

    // Thin orange progress bar animating smoothly over 2.5s
    var targetProgress by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        targetProgress = 1f
    }
    val barProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
        label = "loading_bar",
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .testTag("splash_screen"),
    ) {
        // Center Stage: Orbiting Swirls + Dynamic Shadow + Bouncing Vector Bag (NO TEXT)
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(296.dp),
            contentAlignment = Alignment.Center,
        ) {
            // Rotating Uganda-colored circular swirls and orbiting dots
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationZ = swirlRotation },
            ) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val orbitRadius = size.minDimension * 0.41f
                val arcSize = Size(orbitRadius * 2f, orbitRadius * 2f)
                val arcTopLeft = Offset(cx - orbitRadius, cy - orbitRadius)

                val ugandaBlack = Color(0xFF14171A)
                val ugandaYellow = Color(0xFFFACC15)
                val ugandaRed = Color(0xFFE11D24)

                // Three crisp curved orbital swirl arcs
                drawArc(
                    color = ugandaBlack.copy(alpha = 0.85f),
                    startAngle = 0f,
                    sweepAngle = 62f,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round),
                )
                drawArc(
                    color = ugandaYellow,
                    startAngle = 120f,
                    sweepAngle = 62f,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round),
                )
                drawArc(
                    color = ugandaRed,
                    startAngle = 240f,
                    sweepAngle = 62f,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round),
                )

                // Orbiting dots in Black, Yellow, Red
                val dotAngles = listOf(85f to ugandaBlack, 205f to ugandaYellow, 325f to ugandaRed)
                dotAngles.forEach { (angleDeg, color) ->
                    val rad = Math.toRadians(angleDeg.toDouble())
                    val dotX = cx + (orbitRadius * cos(rad)).toFloat()
                    val dotY = cy + (orbitRadius * sin(rad)).toFloat()
                    drawCircle(
                        color = color,
                        radius = 6.dp.toPx(),
                        center = Offset(dotX, dotY),
                    )
                }

                // Inner subtle secondary dotted ring
                val innerRadius = size.minDimension * 0.34f
                val innerDots = listOf(30f to ugandaRed, 150f to ugandaBlack, 270f to ugandaYellow)
                innerDots.forEach { (angleDeg, color) ->
                    val rad = Math.toRadians(angleDeg.toDouble())
                    val dotX = cx + (innerRadius * cos(rad)).toFloat()
                    val dotY = cy + (innerRadius * sin(rad)).toFloat()
                    drawCircle(
                        color = color.copy(alpha = 0.7f),
                        radius = 3.5.dp.toPx(),
                        center = Offset(dotX, dotY),
                    )
                }
            }

            // Soft oval shadow under the bag that shrinks & fades as bag jumps up
            Canvas(
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = 78.dp)
                    .size(width = 132.dp, height = 26.dp),
            ) {
                val shadowScale = 1f - (jumpFraction * 0.42f)
                val shadowAlpha = 0.24f - (jumpFraction * 0.14f)
                val w = size.width * shadowScale
                val h = size.height * shadowScale
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = shadowAlpha),
                            Color.Black.copy(alpha = shadowAlpha * 0.35f),
                            Color.Transparent,
                        ),
                        center = Offset(size.width / 2f, size.height / 2f),
                        radius = (w / 2f).coerceAtLeast(1f),
                    ),
                    topLeft = Offset((size.width - w) / 2f, (size.height - h) / 2f),
                    size = Size(w, h),
                )
            }

            // Bouncing, Tilting, Squashing & Stretching Ugashop Vector Bag
            UgashopVectorBagLogo(
                modifier = Modifier
                    .size(164.dp)
                    .graphicsLayer {
                        translationY = (-40.dp.toPx()) * jumpFraction
                        rotationZ = tiltDegrees
                        this.scaleX = scaleX
                        this.scaleY = scaleY
                    },
            )
        }

        // Bottom Loading Dots + Thin Orange Loading Bar (NO TEXT)
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(bottom = 44.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val dotColors = listOf(
                    Color(0xFF14171A),
                    Color(0xFFFACC15),
                    Color(0xFFE11D24),
                )
                dotColors.forEachIndexed { idx, color ->
                    val phaseOffset = (dotPhase + idx * 0.28f) % 1f
                    val bump = if (phaseOffset < 0.5f) phaseOffset * 2f else (1f - phaseOffset) * 2f
                    Box(
                        modifier = Modifier
                            .size((8 + bump * 4).dp)
                            .clip(CircleShape)
                            .background(color.copy(alpha = 0.55f + bump * 0.45f)),
                    )
                }
            }

            Box(
                modifier = Modifier
                    .width(148.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFFFFEFE3)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(barProgress.coerceIn(0f, 1f))
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(UgashopOrange),
                )
            }
        }
    }
}

/**
 * Vector-drawn Ugashop Shopping Bag matching the attached icon:
 * - Back red/yellow handle + front black handle
 * - Bag body with Uganda black, red, white swoosh, and yellow/orange stripes
 * - Crisp white shopping cart icon inside
 */
@Composable
fun UgashopVectorBagLogo(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        val ugandaBlack = Color(0xFF111214)
        val ugandaRed = Color(0xFFE11D24)
        val ugandaYellow = Color(0xFFFACC15)
        val ugandaOrange = Color(0xFFFF6A00)

        // 1. Back handle (Red left half, Yellow right half)
        val backHandleRect = androidx.compose.ui.geometry.Rect(
            left = w * 0.36f,
            top = h * 0.08f,
            right = w * 0.72f,
            bottom = h * 0.42f,
        )
        drawArc(
            color = ugandaRed,
            startAngle = 180f,
            sweepAngle = 92f,
            useCenter = false,
            topLeft = backHandleRect.topLeft,
            size = backHandleRect.size,
            style = Stroke(width = w * 0.065f, cap = StrokeCap.Round),
        )
        drawArc(
            color = ugandaYellow,
            startAngle = 270f,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = backHandleRect.topLeft,
            size = backHandleRect.size,
            style = Stroke(width = w * 0.065f, cap = StrokeCap.Round),
        )

        // 2. Right 3D gusset depth panel (Yellow -> Orange -> Red)
        val gussetPath = Path().apply {
            moveTo(w * 0.74f, h * 0.25f)
            lineTo(w * 0.84f, h * 0.28f)
            cubicTo(w * 0.87f, h * 0.45f, w * 0.90f, h * 0.65f, w * 0.88f, h * 0.78f)
            cubicTo(w * 0.87f, h * 0.86f, w * 0.78f, h * 0.89f, w * 0.66f, h * 0.89f)
            lineTo(w * 0.66f, h * 0.28f)
            close()
        }
        drawPath(
            path = gussetPath,
            brush = Brush.verticalGradient(
                colors = listOf(ugandaYellow, ugandaOrange, ugandaRed),
                startY = h * 0.25f,
                endY = h * 0.89f,
            ),
        )

        // 3. Main Front Bag Silhouette
        val bagPath = Path().apply {
            moveTo(w * 0.20f, h * 0.34f)
            // Top curved edge rising gently to right
            quadraticTo(w * 0.50f, h * 0.30f, w * 0.77f, h * 0.24f)
            // Right curved edge
            cubicTo(w * 0.80f, h * 0.44f, w * 0.82f, h * 0.64f, w * 0.80f, h * 0.77f)
            // Bottom-right rounded corner
            cubicTo(w * 0.79f, h * 0.86f, w * 0.70f, h * 0.89f, w * 0.48f, h * 0.89f)
            // Bottom-left rounded corner
            cubicTo(w * 0.22f, h * 0.89f, w * 0.14f, h * 0.86f, w * 0.14f, h * 0.76f)
            // Left edge going up
            cubicTo(w * 0.14f, h * 0.60f, w * 0.17f, h * 0.45f, w * 0.20f, h * 0.34f)
            close()
        }

        // Clip Uganda stripes cleanly inside the bag body
        clipPath(bagPath) {
            // Base Black upper-left fill
            drawRect(color = ugandaBlack, size = size)

            // Sweeping Red diagonal band
            val redBand = Path().apply {
                moveTo(w * 0.10f, h * 0.92f)
                quadraticTo(w * 0.58f, h * 0.74f, w * 0.70f, h * 0.20f)
                lineTo(w * 0.92f, h * 0.20f)
                lineTo(w * 0.92f, h * 0.95f)
                close()
            }
            drawPath(
                path = redBand,
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF991B1B), ugandaRed, ugandaOrange),
                    start = Offset(w * 0.2f, h * 0.75f),
                    end = Offset(w * 0.82f, h * 0.35f),
                ),
            )

            // Sweeping Yellow / Gold lower-right band
            val yellowBand = Path().apply {
                moveTo(w * 0.28f, h * 0.92f)
                quadraticTo(w * 0.68f, h * 0.76f, w * 0.84f, h * 0.36f)
                lineTo(w * 0.92f, h * 0.40f)
                lineTo(w * 0.92f, h * 0.95f)
                close()
            }
            drawPath(
                path = yellowBand,
                brush = Brush.linearGradient(
                    colors = listOf(ugandaYellow, ugandaOrange, ugandaRed),
                    start = Offset(w * 0.35f, h * 0.85f),
                    end = Offset(w * 0.85f, h * 0.60f),
                ),
            )

            // Crisp White diagonal swoosh stripe separating red & yellow
            val whiteSwoosh = Path().apply {
                moveTo(w * 0.12f, h * 0.89f)
                quadraticTo(w * 0.62f, h * 0.74f, w * 0.84f, h * 0.34f)
            }
            drawPath(
                path = whiteSwoosh,
                color = Color.White,
                style = Stroke(width = w * 0.036f, cap = StrokeCap.Round),
            )

            // Subtle top-rim highlight
            drawLine(
                color = Color.White.copy(alpha = 0.85f),
                start = Offset(w * 0.19f, h * 0.34f),
                end = Offset(w * 0.77f, h * 0.24f),
                strokeWidth = w * 0.018f,
                cap = StrokeCap.Round,
            )
        }

        // 4. Front Sleek Black Handle
        val frontHandlePath = Path().apply {
            moveTo(w * 0.33f, h * 0.33f)
            cubicTo(w * 0.33f, h * 0.06f, w * 0.64f, h * 0.06f, w * 0.64f, h * 0.31f)
        }
        drawPath(
            path = frontHandlePath,
            color = ugandaBlack,
            style = Stroke(width = w * 0.068f, cap = StrokeCap.Round),
        )

        // 5. Crisp White Shopping Cart Icon inside the Bag
        val cartStroke = Stroke(
            width = w * 0.044f,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )
        val cartFrame = Path().apply {
            // Cart handle & slanted left stem
            moveTo(w * 0.25f, h * 0.45f)
            lineTo(w * 0.32f, h * 0.46f)
            lineTo(w * 0.38f, h * 0.67f)
            lineTo(w * 0.56f, h * 0.64f)
        }
        drawPath(path = cartFrame, color = Color.White, style = cartStroke)

        // Cart basket horizontal-angled bars
        val cartBars = Path().apply {
            // Top bar
            moveTo(w * 0.34f, h * 0.51f)
            lineTo(w * 0.63f, h * 0.48f)
            // Middle bar
            moveTo(w * 0.36f, h * 0.58f)
            lineTo(w * 0.59f, h * 0.55f)
        }
        drawPath(path = cartBars, color = Color.White, style = cartStroke)

        // Cart wheels
        drawCircle(
            color = Color.White,
            radius = w * 0.028f,
            center = Offset(w * 0.40f, h * 0.725f),
        )
        drawCircle(
            color = Color.White,
            radius = w * 0.028f,
            center = Offset(w * 0.54f, h * 0.70f),
        )
    }
}
