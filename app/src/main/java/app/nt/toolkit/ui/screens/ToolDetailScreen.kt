package app.nt.toolkit.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import app.nt.toolkit.data.HistoryStore
import app.nt.toolkit.data.NetworkSnapshot
import app.nt.toolkit.data.PublicIpInfo
import app.nt.toolkit.network.NetworkRepository
import app.nt.toolkit.network.ToolRunner
import app.nt.toolkit.ui.NtTool
import app.nt.toolkit.ui.components.GlassCard
import app.nt.toolkit.ui.components.IconBadge
import app.nt.toolkit.ui.theme.NtMint
import app.nt.toolkit.ui.toolById
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun ToolDetailScreen(
    toolId: String,
    snapshot: NetworkSnapshot,
    publicIp: PublicIpInfo,
    repository: NetworkRepository,
    historyStore: HistoryStore,
    keepHistory: Boolean,
    haptics: Boolean,
    onBack: () -> Unit
) {
    val tool = toolById(toolId)
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var input by rememberSaveable(toolId) {
        mutableStateOf(
            when (toolId) {
                "ping" -> "8.8.8.8"
                "dns" -> "google.com"
                "ports" -> "example.com"
                "http" -> "https://example.com"
                "subnet" -> "192.168.1.10/24"
                "codec" -> "NT Network Toolkit"
                "hash" -> "NT"
                else -> ""
            }
        )
    }
    var ports by rememberSaveable(toolId) { mutableStateOf("22,53,80,443,8080,8443") }
    var count by rememberSaveable(toolId) { mutableIntStateOf(4) }
    var mode by rememberSaveable(toolId) { mutableStateOf("url_encode") }
    var result by rememberSaveable(toolId) { mutableStateOf("") }
    var running by remember { mutableStateOf(false) }
    var progress by remember { mutableIntStateOf(0) }

    LaunchedEffect(toolId) {
        if (toolId == "netinfo") result = snapshotText(snapshot, publicIp)
        if (toolId == "ip" && publicIp.ip != "—") result = publicIpText(publicIp)
    }
    LaunchedEffect(publicIp) {
        if (toolId == "ip" && result.isBlank()) result = publicIpText(publicIp)
    }

    fun triggerHaptic() {
        if (haptics) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    fun run() {
        if (running) return
        triggerHaptic()
        running = true
        progress = 0
        if (toolId !in listOf("ip", "netinfo")) result = ""
        scope.launch {
            try {
                val output = when (toolId) {
                    "ping" -> ToolRunner.ping(input, count) { live -> result = live }
                    "dns" -> ToolRunner.dns(input)
                    "ports" -> ToolRunner.scanPorts(input, ports)
                    "http" -> ToolRunner.httpInspect(input)
                    "speed" -> {
                        val speed = repository.speedTest { progress = it }
                        "SPEED TEST\n──────────────\n" +
                            "سرعة التنزيل: ${String.format(Locale.US, "%.2f", speed.mbps)} Mbps\n" +
                            "البيانات: ${String.format(Locale.US, "%.2f", speed.bytes / 1_000_000.0)} MB\n" +
                            "زمن الاستجابة الأولي: ${speed.latencyMs}ms\n" +
                            "المدة: ${"%.2f".format(Locale.US, speed.millis / 1000.0)} ثانية"
                    }
                    "subnet" -> ToolRunner.subnet(input)
                    "codec" -> ToolRunner.codec(input, mode)
                    "hash" -> ToolRunner.hash(input)
                    "ip" -> publicIpText(repository.publicIp())
                    "netinfo" -> snapshotText(repository.snapshot(), publicIp)
                    else -> "أداة غير معروفة"
                }
                result = output
                if (keepHistory) historyStore.add(toolId, tool.title, summaryFor(toolId, output))
            } catch (t: Throwable) {
                result = "تعذر إكمال العملية\n──────────────\n${t.message ?: "حدث خطأ غير متوقع"}"
            } finally {
                running = false
                progress = 100
            }
        }
    }

    Column(
        modifier = Modifier
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Rounded.ArrowBack, "رجوع", tint = MaterialTheme.colorScheme.onBackground)
            }
            Spacer(Modifier.width(2.dp))
            IconBadge(tool.icon, tool.color, size = 44)
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(tool.title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
                Text(tool.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        InputCard(
            tool = tool,
            input = input,
            onInput = { input = it },
            ports = ports,
            onPorts = { ports = it },
            count = count,
            onCount = { count = it },
            mode = mode,
            onMode = { mode = it }
        )

        Button(
            onClick = ::run,
            enabled = !running,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = tool.color,
                contentColor = Color(0xFF041412),
                disabledContainerColor = tool.color.copy(alpha = 0.42f)
            ),
            contentPadding = PaddingValues(horizontal = 18.dp)
        ) {
            if (running) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = Color(0xFF041412)
                )
                Spacer(Modifier.width(10.dp))
                Text("جاري التنفيذ…", fontWeight = FontWeight.Bold)
            } else {
                Icon(Icons.Rounded.PlayArrow, null, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (result.isBlank()) "تشغيل الأداة" else "إعادة التشغيل", fontWeight = FontWeight.Bold)
            }
        }

        if (toolId == "speed" && running) {
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Row {
                    Text("تنزيل بيانات الاختبار", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.weight(1f))
                    Text("$progress%", style = MaterialTheme.typography.labelMedium, color = tool.color)
                }
                LinearProgressIndicator(
                    progress = { progress / 100f },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                    color = tool.color,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }
        }

        AnimatedVisibility(
            visible = result.isNotBlank() || running,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            ResultCard(
                result = result.ifBlank { "جاري جمع النتائج…" },
                color = tool.color,
                running = running,
                onCopy = {
                    clipboard.setText(AnnotatedString(result))
                    triggerHaptic()
                },
                onShare = {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "NT — ${tool.title}")
                        putExtra(Intent.EXTRA_TEXT, result)
                    }
                    context.startActivity(Intent.createChooser(intent, "مشاركة النتيجة"))
                }
            )
        }

        TipCard(toolId)
    }
}

