package id.my.mowlandcodes.netscout.data.scanner

data class DiscoveredHost(
    val ipAddress: String,
    val hostname: String? = null,
    val macAddress: String? = null,
    val responseTimeMs: Long = 0
)
