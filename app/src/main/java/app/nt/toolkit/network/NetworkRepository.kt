package app.nt.toolkit.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import app.nt.toolkit.data.NetworkSnapshot
import app.nt.toolkit.data.PublicIpInfo
import app.nt.toolkit.data.SpeedResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.Inet4Address
import java.net.Inet6Address
import java.util.concurrent.TimeUnit

class NetworkRepository(private val context: Context) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .callTimeout(40, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    fun snapshot(): NetworkSnapshot {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return NetworkSnapshot()
        val caps = cm.getNetworkCapabilities(network) ?: return NetworkSnapshot()
        val props = cm.getLinkProperties(network)

        val transport = when {
            caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> "VPN"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi‑Fi"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "بيانات الجوال"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "إيثرنت"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_BLUETOOTH) -> "بلوتوث"
            else -> "شبكة أخرى"
        }

        val ip = props?.linkAddresses
            ?.map { it.address }
            ?.firstOrNull { !it.isLoopbackAddress && (it is Inet4Address || it is Inet6Address) }
            ?.hostAddress
            ?.substringBefore('%')
            ?: "—"

        val gateway = props?.routes
            ?.firstOrNull { it.gateway != null && !it.gateway!!.isAnyLocalAddress }
            ?.gateway
            ?.hostAddress
            ?.substringBefore('%')
            ?: "—"

        val wifiSignal = if (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) {
            runCatching {
                @Suppress("DEPRECATION")
                val wifi = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
                @Suppress("DEPRECATION")
                WifiManager.calculateSignalLevel(wifi.connectionInfo.rssi, 5)
            }.getOrNull()
        } else null

        return NetworkSnapshot(
            connected = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET),
            transport = transport,
            localIp = ip,
            gateway = gateway,
            dnsServers = props?.dnsServers?.mapNotNull { it.hostAddress } ?: emptyList(),
            interfaceName = props?.interfaceName ?: "—",
            vpn = caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN),
            metered = cm.isActiveNetworkMetered,
            wifiSignal = wifiSignal
        )
    }

    suspend fun publicIp(): PublicIpInfo = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url("https://ipwho.is/")
                .header("User-Agent", "NT-Network-Toolkit/1.0")
                .header("Accept", "application/json")
                .build()
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful || body.isBlank()) {
                    return@runCatching PublicIpInfo(error = "تعذر الاتصال بخدمة IP (${response.code})")
                }
                val json = JSONObject(body)
                if (!json.optBoolean("success", true)) {
                    return@runCatching PublicIpInfo(error = json.optString("message", "فشل جلب عنوان IP"))
                }
                PublicIpInfo(
                    ip = json.optString("ip", "—"),
                    country = json.optString("country", "—"),
                    city = json.optString("city", "—"),
                    isp = json.optJSONObject("connection")?.optString("isp", "—") ?: "—",
                    timezone = json.optJSONObject("timezone")?.optString("id", "—") ?: "—",
                    latitude = json.optDouble("latitude").takeUnless { it.isNaN() },
                    longitude = json.optDouble("longitude").takeUnless { it.isNaN() }
                )
            }
        }.getOrElse { PublicIpInfo(error = it.message ?: "تعذر جلب عنوان IP العام") }
    }

    suspend fun speedTest(onProgress: (Int) -> Unit): SpeedResult = withContext(Dispatchers.IO) {
        val totalBytes = 8_000_000L
        val request = Request.Builder()
            .url("https://speed.cloudflare.com/__down?bytes=$totalBytes")
            .header("Cache-Control", "no-cache")
            .header("User-Agent", "NT-Network-Toolkit/1.0")
            .build()
        val started = System.nanoTime()
        client.newCall(request).execute().use { response ->
            check(response.isSuccessful) { "تعذر بدء اختبار السرعة (${response.code})" }
            val source = response.body?.source() ?: error("استجابة فارغة")
            val buffer = ByteArray(64 * 1024)
            var readTotal = 0L
            var firstByteAt = 0L
            while (true) {
                val read = source.read(buffer)
                if (read == -1) break
                if (firstByteAt == 0L) firstByteAt = System.nanoTime()
                readTotal += read
                onProgress(((readTotal * 100) / totalBytes).coerceIn(0, 100).toInt())
            }
            val elapsed = System.nanoTime() - started
            val seconds = elapsed / 1_000_000_000.0
            val mbps = if (seconds > 0) (readTotal * 8.0 / 1_000_000.0) / seconds else 0.0
            val latency = if (firstByteAt > 0) (firstByteAt - started) / 1_000_000 else 0
            SpeedResult(mbps = mbps, bytes = readTotal, millis = elapsed / 1_000_000, latencyMs = latency)
        }
    }
}
