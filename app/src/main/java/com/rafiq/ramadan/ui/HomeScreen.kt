package com.rafiq.ramadan.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rafiq.ramadan.Content
import com.rafiq.ramadan.Fmt
import com.rafiq.ramadan.Hijri
import com.rafiq.ramadan.PrayerTimes
import com.rafiq.ramadan.Store
import com.rafiq.ramadan.Tz
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalTime

@Composable
fun HomeScreen(store: Store, onGo: (Int) -> Unit) {
    var now by remember { mutableStateOf(LocalTime.now()) }
    var refresh by remember { mutableIntStateOf(0) }
    val appear = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        appear.animateTo(1f, tween(700, easing = FastOutSlowInEasing))
        while (true) {
            now = LocalTime.now()
            delay(1000)
        }
    }

    val today = LocalDate.now()
    val day = PrayerTimes.compute(
        today.year, today.monthValue, today.dayOfMonth,
        store.lat, store.lng, Tz.hours(today), store.method, store.hanafi
    )
    val nowMinutes = now.hour * 60 + now.minute
    val next = PrayerTimes.nextKey(nowMinutes, day)
    val nextName = PrayerTimes.names[next.first] ?: ""
    val left = (next.second - nowMinutes).coerceAtLeast(0)
    val countdown = when {
        left >= 60 -> Fmt.ar(left / 60) + " س " + Fmt.ar(left % 60) + " د"
        else -> Fmt.ar(left) + " دقيقة"
    }

    val previous = listOf(day.fajr, day.dhuhr, day.asr, day.maghrib, day.isha)
        .filter { it < next.second && it > nowMinutes - 1440 }
        .maxOrNull() ?: (day.isha - 1440)
    val span = (next.second - previous).coerceAtLeast(1)
    val fraction = ((nowMinutes - previous).toFloat() / span).coerceIn(0f, 1f)
    val ringProgress by animateFloatAsState(
        targetValue = fraction,
        animationSpec = tween(1400, easing = FastOutSlowInEasing),
        label = "ring"
    )

    val ramadan = remember(refresh) { Hijri.ramadanInfo(today) }

    // بطاقة الإفطار / السحور
    val afterMaghrib = nowMinutes >= day.maghrib
    val beforeFajr = nowMinutes < day.fajr
    val night = afterMaghrib || beforeFajr
    val target = if (night) day.fajr + (if (afterMaghrib) 1440 else 0) else day.maghrib
    val toTarget = (target - nowMinutes).coerceAtLeast(0)
    val targetLabel = if (night) "باقي على السحور" else "باقي على الإفطار"
    val targetTime = if (night) day.fajr else day.maghrib

    Column(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                alpha = appear.value
                translationY = (1f - appear.value) * 46f
            }
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(6.dp))

        // ===== الصلاة القادمة =====
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            border = BorderStroke(1.dp, Gold.copy(alpha = 0.28f))
        ) {
            Column(
                modifier = Modifier
                    .background(
                        Brush.linearGradient(
                            listOf(Violet.copy(alpha = 0.30f), Color(0xFF101538), Color(0xFF0B0E28))
                        )
                    )
                    .padding(18.dp)
            ) {
                Text("الصلاة القادمة", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("صلاة $nextName", color = Ink, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                        Text(
                            Fmt.time(next.second, store.use24),
                            color = Gold,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(6.dp))
                        Text("الإمساك " + Fmt.time(day.imsak, store.use24), color = InkDim, fontSize = 12.sp)
                    }
                    Box(modifier = Modifier.size(126.dp), contentAlignment = Alignment.Center) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val stroke = 9.dp.toPx()
                            drawArc(
                                color = Color.White.copy(alpha = 0.08f),
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = stroke, cap = StrokeCap.Round)
                            )
                            drawArc(
                                brush = Brush.sweepGradient(listOf(Gold, Emerald, Gold)),
                                startAngle = -90f,
                                sweepAngle = 360f * ringProgress,
                                useCenter = false,
                                style = Stroke(width = stroke, cap = StrokeCap.Round)
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                countdown,
                                color = Ink,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Text("متبقي", color = InkDim, fontSize = 10.sp)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // ===== الإفطار / السحور =====
        SectionCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(targetLabel, color = InkSoft, fontSize = 12.sp)
                    Text(
                        if (toTarget >= 60) Fmt.ar(toTarget / 60) + " ساعة و" + Fmt.ar(toTarget % 60) + " دقيقة"
                        else Fmt.ar(toTarget) + " دقيقة",
                        color = Ink,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(Fmt.time(targetTime, store.use24), color = Gold, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(10.dp))
            val barProgress by animateFloatAsState(
                targetValue = if (night) 1f - (toTarget.toFloat() / 600f).coerceIn(0f, 1f) else (toTarget.toFloat() / 600f).coerceIn(0f, 1f),
                animationSpec = tween(900),
                label = "bar"
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .background(Color.White.copy(alpha = 0.08f), RoundedCornerShape(4.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(barProgress)
                        .height(7.dp)
                        .background(
                            Brush.horizontalGradient(listOf(Emerald, Gold)),
                            RoundedCornerShape(4.dp)
                        )
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        // ===== رمضان =====
        SectionCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("رمضان " + Fmt.ar(ramadan.year) + "هـ", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(
                        if (ramadan.inRamadan) "اليوم " + Fmt.ar(ramadan.dayNumber) + " من رمضان"
                        else "باقي " + Fmt.ar(ramadan.daysTo) + " يوم على رمضان",
                        color = Ink,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        if (ramadan.inRamadan) "باقي " + Fmt.ar(ramadan.total - ramadan.dayNumber) + " يوم على العيد"
                        else "يبدأ " + Fmt.ar(ramadan.start.dayOfMonth) + "/" + Fmt.ar(ramadan.start.monthValue) + "/" + Fmt.ar(ramadan.start.year),
                        color = InkDim,
                        fontSize = 12.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .size(66.dp)
                        .background(
                            Brush.linearGradient(listOf(Gold.copy(alpha = 0.9f), GoldDeep.copy(alpha = 0.75f))),
                            RoundedCornerShape(20.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        Fmt.ar(if (ramadan.inRamadan) ramadan.dayNumber else ramadan.daysTo),
                        color = Color(0xFF1B1206),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            if (ramadan.inRamadan && ramadan.dayNumber >= 21) {
                Spacer(Modifier.height(10.dp))
                Text(
                    "العشر الأواخر — التمس ليلة القدر",
                    color = Emerald,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        // ===== سجل الصيام =====
        SectionCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("سجل الصيام", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(
                    Fmt.ar(store.fastingCount(ramadan.year, ramadan.total)) + " يوم",
                    color = InkDim,
                    fontSize = 12.sp
                )
            }
            Spacer(Modifier.height(10.dp))
            var start = 1
            while (start <= ramadan.total) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    var i = start
                    while (i < start + 10 && i <= ramadan.total) {
                        val d = i
                        val done = store.isFasting(ramadan.year, d)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(34.dp)
                                .background(
                                    if (done) Emerald.copy(alpha = 0.8f) else Color.White.copy(alpha = 0.05f),
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable {
                                    store.toggleFasting(ramadan.year, d)
                                    refresh++
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                Fmt.ar(d),
                                color = if (done) Color(0xFF04241B) else InkDim,
                                fontSize = 11.sp,
                                fontWeight = if (done) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                        i++
                    }
                }
                Spacer(Modifier.height(6.dp))
                start += 10
            }
        }

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            QuickCard("الأذكار", 2, onGo, Modifier.weight(1f))
            QuickCard("التسبيح", 3, onGo, Modifier.weight(1f))
            QuickCard("المواقيت", 1, onGo, Modifier.weight(1f))
        }

        Spacer(Modifier.height(12.dp))

        val duas = Content.duas
        if (duas.isNotEmpty()) {
            val dua = duas[(today.toEpochDay() % duas.size).toInt()]
            SectionCard {
                Text("دعاء اليوم", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text(dua.text, color = Ink, fontFamily = Amiri, fontSize = 19.sp, lineHeight = 32.sp)
                Spacer(Modifier.height(6.dp))
                Text(dua.title + " — " + dua.source, color = InkDim, fontSize = 11.sp)
            }
        }

        Spacer(Modifier.height(26.dp))
    }
}

@Composable
private fun QuickCard(title: String, tab: Int, onGo: (Int) -> Unit, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.clickable { onGo(tab) },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f)),
        border = BorderStroke(1.dp, Gold.copy(alpha = 0.15f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .background(Emerald, RoundedCornerShape(4.dp))
            )
            Spacer(Modifier.height(7.dp))
            Text(title, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
    }
}
