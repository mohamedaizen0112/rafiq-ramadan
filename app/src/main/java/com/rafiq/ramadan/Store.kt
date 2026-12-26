package com.rafiq.ramadan

import android.content.Context

/** تخزين محلي بسيط لكل إعدادات وعدادات التطبيق (SharedPreferences). */
class Store(context: Context) {

    private val p = context.applicationContext.getSharedPreferences("rafiq_ramadan", Context.MODE_PRIVATE)

    var method: String
        get() = p.getString("method", "egypt") ?: "egypt"
        set(v) = p.edit().putString("method", v).apply()

    var hanafi: Boolean
        get() = p.getBoolean("hanafi", false)
        set(v) = p.edit().putBoolean("hanafi", v).apply()

    var use24: Boolean
        get() = p.getBoolean("use24", false)
        set(v) = p.edit().putBoolean("use24", v).apply()

    var lat: Double
        get() = p.getFloat("lat", 30.0444f).toDouble()
        set(v) = p.edit().putFloat("lat", v.toFloat()).apply()

    var lng: Double
        get() = p.getFloat("lng", 31.2357f).toDouble()
        set(v) = p.edit().putFloat("lng", v.toFloat()).apply()

    var place: String
        get() = p.getString("place", "القاهرة، مصر") ?: "القاهرة، مصر"
        set(v) = p.edit().putString("place", v).apply()

    var notifications: Boolean
        get() = p.getBoolean("notifications", true)
        set(v) = p.edit().putBoolean("notifications", v).apply()

    var tasbihPreset: String
        get() = p.getString("tasbihPreset", "سبحان الله") ?: "سبحان الله"
        set(v) = p.edit().putString("tasbihPreset", v).apply()

    var tasbihTarget: Int
        get() = p.getInt("tasbihTarget", 100)
        set(v) = p.edit().putInt("tasbihTarget", v).apply()

    fun getInt(key: String, def: Int = 0): Int = p.getInt(key, def)
    fun setInt(key: String, value: Int) = p.edit().putInt(key, value).apply()

    fun azkarCount(dateKey: String, categoryId: String, index: Int): Int =
        getInt("azkar:$dateKey:$categoryId:$index", 0)

    fun setAzkarCount(dateKey: String, categoryId: String, index: Int, value: Int) =
        setInt("azkar:$dateKey:$categoryId:$index", value)

    fun tasbihCount(preset: String): Int = getInt("tasbih:$preset", 0)

    fun addTasbih(preset: String) {
        setInt("tasbih:$preset", tasbihCount(preset) + 1)
        setInt("tasbihTotal", getInt("tasbihTotal", 0) + 1)
    }

    fun resetTasbih(preset: String) = setInt("tasbih:$preset", 0)

    fun isFasting(year: Int, day: Int): Boolean = p.getBoolean("fast:$year:$day", false)

    fun toggleFasting(year: Int, day: Int): Boolean {
        val next = !isFasting(year, day)
        p.edit().putBoolean("fast:$year:$day", next).apply()
        return next
    }

    fun fastingCount(year: Int, total: Int): Int {
        var n = 0
        for (i in 1..total) if (isFasting(year, i)) n++
        return n
    }
}
