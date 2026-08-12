package id.my.mowlandcodes.netscout

import id.my.mowlandcodes.netscout.util.NetworkUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NetworkUtilsTest {

    @Test
    fun getSubnetBase_validIp_returnsSubnetPrefix() {
        val ip = "192.168.1.50"
        val base = NetworkUtils.getSubnetBase(ip)
        assertEquals("192.168.1", base)
    }

    @Test
    fun getSubnetBase_invalidIp_returnsNull() {
        val ip = "invalid_ip"
        val base = NetworkUtils.getSubnetBase(ip)
        assertNull(base)
    }

    @Test
    fun getSubnetRange_validIp_returns254Addresses() {
        val ip = "192.168.1.15"
        val range = NetworkUtils.getSubnetRange(ip)
        assertEquals(254, range.size)
        assertEquals("192.168.1.1", range.first())
        assertEquals("192.168.1.254", range.last())
    }

    @Test
    fun getSubnetRange_invalidIp_returnsEmptyList() {
        val ip = "10.0.0"
        val range = NetworkUtils.getSubnetRange(ip)
        assertTrue(range.isEmpty())
    }
}
