package com.example.data.repository

import android.content.Context
import com.example.data.db.AppDatabase
import com.example.data.model.*
import com.example.engine.EmbeddedHttpServerManager
import com.example.engine.ServerRuntimeSimulator
import com.example.service.ServerHostForegroundService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ServerRepository(private val context: Context) {

    private val db = AppDatabase.getDatabase(context)
    val serverDao = db.serverDao()
    val serverLogDao = db.serverLogDao()

    val httpServerManager = EmbeddedHttpServerManager(context)
    val simulator = ServerRuntimeSimulator(serverDao, serverLogDao, httpServerManager)

    val allServers: Flow<List<ServerEntity>> = serverDao.getAllServers()
    val allLogs: Flow<List<ServerLogEntity>> = serverLogDao.getAllLogs(500)

    init {
        CoroutineScope(Dispatchers.IO).launch {
            seedDefaultServersIfEmpty()
        }
    }

    private suspend fun seedDefaultServersIfEmpty() {
        val currentServers = serverDao.getAllServers().first()
        if (currentServers.isEmpty()) {
            val defaults = listOf(
                ServerEntity(
                    id = "default_mc_java",
                    name = "Minecraft Java Server",
                    category = ServerCategory.GAME,
                    subtype = ServerSubtype.MINECRAFT_JAVA,
                    port = 25565,
                    maxMemoryMb = 2048,
                    worldOrDatabaseName = "pocket_craft_world",
                    motd = "Welcome to Pocket Minecraft Server!",
                    maxPlayersOrConnections = 20,
                    customArgs = "-Xms1024M -Xmx2048M -XX:+UseG1GC"
                ),
                ServerEntity(
                    id = "default_palworld",
                    name = "Palworld Co-Op Host",
                    category = ServerCategory.GAME,
                    subtype = ServerSubtype.PALWORLD,
                    port = 8211,
                    maxMemoryMb = 3072,
                    worldOrDatabaseName = "pal_island_01",
                    motd = "Pocket Palworld Server - Guild Realm",
                    maxPlayersOrConnections = 8,
                    customArgs = "-useperfthreads -NoAsyncLoading"
                ),
                ServerEntity(
                    id = "default_terraria",
                    name = "Terraria World Host",
                    category = ServerCategory.GAME,
                    subtype = ServerSubtype.TERRARIA,
                    port = 7777,
                    maxMemoryMb = 1024,
                    worldOrDatabaseName = "crimson_depths",
                    motd = "Terraria Expert Mode World",
                    maxPlayersOrConnections = 12
                ),
                ServerEntity(
                    id = "default_ftp_nas",
                    name = "Local FTP & File Server",
                    category = ServerCategory.DATA_STORAGE,
                    subtype = ServerSubtype.FTP_STORAGE,
                    port = 2121,
                    maxMemoryMb = 512,
                    requireAuth = true,
                    authUsername = "admin",
                    authPasswordHash = "pocket123",
                    worldOrDatabaseName = "shared_files"
                ),
                ServerEntity(
                    id = "default_mysql_db",
                    name = "MySQL / SQLite Database",
                    category = ServerCategory.DATA_STORAGE,
                    subtype = ServerSubtype.DATABASE_ENGINE,
                    port = 3306,
                    maxMemoryMb = 768,
                    requireAuth = true,
                    authUsername = "db_root",
                    authPasswordHash = "rootpass",
                    worldOrDatabaseName = "app_production_db"
                ),
                ServerEntity(
                    id = "default_web_server",
                    name = "Local Web Host (HTTP)",
                    category = ServerCategory.TEST_DEV,
                    subtype = ServerSubtype.HTTP_WEB_SERVER,
                    port = 8000,
                    maxMemoryMb = 256,
                    worldOrDatabaseName = "public_html",
                    motd = "Local Web Server Powered by Android"
                ),
                ServerEntity(
                    id = "default_rest_mock",
                    name = "REST API Mock Server",
                    category = ServerCategory.TEST_DEV,
                    subtype = ServerSubtype.REST_API_MOCK,
                    port = 8081,
                    maxMemoryMb = 256,
                    worldOrDatabaseName = "mock_v1_api"
                ),
                ServerEntity(
                    id = "default_node_runtime",
                    name = "Node.js App Environment",
                    category = ServerCategory.TEST_DEV,
                    subtype = ServerSubtype.NODEJS_RUNTIME,
                    port = 3000,
                    maxMemoryMb = 512,
                    worldOrDatabaseName = "app_index.js"
                )
            )

            defaults.forEach { serverDao.insertServer(it) }
        }
    }

    suspend fun startServer(server: ServerEntity) {
        simulator.startServer(server)
        updateForegroundServiceState()
    }

    suspend fun stopServer(server: ServerEntity) {
        simulator.stopServer(server.id, server.name, server.port)
        updateForegroundServiceState()
    }

    suspend fun startAllServers() {
        val servers = serverDao.getAllServers().first()
        servers.filter { !it.isRunning }.forEach { server ->
            simulator.startServer(server)
        }
        updateForegroundServiceState()
    }

    suspend fun stopAllServers() {
        val servers = serverDao.getRunningServers()
        servers.forEach { server ->
            simulator.stopServer(server.id, server.name, server.port)
        }
        updateForegroundServiceState()
    }

    suspend fun addServer(server: ServerEntity) {
        serverDao.insertServer(server)
    }

    suspend fun updateServer(server: ServerEntity) {
        serverDao.updateServer(server)
    }

    suspend fun deleteServer(server: ServerEntity) {
        if (server.isRunning) {
            stopServer(server)
        }
        serverDao.deleteServerById(server.id)
        serverLogDao.clearLogsForServer(server.id)
    }

    suspend fun sendCommand(server: ServerEntity, cmd: String) {
        simulator.executeCommand(server, cmd)
    }

    suspend fun clearLogs(serverId: String? = null) {
        if (serverId != null) {
            serverLogDao.clearLogsForServer(serverId)
        } else {
            serverLogDao.clearAllLogs()
        }
    }

    private suspend fun updateForegroundServiceState() {
        val running = serverDao.getRunningServers()
        if (running.isNotEmpty()) {
            ServerHostForegroundService.startService(context, running.size)
        } else {
            ServerHostForegroundService.stopService(context)
        }
    }

    fun getLogsForServer(serverId: String): Flow<List<ServerLogEntity>> {
        return serverLogDao.getLogsForServer(serverId)
    }
}
