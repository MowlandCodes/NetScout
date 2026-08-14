package id.my.mowlandcodes.netscout.data.model

data class CveItem(
    val id: String,
    val description: String,
    val severity: String,
    val cvssScore: Double?,
    val publishedDate: String?,
    val sourceUrl: String?
)
