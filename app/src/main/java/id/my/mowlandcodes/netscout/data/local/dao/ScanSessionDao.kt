package id.my.mowlandcodes.netscout.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import id.my.mowlandcodes.netscout.data.local.entity.CveFindingEntity
import id.my.mowlandcodes.netscout.data.local.entity.HostResultEntity
import id.my.mowlandcodes.netscout.data.local.entity.PortResultEntity
import id.my.mowlandcodes.netscout.data.local.entity.ScanSessionEntity
import id.my.mowlandcodes.netscout.data.local.model.ScanSessionWithDetails
import kotlinx.coroutines.flow.Flow

@Dao
interface ScanSessionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertSession(session: ScanSessionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertHosts(hosts: List<HostResultEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertPorts(ports: List<PortResultEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertCves(cves: List<CveFindingEntity>)

    @Transaction
    @Query("SELECT * FROM scan_sessions ORDER BY timestamp DESC")
    fun getAllSessionsWithDetails(): Flow<List<ScanSessionWithDetails>>

    @Transaction
    @Query("SELECT * FROM scan_sessions WHERE id = :sessionId LIMIT 1")
    fun getSessionWithDetailsById(sessionId: Long): ScanSessionWithDetails?

    @Delete
    fun deleteSession(session: ScanSessionEntity)

    @Query("DELETE FROM scan_sessions WHERE id = :sessionId")
    fun deleteSessionById(sessionId: Long)
}
