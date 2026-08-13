package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.*
import com.example.data.repository.ServerRepository
import com.example.engine.NetworkUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.random.Random

class ServerViewModel(application: Application) : AndroidViewModel(application) {

    val repository = ServerRepository(application)

    val allServers: StateFlow<List<ServerEntity>> = repository.allServers
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allLogs: StateFlow<List<ServerLogEntity>> = repository.allLogs
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _selectedCategory = MutableStateFlow<ServerCategory?>(null)
    val selectedCategory: StateFlow<ServerCategory?> = _selectedCategory.asStateFlow()

    private val _localIp = MutableStateFlow("127.0.0.1")
    val localIp: StateFlow<String> = _localIp.asStateFlow()

    private val _networkType = MutableStateFlow("Wi-Fi")
    val networkType: StateFlow<String> = _networkType.asStateFlow()

    private val _batteryTempC = MutableStateFlow(32.4f)
    val batteryTempC: StateFlow<Float> = _batteryTempC.asStateFlow()

    private val _totalCpuUsage = MutableStateFlow(12.5f)
    val totalCpuUsage: StateFlow<Float> = _totalCpuUsage.asStateFlow()

    private val _totalRamUsedMb = MutableStateFlow(1420f)
    val totalRamUsedMb: StateFlow<Float> = _totalRamUsedMb.asStateFlow()

    private val _maxRamAvailableMb = MutableStateFlow(8192f)
    val maxRamAvailableMb: StateFlow<Float> = _maxRamAvailableMb.asStateFlow()

    private val _storageFreeGb = MutableStateFlow(42.8f)
    val storageFreeGb: StateFlow<Float> = _storageFreeGb.asStateFlow()

    private val _remoteAuthToken = MutableStateFlow(NetworkUtils.generateAuthToken())
    val remoteAuthToken: StateFlow<String> = _remoteAuthToken.asStateFlow()

    private val _isServiceEnabled = MutableStateFlow(true)
    val isServiceEnabled: StateFlow<Boolean> = _isServiceEnabled.asStateFlow()

    private val _selectedServerId = MutableStateFlow<String?>(null)
    val selectedServerId: StateFlow<String?> = _selectedServerId.asStateFlow()

    val selectedServer: StateFlow<ServerEntity?> = combine(allServers, _selectedServerId) { servers, id ->
        servers.find { it.id == id } ?: servers.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val selectedServerLogs: StateFlow<List<ServerLogEntity>> = _selectedServerId.flatMapLatest { id ->
        if (id != null) {
            repository.getLogsForServer(id)
        } else {
            repository.allLogs
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        refreshNetworkInfo()
        startSystemTelemetryLoop()
    }

    fun refreshNetworkInfo() {
        val app = getApplication<Application>()
        _localIp.value = NetworkUtils.getLocalIpAddress(app)
        _networkType.value = NetworkUtils.getNetworkType(app)
    }

    private fun startSystemTelemetryLoop() {
        viewModelScope.launch(Dispatchers.Default) {
            while (true) {
                delay(2000)
                val activeServers = allServers.value.filter { it.isRunning }
                val runningCount = activeServers.size

                val baseCpu = if (runningCount > 0) 8f + (runningCount * 6f) + Random.nextFloat() * 4f else 3f + Random.nextFloat() * 2f
                val activeRamMb = activeServers.sumOf { it.memoryUsedMb.toDouble() }.toFloat()
                val systemBaseRam = 1200f
                
                _totalCpuUsage.value = baseCpu.coerceIn(1f, 98f)
                _totalRamUsedMb.value = (systemBaseRam + activeRamMb).coerceIn(1200f, 8000f)

                // Battery temperature simulation
                val targetTemp = 30.0f + (runningCount * 2.5f) + (baseCpu * 0.08f)
                _batteryTempC.value = (_batteryTempC.value * 0.9f) + (targetTemp * 0.1f)
            }
        }
    }

    fun selectCategory(category: ServerCategory?) {
        _selectedCategory.value = category
    }

    fun selectServer(serverId: String?) {
        _selectedServerId.value = serverId
    }

    fun toggleServer(server: ServerEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            if (server.isRunning) {
                repository.stopServer(server)
            } else {
                repository.startServer(server)
            }
        }
    }

    fun startAll() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.startAllServers()
        }
    }

    fun stopAll() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.stopAllServers()
        }
    }

    fun createServer(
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
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val newServer = ServerEntity(
                name = name.ifBlank { subtype.displayName },
                category = category,
                subtype = subtype,
                port = port,
                maxMemoryMb = maxMemoryMb,
                worldOrDatabaseName = worldOrDbName.ifBlank { "default_realm" },
                motd = motd.ifBlank { "Pocket Server Host - $name" },
                maxPlayersOrConnections = maxPlayersOrConns,
                requireAuth = requireAuth,
                authUsername = username.ifBlank { "admin" },
                authPasswordHash = pass.ifBlank { "pass123" },
                autoRestartOnCrash = autoRestart,
                customArgs = customArgs
            )
            repository.addServer(newServer)
        }
    }

    fun updateServer(server: ServerEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateServer(server)
        }
    }

    fun deleteServer(server: ServerEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteServer(server)
        }
    }

    fun sendCommand(server: ServerEntity, cmd: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.sendCommand(server, cmd)
        }
    }

    fun clearLogs(serverId: String? = null) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.clearLogs(serverId)
        }
    }

    fun generateNewAuthToken() {
        _remoteAuthToken.value = NetworkUtils.generateAuthToken()
    }

    fun toggleBackgroundService(enabled: Boolean) {
        _isServiceEnabled.value = enabled
    }
}