@Composable
private fun InputCard(
    tool: NtTool,
    input: String,
    onInput: (String) -> Unit,
    ports: String,
    onPorts: (String) -> Unit,
    count: Int,
    onCount: (Int) -> Unit,
    mode: String,
    onMode: (String) -> Unit
) {
    if (tool.id in listOf("speed", "ip", "netinfo")) {
        GlassCard(Modifier.fillMaxWidth()) {
            Row(Modifier.padding(17.dp), verticalAlignment = Alignment.CenterVertically) {
                IconBadge(tool.icon, tool.color, size = 44)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        when (tool.id) {
                            "speed" -> "جاهز لاختبار السرعة"
                            "ip" -> "معلومات عنوانك العام"
                            else -> "لقطة مباشرة من الشبكة"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        when (tool.id) {
                            "speed" -> "سيتم تنزيل ملف اختبار مؤقت لقياس سرعة التنزيل."
                            "ip" -> "استعلام واحد لجلب IP والموقع والمزود."
                            else -> "بدون إدخال؛ اضغط تشغيل أو انتقل للتحديث."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        return
    }

    GlassCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("المدخلات", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            OutlinedTextField(
                value = input,
                onValueChange = onInput,
                modifier = Modifier.fillMaxWidth(),
                label = {
                    Text(
                        when (tool.id) {
                            "ping", "ports" -> "المضيف أو عنوان IP"
                            "dns" -> "اسم النطاق"
                            "http" -> "الرابط"
                            "subnet" -> "عنوان CIDR"
                            "codec", "hash" -> "النص"
                            else -> "القيمة"
                        }
                    )
                },
                placeholder = {
                    Text(
                        when (tool.id) {
                            "ping", "ports" -> "8.8.8.8"
                            "dns" -> "example.com"
                            "http" -> "https://example.com"
                            "subnet" -> "192.168.1.10/24"
                            "codec" -> "نص للترميز أو الفك"
                            "hash" -> "نص لحساب البصمة"
                            else -> ""
                        }
                    )
                },
                shape = RoundedCornerShape(16.dp),
                minLines = if (tool.id == "codec" || tool.id == "hash") 3 else 1,
                maxLines = if (tool.id == "codec" || tool.id == "hash") 6 else 1,
                singleLine = tool.id !in listOf("codec", "hash")
            )
            if (tool.id == "ping") {
                Text("عدد المحاولات", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(4, 8, 12).forEach { value ->
                        FilterChip(
                            selected = count == value,
                            onClick = { onCount(value) },
                            label = { Text("$value") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = tool.color.copy(alpha = 0.18f),
                                selectedLabelColor = tool.color
                            )
                        )
                    }
                }
            }
            if (tool.id == "ports") {
                OutlinedTextField(
                    value = ports,
                    onValueChange = onPorts,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("المنافذ (مفصولة بفواصل)") },
                    placeholder = { Text("22,80,443") },
                    shape = RoundedCornerShape(16.dp),
                    singleLine = true
                )
            }
            if (tool.id == "codec") {
                Text("نوع العملية", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CodecChip("URL ترميز", "url_encode", mode, tool.color, onMode, Modifier.weight(1f))
                        CodecChip("URL فك", "url_decode", mode, tool.color, onMode, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CodecChip("Base64 ترميز", "base64_encode", mode, tool.color, onMode, Modifier.weight(1f))
                        CodecChip("Base64 فك", "base64_decode", mode, tool.color, onMode, Modifier.weight(1f))
                    }
                    CodecChip("Hex ترميز", "hex_encode", mode, tool.color, onMode, Modifier.fillMaxWidth())
                }
            }
        }
    }
}

@Composable
private fun CodecChip(
    label: String,
    value: String,
    selected: String,
    color: Color,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    FilterChip(
        selected = selected == value,
        onClick = { onSelect(value) },
        label = { Text(label, maxLines = 1) },
        modifier = modifier,
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = color.copy(alpha = 0.18f),
            selectedLabelColor = color
        )
    )
}

@Composable
private fun ResultCard(
    result: String,
    color: Color,
    running: Boolean,
    onCopy: () -> Unit,
    onShare: () -> Unit
) {
    GlassCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("النتيجة", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.weight(1f))
                if (running) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = color)
                } else {
                    IconButton(onClick = onCopy) {
                        Icon(Icons.Rounded.ContentCopy, "نسخ", tint = color, modifier = Modifier.size(19.dp))
                    }
                    IconButton(onClick = onShare) {
                        Icon(Icons.Rounded.Share, "مشاركة", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(19.dp))
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                    .padding(14.dp)
            ) {
                Text(
                    text = result,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    lineHeight = 19.sp
                )
            }
        }
    }
}

