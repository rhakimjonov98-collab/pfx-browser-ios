package com.rasuljon.pfxbrowser.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class HistoryEntry(val id: String, val title: String, val url: String, val visitedAt: Long)

class HistoryStore(context: Context) {
    private val prefs = context.getSharedPreferences("history_v1", Context.MODE_PRIVATE)
    private val maxEntries = 200

    fun all(): List<HistoryEntry> {
        val raw = prefs.getString("items", null) ?: return emptyList()
        val arr = JSONArray(raw)
        val out = mutableListOf<HistoryEntry>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            out.add(HistoryEntry(o.getString("id"), o.optString("title", o.getString("url")), o.getString("url"), o.getLong("visitedAt")))
        }
        return out
    }

    fun record(title: String, url: String) {
        if (url.isBlank() || url.startsWith("about:")) return
        val list = all().toMutableList()
        list.removeAll { it.url == url }
        list.add(0, HistoryEntry(UUID.randomUUID().toString(), title.ifBlank { url }, url, System.currentTimeMillis()))
        if (list.size > maxEntries) list.subList(maxEntries, list.size).clear()
        save(list)
    }

    fun clear() {
        prefs.edit().remove("items").apply()
    }

    private fun save(list: List<HistoryEntry>) {
        val arr = JSONArray()
        for (h in list) {
            val o = JSONObject()
            o.put("id", h.id); o.put("title", h.title); o.put("url", h.url); o.put("visitedAt", h.visitedAt)
            arr.put(o)
        }
        prefs.edit().putString("items", arr.toString()).apply()
    }
}