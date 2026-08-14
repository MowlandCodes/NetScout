package id.my.mowlandcodes.netscout

import id.my.mowlandcodes.netscout.util.ServiceMapper
import org.junit.Assert.assertEquals
import org.junit.Test

class ServiceMapperTest {

    @Test
    fun getKeywordForPortOrService_mapsStandardPortsCorrectly() {
        assertEquals("FTP", ServiceMapper.getKeywordForPortOrService(21, "FTP"))
        assertEquals("OpenSSH", ServiceMapper.getKeywordForPortOrService(22, "SSH"))
        assertEquals("Apache HTTP Server", ServiceMapper.getKeywordForPortOrService(80, "HTTP"))
        assertEquals("OpenSSL", ServiceMapper.getKeywordForPortOrService(443, "HTTPS"))
        assertEquals("HTTP", ServiceMapper.getKeywordForPortOrService(8080, "HTTP-Alt"))
    }

    @Test
    fun getKeywordForPortOrService_fallsBackToCustomServiceNameOrNetwork() {
        assertEquals("MySQL", ServiceMapper.getKeywordForPortOrService(3306, "MySQL"))
        assertEquals("Network", ServiceMapper.getKeywordForPortOrService(9999, ""))
        assertEquals("Network", ServiceMapper.getKeywordForPortOrService(9999, "Unknown"))
        assertEquals("Network", ServiceMapper.getKeywordForPortOrService(9999, null))
    }
}
