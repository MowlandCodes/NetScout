package id.my.mowlandcodes.netscout.ui.history

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import id.my.mowlandcodes.netscout.data.local.AppDatabase
import id.my.mowlandcodes.netscout.data.local.model.ScanSessionWithDetails
import id.my.mowlandcodes.netscout.data.repository.AuditRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HistoryViewModel @JvmOverloads constructor(
    application: Application,
    private val auditRepository: AuditRepository = AuditRepository(
        AppDatabase.getInstance(application).scanSessionDao(),
        AppDatabase.getInstance(application).auditNoteDao()
    )
) : AndroidViewModel(application) {

    val sessions: StateFlow<List<ScanSessionWithDetails>> = auditRepository.getAllSessionsWithDetails()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun deleteSession(sessionId: Long) {
        viewModelScope.launch {
            auditRepository.deleteSession(sessionId)
        }
    }

    fun saveOrUpdateNote(sessionId: Long, existingNoteId: Long?, noteText: String) {
        viewModelScope.launch {
            if (noteText.isBlank()) {
                if (existingNoteId != null) {
                    auditRepository.deleteNote(existingNoteId)
                }
            } else {
                if (existingNoteId != null) {
                    auditRepository.updateNote(existingNoteId, sessionId, noteText)
                } else {
                    auditRepository.addNote(sessionId, noteText)
                }
            }
        }
    }
}
