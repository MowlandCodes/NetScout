package id.my.mowlandcodes.netscout.util

import id.my.mowlandcodes.netscout.data.scanner.TargetPort

object PortParserUtils {

    fun parsePortsInput(rawInput: String): List<TargetPort> {
        if (rawInput.isBlank()) return emptyList()

        val parsedPorts = LinkedHashSet<Int>()
        val tokens = rawInput.split(",", ";", " ")

        for (token in tokens) {
            val cleaned = token.trim()
            if (cleaned.isEmpty()) continue

            if (cleaned.contains("-")) {
                val parts = cleaned.split("-")
                if (parts.size == 2) {
                    val start = parts[0].trim().toIntOrNull()
                    val end = parts[1].trim().toIntOrNull()
                    if (start != null && end != null && start in 1..65535 && end in 1..65535) {
                        val rangeStart = minOf(start, end)
                        val rangeEnd = maxOf(start, end)
                        // Limit single range expansion to 100 ports for safety
                        val clampedEnd = minOf(rangeEnd, rangeStart + 99)
                        for (p in rangeStart..clampedEnd) {
                            parsedPorts.add(p)
                        }
                    }
                }
            } else {
                val p = cleaned.toIntOrNull()
                if (p != null && p in 1..65535) {
                    parsedPorts.add(p)
                }
            }
        }

        return parsedPorts.map { portNumber ->
            TargetPort(portNumber, getKnownServiceName(portNumber))
        }
    }

    fun getKnownServiceName(port: Int): String {
        return when (port) {
            21 -> "FTP"
            22 -> "SSH"
            23 -> "Telnet"
            25 -> "SMTP"
            53 -> "DNS"
            80 -> "HTTP"
            110 -> "POP3"
            143 -> "IMAP"
            443 -> "HTTPS"
            465 -> "SMTPS"
            587 -> "SMTP-Submission"
            993 -> "IMAPS"
            995 -> "POP3S"
            1433 -> "MSSQL"
            1521 -> "OracleDB"
            3306 -> "MySQL"
            3389 -> "RDP"
            5432 -> "PostgreSQL"
            6379 -> "Redis"
            8080 -> "HTTP-Alt"
            8443 -> "HTTPS-Alt"
            27017 -> "MongoDB"
            else -> "Custom"
        }
    }
}
