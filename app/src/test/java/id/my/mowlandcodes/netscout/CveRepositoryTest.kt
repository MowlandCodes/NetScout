package id.my.mowlandcodes.netscout

import id.my.mowlandcodes.netscout.data.remote.api.NvdApiService
import id.my.mowlandcodes.netscout.data.remote.model.CveDataDto
import id.my.mowlandcodes.netscout.data.remote.model.CveWrapperDto
import id.my.mowlandcodes.netscout.data.remote.model.CvssDataDto
import id.my.mowlandcodes.netscout.data.remote.model.CvssV31Dto
import id.my.mowlandcodes.netscout.data.remote.model.DescriptionDto
import id.my.mowlandcodes.netscout.data.remote.model.MetricsDto
import id.my.mowlandcodes.netscout.data.remote.model.NvdResponseDto
import id.my.mowlandcodes.netscout.data.repository.CveRepository
import kotlinx.coroutines.runBlocking
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.anyOrNull
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import retrofit2.Response

class CveRepositoryTest {

    private lateinit var mockApiService: NvdApiService
    private lateinit var repository: CveRepository

    @Before
    fun setUp() {
        mockApiService = mock()
        repository = CveRepository(apiService = mockApiService, settingsManager = null)
    }

    @Test
    fun getCvesForKeyword_parsesResponseCorrectly() {
        runBlocking {
            val sampleDto = NvdResponseDto(
                vulnerabilities = listOf(
                    CveWrapperDto(
                        cve = CveDataDto(
                            id = "CVE-2023-9999",
                            descriptions = listOf(
                                DescriptionDto(lang = "en", value = "Test vulnerability in OpenSSH")
                            ),
                            metrics = MetricsDto(
                                cvssMetricV31 = listOf(
                                    CvssV31Dto(
                                        cvssData = CvssDataDto(
                                            baseScore = 8.5,
                                            baseSeverity = "HIGH"
                                        )
                                    )
                                )
                            ),
                            published = "2023-05-10T10:00:00.000"
                        )
                    )
                )
            )

            whenever(mockApiService.searchCves(eq("OpenSSH"), any(), anyOrNull()))
                .thenReturn(Response.success(sampleDto))

            val result = repository.getCvesForKeyword("OpenSSH")

            assertTrue(result.isSuccess)
            val items = result.getOrThrow()
            assertEquals(1, items.size)
            assertEquals("CVE-2023-9999", items[0].id)
            assertEquals("Test vulnerability in OpenSSH", items[0].description)
            assertEquals("HIGH", items[0].severity)
            assertEquals(8.5, items[0].cvssScore!!, 0.01)
        }
    }

    @Test
    fun getCvesForKeyword_usesCacheOnRepeatedCalls() {
        runBlocking {
            val sampleDto = NvdResponseDto(vulnerabilities = emptyList())
            whenever(mockApiService.searchCves(eq("FTP"), any(), anyOrNull()))
                .thenReturn(Response.success(sampleDto))

            val firstCall = repository.getCvesForKeyword("FTP")
            val secondCall = repository.getCvesForKeyword("FTP")

            assertTrue(firstCall.isSuccess)
            assertTrue(secondCall.isSuccess)
            // API should only be called once due to caching
            verify(mockApiService, times(1)).searchCves(eq("FTP"), any(), anyOrNull())
        }
    }

    @Test
    fun getCvesForKeyword_handlesRateLimit429() {
        runBlocking {
            whenever(mockApiService.searchCves(any(), any(), anyOrNull()))
                .thenReturn(Response.error(429, "Rate limit".toResponseBody(null)))

            val result = repository.getCvesForKeyword("Apache")

            assertTrue(result.isFailure)
            assertTrue(result.exceptionOrNull()?.message?.contains("429") == true)
        }
    }
}
