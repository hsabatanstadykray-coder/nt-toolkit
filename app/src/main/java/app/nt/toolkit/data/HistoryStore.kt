package app.nt.toolkit.data

import android.content.Context
import androidx.compose.runtime.mutableStateListOf
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HistoryStore(context: Context) {
    private val prefs = context.getSharedPreferences("nt_history", Context.MODE_PRIVATE)
    val items = mutableStateListOf<HistoryItem>()

    init {
        load()
    }

    fun add(toolId: String, toolName: String, summary: String) {
        val clean = summary.replace(Regex("\\s+"), " ").trim().take(240)
        items.add(
            0,
            HistoryItem(
                id = System.currentTimeMillis(),
                toolId = toolId,
                toolName = toolName,
                summary = clean,
                timestamp = System.currentTimeMillis()
            )
        )
        while (items.size > 60) items.removeAt(items.lastIndex)
        save()
    }

    fun clear() {
        items.clear()
        prefs.edit().remove("items").apply()
    }

    fun exportText(): String {
        if (items.isEmpty()) return "لا توجد سجلات بعد."
        val formatter = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale("ar"))
        return buildString {
            appendLine("NT — سجل الأدوات")
            appendLine("──────────────")
            items.forEach { item ->
                appendLine("${formatter.format(Date(item.timestamp))}  •  ${item.toolName}")
                appendLine(item.summary)
                appendLine()
            }
        }
    }

    private fun load() {
        val raw = prefs.getString("items", null) ?: return
        runCatching {
            val array = JSONArray(raw)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                items.add(
                    HistoryItem(
                        id = obj.optLong("id", System.currentTimeMillis() - i),
                        toolId = obj.optString("toolId"),
                        toolName = obj.optString("toolName"),
                        summary = obj.optString("summary"),
                        timestamp = obj.optLong("timestamp", System.currentTimeMillis())
                    )
                )
            }
        }
    }

    private fun save() {
        val array = JSONArray()
        items.forEach { item ->
            array.put(
                JSONObject()
                    .put("id", item.id)
                    .put("toolId", item.toolId)
                    .put("toolName", item.toolName)
                    .put("summary", item.summary)
                    .put("timestamp", item.timestamp)
            )
        }
        prefs.edit().putString("items", array.toString()).apply()
    }
}
