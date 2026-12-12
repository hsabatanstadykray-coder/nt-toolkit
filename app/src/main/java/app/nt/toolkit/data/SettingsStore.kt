package app.nt.toolkit.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

enum class ThemeMode(val label: String) {
    SYSTEM("النظام"),
    LIGHT("فاتح"),
    DARK("داكن"),
    AMOLED("أسود عميق")
}

enum class AccentColor(val label: String) {
    MINT("نعناعي"),
    SKY("سماوي"),
    VIOLET("بنفسجي"),
    AMBER("ذهبي"),
    ROSE("وردي")
}

class SettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences("nt_settings", Context.MODE_PRIVATE)

    var themeMode by mutableStateOf(
        runCatching { ThemeMode.valueOf(prefs.getString("theme", ThemeMode.DARK.name)!!) }
            .getOrDefault(ThemeMode.DARK)
    )
        private set

    var accent by mutableStateOf(
        runCatching { AccentColor.valueOf(prefs.getString("accent", AccentColor.MINT.name)!!) }
            .getOrDefault(AccentColor.MINT)
    )
        private set

    var dynamicColor by mutableStateOf(prefs.getBoolean("dynamic_color", false))
        private set

    var animations by mutableStateOf(prefs.getBoolean("animations", true))
        private set

    var haptics by mutableStateOf(prefs.getBoolean("haptics", true))
        private set

    var autoRefresh by mutableStateOf(prefs.getBoolean("auto_refresh", true))
        private set

    var keepHistory by mutableStateOf(prefs.getBoolean("keep_history", true))
        private set

    fun updateTheme(value: ThemeMode) {
        themeMode = value
        prefs.edit().putString("theme", value.name).apply()
    }

    fun updateAccent(value: AccentColor) {
        accent = value
        prefs.edit().putString("accent", value.name).apply()
    }

    fun updateDynamicColor(value: Boolean) {
        dynamicColor = value
        prefs.edit().putBoolean("dynamic_color", value).apply()
    }

    fun updateAnimations(value: Boolean) {
        animations = value
        prefs.edit().putBoolean("animations", value).apply()
    }

    fun updateHaptics(value: Boolean) {
        haptics = value
        prefs.edit().putBoolean("haptics", value).apply()
    }

    fun updateAutoRefresh(value: Boolean) {
        autoRefresh = value
        prefs.edit().putBoolean("auto_refresh", value).apply()
    }

    fun updateKeepHistory(value: Boolean) {
        keepHistory = value
        prefs.edit().putBoolean("keep_history", value).apply()
    }

    fun resetAppearance() {
        updateTheme(ThemeMode.DARK)
        updateAccent(AccentColor.MINT)
        updateDynamicColor(false)
        updateAnimations(true)
        updateHaptics(true)
    }
}
