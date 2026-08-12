package id.my.mowlandcodes.netscout.util

import android.content.Context
import android.net.ConnectivityManager
import android.net.LinkProperties
import android.net.NetworkCapabilities
import java.net.Inet4Address
import java.net.NetworkInterface
import java.util.Collections

object NetworkUtils {

    fun getLocalIpAddress(context: Context): String? {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val activeNetwork = connectivityManager?.activeNetwork ?: return getFallbackLocalIpAddress()
        val linkProperties: LinkProperties = connectivityManager.getLinkProperties(activeNetwork) ?: return getFallbackLocalIpAddress()

        for (linkAddress in linkProperties.linkAddresses) {
            val address = linkAddress.address
            if (address is Inet4Address && !address.isLoopbackAddress) {
                return address.hostAddress
            }
        }
        return getFallbackLocalIpAddress()
    }

    private fun getFallbackLocalIpAddress(): String? {
        try {
            val interfaces = Collections.list(NetworkInterface.getNetworkInterfaces())
            for (intf in interfaces) {
                val addrs = Collections.list(intf.inetAddresses)
                for (addr in addrs) {
                    if (!addr.isLoopbackAddress && addr is Inet4Address) {
                        return addr.hostAddress
                    }
                }
            }
        } catch (_: Exception) { }
        return null
    }

    fun getSubnetBase(ipAddress: String): String? {
        val parts = ipAddress.split(".")
        if (parts.size != 4) return null
        return "${parts[0]}.${parts[1]}.${parts[2]}"
    }

    fun getSubnetRange(ipAddress: String): List<String> {
        val base = getSubnetBase(ipAddress) ?: return emptyList()
        val list = ArrayList<String>(254)
        for (i in 1..254) {
            list.add("$base.$i")
        }
        return list
    }
}
