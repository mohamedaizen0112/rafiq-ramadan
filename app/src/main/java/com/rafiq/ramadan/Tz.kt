package com.rafiq.ramadan

import java.time.LocalDate
import java.util.Calendar
import java.util.TimeZone

object Tz {
    /** فرق التوقيت بالساعات عن UTC في منتصف نهار هذا اليوم (يراعي التوقيت الصيفي). */
    fun hours(date: LocalDate): Double {
        val cal = Calendar.getInstance()
        cal.set(date.year, date.monthValue - 1, date.dayOfMonth, 12, 0, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return TimeZone.getDefault().getOffset(cal.timeInMillis).toDouble() / 3600000.0
    }
}
