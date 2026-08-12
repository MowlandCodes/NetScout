package id.my.mowlandcodes.netscout

import id.my.mowlandcodes.netscout.data.scanner.PortScanProgress
import id.my.mowlandcodes.netscout.data.scanner.PortScannerEngine
import id.my.mowlandcodes.netscout.data.scanner.TargetPort
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PortScannerEngineTest {

    @Test
    fun scanPorts_probesTargetPorts() = runBlocking {
        val scanner = PortScannerEngine(timeoutMs = 100)
        val targets = listOf(
            TargetPort(80, "HTTP"),
            TargetPort(443, "HTTPS")
        )
        // Probe local loopback IP
        val results = scanner.scanPorts("127.0.0.1", targets).toList()

        assertTrue(results.isNotEmpty())
        val lastResult = results.last()
        assertTrue(lastResult is PortScanProgress.Finished)
        val finished = lastResult as PortScanProgress.Finished
        assertEquals(2, finished.results.size)
        assertEquals(80, finished.results[0].port)
        assertEquals(443, finished.results[1].port)
    }
}
