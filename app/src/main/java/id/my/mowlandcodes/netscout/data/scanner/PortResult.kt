package id.my.mowlandcodes.netscout.data.scanner

enum class PortStatus {
    OPEN,
    CLOSED
}

data class TargetPort(
    val port: Int,
    val serviceName: String
)

data class PortResult(
    val port: Int,
    val serviceName: String,
    val status: PortStatus,
    val responseTimeMs: Long = 0
)
