package com.rafiq.ramadan.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rafiq.ramadan.Content
import com.rafiq.ramadan.Fmt

@Composable
fun DuasScreen() {
    var mode by remember { mutableIntStateOf(0) }
    val duas = Content.duas
    val surahs = Content.surahs

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(14.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf("أدعية", "سور قصيرة").forEachIndexed { index, title ->
                val selected = mode == index
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            if (selected) Gold else Color.Transparent,
                            RoundedCornerShape(11.dp)
                        )
                        .clickable { mode = index }
                        .padding(vertical = 9.dp),
                    contentAlignment = androidx.compose.ui.Alignment.Center
                ) {
                    Text(
                        title,
                        color = if (selected) Color(0xFF1B1206) else InkSoft,
                        fontSize = 13.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }

        if (mode == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(duas) { _, dua ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.045f)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Gold.copy(alpha = 0.16f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(dua.title, color = Gold, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            Text(
                                dua.text,
                                color = Ink,
                                fontFamily = Amiri,
                                fontSize = 19.sp,
                                lineHeight = 32.sp
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(dua.source, color = InkDim, fontSize = 11.sp)
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(surahs) { _, surah ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.045f)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Gold.copy(alpha = 0.16f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                surah.name,
                                color = Gold,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(8.dp))
                            surah.ayahs.forEachIndexed { index, ayah ->
                                Text(
                                    ayah + " ﴿" + Fmt.ar(index + 1) + "﴾",
                                    color = Ink,
                                    fontFamily = Amiri,
                                    fontSize = 19.sp,
                                    lineHeight = 34.sp,
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
