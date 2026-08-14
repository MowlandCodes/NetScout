package id.my.mowlandcodes.netscout.data.repository

import id.my.mowlandcodes.netscout.data.local.dao.AuditNoteDao
import id.my.mowlandcodes.netscout.data.local.dao.ScanSessionDao
import id.my.mowlandcodes.netscout.data.local.entity.AuditNoteEntity
import id.my.mowlandcodes.netscout.data.local.entity.CveFindingEntity
import id.my.mowlandcodes.netscout.data.local.entity.HostResultEntity
import id.my.mowlandcodes.netscout.data.local.entity.PortResultEntity
import id.my.mowlandcodes.netscout.data.local.entity.ScanSessionEntity
import id.my.mowlandcodes.netscout.data.local.model.ScanSessionWithDetails
import id.my.mowlandcodes.netscout.data.model.CveItem
import id.my.mowlandcodes.netscout.data.scanner.DiscoveredHost
import id.my.mowlandcodes.netscout.data.scanner.PortResult
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class AuditRepository(
    private val scanSessionDao: ScanSessionDao,
    private val auditNoteDao: AuditNoteDao,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) {

    fun getAllSessionsWithDetails(): Flow<List<ScanSessionWithDetails>> {
        return scanSessionDao.getAllSessionsWithDetails()
    }

    suspend fun getSessionById(sessionId: Long): ScanSessionWithDetails? = withContext(ioDispatcher) {
        scanSessionDao.getSessionWithDetailsById(sessionId)
    }

    suspend fun saveSubnetScanSession(
        targetSubnet: String,
        discoveredHosts: List<DiscoveredHost>
    ): Long = withContext(ioDispatcher) {
        val session = ScanSessionEntity(
            target = targetSubnet,
            type = "SUBNET"
        )
        val sessionId = scanSessionDao.insertSession(session)

        val hostEntities = discoveredHosts.map { host ->
            HostResultEntity(
                sessionId = sessionId,
                ipAddress = host.ipAddress,
                macAddress = host.macAddress,
                hostname = host.hostname,
                isAlive = true
            )
        }
        if (hostEntities.isNotEmpty()) {
            scanSessionDao.insertHosts(hostEntities)
        }
        sessionId
    }

    suspend fun savePortScanSession(
        targetIp: String,
        portResults: List<PortResult>
    ): Long = withContext(ioDispatcher) {
        val session = ScanSessionEntity(
            target = targetIp,
            type = "PORT"
        )
        val sessionId = scanSessionDao.insertSession(session)

        val portEntities = portResults.map { result ->
            PortResultEntity(
                sessionId = sessionId,
                port = result.port,
                serviceName = result.serviceName,
                status = result.status.name,
                responseTimeMs = result.responseTimeMs
            )
        }
        if (portEntities.isNotEmpty()) {
            scanSessionDao.insertPorts(portEntities)
        }
        sessionId
    }

    suspend fun saveCveFindings(
        sessionId: Long,
        cveItems: List<CveItem>
    ) = withContext(ioDispatcher) {
        val cveEntities = cveItems.map { cve ->
            CveFindingEntity(
                sessionId = sessionId,
                cveId = cve.id,
                description = cve.description,
                severity = cve.severity,
                cvssScore = cve.cvssScore,
                sourceUrl = cve.sourceUrl
            )
        }
        if (cveEntities.isNotEmpty()) {
            scanSessionDao.insertCves(cveEntities)
        }
    }

    suspend fun deleteSession(sessionId: Long) = withContext(ioDispatcher) {
        scanSessionDao.deleteSessionById(sessionId)
    }

    suspend fun addNote(sessionId: Long, noteText: String): Long = withContext(ioDispatcher) {
        val noteEntity = AuditNoteEntity(
            sessionId = sessionId,
            note = noteText
        )
        auditNoteDao.insertNote(noteEntity)
    }

    suspend fun updateNote(noteId: Long, sessionId: Long, newText: String) = withContext(ioDispatcher) {
        val noteEntity = AuditNoteEntity(
            id = noteId,
            sessionId = sessionId,
            note = newText,
            updatedAt = System.currentTimeMillis()
        )
        auditNoteDao.updateNote(noteEntity)
    }

    suspend fun deleteNote(noteId: Long) = withContext(ioDispatcher) {
        auditNoteDao.deleteNoteById(noteId)
    }

    fun getNotesForSession(sessionId: Long): Flow<List<AuditNoteEntity>> {
        return auditNoteDao.getNotesForSession(sessionId)
    }
}
