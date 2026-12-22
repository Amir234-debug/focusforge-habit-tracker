package com.amir.focusforge.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.amir.focusforge.data.*
import com.amir.focusforge.util.*
import com.amir.focusforge.ui.theme.*
import com.amir.focusforge.ui.components.*
import com.amir.focusforge.viewmodel.ForgeViewModel
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.runtime.saveable.rememberSaveable
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@Composable
fun TodayScreen(d: Dashboard, today: Long, vm: ForgeViewModel, edit: (Habit) -> Unit) {
    var selected by rememberSaveable(today) { mutableLongStateOf(today) }
    val due = d.habits.filter { it.due(selected) }
    val done = due.count { CheckIn(it.id, selected) in d.checks }
    val rate = d.rate(selected)
    val stats = remember(d, today) { d.habits.associateWith { d.stats(it, today) } }
    val haptic = LocalHapticFeedback.current
    val scroll = rememberScrollState()
    LaunchedEffect(scroll.maxValue) { scroll.scrollTo(scroll.maxValue) }
    Page {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Caption(today.date().format(DateTimeFormatter.ofPattern("EEEE, MMMM d")).uppercase(), Mint)
                Heading("Good " + when (LocalTime.now().hour) {
                    in 0..11 -> "morning"
                    in 12..17 -> "afternoon"
                    else -> "evening"
                })
            }
            FloatingActionButton({ edit(Habit()) }, Modifier.size(48.dp),
                containerColor = Mint, contentColor = Ink, shape = CircleShape) {
                Icon(Icons.Rounded.Add, "Create habit")
            }
        }
        Tile {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Caption(if (today == selected) "DAILY PROGRESS" else selected.date().toString())
                    Heading("$done / ${due.size}")
                    Caption(when {
                        due.isEmpty() -> "No habits scheduled"
                        done == due.size -> "All habits complete"
                        else -> "habits done · ${due.size - done} left"
                    })
                }
                Box(Modifier.weight(1f), Alignment.CenterEnd) {
                    Ring(rate / 100f, Mint, 126.dp) {
                        Text("$rate%", fontSize = 23.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            HorizontalDivider(color = Line)
            Row {
                val minutes = d.sessions.filter { it.day == today }.sumOf { it.minutes }
                listOf(Triple("Best streak", "${stats.values.maxOfOrNull { it.current } ?: 0}d", Amber),
                    Triple("Done today", d.habits.count { it.due(today) && CheckIn(it.id, today) in d.checks }.toString(), Mint),
                    Triple("Focus today", "${minutes}m", Color(0xFFA5B4FC))).forEach { (label, value, tint) ->
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(value, color = tint, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                        Caption(label)
                    }
                }
            }
        }
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val cell = maxOf(38.dp, (maxWidth - 36.dp) / 7)
            Row(Modifier.horizontalScroll(scroll), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (day in today - 6..today) {
                    val active = selected == day
                    Column(Modifier.width(cell).clip(RoundedCornerShape(16.dp))
                        .background(if (active) Mint else Panel).clickable { selected = day }.padding(vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally) {
                        Caption(day.date().dayOfWeek.name.take(2), if (active) Ink else Muted)
                        Text(day.date().dayOfMonth.toString(), color = if (active) Ink else Color.White,
                            fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(5.dp))
                        Box(Modifier.size(5.dp).background(if (active) Ink else if (d.rate(day) > 0) Mint else Line, CircleShape))
                    }
                }
            }
        }
        Title(if (selected == today) "Today’s habits" else selected.date().format(DateTimeFormatter.ofPattern("EEEE, MMM d")))
        if (due.isEmpty()) Tile {
            Caption(if (d.habits.isEmpty()) "Tap + to add your first habit or load sample history in Settings."
                else "Nothing scheduled for this day. Tap a habit below to edit its schedule.")
        }
        for (h in due) {
            val checked = CheckIn(h.id, selected) in d.checks
            val accent = Palette[h.color]
            Tile(Modifier.clip(RoundedCornerShape(22.dp)).clickable { edit(h) }) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(Modifier.size(10.dp).background(accent, CircleShape))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(h.name, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.background(accent.copy(.14f), CircleShape).padding(horizontal = 8.dp, vertical = 3.dp)) {
                                Caption(h.category, if (h.color == 1) Color(0xFFA5B4FC) else accent)
                            }
                            Spacer(Modifier.width(10.dp))
                            Icon(Icons.Rounded.LocalFireDepartment, "Active streak", Modifier.size(16.dp), Amber)
                            Caption("${stats[h]?.current}d", Amber)
                        }
                        val detail = listOf(h.goal, h.reminder).filter { it.isNotBlank() }
                        if (detail.isNotEmpty()) Caption(detail.joinToString("  ·  "))
                    }
                    IconToggleButton(checked, {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        vm.toggle(h, selected)
                    }) {
                        Icon(if (checked) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            "Complete ${h.name}", Modifier.size(34.dp), if (checked) Mint else Muted)
                    }
                }
            }
        }
        if (d.habits.size > due.size) {
            Caption("OFF SCHEDULE")
            d.habits.filterNot { it.due(selected) }.forEach { h ->
                TextButton({ edit(h) }) { Text(h.name) }
            }
        }
    }
}
