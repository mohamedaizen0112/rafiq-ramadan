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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rafiq.ramadan.Content
import com.rafiq.ramadan.Fmt
import com.rafiq.ramadan.Store
import java.time.LocalDate

@Composable
fun AzkarScreen(store: Store) {
    val categories = Content.azkar
    if (categories.isEmpty()) {
        Text("جاري التحميل…", color = InkDim, modifier = Modifier.padding(16.dp))
        return
    }

    var categoryIndex by remember { mutableIntStateOf(0) }
    var refresh by remember { mutableIntStateOf(0) }
    val version = refresh
    val dateKey = LocalDate.now().toString()
    val category = categories[categoryIndex.coerceIn(0, categories.size - 1)]

    Column(modifier = Modifier.fillMaxSize()) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(categories) { index, item ->
                val selected = index == categoryIndex
                Box(
                    modifier = Modifier
                        .background(
                            if (selected) Gold else Color.White.copy(alpha = 0.05f),
                            RoundedCornerShape(20.dp)
                        )
                        .clickable { categoryIndex = index }
                        .padding(horizontal = 14.dp, vertical = 9.dp)
                ) {
                    Text(
                        item.title,
                        color = if (selected) Color(0xFF1B1206) else InkSoft,
                        fontSize = 13.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(category.title, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Box(
                modifier = Modifier
                    .background(Color.White.copy(alpha = 0.06f), RoundedCornerShape(10.dp))
                    .clickable { refresh++ }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text("تصفير", color = InkSoft, fontSize = 11.sp)
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            itemsIndexed(category.items) { index, zikr ->
                val count = store.azkarCount(dateKey, category.id, index)
                val done = count >= zikr.repeat
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (done) store.setAzkarCount(dateKey, category.id, index, 0)
                            else store.setAzkarCount(dateKey, category.id, index, count + 1)
                            refresh++
                        },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (done) Emerald.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.045f)
                    ),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (done) Emerald.copy(alpha = 0.5f) else Gold.copy(alpha = 0.16f)
                    )
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            zikr.text,
                            color = Ink,
                            fontFamily = Amiri,
                            fontSize = 19.sp,
                            lineHeight = 32.sp
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "التكرار: " + Fmt.ar(count.coerceAtMost(zikr.repeat)) + " من " + Fmt.ar(zikr.repeat),
                                color = InkDim,
                                fontSize = 11.sp
                            )
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(
                                        if (done) Emerald.copy(alpha = 0.3f) else Gold.copy(alpha = 0.15f),
                                        RoundedCornerShape(11.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    if (done) "✓" else Fmt.ar(zikr.repeat),
                                    color = if (done) Color(0xFF9DF3D3) else Gold,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
