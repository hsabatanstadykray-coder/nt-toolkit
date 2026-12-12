package app.nt.toolkit.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Lan
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Router
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import app.nt.toolkit.ui.theme.NtAmber
import app.nt.toolkit.ui.theme.NtMint
import app.nt.toolkit.ui.theme.NtRose
import app.nt.toolkit.ui.theme.NtSky
import app.nt.toolkit.ui.theme.NtViolet

data class NtTool(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val color: Color
)

val ntTools = listOf(
    NtTool("ping", "اختبار Ping", "قياس الاستجابة ووصول المضيف", Icons.Rounded.Router, NtMint),
    NtTool("dns", "فحص DNS", "تحويل النطاقات وعرض العناوين", Icons.Rounded.Dns, NtSky),
    NtTool("ports", "فحص المنافذ", "اكتشاف المنافذ المفتوحة الشائعة", Icons.Rounded.Lan, NtViolet),
    NtTool("http", "فاحص HTTP", "الحالة والترويسات وزمن الاستجابة", Icons.Rounded.Language, NtAmber),
    NtTool("speed", "اختبار السرعة", "قياس سرعة التنزيل والاستجابة", Icons.Rounded.Speed, NtMint),
    NtTool("subnet", "حاسبة الشبكة", "حساب CIDR والنطاق والبث", Icons.Rounded.Calculate, NtSky),
    NtTool("codec", "ترميز وفك", "URL وBase64 وHex", Icons.Rounded.Code, NtViolet),
    NtTool("hash", "بصمات النص", "SHA-256 وSHA-1 وMD5", Icons.Rounded.Fingerprint, NtRose),
    NtTool("ip", "عنوان IP العام", "الموقع والمزود والمنطقة الزمنية", Icons.Rounded.Public, NtAmber),
    NtTool("netinfo", "معلومات الشبكة", "العنوان المحلي والبوابة وDNS", Icons.Rounded.Wifi, NtMint)
)

fun toolById(id: String): NtTool = ntTools.firstOrNull { it.id == id } ?: ntTools.first()
