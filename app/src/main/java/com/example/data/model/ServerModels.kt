package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

enum class ServerCategory {
    GAME,
    DATA_STORAGE,
    TEST_DEV,
    CUSTOM_PLUGIN
}

enum class ServerSubtype(val displayName: String, val defaultPort: Int, val category: ServerCategory) {
    MINECRAFT_JAVA("Minecraft (Java Edition)", 25565, ServerCategory.GAME),
    MINECRAFT_BEDROCK("Minecraft (Bedrock Edition)", 19132, ServerCategory.GAME),
    PALWORLD("Palworld Server", 8211, ServerCategory.GAME),
    TERRARIA("Terraria Server", 7777, ServerCategory.GAME),
    VALHEIM("Valheim Server", 2456, ServerCategory.GAME),
    ARK_SURVIVAL("ARK: Survival Evolved", 7778, ServerCategory.GAME),
    
    FTP_STORAGE("File Storage (FTP/SFTP)", 2121, ServerCategory.DATA_STORAGE),
    SAMBA_NAS("Local Network Storage (NAS/SMB)", 4455, ServerCategory.DATA_STORAGE),
    DATABASE_ENGINE("Database (MySQL/SQLite)", 3306, ServerCategory.DATA_STORAGE),
    CLOUD_BACKUP("Cloud Sync & Backup", 8080, ServerCategory.DATA_STORAGE),
    
    HTTP_WEB_SERVER("Local Web Server (HTTP/HTTPS)", 8000, ServerCategory.TEST_DEV),
    NODEJS_RUNTIME("Node.js Runtime Environment", 3000, ServerCategory.TEST_DEV),
    PYTHON_HOST("Python Test Runner Host", 5000, ServerCategory.TEST_DEV),
    REST_API_MOCK("REST API Mock Server", 8081, ServerCategory.TEST_DEV),
    
    CUSTOM_PLUGIN("Custom Server Plugin", 9000, ServerCategory.CUSTOM_PLUGIN)
}

enum class ServerStatus {
    STOPPED,
    STARTING,
    RUNNING,
    CRASHED,
    STOPPING
}

@Entity(tableName = "servers")
data class ServerEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val category: ServerCategory,
    val subtype: ServerSubtype,
    val port: Int,
    val isRunning: Boolean = false,
    val status: ServerStatus = ServerStatus.STOPPED,
    val maxMemoryMb: Int = 1024,
    val autoRestartOnCrash: Boolean = true,
    val requireAuth: Boolean = false,
    val authUsername: String = "admin",
    val authPasswordHash: String = "pass123",
    val motd: String = "Welcome to Pocket Server Host!",
    val worldOrDatabaseName: String = "default_realm",
    val maxPlayersOrConnections: Int = 10,
    val customArgs: String = "--Xmx1024M --nogui",
    val createdTimestamp: Long = System.currentTimeMillis(),
    val uptimeSeconds: Long = 0L,
    val activeConnections: Int = 0,
    val cpuPercent: Float = 0f,
    val memoryUsedMb: Float = 0f,
    val bytesReceived: Long = 0L,
    val bytesSent: Long = 0L
)

@Entity(tableName = "server_logs")
data class ServerLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val serverId: String,
    val serverName: String,
    val timestamp: Long = System.currentTimeMillis(),
    val level: String = "INFO", // INFO, WARN, ERROR, COMMAND
    val message: String
)

data class UserAccount(
    val username: String,
    val role: String, // Admin, User, ReadOnly
    val isEnabled: Boolean = true
)
