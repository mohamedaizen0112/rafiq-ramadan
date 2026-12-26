package com.rafiq.ramadan.ui

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.rafiq.ramadan.Fmt
import com.rafiq.ramadan.Notifier
import com.rafiq.ramadan.PrayerTimes
import com.rafiq.ramadan.Qibla
import com.rafiq.ramadan.Store
import com.rafiq.ramadan.Tz
import com.rafiq.ramadan.rememberAzimuth
import java.time.LocalDate
import java.time.LocalTime

@Composable
fun TimesScreen(store: Store) {
    var refresh by remember { mutableIntStateOf(0) }
    var place by remember { mutableStateOf(store.place) }
    var note by remember { mutableStateOf("") }
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        if (grants.values.any { it }) {
            val fix = lastKnownLocation(context)
            if (fix != null) {
                store.lat = fix.first
                store.lng = fix.second
                store.place = "موقعي الحالي"
                place = store.place
                note = "تم التحديث"
                refresh++
            } else {
                note = "مقدرتش أجيب الموقع — التوقيت على القاهرة"
            }
        } else {
            note = "من غير إذن الموقع، التوقيت على القاهرة"
        }
    }

    val today = LocalDate.now()
    val now = LocalTime.now()
    val day = remember(refresh) {
        PrayerTimes.compute(
            today.year, today.monthValue, today.dayOfMonth,
            store.lat, store.lng, Tz.hours(today), store.method, store.hanafi
        )
    }
    val nowMinutes = now.hour * 60 + now.minute
    val next = PrayerTimes.nextKey(nowMinutes, day)

    val rows = listOf(
        "fajr" to day.fajr,
        "sunrise" to day.sunrise,
        "dhuhr" to day.dhuhr,
        "asr" to day.asr,
        "maghrib" to day.maghrib,
        "isha" to day.isha,
        "imsak" to day.imsak
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(6.dp))

        SectionCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("مواقيت اليوم", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(place, color = Gold, fontSize = 12.sp)
            }
            Spacer(Modifier.height(8.dp))
            rows.forEach { row ->
                val isNext = row.first == next.first && next.second < 1440
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (isNext) Gold.copy(alpha = 0.12f) else Color.Transparent,
                            RoundedCornerShape(12.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 11.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (row.first == "imsak") "الإمساك" else (PrayerTimes.names[row.first] ?: row.first),
                        color = if (isNext) Gold else InkSoft,
                        fontSize = 14.sp,
                        fontWeight = if (isNext) FontWeight.Bold else FontWeight.Normal
                    )
                    Text(
                        Fmt.time(row.second, store.use24),
                        color = if (isNext) Gold else Ink,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // ===== القبلة =====
        val azimuth = rememberAzimuth()
        val bearing = Qibla.bearing(store.lat, store.lng)
        val needle by animateFloatAsState(
            targetValue = (((bearing - (azimuth?.toDouble() ?: 0.0)) + 360.0) % 360.0).toFloat(),
            animationSpec = tween(450),
            label = "needle"
        )
        SectionCard {
            Text("اتجاه القبلة", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.size(150.dp), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val radius = size.minDimension / 2f
                        drawCircle(color = Color.White.copy(alpha = 0.05f), radius = radius)
                        drawCircle(
                            color = Gold.copy(alpha = 0.3f),
                            radius = radius - 2.dp.toPx(),
                            style = Stroke(width = 1.dp.toPx())
                        )
                        rotate(needle) {
                            drawLine(
                                color = Gold,
                                start = center,
                                end = Offset(center.x, center.y - radius * 0.72f),
                                strokeWidth = 5.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                            drawCircle(
                                color = Emerald,
                                radius = 6.dp.toPx(),
                                center = Offset(center.x, center.y - radius * 0.72f)
                            )
                        }
                        drawCircle(color = Color.White.copy(alpha = 0.75f), radius = 4.dp.toPx(), center = center)
                    }
                }
                Column(modifier = Modifier.padding(start = 10.dp)) {
                    Text(
                        Fmt.ar(bearing.toInt()) + "°",
                        color = Gold,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text("من الشمال", color = InkDim, fontSize = 11.sp)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        if (azimuth == null) "جهازك مش بيدعم البوصلة — الاتجاه من الشمال"
                        else "لف الموبايل لحد ما السهم يبقى لفوق",
                        color = InkSoft,
                        fontSize = 11.sp
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        SectionCard {
            Text("طريقة الحساب", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            PrayerTimes.methods.forEach { method ->
                val selected = method.id == store.method
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .background(
                            if (selected) Gold.copy(alpha = 0.15f) else Color.White.copy(alpha = 0.04f),
                            RoundedCornerShape(12.dp)
                        )
                        .clickable {
                            store.method = method.id
                            refresh++
                        }
                        .padding(horizontal = 12.dp, vertical = 11.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        method.title,
                        color = if (selected) Gold else InkSoft,
                        fontSize = 13.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                    )
                    if (selected) Text("✓", color = Gold, fontSize = 13.sp)
                }
            }

            Spacer(Modifier.height(12.dp))

            SettingRow("مذهب العصر: حنفي", store.hanafi) {
                store.hanafi = it
                refresh++
            }
            SettingRow("نظام ٢٤ ساعة", store.use24) {
                store.use24 = it
                refresh++
            }
            SettingRow("تنبيهات الأذان", store.notifications) {
                store.notifications = it
                Notifier.scheduleNext(context, store, 8)
                refresh++
            }
        }

        Spacer(Modifier.height(12.dp))

        SectionCard {
            Text("الموقع", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(place, color = InkSoft, fontSize = 13.sp)
            Spacer(Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Gold.copy(alpha = 0.16f), RoundedCornerShape(14.dp))
                    .clickable {
                        permissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_COARSE_LOCATION,
                                Manifest.permission.ACCESS_FINE_LOCATION
                            )
                        )
                    }
                    .padding(vertical = 13.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("استخدم موقعي الحالي", color = Gold, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Emerald.copy(alpha = 0.16f), RoundedCornerShape(14.dp))
                    .clickable {
                        Notifier.show(context, "تنبيه تجريبي", "كذا هيوصلك تنبيه في ميعاد كل صلاة إن شاء الله")
                    }
                    .padding(vertical = 13.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("جرّب التنبيه", color = Emerald, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
            if (note.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text(note, color = InkDim, fontSize = 11.sp)
            }
        }

        Spacer(Modifier.height(12.dp))
        Text(
            "الحساب فلكي على الجهاز بدون إنترنت. التأكد من الأذان يبقى من المسجد.",
            color = InkDim,
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun SettingRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = InkSoft, fontSize = 13.sp)
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFF1B1206),
                checkedTrackColor = Gold
            )
        )
    }
}

@SuppressLint("MissingPermission")
private fun lastKnownLocation(context: Context): Pair<Double, Double>? {
    val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
    if (!granted) return null
    return try {
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        var best: android.location.Location? = null
        for (provider in listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)) {
            if (manager.isProviderEnabled(provider)) {
                val location = manager.getLastKnownLocation(provider)
                val current = best
                if (location != null && (current == null || location.time > current.time)) best = location
            }
        }
        best?.let { Pair(it.latitude, it.longitude) }
    } catch (e: Exception) {
        null
    }
}
