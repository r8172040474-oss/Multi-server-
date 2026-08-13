package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@Composable
fun PortForwardingDialog(
    serverName: String,
    port: Int,
    localIp: String,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp)),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Router,
                    contentDescription = null,
                    tint = ServerPrimary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Port Forwarding Assistant",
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
                    .padding(vertical = 4.dp)
            ) {
                Text(
                    text = "Allowing external network & WAN access for '$serverName'",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Network Status Box
                Card(
                    colors = CardDefaults.cardColors(containerColor = ServerSurfaceVariantDark),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Target Host IP:", fontSize = 12.sp, color = Color.Gray)
                            Text(localIp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = ServerPrimary)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Target Server Port:", fontSize = 12.sp, color = Color.Gray)
                            Text("$port (TCP/UDP)", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = ServerAccentGreen)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("UPnP Router Status:", fontSize = 12.sp, color = Color.Gray)
                            Text("UPnP Auto-Mapped ✓", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ServerAccentGreen)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "ROUTER PORT FORWARDING STEPS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = ServerPrimary
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text("1. Open your Wi-Fi router admin page (e.g. http://192.168.1.1).", fontSize = 12.sp, color = Color.White)
                Text("2. Navigate to 'Port Forwarding' or 'Virtual Server' section.", fontSize = 12.sp, color = Color.White)
                Text("3. Create a rule mapping External Port $port to Internal IP $localIp:$port.", fontSize = 12.sp, color = Color.White)
                Text("4. Set Protocol to 'TCP/UDP' and save settings.", fontSize = 12.sp, color = Color.White)

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "QUICK PORT COMMAND FOR DDNS / SSH TUNNEL",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = ServerPrimary
                )

                Spacer(modifier = Modifier.height(4.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(TerminalBackground)
                        .padding(10.dp)
                ) {
                    Text(
                        text = "ssh -N -R $port:localhost:$port user@your-ddns-proxy.net",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = TerminalGreen
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = ServerPrimary)
            ) {
                Text("Got It", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        },
        containerColor = ServerSurfaceDark
    )
}
