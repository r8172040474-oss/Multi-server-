package com.example.engine

import com.example.data.db.ServerDao
import com.example.data.db.ServerLogDao
import com.example.data.model.*
import kotlinx.coroutines.*
import java.util.concurrent.ConcurrentHashMap
import kotlin.random.Random

class ServerRuntimeSimulator(
    private val serverDao: ServerDao,
    private val serverLogDao: ServerLogDao,
    private val httpServerManager: EmbeddedHttpServerManager
) {

    private val activeServerJobs = ConcurrentHashMap<String, Job>()
    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())

    suspend fun startServer(server: ServerEntity) {
        if (activeServerJobs.containsKey(server.id)) return

        // Update state to STARTING
        serverDao.updateServerStatus(server.id, ServerStatus.STARTING, isRunning = true)
        log(server.id, server.name, "INFO", "Initializing ${server.subtype.displayName} on port ${server.port}...")
        log(server.id, server.name, "INFO", "Allocating RAM: ${server.maxMemoryMb}MB | Args: '${server.customArgs}'")

        if (server.subtype == ServerSubtype.HTTP_WEB_SERVER || server.subtype == ServerSubtype.REST_API_MOCK) {
            httpServerManager.startHttpServer(
                port = server.port,
                serverName = server.name,
                isRestMock = server.subtype == ServerSubtype.REST_API_MOCK
            ) { level, msg ->
                scope.launch { log(server.id, server.name, level, msg) }
            }
        }

        val job = scope.launch {
            delay(1500) // Startup boot sequence delay
            serverDao.updateServerStatus(server.id, ServerStatus.RUNNING, isRunning = true)
            log(server.id, server.name, "INFO", "Server successfully bound to port ${server.port}. Status: ONLINE [READY]")

            if (server.category == ServerCategory.GAME) {
                log(server.id, server.name, "INFO", "Loaded Realm/World '${server.worldOrDatabaseName}'. Max Players: ${server.maxPlayersOrConnections}")
                log(server.id, server.name, "INFO", "MOTD: \"${server.motd}\"")
            } else if (server.category == ServerCategory.DATA_STORAGE) {
                log(server.id, server.name, "INFO", "Storage mount path: /sdcard/PocketServerHost/${server.worldOrDatabaseName}/")
                if (server.requireAuth) {
                    log(server.id, server.name, "INFO", "User Authentication ENABLED. Primary admin user: '${server.authUsername}'")
                }
            }

            var uptime = 0L
            var rx = 1024L
            var tx = 2048L

            while (isActive) {
                delay(2000)
                uptime += 2

                // Simulate realistic resource metrics
                val baseCpu = when (server.category) {
                    ServerCategory.GAME -> Random.nextFloat() * 18f + 5f
                    ServerCategory.DATA_STORAGE -> Random.nextFloat() * 8f + 2f
                    ServerCategory.TEST_DEV -> Random.nextFloat() * 12f + 3f
                    ServerCategory.CUSTOM_PLUGIN -> Random.nextFloat() * 15f + 4f
                }
                val baseRam = (server.maxMemoryMb * (0.35f + Random.nextFloat() * 0.15f))
                val activeConns = if (Random.nextFloat() > 0.4f) Random.nextInt(1, server.maxPlayersOrConnections.coerceAtLeast(2)) else 0

                val deltaRx = (activeConns * Random.nextLong(200, 1500)) + 120
                val deltaTx = (activeConns * Random.nextLong(400, 3000)) + 240
                rx += deltaRx
                tx += deltaTx

                serverDao.updateServerMetrics(
                    id = server.id,
                    cpu = baseCpu,
                    ram = baseRam,
                    conns = activeConns,
                    uptime = uptime,
                    rx = deltaRx,
                    tx = deltaTx
                )

                // Periodic realistic stdout log events
                if (Random.nextFloat() < 0.25f) {
                    emitRandomEventLog(server, activeConns)
                }

                // Simulate rare crash condition to demonstrate auto-restart recovery!
                if (Random.nextFloat() < 0.005f && server.autoRestartOnCrash) {
                    log(server.id, server.name, "ERROR", "CRITICAL EXCEPTION: OutOfMemory or Thread stall detected!")
                    log(server.id, server.name, "WARN", "Triggering Crash Recovery & Auto-Restart mechanism...")
                    serverDao.updateServerStatus(server.id, ServerStatus.CRASHED, isRunning = true)
                    delay(3000)
                    log(server.id, server.name, "INFO", "Restarting ${server.name} service instance...")
                    uptime = 0L
                    serverDao.updateServerStatus(server.id, ServerStatus.RUNNING, isRunning = true)
                }
            }
        }

        activeServerJobs[server.id] = job
    }

    private suspend fun emitRandomEventLog(server: ServerEntity, conns: Int) {
        val sampleUsers = listOf("Alex", "Steve", "GamerPro99", "DevTester", "NodeClient", "PixelMaster")
        val user = sampleUsers.random()

        val logMessage = when (server.subtype) {
            ServerSubtype.MINECRAFT_JAVA, ServerSubtype.MINECRAFT_BEDROCK -> {
                listOf(
                    "$user joined the game [IP: 192.168.1.${Random.nextInt(10, 250)}]",
                    "Saving world chunk data to disk...",
                    "[$user] /time set day",
                    "Server tick speed stable at 20.0 TPS"
                ).random()
            }
            ServerSubtype.PALWORLD -> {
                listOf(
                    "Palworld Guild member '$user' connected.",
                    "Auto-saving base structures & Pal inventory state...",
                    "Palworld server loop tick rate: 60 FPS"
                ).random()
            }
            ServerSubtype.TERRARIA -> {
                listOf(
                    "Terraria Player '$user' joined the server.",
                    "Blood Moon event started in realm '${server.worldOrDatabaseName}'",
                    "World file saved successfully."
                ).random()
            }
            ServerSubtype.VALHEIM -> {
                listOf(
                    "Valheim Viking '$user' entered Viking Hall.",
                    "World backup generated at /backups/valheim_${System.currentTimeMillis()}.db"
                ).random()
            }
            ServerSubtype.ARK_SURVIVAL -> {
                listOf(
                    "Survivor '$user' spawned on ARK Island.",
                    "Saving tribe data & creature positions..."
                ).random()
            }
            ServerSubtype.FTP_STORAGE -> {
                listOf(
                    "FTP Session: User '$user' authenticated.",
                    "STOR /uploads/dataset_${Random.nextInt(100, 999)}.zip (2.4 MB) OK",
                    "PASV command success. Transferred 18 files."
                ).random()
            }
            ServerSubtype.SAMBA_NAS -> {
                listOf(
                    "SMB Connection from 192.168.1.${Random.nextInt(10, 200)} ($user)",
                    "Shared folder //POCKET-NAS/${server.worldOrDatabaseName} accessed."
                ).random()
            }
            ServerSubtype.DATABASE_ENGINE -> {
                listOf(
                    "Query executed: SELECT * FROM ${server.worldOrDatabaseName}.users WHERE active=1; [1.2ms]",
                    "New DB Connection pooled from 192.168.1.${Random.nextInt(10, 200)}",
                    "InnoDB: Buffer pool hit ratio: 98.4%"
                ).random()
            }
            ServerSubtype.CLOUD_BACKUP -> {
                listOf(
                    "Sync agent triggered differential backup.",
                    "3 files synchronized (Total 14.2 MB)."
                ).random()
            }
            ServerSubtype.NODEJS_RUNTIME -> {
                listOf(
                    "node index.js: App listening on port ${server.port}",
                    "GET /api/v1/status 200 OK - 1.4ms",
                    "V8 Engine Garbage Collection completed: 4.2MB freed"
                ).random()
            }
            ServerSubtype.PYTHON_HOST -> {
                listOf(
                    "python3 app.py: WSGI server started on port ${server.port}",
                    "INFO: werkzeug: 192.168.1.100 - \"GET / HTTP/1.1\" 200 -"
                ).random()
            }
            else -> {
                "Service background task heartbeat. Active connections: $conns"
            }
        }

        log(server.id, server.name, "INFO", logMessage)
    }

    suspend fun stopServer(serverId: String, serverName: String, port: Int) {
        val job = activeServerJobs[serverId]
        job?.cancel()
        activeServerJobs.remove(serverId)

        serverDao.updateServerStatus(serverId, ServerStatus.STOPPING, isRunning = false)
        log(serverId, serverName, "INFO", "Stopping $serverName daemon on port $port...")
        
        httpServerManager.stopServer(port)
        delay(800)

        serverDao.updateServerStatus(serverId, ServerStatus.STOPPED, isRunning = false)
        serverDao.updateServerMetrics(serverId, 0f, 0f, 0, 0, 0, 0)
        log(serverId, serverName, "INFO", "Server process terminated safely. Port $port released.")
    }

    suspend fun executeCommand(server: ServerEntity, commandStr: String) {
        val cmd = commandStr.trim()
        if (cmd.isEmpty()) return

        log(server.id, server.name, "COMMAND", "> $cmd")

        val response = when {
            cmd.equals("help", ignoreCase = true) -> {
                "Available commands: /status, /users, /reload, /save-all, /stop, /kick <user>, /clear"
            }
            cmd.equals("/status", ignoreCase = true) -> {
                "STATUS: ${server.status} | Uptime: ${server.uptimeSeconds}s | Connections: ${server.activeConnections} | CPU: ${String.format("%.1f", server.cpuPercent)}% | RAM: ${String.format("%.0f", server.memoryUsedMb)}MB"
            }
            cmd.equals("/save-all", ignoreCase = true) -> {
                "Saving world state '${server.worldOrDatabaseName}' to storage... [OK]"
            }
            cmd.equals("/reload", ignoreCase = true) -> {
                "Reloading configuration and auth settings... [Done]"
            }
            cmd.equals("/users", ignoreCase = true) -> {
                "Active users online (${server.activeConnections}): Steve, Alex, DevTester"
            }
            cmd.startsWith("/op ", ignoreCase = true) -> {
                val target = cmd.substring(4)
                "Granted Operator / Admin privilege to user '$target'."
            }
            cmd.startsWith("SELECT", ignoreCase = true) -> {
                "Query OK, 4 rows returned (0.002 sec)"
            }
            else -> {
                "Executed: '$cmd' -> Command processed with code 0."
            }
        }

        log(server.id, server.name, "INFO", response)
    }

    private suspend fun log(serverId: String, serverName: String, level: String, message: String) {
        serverLogDao.insertLog(
            ServerLogEntity(
                serverId = serverId,
                serverName = serverName,
                level = level,
                message = message
            )
        )
    }

    fun stopAll() {
        activeServerJobs.values.forEach { it.cancel() }
        activeServerJobs.clear()
        httpServerManager.stopAll()
    }
}
