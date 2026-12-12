package app.nt.toolkit.network

import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Socket
import java.net.URLDecoder
import java.net.URLEncoder
import java.security.MessageDigest
import java.util.Locale
import java.util.concurrent.TimeUnit

object ToolRunner {
    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    suspend fun ping(host: String, count: Int, onLine: (String) -> Unit): String = withContext(Dispatchers.IO) {
        val clean = host.trim().removePrefix("https://").removePrefix("http://").substringBefore('/')
        require(clean.isNotBlank()) { "اكتب اسم المضيف أو عنوان IP" }
        val output = StringBuilder()
        fun emit(line: String) {
            output.appendLine(line)
            onLine(output.toString())
        }
        emit("PING $clean")
        val fromProcess = runCatching {
            val process = ProcessBuilder(
                "/system/bin/ping", "-c", count.toString(), "-W", "2", clean
            ).redirectErrorStream(true).start()
            process.inputStream.bufferedReader().forEachLine { line -> if (line.isNotBlank()) emit(line) }
            process.waitFor()
        }.getOrDefault(-1)
        if (fromProcess != 0) {
            emit("تعذر استخدام ping النظامي، جاري التحقق عبر TCP…")
            val address = InetAddress.getByName(clean)
            emit("العنوان: ${address.hostAddress}")
            repeat(count) { index ->
                val start = System.nanoTime()
                val reachable = runCatching { address.isReachable(2500) }.getOrDefault(false)
                val ms = (System.nanoTime() - start) / 1_000_000
                emit("${index + 1}: ${if (reachable) "نجح" else "لا استجابة"} — ${ms}ms")
            }
        }
        if (output.isBlank()) "لا توجد نتائج." else output.toString().trim()
    }

    suspend fun dns(host: String): String = withContext(Dispatchers.IO) {
        val clean = host.trim().removePrefix("https://").removePrefix("http://").substringBefore('/')
        require(clean.isNotBlank()) { "اكتب اسم النطاق" }
        val addresses = InetAddress.getAllByName(clean)
        buildString {
            appendLine("DNS LOOKUP")
            appendLine("الهدف: $clean")
            appendLine("──────────────")
            addresses.forEachIndexed { index, address ->
                appendLine("${index + 1}. ${address.hostAddress}")
                appendLine("   النوع: ${address.javaClass.simpleName.removeSuffix("Address")}")
                runCatching { address.canonicalHostName }
                    .getOrNull()
                    ?.takeIf { it != address.hostAddress }
                    ?.let { appendLine("   الاسم القانوني: $it") }
            }
            appendLine("──────────────")
            appendLine("العدد: ${addresses.size} عنوان")
        }
    }

    suspend fun scanPorts(host: String, portsText: String): String = withContext(Dispatchers.IO) {
        val clean = host.trim().removePrefix("https://").removePrefix("http://").substringBefore('/')
        require(clean.isNotBlank()) { "اكتب اسم المضيف أو عنوان IP" }
        val ports = (portsText.ifBlank { "22,53,80,443,8080,8443" })
            .split(',', ' ', '،')
            .mapNotNull { it.trim().toIntOrNull() }
            .filter { it in 1..65535 }
            .distinct()
            .take(32)
        require(ports.isNotEmpty()) { "أدخل منفذًا واحدًا على الأقل" }
        val results = coroutineScope {
            ports.map { port ->
                async {
                    val start = System.nanoTime()
                    val open = runCatching {
                        Socket().use { socket ->
                            socket.connect(InetSocketAddress(clean, port), 1200)
                        }
                        true
                    }.getOrDefault(false)
                    Triple(port, open, (System.nanoTime() - start) / 1_000_000)
                }
            }.awaitAll()
        }.sortedBy { it.first }
        buildString {
            appendLine("PORT SCAN")
            appendLine("الهدف: $clean")
            appendLine("──────────────")
            results.forEach { (port, open, ms) ->
                appendLine("${if (open) "●" else "○"} المنفذ $port  ${if (open) "مفتوح" else "مغلق/مفلتر"}  (${ms}ms)")
            }
            appendLine("──────────────")
            appendLine("المفتوح: ${results.count { it.second }} من ${results.size}")
        }
    }

