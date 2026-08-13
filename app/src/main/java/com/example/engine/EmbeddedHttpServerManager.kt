package com.example.engine

import android.content.Context
import android.util.Log
import kotlinx.coroutines.*
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.PrintWriter
import java.net.ServerSocket
import java.net.Socket
import java.util.concurrent.ConcurrentHashMap

class EmbeddedHttpServerManager(private val context: Context) {

    private val activeServers = ConcurrentHashMap<Int, ServerSocket>()
    private val serverScopes = ConcurrentHashMap<Int, CoroutineScope>()

    fun startHttpServer(
        port: Int,
        serverName: String,
        isRestMock: Boolean = false,
        onLog: (String, String) -> Unit
    ) {
        if (activeServers.containsKey(port)) {
            onLog("WARN", "Port $port is already active.")
            return
        }

        val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        serverScopes[port] = scope

        scope.launch {
            try {
                val serverSocket = ServerSocket(port)
                activeServers[port] = serverSocket
                onLog("INFO", "[$serverName] Bound to 0.0.0.0:$port successfully.")
                onLog("INFO", "[$serverName] Listening for incoming HTTP connections...")

                while (isActive) {
                    val clientSocket = serverSocket.accept()
                    launch {
                        handleClientRequest(clientSocket, serverName, isRestMock, onLog)
                    }
                }
            } catch (e: Exception) {
                if (isActive) {
                    onLog("ERROR", "[$serverName] Server socket error on port $port: ${e.localizedMessage}")
                }
            }
        }
    }

    private fun handleClientRequest(
        socket: Socket,
        serverName: String,
        isRestMock: Boolean,
        onLog: (String, String) -> Unit
    ) {
        try {
            val reader = BufferedReader(InputStreamReader(socket.getInputStream()))
            val writer = PrintWriter(socket.getOutputStream(), true)

            val requestLine = reader.readLine() ?: return
            val clientIp = socket.inetAddress.hostAddress
            onLog("INFO", "[$serverName] Request: '$requestLine' from $clientIp")

            val parts = requestLine.split(" ")
            val method = if (parts.isNotEmpty()) parts[0] else "GET"
            val path = if (parts.size > 1) parts[1] else "/"

            if (isRestMock) {
                val jsonResponse = """
                    {
                      "status": "success",
                      "server": "$serverName",
                      "timestamp": ${System.currentTimeMillis()},
                      "endpoint": "$path",
                      "method": "$method",
                      "data": {
                        "message": "Pocket Server Host REST API Mock Endpoint",
                        "items": ["Item #1", "Item #2", "Item #3"]
                      }
                    }
                """.trimIndent()

                writer.println("HTTP/1.1 200 OK")
                writer.println("Content-Type: application/json; charset=utf-8")
                writer.println("Access-Control-Allow-Origin: *")
                writer.println("Content-Length: ${jsonResponse.toByteArray().size}")
                writer.println("Connection: close")
                writer.println()
                writer.println(jsonResponse)
            } else {
                val htmlResponse = """
                    <!DOCTYPE html>
                    <html>
                    <head>
                        <title>$serverName - Pocket Server Host</title>
                        <meta name="viewport" content="width=device-width, initial-scale=1.0">
                        <style>
                            body { font-family: -apple-system, BlinkMacSystemFont, sans-serif; background: #0f172a; color: #f8fafc; padding: 2rem; }
                            .card { background: #1e293b; border: 1px solid #334155; border-radius: 12px; padding: 24px; max-width: 600px; margin: 0 auto; box-shadow: 0 10px 25px rgba(0,0,0,0.5); }
                            h1 { color: #38bdf8; margin-top: 0; }
                            .badge { background: #10b981; color: #064e3b; padding: 4px 10px; border-radius: 20px; font-weight: bold; font-size: 0.85rem; }
                            pre { background: #020617; padding: 12px; border-radius: 8px; color: #a7f3d0; overflow-x: auto; }
                        </style>
                    </head>
                    <body>
                        <div class="card">
                            <h1>🚀 Pocket Server Host</h1>
                            <p><span class="badge">ONLINE</span> Server: <strong>$serverName</strong></p>
                            <p>This web page is being served live directly from an Android smartphone via <strong>Pocket Server Host Engine</strong>.</p>
                            <h3>Request Details</h3>
                            <pre>Method: $method&#10;Path: $path&#10;Client IP: $clientIp</pre>
                            <p style="color: #94a3b8; font-size: 0.9rem;">Status: 200 OK • Powered by Android Local Node</p>
                        </div>
                    </body>
                    </html>
                """.trimIndent()

                writer.println("HTTP/1.1 200 OK")
                writer.println("Content-Type: text/html; charset=utf-8")
                writer.println("Content-Length: ${htmlResponse.toByteArray().size}")
                writer.println("Connection: close")
                writer.println()
                writer.println(htmlResponse)
            }

            socket.close()
        } catch (e: Exception) {
            Log.e("HttpServer", "Client handling error", e)
        }
    }

    fun stopServer(port: Int) {
        try {
            serverScopes[port]?.cancel()
            serverScopes.remove(port)
            activeServers[port]?.close()
            activeServers.remove(port)
        } catch (e: Exception) {
            Log.e("HttpServer", "Error stopping server on port $port", e)
        }
    }

    fun stopAll() {
        activeServers.keys.toList().forEach { port ->
            stopServer(port)
        }
    }
}
