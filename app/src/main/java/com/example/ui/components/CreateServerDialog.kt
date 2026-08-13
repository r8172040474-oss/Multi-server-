package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ServerCategory
import com.example.data.model.ServerSubtype
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateServerDialog(
    onDismiss: () -> Unit,
    onCreate: (
        name: String,
        category: ServerCategory,
        subtype: ServerSubtype,
        port: Int,
        maxMemoryMb: Int,
        worldOrDbName: String,
        motd: String,
        maxPlayersOrConns: Int,
        requireAuth: Boolean,
        username: String,
        pass: String,
        autoRestart: Boolean,
        customArgs: String
    ) -> Unit
) {
    var selectedSubtype by remember { mutableStateOf(ServerSubtype.MINECRAFT_JAVA) }
    var serverName by remember { mutableStateOf("") }
    var portText by remember { mutableStateOf("25565") }
    var memoryMbText by remember { mutableStateOf("2048") }
    var worldName by remember { mutableStateOf("my_realm") }
    var motdText by remember { mutableStateOf("Welcome to Pocket Server Host!") }
    var maxPlayersText by remember { mutableStateOf("16") }
    var requireAuth by remember { mutableStateOf(false) }
    var usernameText by remember { mutableStateOf("admin") }
    var passwordText by remember { mutableStateOf("pass123") }
    var autoRestart by remember { mutableStateOf(true) }
    var customArgsText by remember { mutableStateOf("--nogui") }

    LaunchedEffect(selectedSubtype) {
        portText = selectedSubtype.defaultPort.toString()
        serverName = selectedSubtype.displayName
        when (selectedSubtype.category) {
            ServerCategory.GAME -> {
                memoryMbText = "2048"
                worldName = "my_world_realm"
                maxPlayersText = "16"
            }
            ServerCategory.DATA_STORAGE -> {
                memoryMbText = "1024"
                worldName = "shared_storage"
                requireAuth = true
            }
            ServerCategory.TEST_DEV -> {
                memoryMbText = "512"
                worldName = "public_html"
            }
            ServerCategory.CUSTOM_PLUGIN -> {
                memoryMbText = "1024"
                worldName = "plugin_env"
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp)),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.AddBox,
                    contentDescription = null,
                    tint = ServerPrimary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Deploy New Server Instance",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Color.White
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 8.dp)
            ) {
                Text(
                    text = "SELECT SERVER MODULE / PLUGIN",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = ServerPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))

                var dropdownExpanded by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded = dropdownExpanded,
                    onExpandedChange = { dropdownExpanded = !dropdownExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedSubtype.displayName,
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ServerPrimary,
                            unfocusedBorderColor = ServerOutlineDark
                        )
                    )
                    ExposedDropdownMenu(
                        expanded = dropdownExpanded,
                        onDismissRequest = { dropdownExpanded = false }
                    ) {
                        ServerSubtype.entries.forEach { subtype ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(subtype.displayName, fontWeight = FontWeight.Bold)
                                        Text("Category: ${subtype.category.name} • Default Port: ${subtype.defaultPort}", fontSize = 10.sp, color = Color.Gray)
                                    }
                                },
                                onClick = {
                                    selectedSubtype = subtype
                                    dropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = serverName,
                    onValueChange = { serverName = it },
                    label = { Text("Server Instance Label") },
                    modifier = Modifier.fillMaxWidth().testTag("server_name_input"),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = portText,
                        onValueChange = { portText = it },
                        label = { Text("Port") },
                        modifier = Modifier.weight(1f).testTag("server_port_input"),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = memoryMbText,
                        onValueChange = { memoryMbText = it },
                        label = { Text("RAM (MB)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = worldName,
                    onValueChange = { worldName = it },
                    label = { Text("World / Database / Root Folder") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = motdText,
                    onValueChange = { motdText = it },
                    label = { Text("MOTD / Welcome Banner") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = requireAuth,
                        onCheckedChange = { requireAuth = it }
                    )
                    Text("Require User Authentication / Credentials", fontSize = 12.sp, color = Color.White)
                }

                if (requireAuth) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = usernameText,
                            onValueChange = { usernameText = it },
                            label = { Text("Username") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = passwordText,
                            onValueChange = { passwordText = it },
                            label = { Text("Password") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = autoRestart,
                        onCheckedChange = { autoRestart = it }
                    )
                    Text("Enable Auto-Restart on Crash / Stall", fontSize = 12.sp, color = Color.White)
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = customArgsText,
                    onValueChange = { customArgsText = it },
                    label = { Text("JVM / Custom Startup Flags") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val port = portText.toIntOrNull() ?: selectedSubtype.defaultPort
                    val ram = memoryMbText.toIntOrNull() ?: 1024
                    val maxConns = maxPlayersText.toIntOrNull() ?: 16

                    onCreate(
                        serverName,
                        selectedSubtype.category,
                        selectedSubtype,
                        port,
                        ram,
                        worldName,
                        motdText,
                        maxConns,
                        requireAuth,
                        usernameText,
                        passwordText,
                        autoRestart,
                        customArgsText
                    )
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = ServerPrimary),
                modifier = Modifier.testTag("submit_create_server_button")
            ) {
                Text("Deploy Host Server", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color.Gray)
            }
        },
        containerColor = ServerSurfaceDark
    )
}
