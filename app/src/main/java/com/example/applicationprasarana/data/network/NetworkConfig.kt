package com.example.applicationprasarana.data.network

import android.os.Build

enum class ConnectionMode {
    EMULATOR,
    PHYSICAL_DEVICE
}

object NetworkConfig {
    private val isEmulator: Boolean
        get() = Build.FINGERPRINT.startsWith("generic") ||
                Build.FINGERPRINT.startsWith("unknown") ||
                Build.MODEL.contains("google_sdk") ||
                Build.MODEL.contains("Emulator") ||
                Build.MODEL.contains("Android SDK built for x86") ||
                Build.MANUFACTURER.contains("Genymotion") ||
                Build.BRAND.startsWith("generic") ||
                Build.DEVICE.startsWith("generic") ||
                Build.PRODUCT.contains("sdk")

    private var explicitMode: ConnectionMode? = null

    var currentMode: ConnectionMode
        get() = explicitMode ?: if (isEmulator) ConnectionMode.EMULATOR else ConnectionMode.PHYSICAL_DEVICE
        set(value) {
            explicitMode = value
        }

    private const val EMULATOR_HOST = "10.0.2.2"
    private const val PHYSICAL_HOST = "192.168.18.6"
    private const val LOCALHOST_FALLBACK = "127.0.0.1"

    private const val API_PATH = "pengaduan/"

    private const val TUNNEL_BASE_URL = ""

    @Volatile
    private var cachedWorkingHost: String? = null

    fun getAvailableHosts(): List<String> {
        val list = mutableListOf<String>()
        cachedWorkingHost?.let { list.add(it) }

        if (TUNNEL_BASE_URL.isNotBlank()) {
            list.add(normalize(TUNNEL_BASE_URL))
            return list.distinct()
        }

        // Prioritize localhost (127.0.0.1) which works instantly with adb reverse (USB) and adb forward (Emulator),
        // followed by physical Wi-Fi IP and emulator gateway as fallbacks.
        list.add("http://$LOCALHOST_FALLBACK/$API_PATH")
        list.add("http://$PHYSICAL_HOST/$API_PATH")
        list.add("http://$EMULATOR_HOST/$API_PATH")

        return list.distinct()
    }

    fun getBaseUrl(): String {
        return getAvailableHosts().first()
    }

    fun reportWorkingUrl(url: String) {
        cachedWorkingHost = normalize(url)
    }

    private fun normalize(url: String): String {
        return if (url.endsWith("/")) url else "$url/"
    }

    fun setMode(mode: ConnectionMode) {
        explicitMode = mode
        cachedWorkingHost = null
    }
}
