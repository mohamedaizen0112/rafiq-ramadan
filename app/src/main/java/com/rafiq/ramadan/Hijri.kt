package com.rafiq.ramadan

import java.time.LocalDate
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField

/** التاريخ الهجري بتقويم أم القرى (java.time) */
object Hijri {

    private val months = listOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر", "جمادى الأولى", "جمادى الآخرة",
        "رجب", "شعبان", "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )

    data class H(val day: Int, val month: Int, val year: Int)

    fun of(date: LocalDate): H {
        val h = HijrahDate.from(date)
        return H(
            h.get(ChronoField.DAY_OF_MONTH),
            h.get(ChronoField.MONTH_OF_YEAR),
            h.get(ChronoField.YEAR)
        )
    }

    fun label(date: LocalDate = LocalDate.now()): String {
        val h = of(date)
        return Fmt.ar(h.day) + " " + months[h.month - 1] + " " + Fmt.ar(h.year) + "هـ"
    }

    data class RamadanInfo(
        val inRamadan: Boolean,
        val dayNumber: Int,
        val daysTo: Int,
        val total: Int,
        val start: LocalDate,
        val year: Int
    )

    fun ramadanInfo(today: LocalDate = LocalDate.now()): RamadanInfo {
        var start: LocalDate? = null
        val h = of(today)
        if (h.month == 9) {
            start = today.minusDays((h.day - 1).toLong())
        } else {
            var d = today
            var i = 0
            while (i < 400) {
                val hd = of(d)
                if (hd.month == 9 && hd.day == 1) {
                    start = d
                    break
                }
                d = d.plusDays(1)
                i++
            }
        }
        val s = start ?: today
        var end = s
        var d = s
        var i = 1
        while (i <= 30) {
            d = d.plusDays(1)
            if (of(d).month != 9) break
            end = d
            i++
        }
        val inRamadan = !today.isBefore(s) && !today.isAfter(end)
        val dayNumber = if (inRamadan) (today.toEpochDay() - s.toEpochDay()).toInt() + 1 else 0
        val daysTo = (s.toEpochDay() - today.toEpochDay()).toInt()
        val total = (end.toEpochDay() - s.toEpochDay()).toInt() + 1
        return RamadanInfo(inRamadan, dayNumber, daysTo, total, s, of(s).year)
    }
}
