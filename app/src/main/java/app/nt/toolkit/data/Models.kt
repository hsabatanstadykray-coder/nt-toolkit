package app.nt.toolkit.data

data class NetworkSnapshot(
    val connected: Boolean = false,
    val transport: String = "غير متصل",
    val localIp: String = "—",
    val gateway: String = "—",
    val dnsServers: List<String> = emptyList(),
    val interfaceName: String = "—",
    val vpn: Boolean = false,
    val metered: Boolean = false,
    val wifiSignal: Int? = null
)

data class PublicIpInfo(
    val ip: String = "—",
    val country: String = "—",
    val city: String = "—",
    val isp: String = "—",
    val timezone: String = "—",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val error: String? = null
)

data class HistoryItem(
    val id: Long,
    val toolId: String,
    val toolName: String,
    val summary: String,
    val timestamp: Long
)

data class SpeedResult(
    val mbps: Double,
    val bytes: Long,
    val millis: Long,
    val latencyMs: Long
)
