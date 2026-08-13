package com.example.data.db

import androidx.room.*
import com.example.data.model.ServerLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ServerLogDao {
    @Query("SELECT * FROM server_logs WHERE serverId = :serverId ORDER BY timestamp DESC LIMIT :limit")
    fun getLogsForServer(serverId: String, limit: Int = 300): Flow<List<ServerLogEntity>>

    @Query("SELECT * FROM server_logs ORDER BY timestamp DESC LIMIT :limit")
    fun getAllLogs(limit: Int = 500): Flow<List<ServerLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: ServerLogEntity)

    @Query("DELETE FROM server_logs WHERE serverId = :serverId")
    suspend fun clearLogsForServer(serverId: String)

    @Query("DELETE FROM server_logs")
    suspend fun clearAllLogs()
}
