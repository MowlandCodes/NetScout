package id.my.mowlandcodes.netscout

import id.my.mowlandcodes.netscout.data.scanner.ScanProgress
import id.my.mowlandcodes.netscout.data.scanner.SubnetScannerEngine
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SubnetScannerEngineTest {

    @Test
    fun scanSubnet_emitsProgressAndFinished() = runBlocking {
        val scanner = SubnetScannerEngine(maxConcurrency = 5, timeoutMs = 10)
        // Probe loopback IP range which finishes quickly
        val targets = listOf("127.0.0.1", "127.0.0.2")
        val results = scanner.scanSubnet(targets).toList()

        assertTrue(results.isNotEmpty())
        val lastResult = results.last()
        assertTrue(lastResult is ScanProgress.Finished)
        val finished = lastResult as ScanProgress.Finished
        // Loopback 127.0.0.1 should be reachble in JVM environment
        assertTrue(finished.discoveredHosts.any { it.ipAddress == "127.0.0.1" })
    }
}
