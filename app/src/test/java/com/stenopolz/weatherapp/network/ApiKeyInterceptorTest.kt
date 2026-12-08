package com.stenopolz.weatherapp.network

import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import org.junit.Test

class ApiKeyInterceptorTest {
    private val requestSlot = slot<Request>()
    private val chain = mockk<Interceptor.Chain> {
        every { proceed(capture(requestSlot)) } returns mockk<Response>()
    }

    @Test
    fun `adds appid query parameter`() {
        every { chain.request() } returns Request.Builder()
            .url("https://api.openweathermap.org/data/2.5/weather?lat=1.0&lon=2.0")
            .build()

        ApiKeyInterceptor("test-key").intercept(chain)

        val url = requestSlot.captured.url
        url.queryParameter("appid") shouldBe "test-key"
        url.queryParameter("lat") shouldBe "1.0"
        url.queryParameter("lon") shouldBe "2.0"
    }

    @Test
    fun `replaces an existing appid instead of duplicating it`() {
        every { chain.request() } returns Request.Builder()
            .url("https://api.openweathermap.org/data/2.5/weather?appid=old")
            .build()

        ApiKeyInterceptor("test-key").intercept(chain)

        requestSlot.captured.url.queryParameterValues("appid") shouldBe listOf("test-key")
    }
}
