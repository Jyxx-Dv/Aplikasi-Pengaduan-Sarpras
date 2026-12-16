package com.example.applicationprasarana.data.network

import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException

/**
 * Tries the configured hosts until one of them actually answers.
 *
 * Important: any HTTP response (including 400/401/403/500) is returned to
 * Retrofit immediately. Only network/connection failures trigger a fallback
 * host. This keeps error messages from the server intact and prevents a wrong
 * password from being reported as a network failure after several retries.
 */
class RetryInterceptor(private val maxHosts: Int = 3) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val hosts = NetworkConfig.getAvailableHosts().take(maxHosts)

        var lastException: IOException? = null

        for (hostUrlStr in hosts) {
            val baseHttpUrl = hostUrlStr.toHttpUrlOrNull() ?: continue

            val adjustedUrl = originalRequest.url.newBuilder()
                .scheme(baseHttpUrl.scheme)
                .host(baseHttpUrl.host)
                .port(baseHttpUrl.port)
                .build()

            val candidateRequest = originalRequest.newBuilder()
                .url(adjustedUrl)
                .build()

            try {
                val response = chain.proceed(candidateRequest)
                NetworkConfig.reportWorkingUrl(hostUrlStr)
                return response
            } catch (e: IOException) {
                lastException = e
            }
        }

        throw lastException
            ?: IOException("Tidak dapat terhubung ke server. Periksa koneksi internet Anda.")
    }
}
