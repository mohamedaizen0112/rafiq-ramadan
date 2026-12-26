package com.rafiq.ramadan

import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

/**
 * حساب فلكي لمواقيت الصلاة يعمل بالكامل على الجهاز بدون إنترنت.
 * نفس الخوارزمية المستخدمة في نسخة الويب، متحقق منها مقابل Aladhan بفرق ±دقيقة.
 */
object PrayerTimes {

    data class Day(
        val fajr: Int,
        val sunrise: Int,
        val dhuhr: Int,
        val asr: Int,
        val maghrib: Int,
        val isha: Int,
        val imsak: Int
    )

    data class Method(
        val id: String,
        val title: String,
        val fajrAngle: Double,
        val ishaAngle: Double,
        val ishaMinutes: Int = 0
    )

    val methods = listOf(
        Method("egypt", "الهيئة المصرية العامة للمساحة", 19.5, 17.5),
        Method("mwl", "رابطة العالم الإسلامي", 18.0, 17.0),
        Method("makkah", "أم القرى — مكة المكرمة", 18.5, 0.0, 90),
        Method("karachi", "جامعة العلوم الإسلامية — كراتشي", 18.0, 18.0)
    )

    val names = linkedMapOf(
        "fajr" to "الفجر",
        "sunrise" to "الشروق",
        "dhuhr" to "الظهر",
        "asr" to "العصر",
        "maghrib" to "المغرب",
        "isha" to "العشاء"
    )

    private fun rad(d: Double): Double = Math.toRadians(d)
    private fun deg(r: Double): Double = Math.toDegrees(r)

    private fun fix(a: Double, b: Double): Double {
        var x = a - b * floor(a / b)
        if (x < 0) x += b
        return x
    }

    private fun julian(y: Int, month: Int, day: Int): Double {
        var yy = y
        var m = month
        if (m <= 2) {
            yy -= 1
            m += 12
        }
        val a = floor(yy / 100.0)
        val b = 2 - a + floor(a / 4)
        return floor(365.25 * (yy + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    fun compute(
        year: Int,
        month: Int,
        day: Int,
        lat: Double,
        lng: Double,
        tz: Double,
        methodId: String,
        hanafi: Boolean
    ): Day {
        val method = methods.firstOrNull { it.id == methodId } ?: methods[0]
        val asrFactor = if (hanafi) 2.0 else 1.0

        val jd = julian(year, month, day) - lng / (15.0 * 24.0)
        val d = jd - 2451545.0
        val g = fix(357.529 + 0.98560028 * d, 360.0)
        val q = fix(280.459 + 0.98564736 * d, 360.0)
        val l = fix(q + 1.915 * sin(rad(g)) + 0.020 * sin(rad(2 * g)), 360.0)
        val e = 23.439 - 0.00000036 * d
        val ra = fix(deg(atan2(cos(rad(e)) * sin(rad(l)), cos(rad(l)))) / 15.0, 24.0)
        val decl = deg(asin(sin(rad(e)) * sin(rad(l))))
        val eqt = q / 15.0 - ra

        fun hourAngle(angle: Double): Double {
            val c = (-sin(rad(angle)) - sin(rad(decl)) * sin(rad(lat))) /
                (cos(rad(decl)) * cos(rad(lat)))
            return deg(acos(c.coerceIn(-1.0, 1.0))) / 15.0
        }

        val noon = 12.0 - eqt
        val asrAngle = -deg(atan2(1.0, asrFactor + tan(rad(abs(lat - decl)))))
        val sunrise = noon - hourAngle(0.833)
        val sunset = noon + hourAngle(0.833)
        val fajr = noon - hourAngle(method.fajrAngle)
        val asr = noon + hourAngle(asrAngle)
        val isha = if (method.ishaMinutes > 0) sunset + method.ishaMinutes / 60.0
        else noon + hourAngle(method.ishaAngle)

        val shift = tz - lng / 15.0

        fun toMin(value: Double): Int = Math.round((value + shift) * 60.0).toInt()

        return Day(
            fajr = toMin(fajr),
            sunrise = toMin(sunrise),
            dhuhr = toMin(noon + 1.0 / 60.0),
            asr = toMin(asr),
            maghrib = toMin(sunset),
            isha = toMin(isha),
            imsak = toMin(fajr) - 10
        )
    }

    /** الصلاة القادمة: يعيد مفتاح الصلاة ودقائقها من منتصف الليل (قد تتجاوز 1440 لغدٍ). */
    fun nextKey(nowMinutes: Int, day: Day): Pair<String, Int> {
        val seq = listOf(
            "fajr" to day.fajr,
            "dhuhr" to day.dhuhr,
            "asr" to day.asr,
            "maghrib" to day.maghrib,
            "isha" to day.isha
        )
        for (item in seq) {
            if (item.second > nowMinutes) return item
        }
        return "fajr" to (day.fajr + 1440)
    }
}
