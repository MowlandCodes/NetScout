package id.my.mowlandcodes.netscout

import id.my.mowlandcodes.netscout.data.local.dao.AuditNoteDao
import id.my.mowlandcodes.netscout.data.local.dao.ScanSessionDao
import id.my.mowlandcodes.netscout.data.local.entity.AuditNoteEntity
import id.my.mowlandcodes.netscout.data.local.entity.ScanSessionEntity
import id.my.mowlandcodes.netscout.data.repository.AuditRepository
import id.my.mowlandcodes.netscout.data.scanner.DiscoveredHost
import id.my.mowlandcodes.netscout.data.scanner.PortResult
import id.my.mowlandcodes.netscout.data.scanner.PortStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class AuditRepositoryTest {

    private lateinit var mockScanSessionDao: ScanSessionDao
    private lateinit var mockAuditNoteDao: AuditNoteDao
    private lateinit var repository: AuditRepository

    @Before
    fun setUp() {
        mockScanSessionDao = mock()
        mockAuditNoteDao = mock()
        repository = AuditRepository(
            scanSessionDao = mockScanSessionDao,
            auditNoteDao = mockAuditNoteDao,
            ioDispatcher = Dispatchers.Unconfined
        )
    }

    @Test
    fun saveSubnetScanSession_insertsSessionAndHosts() {
        runBlocking {
            whenever(mockScanSessionDao.insertSession(any())).thenReturn(10L)

            val hosts = listOf(
                DiscoveredHost("192.168.1.1"),
                DiscoveredHost("192.168.1.2")
            )

            val id = repository.saveSubnetScanSession("192.168.1.0/24", hosts)

            assertEquals(10L, id)
            val sessionCaptor = argumentCaptor<ScanSessionEntity>()
            verify(mockScanSessionDao).insertSession(sessionCaptor.capture())
            assertEquals("192.168.1.0/24", sessionCaptor.firstValue.target)
            assertEquals("SUBNET", sessionCaptor.firstValue.type)
            verify(mockScanSessionDao).insertHosts(any())
        }
    }

    @Test
    fun savePortScanSession_insertsSessionAndPorts() {
        runBlocking {
            whenever(mockScanSessionDao.insertSession(any())).thenReturn(20L)

            val ports = listOf(
                PortResult(80, "HTTP", PortStatus.OPEN, 10L),
                PortResult(443, "HTTPS", PortStatus.CLOSED, 15L)
            )

            val id = repository.savePortScanSession("192.168.1.50", ports)

            assertEquals(20L, id)
            val sessionCaptor = argumentCaptor<ScanSessionEntity>()
            verify(mockScanSessionDao).insertSession(sessionCaptor.capture())
            assertEquals("192.168.1.50", sessionCaptor.firstValue.target)
            assertEquals("PORT", sessionCaptor.firstValue.type)
            verify(mockScanSessionDao).insertPorts(any())
        }
    }

    @Test
    fun deleteSession_delegatesToDao() {
        runBlocking {
            repository.deleteSession(5L)
            verify(mockScanSessionDao).deleteSessionById(5L)
        }
    }

    @Test
    fun addAndNoteCrud_delegatesToAuditNoteDao() {
        runBlocking {
            whenever(mockAuditNoteDao.insertNote(any())).thenReturn(1L)

            val noteId = repository.addNote(5L, "Remediated SSH port")
            assertEquals(1L, noteId)

            repository.updateNote(1L, 5L, "Updated note")
            val noteCaptor = argumentCaptor<AuditNoteEntity>()
            verify(mockAuditNoteDao).updateNote(noteCaptor.capture())
            assertEquals("Updated note", noteCaptor.firstValue.note)

            repository.deleteNote(1L)
            verify(mockAuditNoteDao).deleteNoteById(1L)
        }
    }
}
