package com.example.antrianshimazaya.screen

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.antrianshimazaya.data.navigation.Screen
import com.pixplicity.easyprefs.library.Prefs
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// ── Palette Color ─────────────────────
private val Ink        = Color(0xFF0D0D0D)
private val Slate      = Color(0xFF1A1A2E)
private val Surface    = Color(0xFF16213E)
private val Card       = Color(0xFF1E2A45)
private val Accent     = Color(0xFF00C9A7)
private val AccentSoft = Color(0x2200C9A7)
private val TextPrim   = Color(0xFFF0F4F8)
private val TextSec    = Color(0xFF8A9BB0)
private val Warning    = Color(0xFFFFB347)

@Composable
fun SplashScreen(navController: NavController) {

    // ── Animation states ──────────────────────────────────────────────────────
    val logoScale     = remember { Animatable(0.4f) }
    val logoAlpha     = remember { Animatable(0f) }
    val titleAlpha    = remember { Animatable(0f) }
    val subtitleAlpha = remember { Animatable(0f) }
    val taglineAlpha  = remember { Animatable(0f) }
    val footerAlpha   = remember { Animatable(0f) }
    val dividerWidth  = remember { Animatable(0f) }

    // Pulse animation for the dot indicator
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue  = 1.4f,
        animationSpec = infiniteRepeatable(
            tween(800, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "pulseScale"
    )
    val dot1Alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f, targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(600, delayMillis = 0),   RepeatMode.Reverse
        ), label = "d1"
    )
    val dot2Alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f, targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(600, delayMillis = 200), RepeatMode.Reverse
        ), label = "d2"
    )
    val dot3Alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f, targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(600, delayMillis = 400), RepeatMode.Reverse
        ), label = "d3"
    )

    // ── Staggered entrance + navigate ────────────────────────────────────────
    LaunchedEffect(Unit) {
        // Logo pop-in
        launch {
            logoScale.animateTo(1f,  animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium))
        }
        launch {
            logoAlpha.animateTo(1f,  animationSpec = tween(400))
        }
        delay(300)
        // Title fade-up
        launch { titleAlpha.animateTo(1f,    animationSpec = tween(450)) }
        delay(150)
        // Subtitle
        launch { subtitleAlpha.animateTo(1f, animationSpec = tween(400)) }
        delay(100)
        // Divider expand
        launch { dividerWidth.animateTo(1f,  animationSpec = tween(500, easing = FastOutSlowInEasing)) }
        delay(200)
        // Tagline
        launch { taglineAlpha.animateTo(1f,  animationSpec = tween(400)) }
        delay(150)
        // Footer
        launch { footerAlpha.animateTo(1f,   animationSpec = tween(400)) }
        delay(2200)

        val destination = if (!Prefs.getString("token").isNullOrEmpty()) {
            Screen.HomeScreen
        } else {
            Screen.LoginScreen
        }
        navController.navigate(destination) {
            popUpTo(Screen.SplashScreen) { inclusive = true }
        }
    }

    // ── UI ────────────────────────────────────────────────────────────────────
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Ink, Slate, Surface))),
        contentAlignment = Alignment.Center
    ) {

        // ── Decorative orb top-right (sama dengan LoginScreen) ────────────────
        Box(
            modifier = Modifier
                .size(280.dp)
                .offset(x = 100.dp, y = (-120).dp)
                .align(Alignment.TopEnd)
                .background(
                    Brush.radialGradient(listOf(AccentSoft, Color.Transparent)),
                    shape = CircleShape
                )
        )
        // ── Decorative orb bottom-left ────────────────────────────────────────
        Box(
            modifier = Modifier
                .size(220.dp)
                .offset(x = (-70).dp, y = 80.dp)
                .align(Alignment.BottomStart)
                .background(
                    Brush.radialGradient(listOf(Color(0x11FFB347), Color.Transparent)),
                    shape = CircleShape
                )
        )
        // ── Extra subtle center glow ──────────────────────────────────────────
        Box(
            modifier = Modifier
                .size(320.dp)
                .align(Alignment.Center)
                .background(
                    Brush.radialGradient(listOf(Color(0x0800C9A7), Color.Transparent)),
                    shape = CircleShape
                )
        )

        // ── Center Content ────────────────────────────────────────────────────
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            // Logo icon box — same style as LoginScreen brand header
            Box(
                modifier = Modifier
                    .scale(logoScale.value)
                    .alpha(logoAlpha.value)
                    .size(88.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(Card)
                    .border(1.5.dp, Accent.copy(alpha = .4f), RoundedCornerShape(26.dp)),
                contentAlignment = Alignment.Center
            ) {
                // Outer pulse ring
                Box(
                    modifier = Modifier
                        .size((56 * pulseScale).dp)
                        .clip(CircleShape)
                        .background(AccentSoft)
                )
                Icon(
                    Icons.Filled.MedicalServices,
                    contentDescription = "Logo",
                    tint = Accent,
                    modifier = Modifier.size(44.dp)
                )
            }

            Spacer(Modifier.height(24.dp))

            // "ANTRIAN" label
            Text(
                text = "ANTRIAN",
                color = Accent,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 4.sp,
                modifier = Modifier.alpha(titleAlpha.value)
            )

            Spacer(Modifier.height(4.dp))

            // App name
            Text(
                text = "Shimazaya",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrim,
                modifier = Modifier.alpha(titleAlpha.value)
            )

            Spacer(Modifier.height(6.dp))

            // Subtitle
            Text(
                text = "Sistem Antrian Puskesmas",
                fontSize = 14.sp,
                color = TextSec,
                modifier = Modifier.alpha(subtitleAlpha.value)
            )

            Spacer(Modifier.height(24.dp))

            // Animated divider line
            Box(
                modifier = Modifier
                    .alpha(subtitleAlpha.value)
                    .fillMaxWidth(dividerWidth.value * 0.45f)
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color.Transparent, Accent.copy(alpha = .6f), Color.Transparent)
                        )
                    )
            )

            Spacer(Modifier.height(24.dp))

            // Tagline chip
            Box(
                modifier = Modifier
                    .alpha(taglineAlpha.value)
                    .clip(RoundedCornerShape(20.dp))
                    .background(AccentSoft)
                    .border(1.dp, Accent.copy(alpha = .2f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "Tanah Datar • Sumatera Barat",
                    fontSize = 12.sp,
                    color = Accent,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(Modifier.height(48.dp))

            // Loading dots
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.alpha(taglineAlpha.value)
            ) {
                listOf(dot1Alpha, dot2Alpha, dot3Alpha).forEach { a ->
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .alpha(a)
                            .clip(CircleShape)
                            .background(Accent)
                    )
                }
            }
        }

        // ── Footer ────────────────────────────────────────────────────────────
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .alpha(footerAlpha.value)
                .padding(bottom = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Outlined.Shield, null, tint = TextSec, modifier = Modifier.size(13.dp))
                Text("Sistem dilindungi enkripsi SSL", fontSize = 12.sp, color = TextSec)
            }
            Text(
                "© 2025 Dinas Kesehatan Tanah Datar",
                fontSize = 11.sp,
                color = TextSec.copy(alpha = 0.5f)
            )
        }
    }
}