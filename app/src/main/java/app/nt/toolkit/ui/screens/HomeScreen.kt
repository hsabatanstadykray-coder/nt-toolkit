package app.nt.toolkit.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.nt.toolkit.data.HistoryItem
import app.nt.toolkit.data.NetworkSnapshot
import app.nt.toolkit.data.PublicIpInfo
import app.nt.toolkit.ui.NtTool
import app.nt.toolkit.ui.components.GlassCard
import app.nt.toolkit.ui.components.IconBadge
import app.nt.toolkit.ui.components.MetricCell
import app.nt.toolkit.ui.components.NtLogo
import app.nt.toolkit.ui.components.SectionTitle
import app.nt.toolkit.ui.components.StatusPill
import app.nt.toolkit.ui.theme.NtAmber
import app.nt.toolkit.ui.theme.NtMint
import app.nt.toolkit.ui.theme.NtRose
import app.nt.toolkit.ui.theme.NtSky
import app.nt.toolkit.ui.theme.NtViolet
import app.nt.toolkit.ui.toolById
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    snapshot: NetworkSnapshot,
    publicIp: PublicIpInfo,
    refreshing: Boolean,
    history: List<HistoryItem>,
    onRefresh: () -> Unit,
    onOpenTool: (String) -> Unit,
    onOpenHistory: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val rotation by animateFloatAsState(
        targetValue = if (refreshing) 360f else 0f,
        animationSpec = tween(700),
        label = "refresh"
    )
    LazyColumn(
        modifier = Modifier.statusBarsPadding(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                NtLogo(size = 46)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("NT", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
                    Text(
                        "Network Toolkit",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        letterSpacing = 0.8.sp
                    )
                }
                IconButton(onClick = onOpenSettings) {
                    Icon(Icons.Rounded.Settings, "الإعدادات", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = onRefresh, enabled = !refreshing) {
                    Icon(
                        Icons.Rounded.Refresh,
                        "تحديث",
                        tint = if (refreshing) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.rotate(rotation)
                    )
                }
            }
        }

        item {
            HeroCard(snapshot = snapshot, publicIp = publicIp, onRefresh = onRefresh, refreshing = refreshing)
        }

        item {
            SectionTitle("أدوات سريعة", "الكل", onAction = { onOpenTool("all") })
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickToolCard(toolById("ping"), Modifier.weight(1f)) { onOpenTool("ping") }
                    QuickToolCard(toolById("dns"), Modifier.weight(1f)) { onOpenTool("dns") }
                    QuickToolCard(toolById("ports"), Modifier.weight(1f)) { onOpenTool("ports") }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickToolCard(toolById("http"), Modifier.weight(1f)) { onOpenTool("http") }
                    QuickToolCard(toolById("speed"), Modifier.weight(1f)) { onOpenTool("speed") }
                    QuickToolCard(toolById("subnet"), Modifier.weight(1f)) { onOpenTool("subnet") }
                }
            }
        }

        item {
            SectionTitle("حالة الشبكة")
            GlassCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    HealthRow(
                        icon = Icons.Rounded.Wifi,
                        title = "الاتصال",
                        value = if (snapshot.connected) "متصل عبر ${snapshot.transport}" else "لا يوجد اتصال",
                        good = snapshot.connected,
                        color = NtMint
                    )
                    HealthRow(
                        icon = Icons.Rounded.Dns,
                        title = "خوادم DNS",
                        value = if (snapshot.dnsServers.isEmpty()) "غير متاحة" else "${snapshot.dnsServers.size} خادم",
                        good = snapshot.dnsServers.isNotEmpty(),
                        color = NtSky
                    )
                    HealthRow(
                        icon = Icons.Rounded.Speed,
                        title = "نوع الشبكة",
                        value = if (snapshot.metered) "شبكة محدودة البيانات" else "شبكة غير محدودة",
                        good = !snapshot.metered,
                        color = NtAmber
                    )
                    HealthRow(
                        icon = Icons.Rounded.Shield,
                        title = "الحماية",
                        value = if (snapshot.vpn) "VPN نشط" else "بدون VPN",
                        good = true,
                        color = if (snapshot.vpn) NtMint else NtViolet
                    )
                }
            }
        }

        item {
            SectionTitle("آخر النشاطات", "السجل", onAction = onOpenHistory)
            if (history.isEmpty()) {
                EmptyHistory(onOpenTool)
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    history.take(3).forEach { item -> HistoryMiniRow(item, onOpenTool) }
                }
            }
        }
    }
}

