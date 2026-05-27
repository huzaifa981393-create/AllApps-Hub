package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.models.AppService
import com.example.ui.theme.CyberMint
import com.example.ui.theme.CyberPurple
import com.example.ui.theme.CyberSky
import com.example.ui.theme.GlassCardBg
import com.example.ui.theme.GlassCardBorder
import com.example.ui.viewmodel.AllAppsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: AllAppsViewModel,
    modifier: Modifier = Modifier
) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val recentApps by viewModel.recentApps.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()

    // Filter services based on search query or selected category
    val filteredServices = recollectServices(searchQuery, selectedCategory)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp)
    ) {
        // Universal Bento Header Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Logo Box matches top logo in theme
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFF22D3EE), Color(0xFF2563EB))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .border(2.dp, Color.White, RoundedCornerShape(3.dp))
                        )
                    }

                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.Bold)) {
                                append("AllApps")
                            }
                            withStyle(SpanStyle(color = CyberSky, fontWeight = FontWeight.Black)) {
                                append("Hub")
                            }
                        },
                        fontSize = 18.sp,
                        letterSpacing = (-0.5).sp,
                        modifier = Modifier.testTag("app_logo_title")
                    )
                }

                // Avaataar-like user badge
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF2D2F31))
                        .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "User profile signature",
                        tint = CyberSky,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Universal Bento Search Capsule
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.setSearchQuery(it) },
                placeholder = { Text("Search apps or URLs...", color = Color.Gray, fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(20.dp)) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.setSearchQuery("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear Search", tint = Color.Gray)
                        }
                    } else {
                        Icon(Icons.Default.Mic, contentDescription = "Speak search query context", tint = CyberSky, modifier = Modifier.size(20.dp))
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.LightGray,
                    focusedBorderColor = Color(0x6622D3EE),
                    unfocusedBorderColor = Color.White.copy(alpha = 0.05f),
                    focusedContainerColor = Color(0xFF1D1F21),
                    unfocusedContainerColor = Color(0xFF1D1F21)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("universal_search_input")
            )

            // Dynamic browser quick triggers
            if (searchQuery.isNotBlank() && !searchQuery.contains("/")) {
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = { viewModel.openUrlInTab(searchQuery, searchQuery) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0x1A22D3EE)),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Language, contentDescription = null, tint = CyberSky, modifier = Modifier.size(16.dp))
                        Text("Search Web: \"$searchQuery\"", color = CyberSky, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            } else if (searchQuery.contains(".") && searchQuery.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = { viewModel.openUrlInTab(searchQuery, searchQuery) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0x1A4ADE80)),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Language, contentDescription = null, tint = CyberMint, modifier = Modifier.size(16.dp))
                        Text("Direct url connection: \"$searchQuery\"", color = CyberMint, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // App Categories Selector drawer (Bento Pill capsules)
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                val categories = listOf("All") + AppService.CATEGORIES
                items(categories) { cat ->
                    val isSelected = cat == selectedCategory
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(40.dp))
                            .background(if (isSelected) Color(0x2222D3EE) else Color(0xFF2D2F31))
                            .border(
                                width = 1.dp,
                                color = if (isSelected) Color(0x4D22D3EE) else Color.White.copy(alpha = 0.05f),
                                shape = RoundedCornerShape(40.dp)
                            )
                            .clickable { viewModel.setCategory(cat) }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = cat,
                            color = if (isSelected) CyberSky else Color.LightGray,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }

        // Main Bento Grid View section
        if (searchQuery.isBlank() && selectedCategory == "All") {
            // Display Asymmetric High Fidelity Bento Grid
            item {
                FullBentoGridView(viewModel)
            }
        } else {
            // Display dynamic list of filtered workspace services in bento card templates
            item {
                Text(
                    text = "MATCHED ALLAPPS CHANNELS (${filteredServices.size})",
                    color = Color.Gray,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }

            if (filteredServices.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.SearchOff, contentDescription = null, tint = Color.DarkGray, modifier = Modifier.size(44.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("No services match current queries.", color = Color.LightGray, fontSize = 13.sp)
                        }
                    }
                }
            } else {
                items(filteredServices) { service ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.openServiceInTab(service) },
                        shape = RoundedCornerShape(24.dp), // Bento styling high curved corners
                        colors = CardDefaults.cardColors(containerColor = GlassCardBg),
                        border = BorderStroke(1.dp, GlassCardBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Circular icon container
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White.copy(alpha = 0.05f))
                            ) {
                                Icon(
                                    imageVector = getServiceIconByName(service.iconName),
                                    contentDescription = service.name,
                                    tint = CyberSky,
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = service.name,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = service.description,
                                    color = Color.Gray,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            // Incognito Sandbox launch button
                            IconButton(
                                onClick = { viewModel.openServiceInTab(service, isIncognito = true) }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PrivacyTip,
                                    contentDescription = "Launch in secure private incognito container sandbox",
                                    tint = CyberPurple,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            Icon(
                                imageVector = Icons.Default.ArrowForward,
                                contentDescription = null,
                                tint = CyberMint,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// Complete styled High Fidelity Bento Grid exactly like specified design HTML
@Composable
fun FullBentoGridView(viewModel: AllAppsViewModel) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        // --- FEATURED BENTO 1: YOUTUBE (Span 4, Row 2) ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(135.dp)
                .clickable {
                    val youtubeService = AppService.SERVICES.firstOrNull { it.id == "youtube" }
                    if (youtubeService != null) {
                        viewModel.openServiceInTab(youtubeService)
                    } else {
                        viewModel.openUrlInTab("https://m.youtube.com", "YouTube")
                    }
                },
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = GlassCardBg),
            border = BorderStroke(1.dp, GlassCardBorder)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Background video glow aura
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 10.dp, y = (-10).dp)
                        .size(110.dp)
                        .background(Brush.radialGradient(listOf(Color(0x1ADC2626), Color.Transparent)))
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFFDC2626))
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayCircle,
                                contentDescription = "YouTube logo",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        // Watching Now tag
                        Surface(
                            color = Color(0x1ADC2626),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                "WATCHING NOW",
                                color = Color(0xFFEF4444),
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Column {
                        Text(
                            text = "YouTube",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = "Up next: Futuristic Design Trends 2025",
                            color = Color.LightGray,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        // --- ROW 2: Gemini AI (2 cols) & Sub Stack of Gmail / Maps (2 cols) ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // GEMINI WORKSPACE BENTO CARD
            Card(
                modifier = Modifier
                    .weight(1f)
                    .height(152.dp)
                    .clickable {
                        viewModel.setActiveBottomTab("ai_assistant")
                    },
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                border = BorderStroke(1.dp, Color(0x33C084FC))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0x33312E81), // Indigo-900 20%
                                    Color(0x33581C87)  // Purple-900 20%
                                )
                            )
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Pulsing cyber theme element
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFF60A5FA), Color(0xFFC084FC))
                                    )
                                )
                        )

                        Column {
                            Text(
                                text = "Gemini",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "How can I assist your workflow today?",
                                color = Color(0xFFD8B4FE),
                                fontSize = 10.sp,
                                lineHeight = 14.sp
                            )
                        }
                    }
                }
            }

            // GMAIL + MAPS STACK
            Column(
                modifier = Modifier
                    .weight(1f)
                    .height(152.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // GMAIL BENTO CELL
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clickable {
                            val gmailService = AppService.SERVICES.firstOrNull { it.id == "gmail" }
                            if (gmailService != null) {
                                viewModel.openServiceInTab(gmailService)
                            } else {
                                viewModel.openUrlInTab("https://mail.google.com", "Gmail")
                            }
                        },
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = GlassCardBg),
                    border = BorderStroke(1.dp, GlassCardBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White.copy(alpha = 0.05f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Mail,
                                contentDescription = null,
                                tint = Color(0xFFF87171),
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Column {
                            Text(
                                text = "Gmail",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "12 New",
                                color = Color(0xFF4ADE80),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // MAPS BENTO CELL
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clickable {
                            val mapsService = AppService.SERVICES.firstOrNull { it.id == "maps" }
                            if (mapsService != null) {
                                viewModel.openServiceInTab(mapsService)
                            } else {
                                viewModel.openUrlInTab("https://maps.google.com", "Google Maps")
                            }
                        },
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = GlassCardBg),
                    border = BorderStroke(1.dp, GlassCardBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White.copy(alpha = 0.05f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Map,
                                contentDescription = null,
                                tint = Color(0xFF4ADE80),
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Column {
                            Text(
                                text = "Maps",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "8 min to home",
                                color = Color.Gray,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }
        }

        // --- ROW 3: Drive (Square), Photos (Square), Docs (Card width) ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // DRIVE SQUARE
            Card(
                modifier = Modifier
                    .weight(0.9f)
                    .height(72.dp)
                    .clickable {
                        val driveService = AppService.SERVICES.firstOrNull { it.id == "drive" }
                        if (driveService != null) {
                            viewModel.openServiceInTab(driveService)
                        } else {
                            viewModel.openUrlInTab("https://drive.google.com", "Google Drive")
                        }
                    },
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = GlassCardBg),
                border = BorderStroke(1.dp, GlassCardBorder)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Icon(
                        imageVector = Icons.Default.Cloud,
                        contentDescription = "Google Drive cloud service",
                        tint = Color(0xFFEAB308),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            // PHOTOS SQUARE
            Card(
                modifier = Modifier
                    .weight(0.9f)
                    .height(72.dp)
                    .clickable {
                        val photosService = AppService.SERVICES.firstOrNull { it.id == "photos" }
                        if (photosService != null) {
                            viewModel.openServiceInTab(photosService)
                        } else {
                            viewModel.openUrlInTab("https://photos.google.com", "Google Photos")
                        }
                    },
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = GlassCardBg),
                border = BorderStroke(1.dp, GlassCardBorder)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Icon(
                        imageVector = Icons.Default.Image,
                        contentDescription = "Photos service",
                        tint = Color(0xFF60A5FA),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            // DOCS SHORT LIST ITEM
            Card(
                modifier = Modifier
                    .weight(2.2f)
                    .height(72.dp)
                    .clickable {
                        val docsService = AppService.SERVICES.firstOrNull { it.id == "docs" }
                        if (docsService != null) {
                            viewModel.openServiceInTab(docsService)
                        } else {
                            viewModel.openUrlInTab("https://docs.google.com", "Google Docs")
                        }
                    },
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = GlassCardBg),
                border = BorderStroke(1.dp, GlassCardBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White.copy(alpha = 0.05f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Description,
                            contentDescription = null,
                            tint = Color(0xFF3B82F6),
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Column {
                        Text(
                            text = "Docs",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Text(
                            text = "Project Alpha.docx",
                            color = Color.Gray,
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // --- ROW 4: QUICK TRANSLATE ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .clickable {
                    val trService = AppService.SERVICES.firstOrNull { it.id == "translate" }
                    if (trService != null) {
                        viewModel.openServiceInTab(trService)
                    } else {
                        viewModel.openUrlInTab("https://translate.google.com", "Google Translate")
                    }
                },
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0x1A0891B2)),
            border = BorderStroke(1.dp, Color(0x1222D3EE))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.GTranslate,
                        contentDescription = "Translate",
                        tint = CyberSky,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "Quick Translate",
                        color = Color.White,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp
                    )
                }

                Text(
                    text = "EN → JP",
                    color = CyberSky,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}

// Helpers to search/filter service items
fun recollectServices(query: String, category: String): List<AppService> {
    return AppService.SERVICES.filter { service ->
        val matchQuery = query.isBlank() || service.name.contains(query, ignoreCase = true) || service.description.contains(query, ignoreCase = true)
        val matchCategory = category == "All" || service.category == category
        matchQuery && matchCategory
    }
}

// Retrieve relevant imageVector matches based on name representation
fun getServiceIconByName(name: String): androidx.compose.ui.graphics.vector.ImageVector {
    return when (name) {
        "search" -> Icons.Default.Search
        "psychology" -> Icons.Default.Psychology
        "play_circle" -> Icons.Default.PlayCircle
        "mail" -> Icons.Default.Mail
        "map" -> Icons.Default.Map
        "cloud" -> Icons.Default.Cloud
        "description" -> Icons.Default.Description
        "table_chart" -> Icons.Default.TableChart
        "co_present" -> Icons.Default.CoPresent
        "image" -> Icons.Default.Image
        "calendar_month" -> Icons.Default.CalendarMonth
        "g_translate" -> Icons.Default.GTranslate
        "edit_note" -> Icons.Default.EditNote
        "video_call" -> Icons.Default.VideoCall
        "school" -> Icons.Default.School
        else -> Icons.Default.Language
    }
}
