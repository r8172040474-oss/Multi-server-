package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ServerLogEntity
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TerminalView(
    logs: List<ServerLogEntity>,
    onSendCommand: (String) -> Unit,
    onClearLogs: () -> Unit,
    modifier: Modifier = Modifier
) {
    var commandText by remember { mutableStateOf("") }
    var filterText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val timeFormatter = remember { SimpleDateFormat("HH:mm:ss", Locale.US) }

    val filteredLogs = remember(logs, filterText) {
        if (filterText.isBlank()) logs
        else logs.filter { it.message.contains(filterText, ignoreCase = true) || it.level.contains(filterText, ignoreCase = true) }
    }

    LaunchedEffect(filteredLogs.size) {
        if (filteredLogs.isNotEmpty()) {
            listState.animateScrollToItem(0)
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(TerminalBackground)
            .border(1.dp, ServerOutlineDark, RoundedCornerShape(12.dp))
    ) {
        // Terminal Title Bar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .background(ServerSurfaceDark)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Icon(
                Icons.Default.Terminal,
                contentDescription = null,
                tint = TerminalGreen,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "SERVER CONSOLE & LOG TAIL",
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.weight(1f))

            IconButton(
                onClick = onClearLogs,
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    Icons.Default.DeleteSweep,
                    contentDescription = "Clear Logs",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        // Search Filter Bar
        OutlinedTextField(
            value = filterText,
            onValueChange = { filterText = it },
            placeholder = { Text("Filter logs...", fontSize = 11.sp, color = Color.Gray) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(14.dp)) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp)
                .height(42.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = TerminalBackground,
                unfocusedContainerColor = TerminalBackground,
                focusedBorderColor = ServerPrimary,
                unfocusedBorderColor = ServerOutlineDark,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            singleLine = true
        )

        // Terminal Log List
        LazyColumn(
            state = listState,
            reverseLayout = true,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 10.dp, vertical = 4.dp)
                .testTag("terminal_log_list")
        ) {
            items(filteredLogs) { log ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = "[${timeFormatter.format(Date(log.timestamp))}]",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.width(6.dp))

                    Text(
                        text = log.level,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = when (log.level) {
                            "ERROR" -> ServerErrorRed
                            "WARN" -> ServerWarningAmber
                            "COMMAND" -> TerminalCyan
                            else -> TerminalGreen
                        },
                        modifier = Modifier
                            .background(
                                when (log.level) {
                                    "ERROR" -> ServerErrorRed.copy(alpha = 0.2f)
                                    "WARN" -> ServerWarningAmber.copy(alpha = 0.2f)
                                    "COMMAND" -> TerminalCyan.copy(alpha = 0.2f)
                                    else -> TerminalGreen.copy(alpha = 0.15f)
                                },
                                shape = RoundedCornerShape(2.dp)
                            )
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    Text(
                        text = log.message,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = when (log.level) {
                            "COMMAND" -> TerminalCyan
                            "ERROR" -> Color(0xFFFCA5A5)
                            "WARN" -> Color(0xFFFDE68A)
                            else -> Color(0xFFE2E8F0)
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (filteredLogs.isEmpty()) {
                item {
                    Text(
                        text = "No server console logs to display.",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }

        // Command Prompt Input
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .background(ServerSurfaceDark)
                .padding(8.dp)
        ) {
            Text(
                text = ">",
                fontFamily = FontFamily.Monospace,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TerminalCyan,
                modifier = Modifier.padding(horizontal = 6.dp)
            )

            OutlinedTextField(
                value = commandText,
                onValueChange = { commandText = it },
                placeholder = { Text("Send CLI command (e.g. /status, /op)...", fontSize = 11.sp, color = Color.Gray) },
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .testTag("command_input_field"),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = {
                    if (commandText.isNotBlank()) {
                        onSendCommand(commandText)
                        commandText = ""
                    }
                }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = TerminalBackground,
                    unfocusedContainerColor = TerminalBackground,
                    focusedBorderColor = ServerPrimary,
                    unfocusedBorderColor = ServerOutlineDark,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.width(6.dp))

            IconButton(
                onClick = {
                    if (commandText.isNotBlank()) {
                        onSendCommand(commandText)
                        commandText = ""
                    }
                },
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(ServerPrimary)
                    .testTag("send_command_button")
            ) {
                Icon(
                    Icons.Default.Send,
                    contentDescription = "Send Command",
                    tint = Color.Black,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