@Composable
private fun HeroCard(
    snapshot: NetworkSnapshot,
    publicIp: PublicIpInfo,
    onRefresh: () -> Unit,
    refreshing: Boolean
) {
    val shape = RoundedCornerShape(28.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF0B253C), Color(0xFF0D3D4A), Color(0xFF122A46))
                )
            )
            .clickable(onClick = onRefresh)
            .padding(20.dp)
    ) {
        Box(
            Modifier
                .size(180.dp)
                .align(Alignment.TopEnd)
                .clip(CircleShape)
                .background(NtMint.copy(alpha = 0.08f))
        )
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusPill(
                    text = if (snapshot.connected) "متصل" else "غير متصل",
                    color = if (snapshot.connected) NtMint else NtRose,
                    icon = if (snapshot.connected) Icons.Rounded.Bolt else Icons.Rounded.ErrorOutline
                )
                Spacer(Modifier.weight(1f))
                StatusPill(
                    text = snapshot.transport,
                    color = Color(0xFFBCE9FF),
                    icon = Icons.Rounded.Wifi
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    "شبكتك،\nتحت السيطرة.",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color(0xFFF7FBFF),
                    fontWeight = FontWeight.Black,
                    lineHeight = 33.sp
                )
                Text(
                    if (refreshing) "جاري تحديث بيانات الشبكة…" else "تشخيص، سرعة، وأدوات شبكة في مكان واحد",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFB5CCDB)
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White.copy(alpha = 0.07f))
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MetricCell(
                    "IP العام",
                    when {
                        publicIp.error != null -> "غير متاح"
                        publicIp.ip == "—" -> "جارٍ الجلب…"
                        else -> publicIp.ip
                    },
                    Modifier.weight(1f),
                    Color.White
                )
                Box(Modifier.width(1.dp).height(30.dp).background(Color.White.copy(alpha = 0.12f)))
                MetricCell("IP المحلي", snapshot.localIp, Modifier.weight(1f).padding(start = 14.dp), Color.White)
                Box(Modifier.width(1.dp).height(30.dp).background(Color.White.copy(alpha = 0.12f)))
                MetricCell(
                    "الإشارة",
                    snapshot.wifiSignal?.let { "$it/4" } ?: "—",
                    Modifier.weight(0.65f).padding(start = 14.dp),
                    NtMint
                )
            }
        }
    }
}

@Composable
private fun QuickToolCard(tool: NtTool, modifier: Modifier = Modifier, onClick: () -> Unit) {
    GlassCard(modifier = modifier.clickable(onClick = onClick)) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            IconBadge(tool.icon, tool.color, size = 40)
            Text(
                tool.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                tool.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
private fun HealthRow(
    icon: ImageVector,
    title: String,
    value: String,
    good: Boolean,
    color: Color
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(color.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = color, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(value, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(
            if (good) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
            null,
            tint = if (good) NtMint else NtRose,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun HistoryMiniRow(item: HistoryItem, onOpenTool: (String) -> Unit) {
    val tool = toolById(item.toolId)
    GlassCard(Modifier.fillMaxWidth().clickable { onOpenTool(item.toolId) }) {
        Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
            IconBadge(tool.icon, tool.color, size = 38)
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(item.toolName, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                Text(
                    item.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                SimpleDateFormat("HH:mm", Locale("ar")).format(Date(item.timestamp)),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun EmptyHistory(onOpenTool: (String) -> Unit) {
    GlassCard(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            IconBadge(Icons.Rounded.History, MaterialTheme.colorScheme.primary, size = 42)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("سجلك نظيف", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                Text("ابدأ بأداة وستظهر نتائجها هنا.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.Rounded.KeyboardArrowLeft, null, tint = MaterialTheme.colorScheme.primary)
        }
    }
}
