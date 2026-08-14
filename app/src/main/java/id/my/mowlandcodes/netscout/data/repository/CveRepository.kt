package id.my.mowlandcodes.netscout.data.repository

import id.my.mowlandcodes.netscout.data.model.CveItem
import id.my.mowlandcodes.netscout.data.remote.api.NvdApiService
import id.my.mowlandcodes.netscout.data.remote.api.RetrofitClient
import id.my.mowlandcodes.netscout.data.remote.model.CveWrapperDto
import id.my.mowlandcodes.netscout.util.SettingsManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.ConcurrentHashMap

class CveRepository(
    private val apiService: NvdApiService = RetrofitClient.nvdApiService,
    private val settingsManager: SettingsManager? = null
) {
    private val cache = ConcurrentHashMap<String, List<CveItem>>()
    private val mutex = Mutex()
    private var lastRequestTimeMs: Long = 0

    suspend fun getCvesForKeyword(
        keyword: String,
        forceRefresh: Boolean = false
    ): Result<List<CveItem>> {
        val trimmedKeyword = keyword.trim()
        if (trimmedKeyword.isEmpty()) {
            return Result.success(emptyList())
        }

        if (!forceRefresh && cache.containsKey(trimmedKeyword)) {
            return Result.success(cache[trimmedKeyword] ?: emptyList())
        }

        return mutex.withLock {
            // Check cache again inside lock
            if (!forceRefresh && cache.containsKey(trimmedKeyword)) {
                return@withLock Result.success(cache[trimmedKeyword] ?: emptyList())
            }

            val apiKey = settingsManager?.nvdApiKey
            val minDelayMs = if (!apiKey.isNullOrBlank()) 600L else 6000L

            val now = System.currentTimeMillis()
            val elapsed = now - lastRequestTimeMs
            if (elapsed < minDelayMs) {
                delay(minDelayMs - elapsed)
            }

            try {
                val apiKeyParam: String? = apiKey?.takeIf { it.isNotBlank() }
                val response = apiService.searchCves(
                    keyword = trimmedKeyword,
                    resultsPerPage = 20,
                    apiKey = apiKeyParam
                )
                lastRequestTimeMs = System.currentTimeMillis()

                if (response.isSuccessful) {
                    val body = response.body()
                    val cveItems = parseCveResponse(body?.vulnerabilities)
                    cache[trimmedKeyword] = cveItems
                    Result.success(cveItems)
                } else if (response.code() == 429) {
                    Result.failure(Exception("NVD API rate limit exceeded (429). Please wait before trying again or configure an NVD API key in Settings."))
                } else {
                    Result.failure(Exception("NVD API request failed with HTTP ${response.code()}: ${response.message()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    fun clearCache() {
        cache.clear()
    }

    private fun parseCveResponse(vulnerabilities: List<CveWrapperDto>?): List<CveItem> {
        if (vulnerabilities == null) return emptyList()

        return vulnerabilities.mapNotNull { wrapper ->
            val cveData = wrapper.cve ?: return@mapNotNull null
            val id = cveData.id ?: return@mapNotNull null

            val englishDesc = cveData.descriptions
                ?.firstOrNull { it.lang.equals("en", ignoreCase = true) }
                ?.value ?: cveData.descriptions?.firstOrNull()?.value ?: "No description provided."

            val metrics = cveData.metrics
            var cvssScore: Double? = null
            var severity: String = "UNKNOWN"

            val v31 = metrics?.cvssMetricV31?.firstOrNull()?.cvssData
            val v30 = metrics?.cvssMetricV30?.firstOrNull()?.cvssData
            val v2 = metrics?.cvssMetricV2?.firstOrNull()

            if (v31 != null) {
                cvssScore = v31.baseScore
                severity = v31.baseSeverity ?: getSeverityFromScore(cvssScore)
            } else if (v30 != null) {
                cvssScore = v30.baseScore
                severity = v30.baseSeverity ?: getSeverityFromScore(cvssScore)
            } else if (v2 != null) {
                cvssScore = v2.cvssData?.baseScore
                severity = v2.baseSeverity ?: getSeverityFromScore(cvssScore)
            }

            val sourceUrl = cveData.references?.firstOrNull()?.url
                ?: "https://nvd.nist.gov/vuln/detail/$id"

            CveItem(
                id = id,
                description = englishDesc,
                severity = severity,
                cvssScore = cvssScore,
                publishedDate = cveData.published,
                sourceUrl = sourceUrl
            )
        }
    }

    private fun getSeverityFromScore(score: Double?): String {
        if (score == null) return "UNKNOWN"
        return when {
            score >= 9.0 -> "CRITICAL"
            score >= 7.0 -> "HIGH"
            score >= 4.0 -> "MEDIUM"
            score > 0.0 -> "LOW"
            else -> "NONE"
        }
    }
}
