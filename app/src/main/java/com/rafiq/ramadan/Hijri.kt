package com.rafiq.ramadan

import android.icu.util.IslamicCalendar
import android.icu.util.ULocale
import java.time.LocalDate
import java.time.ZoneId

/**
 * التاريخ الهجري.
 * بيستخدم تقويم أم القرى من android.icu (متاح من أندرويد 7)، ولو الجهاز رفضه
 * بيرجع لحساب جدولي بسيط — عشان التطبيق ما يقعش أبدًا بسبب التاريخ.
 */
object Hijri {

    private val months = listOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر", "جمادى الأولى", "جمادى الآخرة",
        "رجب", "شعبان", "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )

    data class H(val day: Int, val month: Int, val year: Int)

    private fun umAlQura(): IslamicCalendar? {
        return try {
            val calendar = IslamicCalendar(android.icu.util.TimeZone.getDefault(), ULocale("ar"))
            calendar.setCalculationType(IslamicCalendar.CalculationType.ISLAMIC_UMALQURA)
            calendar
        } catch (t: Throwable) {
            null
        }
    }

    fun of(date: LocalDate): H {
        return try {
            val calendar = umAlQura()
            if (calendar == null) return tabular(date)
            calendar.timeInMillis = date.atTime(12, 0)
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()
            H(
                calendar.get(android.icu.util.Calendar.DAY_OF_MONTH),
                calendar.get(android.icu.util.Calendar.MONTH) + 1,
                calendar.get(android.icu.util.Calendar.YEAR)
            )
        } catch (t: Throwable) {
            tabular(date)
        }
    }

    /** حساب جدولي (خوارزمية كويتية) — خطة بديلة لو تقويم الجهاز مش متاح. */
    private fun tabular(date: LocalDate): H {
        val jd = date.toEpochDay() + 2440588L
        val l0 = jd - 1948440L + 10632L
        val n = (l0 - 1L) / 10631L
        var l = l0 - 10631L * n + 354L
        val j = ((10985L - l) / 5316L) * ((50L * l) / 17719L) +
            (l / 5670L) * ((43L * l) / 15238L)
        l = l - ((30L - j) / 15L) * ((17719L * j) / 50L) -
            (j / 16L) * ((15238L * j) / 43L) + 29L
        val month = ((24L * l) / 709L).toInt()
        val day = (l - (709L * month) / 24L).toInt()
        val year = (30L * n + j - 30L).toInt()
        val safeMonth = month.coerceIn(1, 12)
        val safeDay = day.coerceIn(1, 30)
        return H(safeDay, safeMonth, year)
    }

    fun label(date: LocalDate = LocalDate.now()): String {
        return try {
            val h = of(date)
            Fmt.ar(h.day) + " " + months[h.month - 1] + " " + Fmt.ar(h.year) + "هـ"
        } catch (t: Throwable) {
            ""
        }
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
