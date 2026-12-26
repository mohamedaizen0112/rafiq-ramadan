package com.rafiq.ramadan.ui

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
import androidx.compose.foundation.layout.width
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

    LaunchedEffect(Unit) {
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
    val hours = left / 60
    val minutes = left % 60
    val countdown = if (hours > 0) Fmt.ar(hours) + " ساعة و" + Fmt.ar(minutes) + " دقيقة"
    else Fmt.ar(minutes) + " دقيقة"

    val ramadan = remember(refresh) { Hijri.ramadanInfo(today) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(8.dp))

        // ---------- بطاقة الصلاة القادمة ----------
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            border = androidx.compose.foundation.BorderStroke(1.dp, Gold.copy(alpha = 0.25f))
        ) {
            Column(
                modifier = Modifier
                    .background(
                        Brush.linearGradient(
                            listOf(Emerald.copy(alpha = 0.28f), Color(0xFF08291F), Color.White.copy(alpha = 0.03f))
                        )
                    )
                    .padding(18.dp)
            ) {
                Text("الصلاة القادمة", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "صلاة $nextName",
                            color = Ink,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            Fmt.time(next.second, store.use24),
                            color = Gold,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("متبقي", color = InkDim, fontSize = 11.sp)
                        Text(
                            countdown,
                            color = Ink,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("الإمساك", color = InkDim, fontSize = 11.sp)
                        Text(Fmt.time(day.imsak, store.use24), color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("الإفطار", color = InkDim, fontSize = 11.sp)
                        Text(Fmt.time(day.maghrib, store.use24), color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // ---------- بطاقة رمضان ----------
        SectionCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "رمضان " + Fmt.ar(ramadan.year) + "هـ",
                        color = Gold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        if (ramadan.inRamadan) "اليوم " + Fmt.ar(ramadan.dayNumber) + " من رمضان"
                        else "باقي " + Fmt.ar(ramadan.daysTo) + " يوم على رمضان",
                        color = Ink,
                        fontSize = 17.sp,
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
                        .size(62.dp)
                        .background(Gold.copy(alpha = 0.16f), RoundedCornerShape(18.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        Fmt.ar(if (ramadan.inRamadan) ramadan.dayNumber else ramadan.daysTo),
                        color = Gold,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // ---------- سجل الصيام ----------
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
            var dayIndex = 1
            while (dayIndex <= ramadan.total) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    var i = dayIndex
                    while (i < dayIndex + 10 && i <= ramadan.total) {
                        val d = i
                        val done = store.isFasting(ramadan.year, d)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(34.dp)
                                .background(
                                    if (done) Emerald.copy(alpha = 0.75f) else Color.White.copy(alpha = 0.05f),
                                    RoundedCornerShape(9.dp)
                                )
                                .clickable {
                                    store.toggleFasting(ramadan.year, d)
                                    refresh++
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                Fmt.ar(d),
                                color = if (done) Color(0xFFEAFFF6) else InkDim,
                                fontSize = 11.sp
                            )
                        }
                        i++
                    }
                }
                Spacer(Modifier.height(6.dp))
                dayIndex += 10
            }
        }

        Spacer(Modifier.height(12.dp))

        // ---------- اختصارات ----------
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            QuickCard("الأذكار", 2, onGo, Modifier.weight(1f))
            QuickCard("التسبيح", 3, onGo, Modifier.weight(1f))
            QuickCard("المواقيت", 1, onGo, Modifier.weight(1f))
        }

        Spacer(Modifier.height(12.dp))

        // ---------- دعاء اليوم ----------
        val duas = Content.duas
        if (duas.isNotEmpty()) {
            val index = (today.toEpochDay() % duas.size).toInt()
            val dua = duas[index]
            SectionCard {
                Text("دعاء اليوم", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text(
                    dua.text,
                    color = Ink,
                    fontFamily = Amiri,
                    fontSize = 19.sp,
                    lineHeight = 32.sp
                )
                Spacer(Modifier.height(6.dp))
                Text(dua.title + " — " + dua.source, color = InkDim, fontSize = 11.sp)
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun QuickCard(title: String, tab: Int, onGo: (Int) -> Unit, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.clickable { onGo(tab) },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f)),
        border = androidx.compose.foundation.BorderStroke(1.dp, Gold.copy(alpha = 0.16f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(Gold, RoundedCornerShape(3.dp))
            )
            Spacer(Modifier.height(6.dp))
            Text(title, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
    }
}
