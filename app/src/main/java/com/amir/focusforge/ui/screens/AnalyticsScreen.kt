package com.amir.focusforge.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.amir.focusforge.data.*
import com.amir.focusforge.util.*
import com.amir.focusforge.ui.theme.*
import com.amir.focusforge.ui.components.*
@Composable
fun AnalyticsScreen(d: Dashboard, today: Long) {
    val days = (today - 27..today).toList()
    val rates = remember(d, today) { days.map { d.rate(it) } }
    val ranks = remember(d, today) {
        d.habits.map { it to d.stats(it, today) }.sortedByDescending { it.second.longest }
    }
    Page {
        Heading("Analytics")
        Tile {
            Title("Weekly consistency")
            Caption("Last 7 days  ·  ${rates.takeLast(7).average().toInt()}% average", Mint)
            WeekBars(rates.takeLast(7), days.takeLast(7).map { it.date().dayOfWeek.name.take(2) })
        }
        Tile {
            Title("Activity")
            Caption("Last 28 days  ·  oldest to newest")
            Heatmap(rates)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Caption("Less")
                listOf(Line, Mint.copy(.35f), Mint.copy(.65f), Mint).forEach {
                    Box(Modifier.size(12.dp).background(it, RoundedCornerShape(3.dp)))
                }
                Caption("More")
            }
        }
        Title("Longest streaks")
        if (ranks.isEmpty()) Caption("Add habits or load a demo in Settings to see your rankings.")
        ranks.forEachIndexed { i, (h, stats) ->
            Tile {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Caption("#${i + 1}   ")
                    Text(h.name, Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                    Icon(Icons.Rounded.LocalFireDepartment, null, Modifier.size(18.dp), Amber)
                    Caption("${stats.longest} days", Amber)
                }
                LinearProgressIndicator(progress = { stats.rate / 100f }, modifier = Modifier.fillMaxWidth(),
                    color = Palette[h.color], trackColor = Line)
                Caption("${stats.rate}% of scheduled days  ·  ${d.sessions.filter { it.habit == h.id }.sumOf { it.minutes }} focus min")
            }
        }
    }
}
