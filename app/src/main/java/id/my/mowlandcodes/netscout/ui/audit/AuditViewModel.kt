package id.my.mowlandcodes.netscout.ui.audit

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import id.my.mowlandcodes.netscout.data.model.CveItem
import id.my.mowlandcodes.netscout.data.repository.CveRepository
import id.my.mowlandcodes.netscout.util.ServiceMapper
import id.my.mowlandcodes.netscout.util.SettingsManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface AuditUiState {
    object Initial : AuditUiState
    data class Loading(val keyword: String) : AuditUiState
    data class Success(val keyword: String, val cves: List<CveItem>) : AuditUiState
    data class Error(val keyword: String, val message: String) : AuditUiState
}

class AuditViewModel(
    application: Application,
    private val cveRepository: CveRepository
) : AndroidViewModel(application) {

    constructor(application: Application) : this(
        application,
        CveRepository(settingsManager = SettingsManager(application))
    )

    private val _uiState = MutableStateFlow<AuditUiState>(AuditUiState.Initial)
    val uiState: StateFlow<AuditUiState> = _uiState.asStateFlow()

    private val _targetIp = MutableStateFlow<String?>(null)
    val targetIp: StateFlow<String?> = _targetIp.asStateFlow()

    private val _portNumber = MutableStateFlow<Int>(0)
    val portNumber: StateFlow<Int> = _portNumber.asStateFlow()

    private val _serviceName = MutableStateFlow<String?>("Unknown")
    val serviceName: StateFlow<String?> = _serviceName.asStateFlow()

    private val _searchKeyword = MutableStateFlow<String>("")
    val searchKeyword: StateFlow<String> = _searchKeyword.asStateFlow()

    fun setTargetParams(ip: String?, port: Int, service: String?) {
        _targetIp.value = ip
        _portNumber.value = port
        _serviceName.value = service

        val keyword = ServiceMapper.getKeywordForPortOrService(port, service)
        _searchKeyword.value = keyword

        if (_uiState.value is AuditUiState.Initial) {
            fetchCves(forceRefresh = false)
        }
    }

    fun fetchCves(forceRefresh: Boolean = false) {
        val keyword = _searchKeyword.value
        if (keyword.isBlank()) return

        viewModelScope.launch {
            _uiState.value = AuditUiState.Loading(keyword)
            val result = cveRepository.getCvesForKeyword(keyword, forceRefresh)
            result.fold(
                onSuccess = { items ->
                    _uiState.value = AuditUiState.Success(keyword, items)
                },
                onFailure = { error ->
                    _uiState.value = AuditUiState.Error(
                        keyword,
                        error.localizedMessage ?: "Failed to load CVE data from NVD API."
                    )
                }
            )
        }
    }
}
