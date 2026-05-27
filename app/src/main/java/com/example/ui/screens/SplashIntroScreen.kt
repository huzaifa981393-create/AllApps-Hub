package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CyberMint
import com.example.ui.theme.CyberPurple
import com.example.ui.theme.CyberSky
import com.example.ui.theme.SpaceDeepBg
import kotlinx.coroutines.delay

@Composable
fun SplashIntroScreen(
    onFlowCompleted: () -> Unit
) {
    // Sub-states: "splash", "permission", "intro1", "intro2", "intro3", "login"
    var currentSubState by remember { mutableStateOf("splash") }

    LaunchedEffect(currentSubState) {
        if (currentSubState == "splash") {
            delay(2200) // Animated splash logo timing
            currentSubState = "permission"
        }
    }

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SpaceDeepBg)
                .padding(innerPadding)
        ) {
            // Background cosmic gradients
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = Color(0x2200F0FF),
                    radius = 300.dp.toPx(),
                    center = androidx.compose.ui.geometry.Offset(size.width * 0.2f, size.height * 0.1f)
                )
                drawCircle(
                    color = Color(0x15B026FF),
                    radius = 400.dp.toPx(),
                    center = androidx.compose.ui.geometry.Offset(size.width * 0.8f, size.height * 0.8f)
                )
            }

            AnimatedContent(
                targetState = currentSubState,
                transitionSpec = {
                    fadeIn(animationSpec = spring(stiffness = Spring.StiffnessLow)) togetherWith
                    fadeOut(animationSpec = spring(stiffness = Spring.StiffnessLow))
                },
                label = "StartupFlow"
            ) { state ->
                when (state) {
                    "splash" -> SplashScreenContent()
                    "permission" -> PermissionScreenContent { currentSubState = "intro1" }
                    "intro1" -> IntroSlideContent(
                        title = "Embedded Workspace",
                        desc = "Experience all your primary workspace documents, emails, schedules, and services compiled securely inside a single high-performance cyber container.",
                        step = 1,
                        icon = Icons.Default.Info,
                        color = CyberSky
                    ) { currentSubState = "intro2" }
                    "intro2" -> IntroSlideContent(
                        title = "Multi-Tab Sandboxing",
                        desc = "Separate browsing threads and sandbox incognito mode options prevent cross-tracking and keep accounts safely layered.",
                        step = 2,
                        icon = Icons.Default.Security,
                        color = CyberPurple
                    ) { currentSubState = "intro3" }
                    "intro3" -> IntroSlideContent(
                        title = "Interlinked AI Companion",
                        desc = "Empowered by high-speed Gemini neural adapters, your context companion handles smart search, quick note summarizations, and web tasks live.",
                        step = 3,
                        icon = Icons.Default.Fingerprint,
                        color = CyberMint
                    ) { currentSubState = "login" }
                    "login" -> SetupAccountContent(onFlowCompleted)
                }
            }
        }
    }
}

@Composable
fun SplashScreenContent() {
    var startPulse by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        startPulse = true
    }

    val alpha by animateFloatAsState(
        targetValue = if (startPulse) 1f else 0.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseLogo"
    )

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Holographic Cyber Logo
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(150.dp)
        ) {
            // Neon Glow aura
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .blur(20.dp)
                    .background(
                        Brush.radialGradient(listOf(CyberSky, CyberPurple, Color.Transparent))
                    )
            )

            Card(
                modifier = Modifier.size(100.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0x3011162C)),
                border = ButtonDefaults.outlinedButtonBorder.copy() // Custom cyan neon line
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        "AH",
                        color = CyberSky,
                        fontSize = 38.sp,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "ALLAPPS HUB",
            color = Color.White,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 4.sp
        )
        Text(
            text = "QUANTUM WORKSPACE V1.0",
            color = CyberSky.copy(alpha = alpha),
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 2.sp
        )
    }
}

@Composable
fun PermissionScreenContent(onAccepted: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(modifier = Modifier.height(40.dp))
            Text(
                "SYSTEM AUTHORIZATION",
                color = CyberSky,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Authorize permissions to build local system layers",
                color = Color.Gray,
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(48.dp))

            // Permission Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xAA13192B))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        "Internet Access (Required)",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Text(
                        "Allows secure WebView sandbox modules to load official Google service platform endpoints and search pages dynamically.",
                        color = Color.LightGray,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        "Local Cache Persistence",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Text(
                        "Stores history logs, bookmarked sites, quick workspace notes, and secure cookies locally for smooth transition reloading.",
                        color = Color.LightGray,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }

        // Action Button
        Button(
            onClick = onAccepted,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = CyberSky)
        ) {
            Text(
                "AUTHORIZE & INITIALIZE",
                color = SpaceDeepBg,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }
    }
}

@Composable
fun IntroSlideContent(
    title: String,
    desc: String,
    step: Int,
    icon: ImageVector,
    color: Color,
    onNext: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = "STEP $step OF 3",
                    color = color,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp
                )
            }

            Spacer(modifier = Modifier.height(40.dp))

            // Floating animated icon
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(160.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .background(Color(0x331E294A))
            ) {
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .blur(16.dp)
                        .background(Brush.radialGradient(listOf(color.copy(alpha = 0.5f), Color.Transparent)))
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(72.dp)
                )
            }

            Spacer(modifier = Modifier.height(40.dp))

            Text(
                text = title.uppercase(),
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = desc,
                color = Color.LightGray,
                fontSize = 14.sp,
                lineHeight = 22.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
        }

        // Stepper bottom indicator + FAB Next
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(3) { index ->
                    Box(
                        modifier = Modifier
                            .size(if (index == step - 1) 24.dp else 8.dp, 8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (index == step - 1) color else Color.DarkGray)
                    )
                }
            }

            FloatingActionButton(
                onClick = onNext,
                containerColor = color,
                contentColor = SpaceDeepBg,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Next Tutorial Slide"
                )
            }
        }
    }
}

@Composable
fun SetupAccountContent(onFlowCompleted: () -> Unit) {
    var userName by remember { mutableStateOf("") }
    var agreedPolicy by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(modifier = Modifier.height(40.dp))
            Text(
                "SECURE INSTANCE SETUP",
                color = CyberMint,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "No server registration is tracked. Setup your container profile name.",
                color = Color.Gray,
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(48.dp))

            // Profile Setup Forms
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xAA13192B))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        "Alias Profile Signature",
                        color = Color.White,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = userName,
                        onValueChange = { userName = it },
                        placeholder = { Text("Enter your workspace alias (e.g., CyberUser)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.LightGray,
                            focusedBorderColor = CyberMint,
                            unfocusedBorderColor = Color.DarkGray
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { agreedPolicy = !agreedPolicy }
                    ) {
                        Checkbox(
                            checked = agreedPolicy,
                            onCheckedChange = { agreedPolicy = it },
                            colors = CheckboxDefaults.colors(checkedColor = CyberMint)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Enable sandbox cookie confinement to safeguard Google logins from outer app contexts.",
                            color = Color.LightGray,
                            fontSize = 11.sp,
                            lineHeight = 15.sp
                        )
                    }
                }
            }
        }

        Button(
            onClick = onFlowCompleted,
            enabled = agreedPolicy && userName.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = CyberMint,
                disabledContainerColor = Color.DarkGray
            )
        ) {
            Text(
                "LAUNCH ALLAPPS WORKSPACE",
                color = if (userName.isNotBlank()) SpaceDeepBg else Color.Gray,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }
    }
}
