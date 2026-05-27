package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.screens.*
import com.example.ui.theme.CyberMint
import com.example.ui.theme.CyberPurple
import com.example.ui.theme.CyberSky
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.AllAppsViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: AllAppsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val isDarkTheme by viewModel.isDarkTheme.collectAsState()
            
            MyApplicationTheme(darkTheme = isDarkTheme) {
                val flowState by viewModel.currentAppFlowState.collectAsState()

                if (flowState != "main") {
                    SplashIntroScreen(
                        onFlowCompleted = { viewModel.setAppFlowState("main") }
                    )
                } else {
                    MainWorkspaceContainer(viewModel)
                }
            }
        }
    }
}

@Composable
fun MainWorkspaceContainer(viewModel: AllAppsViewModel) {
    val activeBottomTab by viewModel.activeBottomTab.collectAsState()
    val selectedWallpaperIndex by viewModel.selectedWallpaperIndex.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        // Futuristic Animated/Custom Drawn Grid Background layer
        CyberWallpaperBackground(wallpaperIndex = selectedWallpaperIndex)

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent, // Let the wallpaper shine through!
            bottomBar = {
                NavigationBar(
                    containerColor = Color(0x730F1426), // Semi-transparent Glass bottom bar
                    tonalElevation = 8.dp,
                    modifier = Modifier.clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                ) {
                    NavigationBarItem(
                        selected = activeBottomTab == "dashboard",
                        onClick = { viewModel.setActiveBottomTab("dashboard") },
                        label = { Text("Hub", fontSize = 10.sp) },
                        icon = { Icon(Icons.Default.Dashboard, contentDescription = "Hub Dashboard") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = CyberSky,
                            selectedTextColor = CyberSky,
                            unselectedIconColor = Color.LightGray,
                            unselectedTextColor = Color.LightGray,
                            indicatorColor = Color(0x3300F0FF)
                        )
                    )

                    NavigationBarItem(
                        selected = activeBottomTab == "browser",
                        onClick = { viewModel.setActiveBottomTab("browser") },
                        label = { Text("Browser", fontSize = 10.sp) },
                        icon = { Icon(Icons.Default.Language, contentDescription = "Active Browsers") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = CyberSky,
                            selectedTextColor = CyberSky,
                            unselectedIconColor = Color.LightGray,
                            unselectedTextColor = Color.LightGray,
                            indicatorColor = Color(0x3300F0FF)
                        )
                    )

                    NavigationBarItem(
                        selected = activeBottomTab == "ai_assistant",
                        onClick = { viewModel.setActiveBottomTab("ai_assistant") },
                        label = { Text("Gemini AI", fontSize = 10.sp) },
                        icon = { Icon(Icons.Default.AutoAwesome, contentDescription = "AI Assistant") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = CyberSky,
                            selectedTextColor = CyberSky,
                            unselectedIconColor = Color.LightGray,
                            unselectedTextColor = Color.LightGray,
                            indicatorColor = Color(0x3300F0FF)
                        )
                    )

                    NavigationBarItem(
                        selected = activeBottomTab == "history",
                        onClick = { viewModel.setActiveBottomTab("history") },
                        label = { Text("Logs", fontSize = 10.sp) },
                        icon = { Icon(Icons.Default.History, contentDescription = "Browsing history & bookmarks") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = CyberSky,
                            selectedTextColor = CyberSky,
                            unselectedIconColor = Color.LightGray,
                            unselectedTextColor = Color.LightGray,
                            indicatorColor = Color(0x3300F0FF)
                        )
                    )

                    NavigationBarItem(
                        selected = activeBottomTab == "notes",
                        onClick = { viewModel.setActiveBottomTab("notes") },
                        label = { Text("Notes", fontSize = 10.sp) },
                        icon = { Icon(Icons.Default.NoteAlt, contentDescription = "Quick Notes") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = CyberSky,
                            selectedTextColor = CyberSky,
                            unselectedIconColor = Color.LightGray,
                            unselectedTextColor = Color.LightGray,
                            indicatorColor = Color(0x3300F0FF)
                        )
                    )

                    NavigationBarItem(
                        selected = activeBottomTab == "settings",
                        onClick = { viewModel.setActiveBottomTab("settings") },
                        label = { Text("Settings", fontSize = 10.sp) },
                        icon = { Icon(Icons.Default.Settings, contentDescription = "Workspace Settings") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = CyberSky,
                            selectedTextColor = CyberSky,
                            unselectedIconColor = Color.LightGray,
                            unselectedTextColor = Color.LightGray,
                            indicatorColor = Color(0x3300F0FF)
                        )
                    )
                }
            },
            floatingActionButton = {
                // Display floating assistant helper launcher button on screens other than the AI assistant itself
                if (activeBottomTab != "ai_assistant") {
                    FloatingActionButton(
                        onClick = { viewModel.setActiveBottomTab("ai_assistant") },
                        containerColor = CyberSky,
                        contentColor = Color.Black,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.offset(y = (-55).dp) // Offset above bottom navigation bar spacing
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = "Launch live AI Assistant")
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                AnimatedContent(
                    targetState = activeBottomTab,
                    transitionSpec = {
                        slideInHorizontally { width -> width / 3 } + fadeIn() togetherWith
                        slideOutHorizontally { width -> -width / 3 } + fadeOut()
                    },
                    label = "WorkspaceTab"
                ) { targetTab ->
                    when (targetTab) {
                        "dashboard" -> DashboardScreen(viewModel = viewModel)
                        "browser" -> BrowserScreen(viewModel = viewModel)
                        "ai_assistant" -> AssistantScreen(viewModel = viewModel)
                        "history" -> HistoryBookmarksScreen(viewModel = viewModel)
                        "notes" -> NotesScreen(viewModel = viewModel)
                        "settings" -> SettingsScreen(viewModel = viewModel)
                    }
                }
            }
        }
    }
}

