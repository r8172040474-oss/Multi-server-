package com.example.data.db

import androidx.room.*
import com.example.data.model.ServerEntity
import com.example.data.model.ServerStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface ServerDao {
    @Query("SELECT * FROM servers ORDER BY createdTimestamp ASC")
    fun getAllServers(): Flow<List<ServerEntity>>

    @Query("SELECT * FROM servers WHERE id = :id")
    fun getServerByIdFlow(id: String): Flow<ServerEntity?>

    @Query("SELECT * FROM servers WHERE id = :id")
    suspend fun getServerById(id: String): ServerEntity?

    @Query("SELECT * FROM servers WHERE isRunning = 1")
    suspend fun getRunningServers(): List<ServerEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertServer(server: ServerEntity)

    @Update
    suspend fun updateServer(server: ServerEntity)

    @Query("UPDATE servers SET status = :status, isRunning = :isRunning WHERE id = :id")
    suspend fun updateServerStatus(id: String, status: ServerStatus, isRunning: Boolean)

    @Query("UPDATE servers SET cpuPercent = :cpu, memoryUsedMb = :ram, activeConnections = :conns, uptimeSeconds = :uptime, bytesReceived = bytesReceived + :rx, bytesSent = bytesSent + :tx WHERE id = :id")
    suspend fun updateServerMetrics(id: String, cpu: Float, ram: Float, conns: Int, uptime: Long, rx: Long, tx: Long)

    @Query("DELETE FROM servers WHERE id = :id")
    suspend fun deleteServerById(id: String)
}
