package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.ui.viewmodel.ServerViewModel

@Composable
fun NetworkRemoteScreen(
    viewModel: ServerViewModel,
    modifier: Modifier = Modifier
) {
    val localIp by viewModel.localIp.collectAsState()
    val networkType by viewModel.networkType.collectAsState()
    val authToken by viewModel.remoteAuthToken.collectAsState()
    val servers by viewModel.allServers.collectAsState()
    val clipboardManager = LocalClipboardManager.current

    var snackbarMessage by remember { mutableStateOf<String?>(null) }
    var ddnsDomain by remember { mutableStateOf("my-pocket-node.ddns.net") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ServerBackgroundDark)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "REMOTE ACCESS & NETWORK TOOLS",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = ServerPrimary
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Web Panel Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = ServerSurfaceDark)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Language, contentDescription = null, tint = ServerPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Local Network Web Panel", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Access the server dashboard & HTTP endpoints live from any PC or browser connected to your Wi-Fi network:",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(10.dp))

                val webUrl = "http://$localIp:8000"
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(TerminalBackground)
                        .padding(10.dp)
                ) {
                    Text(
                        text = webUrl,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp,
                        color = TerminalGreen,
                        modifier = Modifier.weight(1f)
                    )

                    IconButton(
                        onClick = {
                            clipboardManager.setText(AnnotatedString(webUrl))
                            snackbarMessage = "Copied $webUrl to clipboard!"
                        },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = ServerPrimary)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Companion Auth Key Generator
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = ServerSurfaceDark)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.VpnKey, contentDescription = null, tint = ServerAccentGreen)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Companion Remote Pairing Key", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Use this 8-character pairing token to connect companion apps or remote CLI tools securely:",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(ServerSurfaceVariantDark)
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = authToken,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = ServerAccentGreen
                        )
                    }

                    OutlinedButton(
                        onClick = { viewModel.generateNewAuthToken() }
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Regenerate")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // DDNS Proxy & Remote Domain Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = ServerSurfaceDark)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Cloud, contentDescription = null, tint = ServerSecondary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Dynamic DNS (DDNS) & WAN Mapping", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Configure a dynamic domain name for hosting servers over mobile data (5G/LTE) or external WAN connections:",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = ddnsDomain,
                    onValueChange = { ddnsDomain = it },
                    label = { Text("DDNS Hostname / Domain") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ServerPrimary,
                        unfocusedBorderColor = ServerOutlineDark
                    ),
                    singleLine = true
                )
            }
        }

        snackbarMessage?.let { msg ->
            Spacer(modifier = Modifier.height(12.dp))
            Snackbar(
                action = { TextButton(onClick = { snackbarMessage = null }) { Text("Dismiss") } },
                containerColor = ServerSurfaceVariantDark
            ) {
                Text(msg, color = Color.White)
            }
        }
    }
}
