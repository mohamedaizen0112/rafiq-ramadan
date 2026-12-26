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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rafiq.ramadan.Fmt
import com.rafiq.ramadan.Store

private val presets = listOf(
    "سبحان الله",
    "الحمد لله",
    "الله أكبر",
    "لا إله إلا الله",
    "أستغفر الله",
    "لا حول ولا قوة إلا بالله"
)

@Composable
fun TasbihScreen(store: Store) {
    var refresh by remember { mutableIntStateOf(0) }
    val version = refresh
    val haptic = LocalHapticFeedback.current
    val preset = store.tasbihPreset
    val count = store.tasbihCount(preset)
    val total = store.getInt("tasbihTotal", 0)
    val target = store.tasbihTarget

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("الإجمالي", color = InkDim, fontSize = 12.sp)
            Text(Fmt.ar(total), color = Gold, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(18.dp))

        Box(
            modifier = Modifier
                .size(250.dp)
                .background(
                    Brush.radialGradient(
                        listOf(Emerald.copy(alpha = 0.35f), Color(0xFF061F19))
                    ),
                    CircleShape
                )
                .clickable {
                    store.addTasbih(preset)
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    refresh++
                },
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    Fmt.ar(count),
                    color = Color(0xFFFFF7E4),
                    fontSize = 54.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(6.dp))
                Text("اضغط للتسبيح", color = InkDim, fontSize = 12.sp)
            }
        }

        Spacer(Modifier.height(18.dp))

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            var i = 0
            while (i < presets.size) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    var j = i
                    while (j < i + 2 && j < presets.size) {
                        val p = presets[j]
                        val selected = p == preset
                        Box(
                            modifier = Modifier
                                .background(
                                    if (selected) Gold else Color.White.copy(alpha = 0.05f),
                                    RoundedCornerShape(18.dp)
                                )
                                .clickable {
                                    store.tasbihPreset = p
                                    refresh++
                                }
                                .padding(horizontal = 14.dp, vertical = 9.dp)
                        ) {
                            Text(
                                p,
                                color = if (selected) Color(0xFF1B1206) else InkSoft,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                        j++
                    }
                }
                Spacer(Modifier.height(8.dp))
                i += 2
            }
        }

        Spacer(Modifier.height(10.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("الهدف", color = InkSoft, fontSize = 12.sp)
            listOf(33, 100, 1000).forEach { value ->
                val selected = value == target
                Box(
                    modifier = Modifier
                        .background(
                            if (selected) Gold else Color.White.copy(alpha = 0.05f),
                            RoundedCornerShape(11.dp)
                        )
                        .clickable {
                            store.tasbihTarget = value
                            refresh++
                        }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Text(
                        Fmt.ar(value),
                        color = if (selected) Color(0xFF1B1206) else InkSoft,
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
            Box(
                modifier = Modifier
                    .background(Color.White.copy(alpha = 0.06f), RoundedCornerShape(11.dp))
                    .clickable {
                        store.resetTasbih(preset)
                        refresh++
                    }
                    .padding(horizontal = 12.dp, vertical = 7.dp)
            ) {
                Text("تصفير", color = InkSoft, fontSize = 12.sp)
            }
        }

        Spacer(Modifier.height(14.dp))
        Text(
            "التسبيح محفوظ على جهازك.",
            color = InkDim,
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(24.dp))
    }
}
