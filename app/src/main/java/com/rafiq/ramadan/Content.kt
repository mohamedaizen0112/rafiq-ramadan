package com.rafiq.ramadan

import android.content.Context
import org.json.JSONObject

data class Zikr(val text: String, val repeat: Int)

data class AzkarCategory(val id: String, val title: String, val items: List<Zikr>)

data class Dua(val title: String, val text: String, val source: String)

data class Surah(val number: Int, val name: String, val ayahs: List<String>)

/** محتوى التطبيق (أذكار وأدعية وسور) من ملف assets/data.json */
object Content {

    var azkar: List<AzkarCategory> = emptyList()
        private set

    var duas: List<Dua> = emptyList()
        private set

    var surahs: List<Surah> = emptyList()
        private set

    fun load(context: Context) {
        if (azkar.isNotEmpty()) return
        val text = context.assets.open("data.json").bufferedReader().use { it.readText() }
        val root = JSONObject(text)

        val categories = ArrayList<AzkarCategory>()
        val az = root.getJSONArray("azkar")
        for (i in 0 until az.length()) {
            val c = az.getJSONObject(i)
            val items = ArrayList<Zikr>()
            val arr = c.getJSONArray("items")
            for (j in 0 until arr.length()) {
                val item = arr.getJSONObject(j)
                items.add(Zikr(item.getString("text"), item.optInt("repeat", 1)))
            }
            categories.add(AzkarCategory(c.getString("id"), c.getString("title"), items))
        }
        azkar = categories

        val duaList = ArrayList<Dua>()
        val du = root.getJSONArray("duas")
        for (i in 0 until du.length()) {
            val d = du.getJSONObject(i)
            duaList.add(Dua(d.getString("title"), d.getString("text"), d.optString("source", "")))
        }
        duas = duaList

        val surahList = ArrayList<Surah>()
        val su = root.getJSONArray("surahs")
        for (i in 0 until su.length()) {
            val s = su.getJSONObject(i)
            val ayahs = ArrayList<String>()
            val arr = s.getJSONArray("ayahs")
            for (j in 0 until arr.length()) ayahs.add(arr.getString(j))
            surahList.add(Surah(s.optInt("n", i + 1), s.getString("name"), ayahs))
        }
        surahs = surahList
    }
}
