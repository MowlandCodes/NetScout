package id.my.mowlandcodes.netscout.util

object ServiceMapper {
    /**
     * Maps a port number or raw service name to a high-signal keyword for NVD CVE search.
     */
    fun getKeywordForPortOrService(port: Int, rawServiceName: String?): String {
        return when (port) {
            21 -> "FTP"
            22 -> "OpenSSH"
            80 -> "Apache HTTP Server"
            443 -> "OpenSSL"
            8080 -> "HTTP"
            else -> {
                val cleaned = rawServiceName?.trim()
                if (!cleaned.isNullOrEmpty() && cleaned != "Unknown") {
                    cleaned
                } else {
                    "Network"
                }
            }
        }
    }
}
