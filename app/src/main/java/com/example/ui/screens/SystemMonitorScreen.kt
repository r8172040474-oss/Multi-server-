package com.example.ui.screens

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.MetricGaugeCard
import com.example.ui.theme.*
import com.example.ui.viewmodel.ServerViewModel

@Composable
fun SystemMonitorScreen(
    viewModel: ServerViewModel,
    modifier: Modifier = Modifier
) {
    val totalCpu by viewModel.totalCpuUsage.collectAsState()
    val totalRamUsed by viewModel.totalRamUsedMb.collectAsState()
    val maxRam by viewModel.maxRamAvailableMb.collectAsState()
    val batteryTemp by viewModel.batteryTempC.collectAsState()
    val storageFreeGb by viewModel.storageFreeGb.collectAsState()
    val isServiceEnabled by viewModel.isServiceEnabled.collectAsState()

    var tempLimitC by remember { mutableFloatStateOf(45f) }
    var autoRecoveryEnabled by remember { mutableStateOf(true) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ServerBackgroundDark)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "HARDWARE METRICS & BACKGROUND DAEMON",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = ServerPrimary
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Hardware Gauges Grid
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricGaugeCard(
                title = "SYSTEM CPU UTILIZATION",
                value = "${String.format("%.1f", totalCpu)}%",
                subValue = "All Cores Active",
                progress = totalCpu / 100f,
                icon = Icons.Default.Memory,
                iconTint = ServerPrimary,
                modifier = Modifier.fillMaxWidth()
            )

            MetricGaugeCard(
                title = "RAM MEMORY ALLOCATION",
                value = "${totalRamUsed.toInt()} MB Used",
                subValue = "System Free: ${(maxRam - totalRamUsed).toInt()} MB",
                progress = totalRamUsed / maxRam,
                icon = Icons.Default.SdStorage,
                iconTint = ServerSecondary,
                modifier = Modifier.fillMaxWidth()
            )

            MetricGaugeCard(
                title = "BATTERY TEMPERATURE",
                value = "${String.format("%.1f", batteryTemp)}°C",
                subValue = if (batteryTemp > tempLimitC) "OVERHEAT THROTTLE ACTIVE" else "Thermal State Normal",
                progress = batteryTemp / 50f,
                icon = Icons.Default.Thermostat,
                iconTint = if (batteryTemp > tempLimitC) ServerWarningAmber else ServerAccentGreen,
                modifier = Modifier.fillMaxWidth()
            )

            MetricGaugeCard(
                title = "INTERNAL STORAGE SPACE",
                value = "$storageFreeGb GB Free",
                subValue = "Storage Mount: /sdcard/PocketServerHost",
                progress = 0.65f,
                icon = Icons.Default.Folder,
                iconTint = ServerAccentGreen,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Foreground Daemon Settings Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = ServerSurfaceDark)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Persistent Background Daemon", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White)
                        Text(
                            "Keep CPU WakeLock active and display background status notification so servers remain online when phone screen is locked.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = isServiceEnabled,
                        onCheckedChange = { viewModel.toggleBackgroundService(it) },
                        colors = SwitchDefaults.colors(checkedThumbColor = ServerAccentGreen)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = ServerOutlineDark)
                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Auto-Restart on Crash / Stall", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White)
                        Text(
                            "Automatically reboot game servers or DB daemons if a crash or unhandled exception occurs.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = autoRecoveryEnabled,
                        onCheckedChange = { autoRecoveryEnabled = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = ServerAccentGreen)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = ServerOutlineDark)
                Spacer(modifier = Modifier.height(14.dp))

                // Thermal Protection Threshold Slider
                Text("Thermal Overheat Throttle Limit (${tempLimitC.toInt()}°C)", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
                Text(
                    "Automatically pause non-essential game ticks if battery temperature exceeds this safety limit.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Slider(
                    value = tempLimitC,
                    onValueChange = { tempLimitC = it },
                    valueRange = 38f..50f,
                    steps = 12,
                    colors = SliderDefaults.colors(thumbColor = ServerPrimary, activeTrackColor = ServerPrimary)
                )
            }
        }
    }
}
