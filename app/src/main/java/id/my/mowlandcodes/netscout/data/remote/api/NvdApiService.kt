package id.my.mowlandcodes.netscout.data.remote.api

import id.my.mowlandcodes.netscout.data.remote.model.NvdResponseDto
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface NvdApiService {

    @GET("rest/json/cves/2.0")
    suspend fun searchCves(
        @Query("keywordSearch") keyword: String,
        @Query("resultsPerPage") resultsPerPage: Int = 20,
        @Header("apiKey") apiKey: String? = null
    ): Response<NvdResponseDto>
}
