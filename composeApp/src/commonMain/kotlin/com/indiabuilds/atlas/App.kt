package com.indiabuilds.atlas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import com.indiabuilds.atlas.data.AtlasViewModel
import com.indiabuilds.atlas.ui.AtlasApp
import com.indiabuilds.atlas.ui.AtlasTheme

@Composable
private fun LoadingScreen(message: String? = null) {
    val t = rememberInfiniteTransition(label = "load")
    val rot by t.animateFloat(0f, 360f, infiniteRepeatable(tween(1500, easing = LinearEasing)), label = "rot")
    val pulse by t.animateFloat(0.55f, 1f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "pulse")
    Box(Modifier.fillMaxSize().background(Color(0xFF07090D)), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Canvas(Modifier.size(84.dp)) {
                val sw = 7.dp.toPx()
                val tl = Offset(sw / 2, sw / 2)
                val sz = Size(size.width - sw, size.height - sw)
                val cols = listOf(Color(0xFFFF9933), Color.White, Color(0xFF138808))
                cols.forEachIndexed { i, c ->
                    drawArc(
                        c.copy(alpha = pulse), rot + i * 120f, 80f, false, tl, sz,
                        style = Stroke(sw, cap = StrokeCap.Round)
                    )
                }
            }
            Text(
                "INDIA BUILDS", style = MaterialTheme.typography.labelLarge,
                color = Color.White.copy(alpha = pulse), letterSpacing = 4.sp,
                modifier = Modifier.padding(top = 22.dp)
            )
            if (message != null) Text(
                message, color = Color(0xFFFF9F43), textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 18.dp, start = 32.dp, end = 32.dp)
            )
        }
    }
}

@Composable
fun App() {
    val vm = remember { AtlasViewModel() }
    LaunchedEffect(Unit) { vm.load() }
    AtlasTheme(dark = vm.darkOverride ?: true) {
        when {
            vm.error != null -> LoadingScreen(vm.error)
            !vm.ready -> LoadingScreen()
            else -> AtlasApp(vm)
        }
    }
}
