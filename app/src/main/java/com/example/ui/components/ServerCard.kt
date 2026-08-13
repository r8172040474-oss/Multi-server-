package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ServerCategory
import com.example.data.model.ServerEntity
import com.example.data.model.ServerStatus
import com.example.ui.theme.*

@Composable
fun ServerCard(
    server: ServerEntity,
    onToggle: () -> Unit,
    onOpenConsole: () -> Unit,
    onEditConfig: () -> Unit,
    onOpenWebRemote: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(
                width = 1.dp,
                color = when (server.status) {
                    ServerStatus.RUNNING -> ServerAccentGreen.copy(alpha = 0.6f)
                    ServerStatus.STARTING -> ServerPrimary.copy(alpha = 0.6f)
                    ServerStatus.CRASHED -> ServerErrorRed.copy(alpha = 0.6f)
                    else -> ServerOutlineDark
                },
                shape = RoundedCornerShape(16.dp)
            ),
        colors = CardDefaults.cardColors(containerColor = ServerSurfaceDark)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header Row: Icon, Title, Subtitle, Status Chip
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            when (server.category) {
                                ServerCategory.GAME -> Color(0xFF1E3A8A)
                                ServerCategory.DATA_STORAGE -> Color(0xFF065F46)
                                ServerCategory.TEST_DEV -> Color(0xFF581C87)
                                ServerCategory.CUSTOM_PLUGIN -> Color(0xFF701A75)
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when (server.category) {
                            ServerCategory.GAME -> Icons.Default.SportsEsports
                            ServerCategory.DATA_STORAGE -> Icons.Default.FolderShared
                            ServerCategory.TEST_DEV -> Icons.Default.Terminal
                            ServerCategory.CUSTOM_PLUGIN -> Icons.Default.Extension
                        },
                        contentDescription = null,
                        tint = Color.White
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = server.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = ServerSurfaceVariantDark,
                            modifier = Modifier.padding(top = 2.dp)
                        ) {
                            Text(
                                text = "PORT ${server.port}",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = ServerPrimary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = server.subtype.displayName,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Power Start/Stop Switch Button
                IconButton(
                    onClick = onToggle,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(
                            if (server.isRunning) ServerAccentGreen.copy(alpha = 0.2f)
                            else ServerSurfaceVariantDark
                        )
                        .testTag("toggle_server_${server.id}")
                ) {
                    Icon(
                        imageVector = if (server.isRunning) Icons.Default.PowerSettingsNew else Icons.Outlined.PowerSettingsNew,
                        contentDescription = "Toggle Server",
                        tint = if (server.isRunning) ServerAccentGreen else Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Status indicator banner
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        when (server.status) {
                            ServerStatus.RUNNING -> ServerAccentGreen.copy(alpha = 0.12f)
                            ServerStatus.STARTING -> ServerPrimary.copy(alpha = 0.12f)
                            ServerStatus.CRASHED -> ServerErrorRed.copy(alpha = 0.12f)
                            else -> ServerSurfaceVariantDark.copy(alpha = 0.5f)
                        }
                    )
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(
                            when (server.status) {
                                ServerStatus.RUNNING -> ServerAccentGreen
                                ServerStatus.STARTING -> ServerPrimary
                                ServerStatus.CRASHED -> ServerErrorRed
                                else -> Color.Gray
                            }
                        )
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = when (server.status) {
                        ServerStatus.RUNNING -> "ONLINE • Uptime ${formatUptime(server.uptimeSeconds)}"
                        ServerStatus.STARTING -> "STARTING UP..."
                        ServerStatus.CRASHED -> "CRASHED • Auto-Recovery active"
                        ServerStatus.STOPPING -> "STOPPING..."
                        ServerStatus.STOPPED -> "OFFLINE • Click power button to launch"
                    },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = when (server.status) {
                        ServerStatus.RUNNING -> ServerAccentGreen
                        ServerStatus.STARTING -> ServerPrimary
                        ServerStatus.CRASHED -> ServerErrorRed
                        else -> Color.Gray
                    }
                )

                Spacer(modifier = Modifier.weight(1f))

                if (server.isRunning) {
                    Text(
                        text = "${server.activeConnections} active",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = ServerPrimary
                    )
                }
            }

            AnimatedVisibility(visible = server.isRunning) {
                Column(modifier = Modifier.padding(top = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "CPU: ${String.format("%.1f", server.cpuPercent)}%",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "RAM: ${server.memoryUsedMb.toInt()} / ${server.maxMemoryMb} MB",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { (server.memoryUsedMb / server.maxMemoryMb).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp)),
                        color = ServerPrimary,
                        trackColor = ServerOutlineDark
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Bottom Action Bar: Terminal, Edit Config, Web Remote, Delete
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onOpenConsole,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(34.dp).testTag("console_button_${server.id}")
                    ) {
                        Icon(Icons.Default.Terminal, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Console", fontSize = 11.sp)
                    }

                    OutlinedButton(
                        onClick = onEditConfig,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Config", fontSize = 11.sp)
                    }

                    if (server.category == ServerCategory.TEST_DEV || server.category == ServerCategory.DATA_STORAGE) {
                        OutlinedButton(
                            onClick = onOpenWebRemote,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Icon(Icons.Default.Language, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Web", fontSize = 11.sp)
                        }
                    }
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        Icons.Outlined.Delete,
                        contentDescription = "Delete Server",
                        tint = Color.Gray.copy(alpha = 0.7f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

private fun formatUptime(seconds: Long): String {
    val hrs = seconds / 3600
    val mins = (seconds % 3600) / 60
    val secs = seconds % 60
    return if (hrs > 0) String.format("%dh %dm", hrs, mins) else String.format("%dm %ds", mins, secs)
}
