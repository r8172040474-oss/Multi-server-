package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.ServerViewModel

enum class NavigationTab(val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    DASHBOARD("Dashboard", Icons.Default.Dns),
    LOGS("Live Console", Icons.Default.Terminal),
    REMOTE("Remote & Network", Icons.Default.Lan),
    MONITOR("System Hardware", Icons.Default.Assessment)
}

class MainActivity : ComponentActivity() {

    private val viewModel: ServerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            PocketServerHostTheme {
                var currentTab by remember { mutableStateOf(NavigationTab.DASHBOARD) }

                Scaffold(
                    bottomBar = {
                        NavigationBar(
                            containerColor = ServerSurfaceDark,
                            contentColor = Color.White,
                            windowInsets = WindowInsets.navigationBars,
                            modifier = Modifier.testTag("bottom_navigation_bar")
                        ) {
                            NavigationTab.entries.forEach { tab ->
                                NavigationBarItem(
                                    selected = currentTab == tab,
                                    onClick = { currentTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = tab.icon,
                                            contentDescription = tab.title
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.title,
                                            fontSize = 10.sp
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Color.Black,
                                        selectedTextColor = ServerPrimary,
                                        indicatorColor = ServerPrimary,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                                )
                            }
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    AnimatedContent(
                        targetState = currentTab,
                        label = "tab_transition",
                        modifier = Modifier.padding(innerPadding)
                    ) { tab ->
                        when (tab) {
                            NavigationTab.DASHBOARD -> {
                                DashboardScreen(
                                    viewModel = viewModel,
                                    onOpenConsoleForServer = { serverId ->
                                        viewModel.selectServer(serverId)
                                        currentTab = NavigationTab.LOGS
                                    },
                                    onOpenWebRemoteForServer = { serverId ->
                                        viewModel.selectServer(serverId)
                                        currentTab = NavigationTab.REMOTE
                                    }
                                )
                            }
                            NavigationTab.LOGS -> {
                                LiveLogsScreen(viewModel = viewModel)
                            }
                            NavigationTab.REMOTE -> {
                                NetworkRemoteScreen(viewModel = viewModel)
                            }
                            NavigationTab.MONITOR -> {
                                SystemMonitorScreen(viewModel = viewModel)
                            }
                        }
                    }
                }
            }
        }
    }
}