    suspend fun httpInspect(rawUrl: String): String = withContext(Dispatchers.IO) {
        var url = rawUrl.trim()
        require(url.isNotBlank()) { "اكتب رابطًا" }
        if (!url.startsWith("http://") && !url.startsWith("https://")) url = "https://$url"
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "NT-Network-Toolkit/1.0")
            .build()
        val started = System.nanoTime()
        client.newCall(request).execute().use { response ->
            val elapsed = (System.nanoTime() - started) / 1_000_000
            buildString {
                appendLine("HTTP INSPECTOR")
                appendLine("${response.request.url}")
                appendLine("──────────────")
                appendLine("الحالة: ${response.code} ${response.message}")
                appendLine("البروتوكول: ${response.protocol}")
                appendLine("الزمن: ${elapsed}ms")
                appendLine("الأمان: ${if (response.request.url.isHttps) "HTTPS مشفر" else "HTTP غير مشفر"}")
                appendLine("──────────────")
                response.headers.names().sorted().forEach { name ->
                    appendLine("$name: ${response.headers.values(name).joinToString(", ")}")
                }
            }.trim()
        }
    }

    fun subnet(cidr: String): String {
        val value = cidr.trim()
        val parts = value.split('/')
        require(parts.size == 2) { "اكتب الصيغة مثل 192.168.1.10/24" }
        val octets = parts[0].split('.')
        require(octets.size == 4) { "عنوان IPv4 غير صالح" }
        val ip = octets.fold(0L) { acc, part ->
            val n = part.toIntOrNull() ?: error("عنوان IPv4 غير صالح")
            require(n in 0..255) { "كل جزء يجب أن يكون بين 0 و255" }
            (acc shl 8) or n.toLong()
        }
        val prefix = parts[1].toIntOrNull() ?: error("بادئة CIDR غير صالحة")
        require(prefix in 0..32) { "بادئة CIDR يجب أن تكون بين 0 و32" }
        val mask = when (prefix) {
            0 -> 0L
            else -> (0xFFFFFFFFL shl (32 - prefix)) and 0xFFFFFFFFL
        }
        val network = ip and mask
        val broadcast = network or (mask xor 0xFFFFFFFFL)
        val first = if (prefix >= 31) network else network + 1
        val last = if (prefix >= 31) broadcast else broadcast - 1
        val hosts = when {
            prefix == 32 -> 1L
            prefix == 31 -> 2L
            else -> (broadcast - network - 1).coerceAtLeast(0)
        }
        fun format(v: Long): String = listOf(24, 16, 8, 0).joinToString(".") { shift ->
            ((v shr shift) and 0xFF).toString()
        }
        return buildString {
            appendLine("SUBNET CALCULATOR")
            appendLine("المدخل: $value")
            appendLine("──────────────")
            appendLine("عنوان الشبكة: ${format(network)}")
            appendLine("قناع الشبكة: ${format(mask)}")
            appendLine("البث: ${format(broadcast)}")
            appendLine("أول مضيف: ${format(first)}")
            appendLine("آخر مضيف: ${format(last)}")
            appendLine("عدد المضيفين: $hosts")
            appendLine("نطاق CIDR: /$prefix")
        }.trim()
    }

    fun codec(input: String, mode: String): String {
        require(input.isNotEmpty()) { "اكتب نصًا أولًا" }
        return when (mode) {
            "url_encode" -> URLEncoder.encode(input, "UTF-8")
            "url_decode" -> URLDecoder.decode(input, "UTF-8")
            "base64_encode" -> Base64.encodeToString(input.toByteArray(), Base64.NO_WRAP)
            "base64_decode" -> String(Base64.decode(input, Base64.DEFAULT), Charsets.UTF_8)
            "hex_encode" -> input.toByteArray().joinToString(" ") { "%02X".format(it) }
            else -> error("وضع غير معروف")
        }
    }

    fun hash(input: String): String {
        require(input.isNotEmpty()) { "اكتب نصًا أولًا" }
        fun digest(algorithm: String): String = MessageDigest.getInstance(algorithm)
            .digest(input.toByteArray())
            .joinToString("") { "%02x".format(it) }
        return buildString {
            appendLine("SHA-256")
            appendLine(digest("SHA-256"))
            appendLine()
            appendLine("SHA-1")
            appendLine(digest("SHA-1"))
            appendLine()
            appendLine("MD5")
            appendLine(digest("MD5"))
        }.trim()
    }
}
