package com.omerosman.duaa100.data

import android.content.Context
import org.json.JSONObject

class DuaRepository(private val context: Context) {

    val book: Book by lazy { load() }

    private fun load(): Book {
        val json = context.assets.open("duas.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
        val root = JSONObject(json)
        val sArr = root.getJSONArray("sections")
        val sections = (0 until sArr.length()).map { i ->
            val o = sArr.getJSONObject(i)
            Section(o.getInt("id"), o.getString("title"), o.getString("short"), o.getString("key"))
        }
        val dArr = root.getJSONArray("duas")
        val duas = (0 until dArr.length()).map { i ->
            val o = dArr.getJSONObject(i)
            Dua(
                id = o.getInt("id"),
                section = o.getInt("section"),
                text = o.getString("text"),
                note = o.optString("note", ""),
                ref = o.optString("ref", ""),
            )
        }
        return Book(
            title = root.getString("title"),
            author = root.getString("author"),
            publisher = root.getString("publisher"),
            intro = root.getString("intro"),
            closing = root.getString("closing"),
            sections = sections,
            duas = duas,
        )
    }

    fun search(query: String): List<Dua> {
        val q = Arabic.normalize(query)
        if (q.length < 2) return emptyList()
        val words = q.split(' ').filter { it.isNotBlank() }
        return book.duas.filter { d -> words.all { d.searchKey.contains(it) } }
    }
}
