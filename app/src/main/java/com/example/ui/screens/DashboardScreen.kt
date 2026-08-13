package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ServerCategory
import com.example.data.model.ServerEntity
import com.example.ui.components.CreateServerDialog
import com.example.ui.components.MetricGaugeCard
import com.example.ui.components.PortForwardingDialog
import com.example.ui.components.ServerCard
import com.example.ui.theme.*
import com.example.ui.viewmodel.ServerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: ServerViewModel,
    onOpenConsoleForServer: (String) -> Unit,
    onOpenWebRemoteForServer: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val servers by viewModel.allServers.collectAsState()
    val localIp by viewModel.localIp.collectAsState()
    val networkType by viewModel.networkType.collectAsState()
    val batteryTemp by viewModel.batteryTempC.collectAsState()
    val totalCpu by viewModel.totalCpuUsage.collectAsState()
    val totalRamUsed by viewModel.totalRamUsedMb.collectAsState()
    val maxRam by viewModel.maxRamAvailableMb.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()

    var showCreateDialog by remember { mutableStateOf(false) }
    var portForwardingServer by remember { mutableStateOf<ServerEntity?>(null) }

    val activeCount = remember(servers) { servers.count { it.isRunning } }

    val filteredServers = remember(servers, selectedCategory) {
        if (selectedCategory == null) servers
        else servers.filter { it.category == selectedCategory }
    }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showCreateDialog = true },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Deploy Server", fontWeight = FontWeight.Bold) },
                containerColor = ServerPrimary,
                contentColor = Color.Black,
                modifier = Modifier.testTag("deploy_server_fab")
            )
        },
        containerColor = ServerBackgroundDark,
        modifier = modifier
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 88.dp)
        ) {
            // Hero Header Banner with Image Asset
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.server_hero_banner_1786641254899),
                        contentDescription = "Server Hosting Banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Gradient overlay
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        ServerBackgroundDark.copy(alpha = 0.8f),
                                        ServerBackgroundDark
                                    )
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(if (activeCount > 0) ServerAccentGreen else Color.Gray)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (activeCount > 0) "NODE ONLINE • $activeCount RUNNING" else "HOST NODE STANDBY",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (activeCount > 0) ServerAccentGreen else Color.Gray,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        Text(
                            text = "Pocket Server Host",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )

                        Text(
                            text = "$networkType • Local IP: $localIp",
                            fontSize = 12.sp,
                            color = ServerPrimary,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }

            // Quick Control Buttons (Start All, Stop All)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { viewModel.startAll() },
                        colors = ButtonDefaults.buttonColors(containerColor = ServerAccentGreen.copy(alpha = 0.2f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .border(1.dp, ServerAccentGreen.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .testTag("start_all_button"),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = ServerAccentGreen, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Start All", color = ServerAccentGreen, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }

                    Button(
                        onClick = { viewModel.stopAll() },
                        colors = ButtonDefaults.buttonColors(containerColor = ServerErrorRed.copy(alpha = 0.2f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .border(1.dp, ServerErrorRed.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .testTag("stop_all_button"),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Icon(Icons.Default.Stop, contentDescription = null, tint = ServerErrorRed, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Stop All", color = ServerErrorRed, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }

            // Real-Time Hardware Telemetry Gauges Row
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricGaugeCard(
                        title = "CPU LOAD",
                        value = "${String.format("%.1f", totalCpu)}%",
                        subValue = "Quad-Core Host",
                        progress = totalCpu / 100f,
                        icon = Icons.Default.Memory,
                        iconTint = ServerPrimary,
                        modifier = Modifier.weight(1f)
                    )

                    MetricGaugeCard(
                        title = "RAM FOOTPRINT",
                        value = "${totalRamUsed.toInt()} MB",
                        subValue = "Of ${maxRam.toInt()} MB",
                        progress = totalRamUsed / maxRam,
                        icon = Icons.Default.SdStorage,
                        iconTint = ServerSecondary,
                        modifier = Modifier.weight(1f)
                    )

                    MetricGaugeCard(
                        title = "BATTERY TEMP",
                        value = "${String.format("%.1f", batteryTemp)}°C",
                        subValue = if (batteryTemp > 42f) "THROTTLE WARN" else "SAFE COOL",
                        progress = batteryTemp / 50f,
                        icon = Icons.Default.Thermostat,
                        iconTint = if (batteryTemp > 42f) ServerWarningAmber else ServerAccentGreen,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Category Filter Chips
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    Text(
                        text = "SERVER MODULE CATEGORIES",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        item {
                            FilterChip(
                                selected = selectedCategory == null,
                                onClick = { viewModel.selectCategory(null) },
                                label = { Text("All (${servers.size})") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ServerPrimary,
                                    selectedLabelColor = Color.Black
                                )
                            )
                        }

                        items(ServerCategory.entries.toTypedArray()) { category ->
                            val count = servers.count { it.category == category }
                            FilterChip(
                                selected = selectedCategory == category,
                                onClick = { viewModel.selectCategory(category) },
                                label = { Text("${category.name.replace('_', ' ')} ($count)") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ServerPrimary,
                                    selectedLabelColor = Color.Black
                                )
                            )
                        }
                    }
                }
            }

            // Servers List Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "HOSTED SERVERS",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "${filteredServers.size} configured",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Server Cards List
            items(filteredServers, key = { it.id }) { server ->
                ServerCard(
                    server = server,
                    onToggle = { viewModel.toggleServer(server) },
                    onOpenConsole = { onOpenConsoleForServer(server.id) },
                    onEditConfig = { portForwardingServer = server },
                    onOpenWebRemote = { onOpenWebRemoteForServer(server.id) },
                    onDelete = { viewModel.deleteServer(server) },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }

            if (filteredServers.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Dns, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(48.dp))
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("No servers in this category.", color = Color.Gray, fontSize = 14.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            TextButton(onClick = { showCreateDialog = true }) {
                                Text("+ Deploy a new server instance", color = ServerPrimary)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateServerDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { name, category, subtype, port, ram, world, motd, maxPlayers, auth, user, pass, autoRestart, args ->
                viewModel.createServer(
                    name, category, subtype, port, ram, world, motd, maxPlayers, auth, user, pass, autoRestart, args
                )
            }
        )
    }

    portForwardingServer?.let { server ->
        PortForwardingDialog(
            serverName = server.name,
            port = server.port,
            localIp = localIp,
            onDismiss = { portForwardingServer = null }
        )
    }
}
