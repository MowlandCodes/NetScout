package id.my.mowlandcodes.netscout.ui.portscan

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import id.my.mowlandcodes.netscout.data.local.AppDatabase
import id.my.mowlandcodes.netscout.data.repository.AuditRepository
import id.my.mowlandcodes.netscout.data.scanner.PortResult
import id.my.mowlandcodes.netscout.data.scanner.PortScanProgress
import id.my.mowlandcodes.netscout.data.scanner.PortScannerEngine
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class PortScanUiState {
    object Initial : PortScanUiState()
    data class Scanning(
        val scannedCount: Int,
        val totalCount: Int,
        val currentResults: List<PortResult>
    ) : PortScanUiState()
    data class Success(val results: List<PortResult>) : PortScanUiState()
    data class Error(val message: String) : PortScanUiState()
}

class PortScanViewModel @JvmOverloads constructor(
    application: Application,
    private val scannerEngine: PortScannerEngine = PortScannerEngine(),
    private val auditRepository: AuditRepository = AuditRepository(
        AppDatabase.getInstance(application).scanSessionDao(),
        AppDatabase.getInstance(application).auditNoteDao()
    )
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow<PortScanUiState>(PortScanUiState.Initial)
    val uiState: StateFlow<PortScanUiState> = _uiState.asStateFlow()

    private val _targetIp = MutableStateFlow<String?>(null)
    val targetIp: StateFlow<String?> = _targetIp.asStateFlow()

    private var scanJob: Job? = null

    fun setTargetIp(ip: String) {
        if (_targetIp.value != ip) {
            _targetIp.value = ip
            startScan()
        }
    }

    fun startScan() {
        val ip = _targetIp.value ?: return
        if (ip.isBlank()) {
            _uiState.value = PortScanUiState.Error("No target IP specified.")
            return
        }

        scanJob?.cancel()
        val currentResults = mutableListOf<PortResult>()

        scanJob = viewModelScope.launch {
            _uiState.value = PortScanUiState.Scanning(0, PortScannerEngine.DEFAULT_TARGET_PORTS.size, emptyList())
            scannerEngine.scanPorts(ip).collect { progress ->
                when (progress) {
                    is PortScanProgress.Progress -> {
                        currentResults.add(progress.result)
                        _uiState.value = PortScanUiState.Scanning(
                            scannedCount = progress.scannedCount,
                            totalCount = progress.totalCount,
                            currentResults = currentResults.sortedBy { it.port }
                        )
                    }
                    is PortScanProgress.Finished -> {
                        _uiState.value = PortScanUiState.Success(progress.results)
                        auditRepository.savePortScanSession(ip, progress.results)
                    }
                }
            }
        }
    }
}
