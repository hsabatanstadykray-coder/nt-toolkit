package app.nt.toolkit.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.nt.toolkit.ui.theme.NtMint
import app.nt.toolkit.ui.theme.NtSky
import app.nt.toolkit.ui.theme.NtViolet
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SplashScreen(onDone: () -> Unit) {
    val scale = remember { Animatable(0.62f) }
    val alpha = remember { Animatable(0f) }
    val lift = remember { Animatable(18f) }
    val transition = rememberInfiniteTransition(label = "splash-orbit")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 6.28318f,
        animationSpec = infiniteRepeatable(tween(6500, easing = LinearEasing), RepeatMode.Restart),
        label = "angle"
    )

    LaunchedEffect(Unit) {
        alpha.animateTo(1f, tween(420, easing = FastOutSlowInEasing))
        scale.animateTo(1f, tween(680, easing = FastOutSlowInEasing))
        lift.animateTo(0f, tween(680, easing = FastOutSlowInEasing))
        delay(680)
        onDone()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF0C2A3D), Color(0xFF070D16), Color(0xFF05080E)),
                    radius = 1200f
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f)
            drawCircle(NtMint.copy(alpha = 0.055f), radius = size.minDimension * 0.34f, center = center)
            drawCircle(NtSky.copy(alpha = 0.035f), radius = size.minDimension * 0.48f, center = center)
            repeat(16) { i ->
                val radius = size.minDimension * (0.20f + (i % 5) * 0.057f)
                val theta = angle + i * 0.73f
                val p = androidx.compose.ui.geometry.Offset(center.x + cos(theta) * radius, center.y + sin(theta) * radius)
                val c = when (i % 3) {
                    0 -> NtMint
                    1 -> NtSky
                    else -> NtViolet
                }
                drawCircle(c.copy(alpha = 0.30f + (i % 4) * 0.08f), radius = 1.8f + (i % 3), center = p)
            }
            drawCircle(
                color = Color.White.copy(alpha = 0.07f),
                radius = size.minDimension * 0.19f,
                center = center,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1f)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
                this.alpha = alpha.value
                translationY = lift.value
            }
        ) {
            Box(
                modifier = Modifier
                    .size(112.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF102C43), Color(0xFF0A1A2A), Color(0xFF164A5B))))
                    .border(1.dp, NtMint.copy(alpha = 0.45f), RoundedCornerShape(32.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "NT",
                    color = Color(0xFFF5FAFF),
                    fontSize = 38.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-1).sp
                )
            }
            Spacer(Modifier.height(22.dp))
            Text(
                "NETWORK TOOLKIT",
                style = MaterialTheme.typography.labelLarge,
                color = Color(0xFFD2E7F2),
                letterSpacing = 3.sp
            )
            Spacer(Modifier.height(7.dp))
            Text(
                "أدوات شبكة بلا حدود",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF8EA9B9)
            )
        }
    }
}
