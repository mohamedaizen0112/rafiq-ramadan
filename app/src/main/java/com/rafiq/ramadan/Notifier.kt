package com.rafiq.ramadan

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import java.time.LocalDate
import java.util.Calendar
import java.util.TimeZone

/** تنبيهات مواقيت الصلاة: إشعارات محلية مجدولة بـ AlarmManager. */
object Notifier {

    const val CHANNEL_ID = "prayer_times"
    private const val REQUEST_BASE = 1200

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java) ?: return
            if (manager.getNotificationChannel(CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "مواقيت الصلاة",
                    NotificationManager.IMPORTANCE_HIGH
                )
                channel.description = "تنبيه عند دخول وقت الصلاة"
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun show(context: Context, title: String, body: String) {
        ensureChannel(context)
        val open = Intent(context, MainActivity::class.java)
        val pi = PendingIntent.getActivity(
            context, 0, open,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pi)
            .build()
        try {
            NotificationManagerCompat.from(context)
                .notify((System.currentTimeMillis() % 100000).toInt(), notification)
        } catch (e: SecurityException) {
            // الإذن غير ممنوح
        }
    }

    private fun tzOffsetHours(date: LocalDate): Double {
        val cal = Calendar.getInstance()
        cal.set(date.year, date.monthValue - 1, date.dayOfMonth, 12, 0, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return TimeZone.getDefault().getOffset(cal.timeInMillis).toDouble() / 3600000.0
    }

    /** يجدول أقرب [count] صلوات قادمة (اليوم وغدًا) بإشعارات دقيقة. */
    fun scheduleNext(context: Context, store: Store, count: Int = 8) {
        if (!store.notifications) return
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val now = Calendar.getInstance()
        val nowMinutes = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
        val today = LocalDate.now()

        var scheduled = 0
        var dayOffset = 0
        while (scheduled < count && dayOffset < 3) {
            val date = today.plusDays(dayOffset.toLong())
            val day = PrayerTimes.compute(
                date.year, date.monthValue, date.dayOfMonth,
                store.lat, store.lng, tzOffsetHours(date), store.method, store.hanafi
            )
            val sequence = listOf(
                "fajr" to day.fajr,
                "dhuhr" to day.dhuhr,
                "asr" to day.asr,
                "maghrib" to day.maghrib,
                "isha" to day.isha
            )
            for (item in sequence) {
                val minutesFromNow = item.second + dayOffset * 1440 - nowMinutes
                if (minutesFromNow <= 0) continue
                val triggerAt = System.currentTimeMillis() + minutesFromNow * 60_000L
                val intent = Intent(context, PrayerAlarmReceiver::class.java)
                    .putExtra("prayer", item.first)
                val pending = PendingIntent.getBroadcast(
                    context,
                    REQUEST_BASE + scheduled,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                val exact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
                if (exact) {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
                } else {
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
                }
                scheduled++
                if (scheduled >= count) break
            }
            dayOffset++
        }
    }
}
