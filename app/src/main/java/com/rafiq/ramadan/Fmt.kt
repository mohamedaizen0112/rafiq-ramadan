package com.rafiq.ramadan

object Fmt {
    private const val DIGITS = "٠١٢٣٤٥٦٧٨٩"

    fun ar(value: String): String {
        val sb = StringBuilder(value.length)
        for (ch in value) {
            sb.append(if (ch in '0'..'9') DIGITS[ch - '0'] else ch)
        }
        return sb.toString()
    }

    fun ar(value: Int): String = ar(value.toString())

    fun pad(n: Int): String = if (n < 10) "0$n" else "$n"

    fun time(minutes: Int, use24: Boolean): String {
        val m = ((minutes % 1440) + 1440) % 1440
        val h = m / 60
        val mm = m % 60
        if (use24) return ar(pad(h) + ":" + pad(mm))
        val suffix = if (h < 12) "ص" else "م"
        var h12 = h % 12
        if (h12 == 0) h12 = 12
        return ar("$h12:" + pad(mm)) + " " + suffix
    }
}
