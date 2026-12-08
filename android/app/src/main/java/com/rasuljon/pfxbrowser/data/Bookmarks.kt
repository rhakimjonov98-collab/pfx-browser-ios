package com.rasuljon.pfxbrowser.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class Bookmark(val id: String, val title: String, val url: String)

class BookmarksStore(context: Context) {
    private val prefs = context.getSharedPreferences("bookmarks_v1", Context.MODE_PRIVATE)

    fun all(): List<Bookmark> {
        val raw = prefs.getString("items", null) ?: return emptyList()
        val arr = JSONArray(raw)
        val out = mutableListOf<Bookmark>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            out.add(Bookmark(o.getString("id"), o.getString("title"), o.getString("url")))
        }
        return out
    }

    fun add(title: String, url: String) {
        val list = all().toMutableList()
        if (list.any { it.url == url }) return
        list.add(0, Bookmark(java.util.UUID.randomUUID().toString(), title.ifBlank { url }, url))
        save(list)
    }

    fun remove(id: String) {
        save(all().filter { it.id != id })
    }

    private fun save(list: List<Bookmark>) {
        val arr = JSONArray()
        for (b in list) {
            val o = JSONObject()
            o.put("id", b.id); o.put("title", b.title); o.put("url", b.url)
            arr.put(o)
        }
        prefs.edit().putString("items", arr.toString()).apply()
    }
}