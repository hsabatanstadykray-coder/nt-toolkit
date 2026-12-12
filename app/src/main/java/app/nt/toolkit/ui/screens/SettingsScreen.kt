package app.nt.toolkit.ui.screens

import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.nt.toolkit.data.AccentColor
import app.nt.toolkit.data.HistoryStore
import app.nt.toolkit.data.SettingsStore
import app.nt.toolkit.data.ThemeMode
import app.nt.toolkit.ui.components.GlassCard
import app.nt.toolkit.ui.components.IconBadge
import app.nt.toolkit.ui.components.NtLogo
import app.nt.toolkit.ui.components.SectionTitle
import app.nt.toolkit.ui.theme.NtMint
import app.nt.toolkit.ui.theme.NtRose
import app.nt.toolkit.ui.theme.accentColor

@Composable
fun SettingsScreen(
    settings: SettingsStore,
    historyStore: HistoryStore,
    diagnostics: String
) {
    val context = LocalContext.current
    var confirmClear by remember { mutableStateOf(false) }
    val version = remember {
        runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        }.getOrNull() ?: "1.0.0"
    }

    LazyColumn(
        modifier = Modifier.statusBarsPadding(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 30.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("الإعدادات", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
                    Text("خصص NT على ذوقك", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                NtLogo(size = 46)
            }
        }

        item { SectionTitle("المظهر") }
        item {
            GlassCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(17.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBadge(Icons.Rounded.Palette, accentColor(settings.accent), size = 42)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("وضع الثيم", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                            Text("داكن، فاتح، أو أسود عميق", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ThemeChip(ThemeMode.SYSTEM, settings, Modifier.weight(1f))
                            ThemeChip(ThemeMode.LIGHT, settings, Modifier.weight(1f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ThemeChip(ThemeMode.DARK, settings, Modifier.weight(1f))
                            ThemeChip(ThemeMode.AMOLED, settings, Modifier.weight(1f))
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("لون التمييز", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                            Text(settings.accent.label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AccentColor.entries.forEach { accent -> AccentDot(accent, settings) }
                        }
                    }
                    ToggleRow(
                        icon = Icons.Rounded.Palette,
                        title = "ألوان النظام",
                        subtitle = if (Build.VERSION.SDK_INT >= 31) "استخدام ألوان خلفية أندرويد" else "يتطلب أندرويد 12+",
                        checked = settings.dynamicColor,
                        enabled = Build.VERSION.SDK_INT >= 31,
                        color = NtMint,
                        onChecked = settings::updateDynamicColor
                    )
                }
            }
        }

        item { SectionTitle("التجربة") }
        item {
            GlassCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    ToggleRow(
                        icon = Icons.Rounded.Animation,
                        title = "الحركات",
                        subtitle = "خلفية متحركة وتأثيرات انتقال",
                        checked = settings.animations,
                        color = settings.accent.let(::accentColor),
                        onChecked = settings::updateAnimations
                    )
                    ToggleRow(
                        icon = Icons.Rounded.Vibration,
                        title = "الاهتزاز",
                        subtitle = "ردود لمس خفيفة عند التشغيل",
                        checked = settings.haptics,
                        color = settings.accent.let(::accentColor),
                        onChecked = settings::updateHaptics
                    )
                    ToggleRow(
                        icon = Icons.Rounded.Wifi,
                        title = "التحديث التلقائي",
                        subtitle = "تحديث معلومات الشبكة كل 30 ثانية",
                        checked = settings.autoRefresh,
                        color = settings.accent.let(::accentColor),
                        onChecked = settings::updateAutoRefresh
                    )
                    ToggleRow(
                        icon = Icons.Rounded.History,
                        title = "حفظ السجل",
                        subtitle = "حفظ نتائج الأدوات محليًا",
                        checked = settings.keepHistory,
                        color = settings.accent.let(::accentColor),
                        onChecked = settings::updateKeepHistory
                    )
                }
            }
        }

        item { SectionTitle("البيانات والخصوصية") }
        item {
            GlassCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBadge(Icons.Rounded.PrivacyTip, NtMint, size = 42)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("بياناتك تبقى معك", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                            Text(
                                "لا مفاتيح ولا حسابات. الاستعلامات تذهب مباشرة للخدمة التي تختارها.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        OutlinedButton(
                            onClick = {
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "NT — تشخيص الشبكة")
                                    putExtra(Intent.EXTRA_TEXT, diagnostics)
                                }
                                context.startActivity(Intent.createChooser(intent, "مشاركة التشخيص"))
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.Share, null, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("مشاركة التشخيص")
                        }
                        OutlinedButton(
                            onClick = { confirmClear = true },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = NtRose)
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, null, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("مسح السجل")
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("الإصدار $version", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.weight(1f))
                        Text("${historyStore.items.size} سجل محلي", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        item { SectionTitle("حول التطبيق") }
        item {
            GlassCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        NtLogo(size = 48)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("NT — Network Toolkit", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                            Text("تطبيق شبكة أصلي بـ Kotlin وJetpack Compose", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        OutlinedButton(
                            onClick = {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/hsabatanstadykray-coder/nt-toolkit")))
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.OpenInNew, null, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("GitHub")
                        }
                        OutlinedButton(
                            onClick = { settings.resetAppearance() },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.Refresh, null, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("استعادة المظهر")
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Info, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("صُنع بعناية ليكون سريعًا وواضحًا وبدون إعلانات.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("مسح سجل الأدوات؟") },
            text = { Text("سيتم حذف ${historyStore.items.size} نتيجة محفوظة محليًا. الإعدادات لن تتأثر.") },
            confirmButton = {
                Button(
                    onClick = {
                        historyStore.clear()
                        confirmClear = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NtRose)
                ) { Text("مسح") }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) { Text("إلغاء") }
            }
        )
    }
}

@Composable
private fun ThemeChip(mode: ThemeMode, settings: SettingsStore, modifier: Modifier = Modifier) {
    FilterChip(
        selected = settings.themeMode == mode,
        onClick = { settings.updateTheme(mode) },
        label = { Text(mode.label, maxLines = 1) },
        modifier = modifier,
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = accentColor(settings.accent).copy(alpha = 0.18f),
            selectedLabelColor = accentColor(settings.accent)
        )
    )
}

@Composable
private fun AccentDot(accent: AccentColor, settings: SettingsStore) {
    val color = accentColor(accent)
    val selected = settings.accent == accent
    Box(
        modifier = Modifier
            .size(27.dp)
            .clip(CircleShape)
            .background(color)
            .border(if (selected) 3.dp else 1.dp, if (selected) Color.White else Color.Transparent, CircleShape)
            .clickable { settings.updateAccent(accent) }
    )
}

@Composable
private fun ToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    color: Color,
    enabled: Boolean = true,
    onChecked: (Boolean) -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconBadge(icon, color, size = 42)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(
            checked = checked,
            onCheckedChange = onChecked,
            enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFF041412),
                checkedTrackColor = color
            )
        )
    }
}
