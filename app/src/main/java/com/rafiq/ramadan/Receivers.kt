package com.rafiq.ramadan

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class PrayerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val key = intent.getStringExtra("prayer") ?: "fajr"
        val name = PrayerTimes.names[key] ?: "الصلاة"
        Notifier.show(context, "حان الآن وقت صلاة $name", "الله أكبر — تقبل الله منا ومنكم")
        Notifier.scheduleNext(context, Store(context), 8)
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        if (action == Intent.ACTION_BOOT_COMPLETED || action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            Notifier.scheduleNext(context, Store(context), 8)
        }
    }
}
