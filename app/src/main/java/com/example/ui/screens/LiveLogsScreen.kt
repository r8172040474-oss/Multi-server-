package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.TerminalView
import com.example.ui.theme.*
import com.example.ui.viewmodel.ServerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveLogsScreen(
    viewModel: ServerViewModel,
    modifier: Modifier = Modifier
) {
    val servers by viewModel.allServers.collectAsState()
    val selectedServerId by viewModel.selectedServerId.collectAsState()
    val logs by viewModel.selectedServerLogs.collectAsState()
    val selectedServer by viewModel.selectedServer.collectAsState()

    var dropdownExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ServerBackgroundDark)
            .padding(16.dp)
    ) {
        // Top Toolbar: Server Dropdown Selector
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                Icons.Default.Dns,
                contentDescription = null,
                tint = ServerPrimary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))

            ExposedDropdownMenuBox(
                expanded = dropdownExpanded,
                onExpandedChange = { dropdownExpanded = !dropdownExpanded },
                modifier = Modifier.weight(1f)
            ) {
                OutlinedTextField(
                    value = selectedServer?.name ?: "All Server Logs",
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = ServerSurfaceDark,
                        unfocusedContainerColor = ServerSurfaceDark,
                        focusedBorderColor = ServerPrimary,
                        unfocusedBorderColor = ServerOutlineDark,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    singleLine = true
                )

                ExposedDropdownMenu(
                    expanded = dropdownExpanded,
                    onDismissRequest = { dropdownExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("All Server Logs (Unified)", fontWeight = FontWeight.Bold) },
                        onClick = {
                            viewModel.selectServer(null)
                            dropdownExpanded = false
                        }
                    )

                    servers.forEach { server ->
                        DropdownMenuItem(
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(server.name)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(":${server.port}", fontSize = 11.sp, color = ServerPrimary)
                                }
                            },
                            onClick = {
                                viewModel.selectServer(server.id)
                                dropdownExpanded = false
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Embedded Dark Terminal Log View
        TerminalView(
            logs = logs,
            onSendCommand = { cmd ->
                selectedServer?.let { server ->
                    viewModel.sendCommand(server, cmd)
                } ?: run {
                    servers.firstOrNull()?.let { server ->
                        viewModel.sendCommand(server, cmd)
                    }
                }
            },
            onClearLogs = { viewModel.clearLogs(selectedServerId) },
            modifier = Modifier.weight(1f)
        )
    }
}
