package com.amir.focusforge.ui.components

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.amir.focusforge.data.*
import com.amir.focusforge.util.*
import com.amir.focusforge.ui.theme.*

import androidx.compose.animation.core.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.Dp

@Composable
fun Page(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp), content = content)
}

@Composable
fun Tile(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Surface(modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), color = Panel,
        border = BorderStroke(1.dp, Line)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
    }
}

@Composable
fun Heading(label: String) {
    Text(label, fontSize = 31.sp, fontWeight = FontWeight.Bold, letterSpacing = (-1).sp)
}

@Composable
fun Title(label: String) {
    Text(label, fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
}

@Composable
fun Caption(label: String, tint: Color = Muted) {
    Text(label, color = tint, fontSize = 12.sp, lineHeight = 17.sp, fontWeight = FontWeight.Medium)
}

@Composable
fun Ring(value: Float, tint: Color, diameter: Dp, inside: @Composable () -> Unit) {
    val motion = remember(tint) { Animatable(0f) }
    LaunchedEffect(value, tint) {
        motion.animateTo(value, tween(if (diameter > 160.dp && motion.value > 0f) 100 else 650,
            easing = LinearEasing))
    }
    Box(Modifier.widthIn(max = diameter).fillMaxWidth().aspectRatio(1f), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val stroke = w * .055f
            val inset = stroke * 1.5f
            val r = w / 2 - inset
            drawCircle(Brush.radialGradient(listOf(Color.Transparent, tint.copy(.14f), Color.Transparent),
                radius = w / 2))
            drawCircle(Line, r, style = Stroke(stroke))
            if (diameter > 160.dp) repeat(60) {
                val a = Math.PI * it / 30
                val v = Offset(kotlin.math.cos(a).toFloat(), kotlin.math.sin(a).toFloat())
                drawLine(Muted.copy(.55f), center + v * (r - stroke),
                    center + v * (r - stroke * if (it % 5 == 0) 1.55f else 1.2f), 2f)
            }
            if (motion.value > 0f) {
                for (i in 3 downTo 0) drawArc(if (i == 0) tint else tint.copy(.06f),
                    -90f, 360 * motion.value, false, Offset(inset, inset), Size(2*r, 2*r),
                    style = Stroke(stroke * (1 + i * .52f), cap = StrokeCap.Round))
                val angle = 2 * Math.PI * motion.value
                drawCircle(Color.White, stroke * .25f,
                    center + Offset(kotlin.math.sin(angle).toFloat(), -kotlin.math.cos(angle).toFloat()) * r)
            }
        }
        inside()
    }
}

@Composable
fun WeekBars(values: List<Int>, labels: List<String>) {
    val growth = remember { Animatable(0f) }
    LaunchedEffect(Unit) { growth.animateTo(1f, tween(600)) }
    Canvas(Modifier.fillMaxWidth().height(132.dp).semantics {
        contentDescription = labels.zip(values).joinToString { (d, n) -> "$d $n%" }
    }) {
        val step = size.width / 7
        repeat(5) {
            val y = size.height * it / 4
            drawLine(Line, Offset(0f, y), Offset(size.width, y))
        }
        values.forEachIndexed { i, n ->
            val h = maxOf(3.dp.toPx(), size.height * n / 100 * growth.value)
            drawRoundRect(Brush.verticalGradient(listOf(Mint, Mint.copy(.5f)), size.height - h, size.height),
                Offset(step * (i + .21f), size.height - h), Size(step * .58f, h), CornerRadius(7.dp.toPx()))
        }
    }
    Row { labels.forEach { Box(Modifier.weight(1f), Alignment.Center) { Caption(it) } } }
}

@Composable
fun Heatmap(values: List<Int>) {
    values.chunked(7).forEach { week ->
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            week.forEach { n ->
                Box(Modifier.weight(1f).aspectRatio(1.6f).background(
                    if (n == 0) Line else Mint.copy(.13f + n * .0087f), RoundedCornerShape(5.dp))
                    .semantics { contentDescription = "$n percent" })
            }
        }
    }
}
