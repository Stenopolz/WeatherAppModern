package com.stenopolz.weatherapp.network

import okhttp3.Interceptor
import okhttp3.Response

/**
 * Adds the OpenWeatherMap API key as the `appid` query parameter to every request.
 */
class ApiKeyInterceptor(
    private val apiKey: String,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val url = request.url.newBuilder()
            .setQueryParameter("appid", apiKey)
            .build()
        return chain.proceed(request.newBuilder().url(url).build())
    }
}
