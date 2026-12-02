package com.example.ui.main

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AuthRepository
import com.example.data.SignalRepository
import com.example.service.FloatingMenuService

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(authRepository: AuthRepository, onLogout: () -> Unit) {
    val context = LocalContext.current
    var hasOverlayPermission by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                Settings.canDrawOverlays(context)
            } else {
                true
            }
        )
    }

    var activeSignalText by remember { mutableStateOf("Loading...") }
    var activeCashoutText by remember { mutableStateOf("0.00x") }
    var registrationUrl by remember { mutableStateOf("https://example.com/register") }
    var gameLoginUrl by remember { mutableStateOf("https://example.com/login") }

    val signalRepository = remember { SignalRepository() }

    // Infinite transition for fluid video-like motion & dynamic background gradient animation
    val infiniteTransition = rememberInfiniteTransition(label = "video_motion")
    val motionPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "motion_phase"
    )

    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )

    // Fetch signal & settings and automatically launch floating menu upon login
    LaunchedEffect(Unit) {
        val signalResult = signalRepository.getActiveSignal()
        signalResult.onSuccess { signal ->
            if (signal != null) {
                activeSignalText = signal.betTime
                activeCashoutText = "${signal.cashout}x"
            } else {
                activeSignalText = "No Active Signal"
                activeCashoutText = "--"
            }
        }.onFailure {
            activeSignalText = "Offline / Error"
        }

        val settingsResult = signalRepository.getAppSettings()
        settingsResult.onSuccess { settings ->
            if (settings != null) {
                if (!settings.registrationUrl.isNullOrBlank()) {
                    registrationUrl = settings.registrationUrl!!
                }
                if (!settings.gameLoginUrl.isNullOrBlank()) {
                    gameLoginUrl = settings.gameLoginUrl!!
                }
            }
        }

        // Automatically start floating service if permission is granted
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M || Settings.canDrawOverlays(context)) {
            hasOverlayPermission = true
            val intent = Intent(context, FloatingMenuService::class.java).apply {
                putExtra("REG_URL", registrationUrl)
                putExtra("GAME_URL", gameLoginUrl)
                putExtra("BET_TIME", activeSignalText)
                putExtra("CASHOUT", activeCashoutText)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        } else {
            hasOverlayPermission = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("JK SIGNAL — LIVE PREDICTION", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0F0F1A)),
                actions = {
                    IconButton(onClick = {
                        val intent = Intent(context, FloatingMenuService::class.java)
                        context.stopService(intent)
                        authRepository.signOut()
                        onLogout()
                    }) {
                        Icon(Icons.Default.Logout, contentDescription = "Logout", tint = Color(0xFF00E5FF))
                    }
                }
            )
        },
        containerColor = Color(0xFF05050A)
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF1F0D3D),
                            Color(0xFF0D0620),
                            Color(0xFF05050A)
                        ),
                        radius = 800f + (motionPhase % 200f)
                    )
                )
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Large Immersive Full Screen Live Prediction Display Card with Animated Video Movement Lighting
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .border(
                            width = 3.dp,
                            brush = Brush.sweepGradient(
                                listOf(
                                    Color(0xFF00E5FF).copy(alpha = glowAlpha),
                                    Color(0xFFE040FB),
                                    Color(0xFFFFEA00).copy(alpha = glowAlpha),
                                    Color(0xFF7C4DFF),
                                    Color(0xFF00E5FF).copy(alpha = glowAlpha)
                                )
                            ),
                            shape = RoundedCornerShape(24.dp)
                        )
                        .shadow(40.dp, RoundedCornerShape(24.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color(0xEE0D0D1A))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color(0x449C27B0),
                                        Color(0x2200E5FF),
                                        Color(0x660D0D1A)
                                    )
                                )
                            )
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            // Pulsing Live Indicator with Video Flow Animation Badge
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .background(Color(0xFF00E5FF), CircleShape)
                                        .shadow(10.dp, CircleShape)
                                )
                                Text(
                                    text = "⚡ FLOATING MODE ACTIVE ⚡",
                                    color = Color(0xFF00E5FF),
                                    fontWeight = FontWeight.Black,
                                    fontSize = 15.sp,
                                    letterSpacing = 2.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(28.dp))

                            // BET TIME BOX with Neon Glow
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(100.dp)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(Color(0xFF002244), Color(0xFF0055AA))
                                        ),
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .border(2.dp, Color(0xFF00E5FF), RoundedCornerShape(16.dp))
                                    .shadow(12.dp, RoundedCornerShape(16.dp))
                                    .padding(horizontal = 20.dp, vertical = 12.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Column {
                                    Text(
                                        text = "⏳ BET TIME",
                                        color = Color(0xFFB0D0FF),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = activeSignalText,
                                        color = Color.White,
                                        fontSize = 34.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            // CASHOUT BOX with Golden Glow
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(100.dp)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(Color(0xFF442200), Color(0xFF885500))
                                        ),
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .border(2.dp, Color(0xFFFFEA00), RoundedCornerShape(16.dp))
                                    .shadow(12.dp, RoundedCornerShape(16.dp))
                                    .padding(horizontal = 20.dp, vertical = 12.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Column {
                                    Text(
                                        text = "💸 CASHOUT",
                                        color = Color(0xFFFFE082),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = activeCashoutText,
                                        color = Color(0xFFFFEA00),
                                        fontSize = 34.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(25.dp))

                            Text(
                                text = "✨ Floating Mod Menu & Video Animation background running in background",
                                color = Color(0xFFB0B0C0),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                // Overlay Permission Card if needed
                if (!hasOverlayPermission) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF2A1414)),
                        border = BorderStroke(1.dp, Color(0xFFFF5252))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(text = "Floating Permission Required", color = Color(0xFFFF5252), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "Please allow 'Display over other apps' so the floating mod menu can launch automatically.", color = Color.White, fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                        val intent = Intent(
                                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                            Uri.parse("package:${context.packageName}")
                                        )
                                        context.startActivity(intent)
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9C27B0))
                            ) {
                                Text("Allow Permission", fontSize = 13.sp)
                            }
                        }
                    }
                }

                // Relaunch Button
                Button(
                    onClick = {
                        val intent = Intent(context, FloatingMenuService::class.java).apply {
                            putExtra("REG_URL", registrationUrl)
                            putExtra("GAME_URL", gameLoginUrl)
                            putExtra("BET_TIME", activeSignalText)
                            putExtra("CASHOUT", activeCashoutText)
                        }
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            context.startForegroundService(intent)
                        } else {
                            context.startService(intent)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    contentPadding = PaddingValues(0.dp),
                    shape = RoundedCornerShape(26.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFF7B1FA2), Color(0xFFAB47BC), Color(0xFFE040FB))
                                ),
                                shape = RoundedCornerShape(26.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "RELAUNCH FLOATING MENU",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }
    }
}
