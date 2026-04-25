package com.example.antrianshimazaya.screen


import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.antrianshimazaya.data.navigation.Screen
import com.pixplicity.easyprefs.library.Prefs

// ── Palette ──────────────────────────────────────────────────────────────────
private val Ink       = Color(0xFF0D0D0D)
private val Slate     = Color(0xFF1A1A2E)
private val Surface   = Color(0xFF16213E)
private val Card      = Color(0xFF1E2A45)
private val Accent    = Color(0xFF00C9A7)
private val AccentSoft= Color(0x2200C9A7)
private val TextPrim  = Color(0xFFF0F4F8)
private val TextSec   = Color(0xFF8A9BB0)
private val Warning   = Color(0xFFFFB347)
private val Danger    = Color(0xFFFF6B6B)

data class AntrianItem(
    val nomor: String,
    val nama: String,
    val layanan: String,
    val status: AntrianStatus
)

enum class AntrianStatus { MENUNGGU, DIPANGGIL, SELESAI }

@Composable
fun HomeScreen(
    navController: NavController
) {
    val url = Prefs.getString("base_url", "")
    val daftarAntrian = listOf(
        AntrianItem("A-001", "Budi Santoso",   "Kasir Utama",    AntrianStatus.SELESAI),
        AntrianItem("A-002", "Siti Rahayu",    "Layanan Member", AntrianStatus.DIPANGGIL),
        AntrianItem("A-003", "Ahmad Fauzi",    "Kasir Utama",    AntrianStatus.MENUNGGU),
        AntrianItem("A-004", "Dewi Lestari",   "Customer Service",AntrianStatus.MENUNGGU),
        AntrianItem("A-005", "Eko Prasetyo",   "Layanan Member", AntrianStatus.MENUNGGU),
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Ink, Slate, Surface))
            )
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            TopBar(
                navController
            )
            NowServingCard(item = daftarAntrian.first { it.status == AntrianStatus.DIPANGGIL })
            StatsRow(
                menunggu  = daftarAntrian.count { it.status == AntrianStatus.MENUNGGU },
                dipanggil = daftarAntrian.count { it.status == AntrianStatus.DIPANGGIL },
                selesai   = daftarAntrian.count { it.status == AntrianStatus.SELESAI }
            )

            Text(
                text = url,
                color = TextSec,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 2.sp,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
            )
            Text(
                text = "Daftar Antrian",
                color = TextSec,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 2.sp,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
            )

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(daftarAntrian) { item ->
                    AntrianCard(item = item)
                }
                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }
}

@Composable
private fun TopBar(navController: NavController) {
    var showLogoutDialog by remember { mutableStateOf(false) }
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            containerColor = Card,
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(
                    text = "Keluar ?",
                    color = TextPrim,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Apakah kamu yakin ingin keluar dari aplikasi?",
                    color = TextSec,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        Prefs.clear()
                        showLogoutDialog = false
                        navController.navigate(Screen.LoginScreen)
                    }
                ) {
                    Text(text = "Keluar", color = Danger, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text(text = "Batal", color = TextSec)
                }
            }
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "ANTRIAN",
                color = Accent,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 3.sp
            )
            Text(
                text = "Shimazaya",
                color = TextPrim,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(Card)
                    .border(1.dp, AccentSoft, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Notifications,
                    contentDescription = "Notifikasi",
                    tint = Accent,
                    modifier = Modifier.size(20.dp)
                )
            }

            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(Danger.copy(alpha = .12f))
                    .border(1.dp, Danger.copy(alpha = .3f), CircleShape)
                    .clickable { showLogoutDialog = true },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                    contentDescription = "Logout",
                    tint = Danger,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun NowServingCard(item: AntrianItem) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f, targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            tween(900, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "scale"
    )

    Box(
        modifier = Modifier
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.linearGradient(listOf(Color(0xFF00836F), Color(0xFF004D3D)))
            )
            .padding(24.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .scale(scale)
                        .clip(CircleShape)
                        .background(Accent)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "SEDANG DILAYANI",
                    color = Accent,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = item.nomor,
                color = TextPrim,
                fontSize = 48.sp,
                fontWeight = FontWeight.Black,
                lineHeight = 48.sp
            )
            Spacer(Modifier.height(4.dp))
            Text(text = item.nama,    color = TextPrim, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Text(text = item.layanan, color = Color(0xFF80DDD0), fontSize = 13.sp)
        }

        // Decorative circle
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(80.dp)
                .clip(CircleShape)
                .background(Color(0x1500C9A7))
        )
    }
}

@Composable
private fun StatsRow(menunggu: Int, dipanggil: Int, selesai: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        StatChip(label = "Menunggu",  value = menunggu,  color = Warning,  modifier = Modifier.weight(1f))
        StatChip(label = "Dipanggil", value = dipanggil, color = Accent,   modifier = Modifier.weight(1f))
        StatChip(label = "Selesai",   value = selesai,   color = TextSec,  modifier = Modifier.weight(1f))
    }
}

@Composable
private fun StatChip(label: String, value: Int, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Card)
            .padding(vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value.toString(),
            color = color,
            fontSize = 26.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            text = label,
            color = TextSec,
            fontSize = 11.sp,
            textAlign = TextAlign.Center
        )
    }
}

// ── Antrian Card ─────────────────────────────────────────────────────────────
@Composable
private fun AntrianCard(item: AntrianItem) {
    val (statusColor, statusLabel) = when (item.status) {
        AntrianStatus.MENUNGGU  -> Warning to "Menunggu"
        AntrianStatus.DIPANGGIL -> Accent  to "Dipanggil"
        AntrianStatus.SELESAI   -> TextSec to "Selesai"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Card)
            .border(
                width = 1.dp,
                color = if (item.status == AntrianStatus.DIPANGGIL) Accent.copy(alpha = .4f)
                else Color.Transparent,
                shape = RoundedCornerShape(16.dp)
            )
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Avatar
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(statusColor.copy(alpha = .15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Person,
                contentDescription = null,
                tint = statusColor,
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(Modifier.width(14.dp))

        // Info
        Column(modifier = Modifier.weight(1f)) {
            Text(text = item.nama,    color = TextPrim, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(2.dp))
            Text(text = item.layanan, color = TextSec,  fontSize = 12.sp)
        }

        // Nomor + Status
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = item.nomor,
                color = TextPrim,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(statusColor.copy(alpha = .15f))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = statusLabel,
                    color = statusColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
