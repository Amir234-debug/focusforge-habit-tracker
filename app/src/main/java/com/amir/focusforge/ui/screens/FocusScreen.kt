package com.amir.focusforge.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.util.Locale

val modes = listOf("Focus", "Short break", "Long break")

@Composable
fun FocusScreen(d: Dashboard, today: Long, vm: ForgeViewModel) {
    val timer by vm.timer.collectAsStateWithLifecycle()
    val running = timer.phase == Phase.Running
    val locked = running || timer.phase == Phase.Paused
    val tint = if (timer.mode == 0) Indigo else Mint
    var menu by remember { mutableStateOf(false) }
    Page {
        Heading("Focus")
        Row(Modifier.fillMaxWidth().background(Panel, CircleShape).padding(4.dp)) {
            modes.forEachIndexed { i, name ->
                Box(Modifier.weight(1f).clip(CircleShape)
                    .background(if (i == timer.mode) tint else Color.Transparent)
                    .clickable(enabled = !locked) { vm.mode(i) }.padding(vertical = 14.dp), Alignment.Center) {
                    Caption(name, if (i == timer.mode) Color.White else Muted)
                }
            }
        }
        Box(Modifier.fillMaxWidth(), Alignment.Center) {
            Ring(timer.left.toFloat() / timer.total, tint, 272.dp) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Caption(timer.phase.name.uppercase())
                    val sec = (timer.left + 999) / 1000
                    Text(String.format(Locale.ROOT, "%02d:%02d", sec / 60, sec % 60),
                        fontSize = 42.sp, fontWeight = FontWeight.Bold, letterSpacing = (-1).sp)
                    Caption(modes[timer.mode])
                }
            }
        }
        Row(Modifier.fillMaxWidth(), Arrangement.Center, Alignment.CenterVertically) {
            Button(vm::press, Modifier.height(60.dp).width(174.dp),
                colors = ButtonDefaults.buttonColors(containerColor = tint, contentColor = Color.White)) {
                Icon(if (running) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, null)
                Text(when (timer.phase) {
                    Phase.Running -> "Pause"
                    Phase.Paused -> "Resume"
                    Phase.Ready -> "Start"
                    Phase.Finished -> "Start again"
                })
            }
            Spacer(Modifier.width(12.dp))
            FilledTonalIconButton({ vm.mode(timer.mode) }, Modifier.size(60.dp)) {
                Icon(Icons.Rounded.Refresh, "Reset")
            }
        }
        Tile {
            if (timer.mode == 0) {
                Caption("LINKED HABIT")
                Box {
                    Row(Modifier.fillMaxWidth().clickable(enabled = !locked) { menu = true }.padding(vertical = 6.dp)) {
                        Text(d.habits.find { it.id == timer.habit }?.name ?: "No habit linked", Modifier.weight(1f))
                        Icon(Icons.Rounded.ExpandMore, "Select habit")
                    }
                    DropdownMenu(menu, { menu = false }) {
                        DropdownMenuItem({ Text("No habit") }, { vm.link(null); menu = false })
                        d.habits.forEach { h ->
                            DropdownMenuItem({ Text(h.name) }, { vm.link(h.id); menu = false })
                        }
                    }
                }
                HorizontalDivider(color = Line)
            }
            val sessions = d.sessions.filter { it.day == today }
            Caption("Today  ·  ${sessions.size} focus sessions  ·  ${sessions.sumOf { it.minutes }} min")
            if (locked) Caption("Reset to switch modes or change the linked habit.")
        }
    }
}
