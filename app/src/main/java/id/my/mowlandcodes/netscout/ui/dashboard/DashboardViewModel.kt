package id.my.mowlandcodes.netscout.ui.dashboard

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import id.my.mowlandcodes.netscout.data.local.AppDatabase
import id.my.mowlandcodes.netscout.data.repository.AuditRepository
import id.my.mowlandcodes.netscout.data.scanner.DiscoveredHost
import id.my.mowlandcodes.netscout.data.scanner.ScanProgress
import id.my.mowlandcodes.netscout.data.scanner.SubnetScannerEngine
import id.my.mowlandcodes.netscout.util.NetworkUtils
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class DashboardUiState {
    object Initial : DashboardUiState()
    data class Scanning(
        val scannedCount: Int,
        val totalCount: Int,
        val foundHosts: List<DiscoveredHost>
    ) : DashboardUiState()
    data class Success(val hosts: List<DiscoveredHost>) : DashboardUiState()
    data class Error(val message: String) : DashboardUiState()
}

class DashboardViewModel @JvmOverloads constructor(
    application: Application,
    private val scannerEngine: SubnetScannerEngine = SubnetScannerEngine(),
    private val auditRepository: AuditRepository = AuditRepository(
        AppDatabase.getInstance(application).scanSessionDao(),
        AppDatabase.getInstance(application).auditNoteDao()
    )
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow<DashboardUiState>(DashboardUiState.Initial)
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    private val _localIp = MutableStateFlow<String?>(null)
    val localIp: StateFlow<String?> = _localIp.asStateFlow()

    private var scanJob: Job? = null

    init {
        loadNetworkInfo()
    }

    fun loadNetworkInfo() {
        val ip = NetworkUtils.getLocalIpAddress(getApplication())
        _localIp.value = ip
    }

    fun startScan() {
        val ip = _localIp.value ?: NetworkUtils.getLocalIpAddress(getApplication())
        if (ip == null) {
            _uiState.value = DashboardUiState.Error("No active network connection found.")
            return
        }

        val range = NetworkUtils.getSubnetRange(ip)
        if (range.isEmpty()) {
            _uiState.value = DashboardUiState.Error("Invalid subnet for IP: $ip")
            return
        }

        scanJob?.cancel()
        val currentHosts = mutableListOf<DiscoveredHost>()

        scanJob = viewModelScope.launch {
            _uiState.value = DashboardUiState.Scanning(0, range.size, emptyList())
            scannerEngine.scanSubnet(range).collect { progress ->
                when (progress) {
                    is ScanProgress.Progress -> {
                        if (progress.foundHost != null) {
                            currentHosts.add(progress.foundHost)
                        }
                        _uiState.value = DashboardUiState.Scanning(
                            scannedCount = progress.scannedCount,
                            totalCount = progress.totalCount,
                            foundHosts = currentHosts.toList()
                        )
                    }
                    is ScanProgress.Finished -> {
                        _uiState.value = DashboardUiState.Success(progress.discoveredHosts)
                        val subnetLabel = if (range.isNotEmpty()) "${range.first()}/24" else ip
                        try {
                            auditRepository.saveSubnetScanSession(subnetLabel, progress.discoveredHosts)
                        } catch (_: Exception) {
                            // Persistence error should not crash UI
                        }
                    }
                }
            }
        }
    }

    fun stopScan() {
        scanJob?.cancel()
        val currentState = _uiState.value
        if (currentState is DashboardUiState.Scanning) {
            _uiState.value = DashboardUiState.Success(currentState.foundHosts)
        }
    }
}
