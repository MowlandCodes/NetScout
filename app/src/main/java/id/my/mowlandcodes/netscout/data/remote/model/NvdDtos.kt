package id.my.mowlandcodes.netscout.data.remote.model

import com.google.gson.annotations.SerializedName

data class NvdResponseDto(
    @SerializedName("resultsPerPage") val resultsPerPage: Int? = null,
    @SerializedName("startIndex") val startIndex: Int? = null,
    @SerializedName("totalResults") val totalResults: Int? = null,
    @SerializedName("format") val format: String? = null,
    @SerializedName("version") val version: String? = null,
    @SerializedName("timestamp") val timestamp: String? = null,
    @SerializedName("vulnerabilities") val vulnerabilities: List<CveWrapperDto>? = null
)

data class CveWrapperDto(
    @SerializedName("cve") val cve: CveDataDto? = null
)

data class CveDataDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("sourceIdentifier") val sourceIdentifier: String? = null,
    @SerializedName("published") val published: String? = null,
    @SerializedName("lastModified") val lastModified: String? = null,
    @SerializedName("vulnStatus") val vulnStatus: String? = null,
    @SerializedName("descriptions") val descriptions: List<DescriptionDto>? = null,
    @SerializedName("metrics") val metrics: MetricsDto? = null,
    @SerializedName("references") val references: List<ReferenceDto>? = null
)

data class DescriptionDto(
    @SerializedName("lang") val lang: String? = null,
    @SerializedName("value") val value: String? = null
)

data class MetricsDto(
    @SerializedName("cvssMetricV31") val cvssMetricV31: List<CvssV31Dto>? = null,
    @SerializedName("cvssMetricV30") val cvssMetricV30: List<CvssV30Dto>? = null,
    @SerializedName("cvssMetricV2") val cvssMetricV2: List<CvssV2Dto>? = null
)

data class CvssV31Dto(
    @SerializedName("source") val source: String? = null,
    @SerializedName("type") val type: String? = null,
    @SerializedName("cvssData") val cvssData: CvssDataDto? = null
)

data class CvssV30Dto(
    @SerializedName("source") val source: String? = null,
    @SerializedName("type") val type: String? = null,
    @SerializedName("cvssData") val cvssData: CvssDataDto? = null
)

data class CvssV2Dto(
    @SerializedName("source") val source: String? = null,
    @SerializedName("type") val type: String? = null,
    @SerializedName("cvssData") val cvssData: CvssDataDto? = null,
    @SerializedName("baseSeverity") val baseSeverity: String? = null
)

data class CvssDataDto(
    @SerializedName("version") val version: String? = null,
    @SerializedName("vectorString") val vectorString: String? = null,
    @SerializedName("baseScore") val baseScore: Double? = null,
    @SerializedName("baseSeverity") val baseSeverity: String? = null
)

data class ReferenceDto(
    @SerializedName("url") val url: String? = null,
    @SerializedName("source") val source: String? = null
)
