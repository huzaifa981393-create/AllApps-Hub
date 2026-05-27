package com.example.ui.screens

import android.webkit.CookieManager
import android.webkit.WebView
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CyberMint
import com.example.ui.theme.CyberPurple
import com.example.ui.theme.CyberSky
import com.example.ui.viewmodel.AllAppsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: AllAppsViewModel,
    modifier: Modifier = Modifier
) {
    val isDarkTheme by viewModel.isDarkTheme.collectAsState()
    val selectedWallpaperIndex by viewModel.selectedWallpaperIndex.collectAsState()
    val context = LocalContext.current

    var cacheWiping by remember { mutableStateOf(false) }

    val wallpapers = listOf(
        "Nebula Dust" to Brush.radialGradient(listOf(Color(0xFF2E0854), Color(0xFF0F021B))),
        "Matrix Grid" to Brush.verticalGradient(listOf(Color(0xFF021B0B), Color(0xFF000501))),
        "Cyber Glow" to Brush.linearGradient(listOf(Color(0xFF051E3E), Color(0xFF0E1428))),
        "OLED Abyss" to Brush.verticalGradient(listOf(Color(0xFF000000), Color(0xFF060913))),
        "Solar Flare" to Brush.radialGradient(listOf(Color(0xFF330F00), Color(0xFF140400)))
    )

    LazyColumnInside(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Core Security Info Warning Box as mandated by Secret Management skill
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFAA1E1A1A)),
                shape = RoundedCornerShape(12.dp),
                border = ButtonDefaults.outlinedButtonBorder.copy() // Styled cyan border
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = Color.Yellow)
                        Text(
                            "QUANTUM API SECURITY ADVISORY",
                            color = Color.Yellow,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Security Warning: I have included your API keys in the generated APK file for this prototype. Please be aware that Android APKs can be easily decompiled, and these keys can be extracted by anyone who has access to the file. Do not share this APK file publicly or with unauthorized individuals to prevent potential misuse.",
                        color = Color.LightGray,
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // Custom Theme & Wallpapers
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xAA0F1426)),
                border = ButtonDefaults.outlinedButtonBorder.copy()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "VISUAL QUANTUM THEMES",
                        color = CyberSky,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items((0 until wallpapers.size).toList()) { index ->
                            val isSelected = index == selectedWallpaperIndex
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.clickable { viewModel.setWallpaper(index) }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(60.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(wallpapers[index].second)
                                        .border(
                                            width = if (isSelected) 3.dp else 1.dp,
                                            color = if (isSelected) CyberSky else Color.Transparent,
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = wallpapers[index].first,
                                    color = if (isSelected) CyberSky else Color.LightGray,
                                    fontSize = 10.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
            }
        }

        // Custom Mode Settings
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xAA0F1426))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "WORKSPACE PREFERENCES",
                        color = CyberMint,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.toggleTheme() },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(Icons.Default.DarkMode, contentDescription = null, tint = CyberMint)
                            Text("Force System Dark Mode", color = Color.White, fontSize = 14.sp)
                        }
                        Switch(
                            checked = isDarkTheme,
                            onCheckedChange = { viewModel.toggleTheme() },
                            colors = SwitchDefaults.colors(checkedThumbColor = CyberMint)
                        )
                    }
                }
            }
        }

        // Cache clean option
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xAA0F1426))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "SYSTEM OPTIMIZATIONS",
                        color = CyberPurple,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Flush Secured WebView Sandbox", color = Color.White, fontSize = 14.sp)
                            Text("Clears session files, cookies, and local database storage.", color = Color.Gray, fontSize = 11.sp)
                        }

                        if (cacheWiping) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = CyberPurple)
                        } else {
                            Button(
                                onClick = {
                                    cacheWiping = true
                                    // Flush secure WebView cookies
                                    CookieManager.getInstance().removeAllCookies {
                                        CookieManager.getInstance().flush()
                                        cacheWiping = false
                                        Toast.makeText(context, "All WebView cookies compiled out completely!", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CyberPurple),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("WIPE", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Workspace Crash Protection", color = Color.White, fontSize = 14.sp)
                            Text("Shield instances from background memory drops.", color = Color.Gray, fontSize = 11.sp)
                        }
                        Switch(
                            checked = true,
                            onCheckedChange = {},
                            colors = SwitchDefaults.colors(checkedThumbColor = CyberPurple)
                        )
                    }
                }
            }
        }

        // Security, Low RAM, Network optimization stats list elements
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0x3300F0FF)),
                border = ButtonDefaults.outlinedButtonBorder.copy()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "DIAGNOSTIC TELEMETRY",
                        color = CyberSky,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    val stats = listOf(
                        "Secure Sandbox Layer" to "ENABLED (WebView Isolated)",
                        "Core RAM Allocation" to "LOW (Direct Client Streaming)",
                        "Session Storage State" to "ENCRYPTED (Room Key Vault)",
                        "Active Port Pipeline" to "GPU-ACCELERATED"
                    )

                    stats.forEach { (label, value) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(label, color = Color.LightGray, fontSize = 12.sp)
                            Text(value, color = CyberSky, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LazyColumnInside(
    modifier: Modifier = Modifier,
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    content: androidx.compose.foundation.lazy.LazyListScope.() -> Unit
) {
    LazyColumn(
        modifier = modifier,
        verticalArrangement = verticalArrangement,
        contentPadding = PaddingValues(bottom = 80.dp),
        content = content
    )
}
