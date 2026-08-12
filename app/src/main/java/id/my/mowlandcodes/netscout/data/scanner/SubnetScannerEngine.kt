package id.my.mowlandcodes.netscout.data.scanner

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import java.net.InetAddress
import kotlin.system.measureTimeMillis

sealed class ScanProgress {
    data class Progress(val scannedCount: Int, val totalCount: Int, val foundHost: DiscoveredHost? = null) : ScanProgress()
    data class Finished(val discoveredHosts: List<DiscoveredHost>) : ScanProgress()
}

class SubnetScannerEngine(
    private val maxConcurrency: Int = 20,
    private val timeoutMs: Int = 500
) {

    fun scanSubnet(ipList: List<String>): Flow<ScanProgress> = flow {
        val semaphore = Semaphore(maxConcurrency)
        val discoveredList = mutableListOf<DiscoveredHost>()
        var scannedCount = 0
        val totalCount = ipList.size

        coroutineScope {
            val deferreds = ipList.map { ip ->
                async(Dispatchers.IO) {
                    semaphore.withPermit {
                        val host = probeHost(ip)
                        synchronized(discoveredList) {
                            scannedCount++
                            if (host != null) {
                                discoveredList.add(host)
                            }
                        }
                        ScanProgress.Progress(scannedCount, totalCount, host)
                    }
                }
            }

            for (deferred in deferreds) {
                val progress = deferred.await()
                emit(progress)
            }
        }

        emit(ScanProgress.Finished(discoveredList.sortedBy { ipToLong(it.ipAddress) }))
    }.flowOn(Dispatchers.IO)

    private fun probeHost(ip: String): DiscoveredHost? {
        return try {
            val inetAddress = InetAddress.getByName(ip)
            val startTime = System.currentTimeMillis()
            val isReachable = inetAddress.isReachable(timeoutMs)
            val elapsed = System.currentTimeMillis() - startTime

            if (isReachable) {
                val hostname = try { inetAddress.canonicalHostName } catch (_: Exception) { null }
                val displayHostname = if (hostname != ip) hostname else null
                DiscoveredHost(
                    ipAddress = ip,
                    hostname = displayHostname,
                    macAddress = null, // MAC table lookup restricted on Android 10+
                    responseTimeMs = elapsed
                )
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun ipToLong(ip: String): Long {
        val parts = ip.split(".")
        if (parts.size != 4) return 0L
        return parts[0].toLong() shl 24 or
                (parts[1].toLong() shl 16) or
                (parts[2].toLong() shl 8) or
                parts[3].toLong()
    }
}