@Composable
private fun TipCard(toolId: String) {
    val tip = when (toolId) {
        "ping" -> "قد يمنع بعض المضيفين طلبات ICMP؛ إذا لم يصل رد النظامي فسيتم التحقق عبر TCP."
        "dns" -> "الاسم قد يرجع عدة عناوين IPv4 وIPv6. استخدمه للتأكد من أن النطاق يُحلل صحيحًا."
        "ports" -> "الفحص يغطي المنافذ الشائعة فقط. لا تفحص شبكة لا تملك صلاحية فحصها."
        "http" -> "يعرض الحالة والبروتوكول والترويسات؛ مناسب لفحص إعدادات المواقع وCDN."
        "speed" -> "السرعة تتأثر بالشبكة والخادم. كرر الاختبار للحصول على قراءة أفضل."
        "subnet" -> "أدخل عنوانًا مع البادئة مثل 192.168.1.10/24 لحساب تفاصيل الشبكة الفرعية."
        "codec" -> "الترميز مناسب للروابط وBase64؛ لا تستخدمه لتشفير كلمات المرور."
        "hash" -> "البصمات أحادية الاتجاه. SHA-256 هو الخيار الأفضل للتحقق من سلامة النص."
        "ip" -> "المعلومات من خدمة ipwho.is وقد تختلف دقة الموقع حسب مزود الإنترنت."
        else -> "عنوان IP المحلي هو عنوان جهازك داخل الشبكة، وليس عنوانك العام على الإنترنت."
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(NtMint.copy(alpha = 0.055f))
            .padding(14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(Icons.Rounded.Info, null, tint = NtMint, modifier = Modifier.size(17.dp))
        Spacer(Modifier.width(8.dp))
        Text(tip, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun publicIpText(info: PublicIpInfo): String {
    if (info.error != null) return "IP LOOKUP\n──────────────\n${info.error}"
    return buildString {
        appendLine("IP LOOKUP")
        appendLine("──────────────")
        appendLine("العنوان العام: ${info.ip}")
        appendLine("الدولة: ${info.country}")
        appendLine("المدينة: ${info.city}")
        appendLine("المزود: ${info.isp}")
        appendLine("المنطقة الزمنية: ${info.timezone}")
        if (info.latitude != null && info.longitude != null) {
            appendLine(String.format(Locale.US, "الإحداثيات: %.4f, %.4f", info.latitude, info.longitude))
        }
    }.trim()
}

private fun snapshotText(snapshot: NetworkSnapshot, info: PublicIpInfo): String = buildString {
    appendLine("NETWORK INFO")
    appendLine("──────────────")
    appendLine("الحالة: ${if (snapshot.connected) "متصل" else "غير متصل"}")
    appendLine("نوع الاتصال: ${snapshot.transport}")
    appendLine("الواجهة: ${snapshot.interfaceName}")
    appendLine("IP المحلي: ${snapshot.localIp}")
    appendLine("IP العام: ${if (info.ip == "—") "غير متاح" else info.ip}")
    appendLine("البوابة: ${snapshot.gateway}")
    appendLine("DNS: ${snapshot.dnsServers.joinToString(", ").ifBlank { "—" }}")
    appendLine("VPN: ${if (snapshot.vpn) "نشط" else "غير نشط"}")
    appendLine("شبكة محدودة: ${if (snapshot.metered) "نعم" else "لا"}")
    snapshot.wifiSignal?.let { appendLine("إشارة Wi‑Fi: $it/4") }
}.trim()

private fun summaryFor(toolId: String, output: String): String = when (toolId) {
    "speed" -> output.lineSequence().firstOrNull { it.contains("سرعة التنزيل") } ?: output
    "ip" -> output.lineSequence().firstOrNull { it.contains("العنوان العام") } ?: output
    "netinfo" -> output.lineSequence().firstOrNull { it.contains("IP المحلي") } ?: output
    else -> output.lineSequence().filter { it.isNotBlank() && !it.startsWith("─") }.drop(1).firstOrNull() ?: output
}
