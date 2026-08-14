package id.my.mowlandcodes.netscout

import id.my.mowlandcodes.netscout.util.PortParserUtils
import org.junit.Assert.assertEquals
import org.junit.Test

class PortParserUtilsTest {

    @Test
    fun parsePortsInput_parsesCommaSeparatedPorts() {
        val ports = PortParserUtils.parsePortsInput("22, 80, 443, 3306")
        assertEquals(4, ports.size)
        assertEquals(22, ports[0].port)
        assertEquals("SSH", ports[0].serviceName)
        assertEquals(80, ports[1].port)
        assertEquals("HTTP", ports[1].serviceName)
        assertEquals(443, ports[2].port)
        assertEquals("HTTPS", ports[2].serviceName)
        assertEquals(3306, ports[3].port)
        assertEquals("MySQL", ports[3].serviceName)
    }

    @Test
    fun parsePortsInput_parsesPortRanges() {
        val ports = PortParserUtils.parsePortsInput("8080-8083")
        assertEquals(4, ports.size)
        assertEquals(8080, ports[0].port)
        assertEquals(8081, ports[1].port)
        assertEquals(8082, ports[2].port)
        assertEquals(8083, ports[3].port)
    }

    @Test
    fun parsePortsInput_ignoresInvalidOrOutOfBoundsPorts() {
        val ports = PortParserUtils.parsePortsInput("-10, 0, 80, 99999, abc")
        assertEquals(1, ports.size)
        assertEquals(80, ports[0].port)
    }

    @Test
    fun parsePortsInput_deduplicatesInput() {
        val ports = PortParserUtils.parsePortsInput("80, 80, 80, 22")
        assertEquals(2, ports.size)
        assertEquals(80, ports[0].port)
        assertEquals(22, ports[1].port)
    }

    @Test
    fun getKnownServiceName_returnsCorrectMapping() {
        assertEquals("PostgreSQL", PortParserUtils.getKnownServiceName(5432))
        assertEquals("Redis", PortParserUtils.getKnownServiceName(6379))
        assertEquals("MongoDB", PortParserUtils.getKnownServiceName(27017))
        assertEquals("Custom", PortParserUtils.getKnownServiceName(12345))
    }
}