@Composable
fun CyberWallpaperBackground(wallpaperIndex: Int, modifier: Modifier = Modifier) {
    val brush = when (wallpaperIndex) {
        0 -> { // Nebula Purple
            Brush.radialGradient(
                colors = listOf(Color(0xFF2E0854), Color(0xFF0F021B), Color(0xFF020005)),
                center = Offset.Unspecified
            )
        }
        1 -> { // Cyberpunk Matrix
            Brush.verticalGradient(
                colors = listOf(Color(0xFF021B0B), Color(0xFF000501))
            )
        }
        2 -> { // Holographic Blue
            Brush.linearGradient(
                colors = listOf(Color(0xFF051E3E), Color(0xFF0E1428), Color(0xFF03050B))
            )
        }
        3 -> { // OLED Deep Space
            Brush.verticalGradient(
                colors = listOf(Color(0xFF000000), Color(0xFF060913))
            )
        }
        4 -> { // Solar Flare
            Brush.radialGradient(
                colors = listOf(Color(0xFF330F00), Color(0xFF140400), Color(0xFF050000))
            )
        }
        else -> {
            Brush.verticalGradient(
                colors = listOf(Color(0xFF060913), Color(0xFF000000))
            )
        }
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(brush)
    ) {
        // Draw cyber grids if selected MATRIX / DIGITAL styles
        if (wallpaperIndex == 1) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val step = 60.dp.toPx()
                val lineCountWidth = (size.width / step).toInt()
                val lineCountHeight = (size.height / step).toInt()
                for (i in 0..lineCountWidth) {
                    drawLine(
                        color = Color(0x1500FF88),
                        start = Offset(i * step, 0f),
                        end = Offset(i * step, size.height),
                        strokeWidth = 1.dp.toPx()
                    )
                }
                for (i in 0..lineCountHeight) {
                    drawLine(
                        color = Color(0x1500FF88),
                        start = Offset(0f, i * step),
                        end = Offset(size.width, i * step),
                        strokeWidth = 1.dp.toPx()
                    )
                }
            }
        } else if (wallpaperIndex == 0 || wallpaperIndex == 2 || wallpaperIndex == 4) {
            // Draw floating tech circles
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = when(wallpaperIndex) {
                        0 -> Color(0x10B026FF)
                        4 -> Color(0x10FF5500)
                        else -> Color(0x1000F0FF)
                    },
                    radius = 350.dp.toPx(),
                    center = Offset(size.width * 0.1f, size.height * 0.2f)
                )
                drawCircle(
                    color = when(wallpaperIndex) {
                        0 -> Color(0x1000FF88)
                        4 -> Color(0x10FFAA00)
                        else -> Color(0x10B026FF)
                    },
                    radius = 450.dp.toPx(),
                    center = Offset(size.width * 0.9f, size.height * 0.8f)
                )
            }
        }
    }
}
