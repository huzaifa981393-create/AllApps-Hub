package com.example.ui.screens

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import android.view.ViewGroup
import com.example.data.Bookmark
import com.example.ui.theme.CyberSky
import com.example.ui.viewmodel.AllAppsViewModel
import com.example.ui.viewmodel.TabInstance

@SuppressLint("SetJavaScriptEnabled")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowserScreen(
    viewModel: AllAppsViewModel,
    modifier: Modifier = Modifier
) {
    val tabs by viewModel.tabs.collectAsState()
    val activeTabId by viewModel.activeTabId.collectAsState()
    val bookmarks by viewModel.bookmarks.collectAsState()

    val activeTab = tabs.find { it.id == activeTabId } ?: tabs.firstOrNull()

    var showTabMenu by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF060913))
    ) {
        if (activeTab == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No active workspace threads.", color = Color.Gray)
            }
            return@Column
        }

        // Top Toolbar
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 1.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F1426)),
            shape = RoundedCornerShape(0.dp)
        ) {
            Column(modifier = Modifier.padding(8.dp)) {
                // Address Bar / Search + Action Controllers
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    IconButton(
                        onClick = { viewModel.closeTab(activeTab.id) },
                        colors = IconButtonDefaults.iconButtonColors(contentColor = Color.LightGray)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close Module Thread")
                    }

                    // Navigation Controls
                    IconButton(
                        onClick = { /* Controlled inside webview helper */ },
                        enabled = activeTab.canGoBack,
                        colors = IconButtonDefaults.iconButtonColors(contentColor = if (activeTab.canGoBack) Color.White else Color.DarkGray)
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Go Back")
                    }

                    // Address Display
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0x3300F0FF)),
                        border = ButtonDefaults.outlinedButtonBorder.copy() // Styled cyan outline
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Icon(
                                imageVector = if (activeTab.isIncognito) Icons.Default.PrivacyTip else Icons.Default.Lock,
                                contentDescription = "Security Status",
                                tint = if (activeTab.isIncognito) Color(0xFFB026FF) else CyberSky,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = activeTab.url.removePrefix("https://").removePrefix("www."),
                                color = Color.White,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            if (activeTab.isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = CyberSky
                                )
                            }
                        }
                    }

                    // Desktop mode toggler
                    IconButton(
                        onClick = {
                            viewModel.updateTabState(activeTab.id) {
                                it.copy(isDesktop = !it.isDesktop)
                            }
                        },
                        colors = IconButtonDefaults.iconButtonColors(
                            contentColor = if (activeTab.isDesktop) CyberSky else Color.LightGray
                        )
                    ) {
                        Icon(Icons.Default.Computer, contentDescription = "Toggle Desktop Mode")
                    }

                    // Bookmark Toggler
                    val isBookmarked = bookmarks.any { it.url == activeTab.url }
                    IconButton(
                        onClick = { viewModel.toggleBookmark(activeTab.name, activeTab.url) },
                        colors = IconButtonDefaults.iconButtonColors(
                            contentColor = if (isBookmarked) Color.Yellow else Color.LightGray
                        )
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Default.Star else Icons.Default.StarBorder,
                            contentDescription = "Save Bookmark"
                        )
                    }

                    // More dropdown handler
                    IconButton(
                        onClick = { showTabMenu = !showTabMenu },
                        colors = IconButtonDefaults.iconButtonColors(contentColor = Color.White)
                    ) {
                        Icon(Icons.Default.Layers, contentDescription = "Manage Hub Threads")
                    }
                }

                // Loading progress bar indexer
                if (activeTab.isLoading && activeTab.progress < 100) {
                    LinearProgressIndicator(
                        progress = { activeTab.progress / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                            .height(2.dp),
                        color = CyberSky,
                        trackColor = Color.Transparent,
                    )
                }

                // Scrolling tab indexes live switcher
                Spacer(modifier = Modifier.height(4.dp))
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp)
                ) {
                    items(tabs) { tab ->
                        val isSelected = tab.id == activeTabId
                        Card(
                            modifier = Modifier
                                .height(32.dp)
                                .clickable { viewModel.selectTab(tab.id) },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) Color(0xAA111424) else Color(0x33FFFFFF)
                            ),
                            border = if (isSelected) ButtonDefaults.outlinedButtonBorder.copy() else null
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .padding(horizontal = 12.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = tab.name,
                                    color = if (isSelected) CyberSky else Color.LightGray,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    maxLines = 1
                                )
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Dismiss tab",
                                    tint = Color.Gray,
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clickable { viewModel.closeTab(tab.id) }
                                )
                            }
                        }
                    }

                    item {
                        IconButton(
                            onClick = { viewModel.openUrlInTab("https://www.google.com", "Google Search") },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Add New Workspace Tab", tint = CyberSky)
                        }
                    }
                }
            }
        }

        // Active WebView Viewport
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            WebViewContainer(
                tab = activeTab,
                onProgressChanged = { progress ->
                    viewModel.updateTabState(activeTab.id) { it.copy(progress = progress) }
                },
                onLoadingStateChanged = { loading ->
                    viewModel.updateTabState(activeTab.id) { it.copy(isLoading = loading) }
                },
                onTitleChanged = { title ->
                    viewModel.updateTabState(activeTab.id) { it.copy(name = title) }
                },
                onNavigationStateChanged = { canBack, canForward ->
                    viewModel.updateTabState(activeTab.id) {
                        it.copy(canGoBack = canBack, canGoForward = canForward)
                    }
                },
                onPageFinished = { title, url ->
                    viewModel.updateTabState(activeTab.id) { it.copy(name = title, url = url) }
                    // Add to browsing history
                    viewModel.addHistory(title, url)
                }
            )
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WebViewContainer(
    tab: TabInstance,
    onProgressChanged: (Int) -> Unit,
    onLoadingStateChanged: (Boolean) -> Unit,
    onTitleChanged: (String) -> Unit,
    onNavigationStateChanged: (Boolean, Boolean) -> Unit,
    onPageFinished: (String, String) -> Unit
) {
    val context = LocalContext.current

    // Keep WebView instances mapped or reused. To support desktop toggle, WebSettings is mutated.
    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { ctx ->
            WebView(ctx).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = true
                    databaseEnabled = true
                    loadWithOverviewMode = true
                    useWideViewPort = true
                    allowFileAccess = true
                    cacheMode = WebSettings.LOAD_DEFAULT
                    mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                }

                webViewClient = object : WebViewClient() {
                    override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                        onLoadingStateChanged(true)
                    }

                    override fun onPageFinished(view: WebView?, url: String?) {
                        onLoadingStateChanged(false)
                        val title = view?.title ?: ""
                        onPageFinished(title, url ?: "")
                        onNavigationStateChanged(view?.canGoBack() ?: false, view?.canGoForward() ?: false)
                    }
                }

                webChromeClient = object : WebChromeClient() {
                    override fun onProgressChanged(view: WebView?, newProgress: Int) {
                        onProgressChanged(newProgress)
                    }

                    override fun onReceivedTitle(view: WebView?, title: String?) {
                        onTitleChanged(title ?: "")
                    }
                }
            }
        },
        update = { webView ->
            // Update User Agent if Desktop Mode is enabled
            val desktopUserAgent = "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
            val defaultUserAgent = webView.settings.userAgentString

            if (tab.isDesktop) {
                webView.settings.userAgentString = desktopUserAgent
            } else {
                webView.settings.userAgentString = null // Reset to default
            }

            // Only trigger url load if different
            if (webView.url != tab.url) {
                webView.loadUrl(tab.url)
            }
        }
    )
}
