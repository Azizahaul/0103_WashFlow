package com.example.washflow.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalLaundryService
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.washflow.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val SplashCyan = Color(0xFF3FA3B4)
private val SplashDeepTeal = Color(0xFF1F6E7D)

@Composable
fun SplashScreen(
    onSplashFinished: () -> Unit
) {
    // Animasi masuk logo & teks
    val logoScale = remember { Animatable(0.4f) }
    val logoAlpha = remember { Animatable(0f) }
    val textAlpha = remember { Animatable(0f) }
    val textOffsetY = remember { Animatable(24f) }

    // Animasi looping (riak lingkaran & sedikit goyangan mesin cuci)
    val infiniteTransition = rememberInfiniteTransition(label = "washflow_splash")

    val rippleScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.55f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ripple_scale"
    )

    val rippleAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ripple_alpha"
    )

    val iconTilt by infiniteTransition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "icon_tilt"
    )

    val bubbleFloat by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "bubble_float"
    )

    // Urutan animasi + timer pindah halaman
    LaunchedEffect(Unit) {
        launch {
            logoAlpha.animateTo(1f, animationSpec = tween(450))
        }
        launch {
            logoScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        delay(350)
        launch {
            textAlpha.animateTo(1f, animationSpec = tween(550))
        }
        launch {
            textOffsetY.animateTo(0f, animationSpec = tween(550, easing = FastOutSlowInEasing))
        }

        delay(1900)
        onSplashFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SplashCyan),
        contentAlignment = Alignment.Center
    ) {
        // Latar belakang foto laundry
        Image(
            painter = painterResource(id = R.drawable.bg_laundry_pelanggan),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = Alignment.BottomCenter,
            modifier = Modifier.fillMaxSize()
        )

        // Gradasi toska transparan agar menyatu dengan tema WashFlow
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            SplashDeepTeal.copy(alpha = 0.85f),
                            SplashCyan.copy(alpha = 0.78f),
                            SplashDeepTeal.copy(alpha = 0.88f)
                        )
                    )
                )
        )

        // Efek gelembung sabun naik halus
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val bubbles = listOf(
                Triple(0.18f, 0.85f, 18f),
                Triple(0.80f, 0.78f, 24f),
                Triple(0.32f, 0.65f, 12f),
                Triple(0.70f, 0.55f, 15f),
                Triple(0.50f, 0.90f, 20f)
            )
            bubbles.forEachIndexed { idx, (xFrac, yStartFrac, radius) ->
                val progress = (bubbleFloat + idx * 0.2f) % 1f
                val yPos = h * (yStartFrac - progress * 0.55f)
                val alpha = (1f - progress) * 0.28f
                drawCircle(
                    color = Color.White.copy(alpha = alpha),
                    radius = radius,
                    center = Offset(w * xFrac, yPos)
                )
            }
        }

        // Konten utama di tengah
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 32.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                // Lingkaran riak animasi
                Box(
                    modifier = Modifier
                        .size(104.dp)
                        .scale(rippleScale)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = rippleAlpha))
                )

                // Lingkaran logo utama
                Surface(
                    modifier = Modifier
                        .size(104.dp)
                        .scale(logoScale.value)
                        .alpha(logoAlpha.value),
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 10.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.LocalLaundryService,
                            contentDescription = "Logo WashFlow",
                            tint = SplashCyan,
                            modifier = Modifier
                                .size(54.dp)
                                .graphicsLayer { rotationZ = iconTilt }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "WashFlow",
                style = MaterialTheme.typography.headlineLarge,
                fontSize = 36.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                modifier = Modifier
                    .alpha(textAlpha.value)
                    .graphicsLayer { translationY = textOffsetY.value }
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Cucian beres tanpa ribet.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.92f),
                modifier = Modifier
                    .alpha(textAlpha.value)
                    .graphicsLayer { translationY = textOffsetY.value }
            )
        }

        // Indikator loading tipis di bawah
        LinearProgressIndicator(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 56.dp)
                .width(120.dp)
                .height(4.dp)
                .clip(CircleShape)
                .alpha(textAlpha.value),
            color = Color.White,
            trackColor = Color.White.copy(alpha = 0.28f)
        )
    }
}