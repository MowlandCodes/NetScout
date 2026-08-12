package id.my.mowlandcodes.netscout.data.scanner

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.net.InetSocketAddress
import java.net.Socket

sealed class PortScanProgress {
    data class Progress(val scannedCount: Int, val totalCount: Int, val result: PortResult) : PortScanProgress()
    data class Finished(val results: List<PortResult>) : PortScanProgress()
}

class PortScannerEngine(
    private val timeoutMs: Int = 1000
) {
    companion object {
        val DEFAULT_TARGET_PORTS = listOf(
            TargetPort(21, "FTP"),
            TargetPort(22, "SSH"),
            TargetPort(80, "HTTP"),
            TargetPort(443, "HTTPS"),
            TargetPort(8080, "HTTP-Alt")
        )
    }

    fun scanPorts(
        targetIp: String,
        ports: List<TargetPort> = DEFAULT_TARGET_PORTS
    ): Flow<PortScanProgress> = flow {
        val resultsList = mutableListOf<PortResult>()
        var scannedCount = 0
        val totalCount = ports.size

        coroutineScope {
            val deferreds = ports.map { targetPort ->
                async(Dispatchers.IO) {
                    val result = probePort(targetIp, targetPort)
                    synchronized(resultsList) {
                        scannedCount++
                        resultsList.add(result)
                    }
                    PortScanProgress.Progress(scannedCount, totalCount, result)
                }
            }

            for (deferred in deferreds) {
                val progress = deferred.await()
                emit(progress)
            }
        }

        emit(PortScanProgress.Finished(resultsList.sortedBy { it.port }))
    }.flowOn(Dispatchers.IO)

    private fun probePort(host: String, targetPort: TargetPort): PortResult {
        val startTime = System.currentTimeMillis()
        var socket: Socket? = null
        return try {
            socket = Socket()
            socket.connect(InetSocketAddress(host, targetPort.port), timeoutMs)
            val elapsed = System.currentTimeMillis() - startTime
            PortResult(
                port = targetPort.port,
                serviceName = targetPort.serviceName,
                status = PortStatus.OPEN,
                responseTimeMs = elapsed
            )
        } catch (_: Exception) {
            val elapsed = System.currentTimeMillis() - startTime
            PortResult(
                port = targetPort.port,
                serviceName = targetPort.serviceName,
                status = PortStatus.CLOSED,
                responseTimeMs = elapsed
            )
        } finally {
            try { socket?.close() } catch (_: Exception) {}
        }
    }
}
