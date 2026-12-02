package com.example.ui.floating

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun FloatingMenuView(
    betTime: String,
    cashout: String,
    registrationUrl: String,
    gameLoginUrl: String,
    onRegisterClick: () -> Unit,
    onGameLoginClick: () -> Unit,
    onCloseClick: () -> Unit
) {
    var isMinimized by remember { mutableStateOf(false) }

    // Rotating sweep gradient angle for continuous circular glowing fire rotation (gol-gol ghumna)
    val infiniteTransition = rememberInfiniteTransition(label = "rotating_fire")
    val angleRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "angle_rotation"
    )

    // Pulsing fire intensity for burning effect
    val fireIntensity by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "fire_intensity"
    )

    val blazingFireColors = listOf(
        Color(0xFFFF1744), // Red Fire
        Color(0xFFFF6D00), // Orange Fire
        Color(0xFFFFEA00), // Yellow Flame
        Color(0xFF00E5FF), // Cyan Spark
        Color(0xFFE040FB), // Magenta Plasma
        Color(0xFFFF1744)  // Loop back
    )

    Box(
        modifier = Modifier.wrapContentSize(),
        contentAlignment = Alignment.Center
    ) {
        if (isMinimized) {
            // Minimized Floating Circular Icon with Rotating Fire Border
            Box(
                modifier = Modifier
                    .size(68.dp)
                    .shadow(32.dp, CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(Color(0xFFFF3D00), Color(0xFFFF9100), Color(0xFF141422))
                        ),
                        shape = CircleShape
                    )
                    .border(
                        width = 4.dp,
                        brush = Brush.sweepGradient(blazingFireColors),
                        shape = CircleShape
                    )
                    .clickable { isMinimized = false },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "JK",
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 20.sp,
                    fontStyle = FontStyle.Italic
                )
            }
        } else {
            // Expanded Floating Mod Menu with Continuous Circular Rotating Fire Burning Border & Buttons
            Card(
                modifier = Modifier
                    .width(340.dp)
                    .wrapContentHeight()
                    .border(
                        width = 4.5.dp,
                        brush = Brush.sweepGradient(blazingFireColors),
                        shape = RoundedCornerShape(24.dp)
                    )
                    .shadow(50.dp, RoundedCornerShape(24.dp)),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0A040F))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xFF2E0800),
                                    Color(0xFF140308),
                                    Color(0xFF0A040F)
                                )
                            )
                        )
                        .padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Header: JK SIGNAL with Fire Spark
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "🔥 JK",
                                color = Color(0xFFFF3D00),
                                fontSize = 23.sp,
                                fontWeight = FontWeight.Black,
                                fontStyle = FontStyle.Italic
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "SIGNAL 🔥",
                                color = Color(0xFFFFEA00),
                                fontSize = 23.sp,
                                fontWeight = FontWeight.Black,
                                fontStyle = FontStyle.Italic
                            )
                        }

                        // BET TIME SECTION with Rotating Fire Border
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(68.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFF4A0E00), Color(0xFF260700))
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .border(
                                    width = 2.5.dp,
                                    brush = Brush.sweepGradient(blazingFireColors),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Column {
                                Text(
                                    text = "⏳ BET TIME",
                                    color = Color(0xFFFFCC80),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = betTime.ifBlank { "06:12 PM" },
                                    color = Color.White,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // CASHOUT SECTION with Rotating Fire Border
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(68.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFF4A2200), Color(0xFF261100))
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .border(
                                    width = 2.5.dp,
                                    brush = Brush.sweepGradient(blazingFireColors),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Column {
                                Text(
                                    text = "💸 CASHOUT",
                                    color = Color(0xFFFFE082),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = cashout.ifBlank { "22.53x" },
                                    color = Color(0xFFFFEA00),
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // REGISTER BUTTON with Rotating Fire Border
                        Button(
                            onClick = onRegisterClick,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .border(
                                    width = 2.dp,
                                    brush = Brush.sweepGradient(blazingFireColors),
                                    shape = RoundedCornerShape(23.dp)
                                ),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            contentPadding = PaddingValues(0.dp),
                            shape = RoundedCornerShape(23.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(Color(0xFFB71C1C), Color(0xFFE65100), Color(0xFFF57F17))
                                        ),
                                        shape = RoundedCornerShape(23.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "REGISTER",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    fontStyle = FontStyle.Italic
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // GAME LOGIN BUTTON with Rotating Fire Border
                        Button(
                            onClick = onGameLoginClick,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .border(
                                    width = 2.dp,
                                    brush = Brush.sweepGradient(blazingFireColors),
                                    shape = RoundedCornerShape(23.dp)
                                ),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            contentPadding = PaddingValues(0.dp),
                            shape = RoundedCornerShape(23.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(Color(0xFFE65100), Color(0xFFF57F17), Color(0xFFFFD600))
                                        ),
                                        shape = RoundedCornerShape(23.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "GAME LOGIN",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    fontStyle = FontStyle.Italic
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // MINIMIZE MENU BUTTON & CLOSE OPTION
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = { isMinimized = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                                    .border(
                                        width = 1.5.dp,
                                        brush = Brush.sweepGradient(blazingFireColors),
                                        shape = RoundedCornerShape(20.dp)
                                    ),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0x55FF3D00)),
                                shape = RoundedCornerShape(20.dp),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text(
                                    text = "− MINIMIZE",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            IconButton(
                                onClick = onCloseClick,
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(Color(0x44FF1744), CircleShape)
                                    .border(1.5.dp, Color(0xFFFF1744), CircleShape)
                            ) {
                                Text(text = "✕", color = Color(0xFFFF1744), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
