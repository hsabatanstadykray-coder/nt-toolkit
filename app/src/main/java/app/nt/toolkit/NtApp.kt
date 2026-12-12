package app.nt.toolkit

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.nt.toolkit.data.HistoryStore
import app.nt.toolkit.data.NetworkSnapshot
import app.nt.toolkit.data.PublicIpInfo
import app.nt.toolkit.data.SettingsStore
import app.nt.toolkit.network.NetworkRepository
import app.nt.toolkit.ui.components.AuroraBackground
import app.nt.toolkit.ui.screens.HistoryScreen
import app.nt.toolkit.ui.screens.HomeScreen
import app.nt.toolkit.ui.screens.SettingsScreen
import app.nt.toolkit.ui.screens.SplashScreen
import app.nt.toolkit.ui.screens.ToolDetailScreen
import app.nt.toolkit.ui.screens.ToolsScreen
import app.nt.toolkit.ui.theme.NtTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers

private enum class MainTab(val label: String, val icon: ImageVector) {
    HOME("الرئيسية", Icons.Rounded.Home),
    TOOLS("الأدوات", Icons.Rounded.Apps),
    HISTORY("السجل", Icons.Rounded.History),
    SETTINGS("الإعدادات", Icons.Rounded.Settings)
}

@Composable
fun NtApp() {
    val context = LocalContext.current.applicationContext
    val settings = remember { SettingsStore(context) }
    val historyStore = remember { HistoryStore(context) }
    val repository = remember { NetworkRepository(context) }
    val scope = rememberCoroutineScope()

    var showSplash by remember { mutableStateOf(true) }
    var tab by rememberSaveable { mutableStateOf(MainTab.HOME) }
    var activeTool by rememberSaveable { mutableStateOf<String?>(null) }
    var snapshot by remember { mutableStateOf(NetworkSnapshot()) }
    var publicIp by remember { mutableStateOf(PublicIpInfo()) }
    var refreshing by remember { mutableStateOf(false) }

    fun refresh() {
        if (refreshing) return
        refreshing = true
        scope.launch {
            snapshot = withContext(Dispatchers.Default) { repository.snapshot() }
            publicIp = repository.publicIp()
            refreshing = false
        }
    }

    fun openTool(id: String) {
        if (id == "all") {
            tab = MainTab.TOOLS
        } else {
            activeTool = id
        }
    }

    LaunchedEffect(Unit) { refresh() }
    LaunchedEffect(settings.autoRefresh) {
        while (settings.autoRefresh) {
            delay(30_000)
            if (settings.autoRefresh) snapshot = withContext(Dispatchers.Default) { repository.snapshot() }
        }
    }

    NtTheme(settings) {
        if (showSplash) {
            SplashScreen { showSplash = false }
        } else {
            AuroraBackground(animations = settings.animations) {
                Scaffold(
                    containerColor = Color.Transparent,
                    bottomBar = {
                        if (activeTool == null) {
                            NtBottomBar(selected = tab, onSelect = { tab = it })
                        }
                    }
                ) { innerPadding ->
                    AnimatedContent(
                        targetState = activeTool,
                        transitionSpec = {
                            if (targetState != null) {
                                (slideInHorizontally { it / 3 } + fadeIn()) togetherWith
                                    (slideOutHorizontally { -it / 6 } + fadeOut())
                            } else {
                                (slideInHorizontally { -it / 5 } + fadeIn()) togetherWith
                                    (slideOutHorizontally { it / 6 } + fadeOut())
                            }
                        },
                        label = "tool-detail"
                    ) { tool ->
                        if (tool != null) {
                            Box(Modifier.fillMaxSize().padding(innerPadding)) {
                                ToolDetailScreen(
                                    toolId = tool,
                                    snapshot = snapshot,
                                    publicIp = publicIp,
                                    repository = repository,
                                    historyStore = historyStore,
                                    keepHistory = settings.keepHistory,
                                    haptics = settings.haptics,
                                    onBack = { activeTool = null }
                                )
                            }
                        } else {
                            Box(Modifier.fillMaxSize().padding(innerPadding)) {
                                AnimatedContent(targetState = tab, label = "main-tab") { current ->
                                    when (current) {
                                        MainTab.HOME -> HomeScreen(
                                            snapshot = snapshot,
                                            publicIp = publicIp,
                                            refreshing = refreshing,
                                            history = historyStore.items,
                                            onRefresh = { refresh() },
                                            onOpenTool = { openTool(it) },
                                            onOpenHistory = { tab = MainTab.HISTORY },
                                            onOpenSettings = { tab = MainTab.SETTINGS }
                                        )
                                        MainTab.TOOLS -> ToolsScreen(onOpenTool = { activeTool = it })
                                        MainTab.HISTORY -> HistoryScreen(
                                            historyStore = historyStore,
                                            onOpenTool = { activeTool = it }
                                        )
                                        MainTab.SETTINGS -> SettingsScreen(
                                            settings = settings,
                                            historyStore = historyStore,
                                            diagnostics = diagnostics(snapshot, publicIp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NtBottomBar(selected: MainTab, onSelect: (MainTab) -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        tonalElevation = 0.dp,
        shadowElevation = 12.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MainTab.entries.forEach { item ->
                val active = selected == item
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(17.dp))
                        .clickable { onSelect(item) }
                        .padding(vertical = 7.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(11.dp))
                            .background(if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f) else Color.Transparent)
                            .padding(horizontal = 13.dp, vertical = 5.dp)
                    ) {
                        Icon(
                            item.icon,
                            item.label,
                            tint = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    Text(
                        item.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}

private fun diagnostics(snapshot: NetworkSnapshot, publicIp: PublicIpInfo): String = buildString {
    appendLine("NT — تشخيص الشبكة")
    appendLine("────────────────")
    appendLine("الحالة: ${if (snapshot.connected) "متصل" else "غير متصل"}")
    appendLine("الاتصال: ${snapshot.transport}")
    appendLine("الواجهة: ${snapshot.interfaceName}")
    appendLine("IP المحلي: ${snapshot.localIp}")
    appendLine("IP العام: ${if (publicIp.ip == "—") "غير متاح" else publicIp.ip}")
    appendLine("البوابة: ${snapshot.gateway}")
    appendLine("DNS: ${snapshot.dnsServers.joinToString(", ").ifBlank { "—" }}")
    appendLine("VPN: ${if (snapshot.vpn) "نشط" else "غير نشط"}")
    append("محدود البيانات: ${if (snapshot.metered) "نعم" else "لا"}")
}
