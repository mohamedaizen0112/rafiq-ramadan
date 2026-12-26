package com.rafiq.ramadan.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rafiq.ramadan.Hijri
import com.rafiq.ramadan.Store
import kotlin.random.Random

private data class Tab(val title: String, val icon: ImageVector)

private val tabs = listOf(
    Tab("الرئيسية", Icons.Filled.Home),
    Tab("المواقيت", Icons.Filled.DateRange),
    Tab("الأذكار", Icons.Filled.Star),
    Tab("التسبيح", Icons.Filled.Refresh),
    Tab("الأدعية", Icons.Filled.Favorite)
)

private data class Star(val x: Float, val y: Float, val r: Float, val phase: Float)

@Composable
fun RafiqApp(store: Store) {
    var tab by rememberSaveable { mutableStateOf(0) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        RafiqTheme {
            Box(modifier = Modifier.fillMaxSize()) {
                NightSky()
                Scaffold(
                    containerColor = Color.Transparent,
                    bottomBar = {
                        NavigationBar(containerColor = Color(0xFF0B0D24)) {
                            tabs.forEachIndexed { index, item ->
                                NavigationBarItem(
                                    selected = tab == index,
                                    onClick = { tab = index },
                                    icon = { Icon(item.icon, contentDescription = item.title) },
                                    label = { Text(item.title, fontSize = 11.sp) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Gold,
                                        selectedTextColor = Gold,
                                        indicatorColor = Gold.copy(alpha = 0.14f),
                                        unselectedIconColor = InkDim,
                                        unselectedTextColor = InkDim
                                    )
                                )
                            }
                        }
                    }
                ) { padding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                    ) {
                        AppHeader(onSettings = { tab = 1 })
                        AnimatedContent(
                            targetState = tab,
                            transitionSpec = {
                                val direction = if (targetState > initialState) 1 else -1
                                (fadeIn(tween(260)) + slideInHorizontally(tween(320)) { it / 6 * direction }) togetherWith
                                    (fadeOut(tween(160)) + slideOutHorizontally(tween(320)) { -it / 8 * direction })
                            },
                            label = "tabs"
                        ) { index ->
                            when (index) {
                                0 -> HomeScreen(store = store, onGo = { tab = it })
                                1 -> TimesScreen(store = store)
                                2 -> AzkarScreen(store = store)
                                3 -> TasbihScreen(store = store)
                                else -> DuasScreen()
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NightSky() {
    val transition = rememberInfiniteTransition(label = "sky")
    val twinkle by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3600, easing = LinearEasing), RepeatMode.Reverse),
        label = "twinkle"
    )
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(20000, easing = LinearEasing), RepeatMode.Reverse),
        label = "drift"
    )
    val stars = remember {
        List(80) {
            Star(
                x = Random.nextFloat(),
                y = Random.nextFloat(),
                r = 0.7f + Random.nextFloat() * 1.7f,
                phase = Random.nextFloat()
            )
        }
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        drawRect(Brush.verticalGradient(listOf(Bg, Bg2, Bg)))
        val glowCenter = Offset(size.width * 0.78f, size.height * (0.05f + drift * 0.08f))
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Gold.copy(alpha = 0.10f), Color.Transparent),
                center = glowCenter,
                radius = size.minDimension * 0.55f
            ),
            radius = size.minDimension * 0.55f,
            center = glowCenter
        )
        val violetCenter = Offset(size.width * 0.15f, size.height * (0.75f - drift * 0.06f))
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Violet.copy(alpha = 0.12f), Color.Transparent),
                center = violetCenter,
                radius = size.minDimension * 0.6f
            ),
            radius = size.minDimension * 0.6f,
            center = violetCenter
        )
        stars.forEach { star ->
            val alpha = (0.10f + 0.55f * star.phase) * (0.35f + 0.65f * twinkle)
            drawCircle(
                color = Color.White.copy(alpha = alpha.coerceIn(0.05f, 0.7f)),
                radius = star.r.dp.toPx(),
                center = Offset(star.x * size.width, star.y * size.height)
            )
        }
    }
}

@Composable
private fun AppHeader(onSettings: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 18.dp, end = 8.dp, top = 14.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = "رفيق رمضان",
                color = Ink,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = Hijri.label(),
                color = InkDim,
                fontSize = 12.sp
            )
        }
        IconButton(onClick = onSettings) {
            Icon(Icons.Filled.Settings, contentDescription = "الإعدادات", tint = Gold)
        }
    }
}

@Composable
fun SectionCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f)),
        border = BorderStroke(1.dp, Gold.copy(alpha = 0.16f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            content()
        }
    }
}
