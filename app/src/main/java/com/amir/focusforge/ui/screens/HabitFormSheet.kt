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
import androidx.compose.ui.unit.dp
import com.amir.focusforge.data.*
import com.amir.focusforge.util.*
import com.amir.focusforge.ui.theme.*
import com.amir.focusforge.ui.components.*
import com.amir.focusforge.viewmodel.ForgeViewModel
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.*
import android.app.TimePickerDialog
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitFormSheet(original: Habit, vm: ForgeViewModel, close: () -> Unit) {
    var h by remember { mutableStateOf(original) }
    var delete by remember { mutableStateOf(false) }
    var frequency by remember { mutableIntStateOf(when (h.days) { 127 -> 0; 31 -> 1; else -> 2 }) }
    val context = LocalContext.current
    val editing = h.id != 0L
    ModalBottomSheet(onDismissRequest = close, containerColor = Panel,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(Modifier.fillMaxWidth().imePadding().verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Heading(if (editing) "Edit habit" else "New habit")
            OutlinedTextField(h.name, { h = h.copy(name = it.take(60)) }, Modifier.fillMaxWidth(),
                singleLine = true, label = { Text("Habit name") })
            OutlinedTextField(h.goal, { h = h.copy(goal = it.take(60)) }, Modifier.fillMaxWidth(),
                singleLine = true, label = { Text("Daily target  ·  e.g. 20 pages") })
            Caption("CATEGORY")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("Health", "Coding", "Mindset", "Fitness", "Study", "Finance")) { cat ->
                    FilterChip(h.category == cat, { h = h.copy(category = cat) }, { Text(cat) })
                }
            }
            Caption("ACCENT")
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                Palette.forEachIndexed { i, color ->
                    IconButton({ h = h.copy(color = i) }, Modifier.weight(1f).semantics {
                        contentDescription = listOf("Green", "Indigo", "Purple", "Amber", "Blue", "Rose")[i]
                        selected = h.color == i
                    }) {
                        Box(Modifier.size(32.dp).background(color, CircleShape), Alignment.Center) {
                            if (h.color == i) Icon(Icons.Rounded.Check, null, tint = Ink)
                        }
                    }
                }
            }
            Caption("FREQUENCY")
            Row(Modifier.horizontalScroll(rememberScrollState()), Arrangement.spacedBy(8.dp)) {
                listOf("Daily", "Weekdays", "Custom").forEachIndexed { i, label ->
                    FilterChip(frequency == i, {
                        frequency = i
                        h = h.copy(days = listOf(127, 31, 0)[i])
                    }, { Text(label) })
                }
            }
            if (frequency == 2) Row(Modifier.horizontalScroll(rememberScrollState())) {
                listOf("Mo", "Tu", "We", "Th", "Fr", "Sa", "Su").forEachIndexed { i, label ->
                    val bit = 1 shl i
                    val on = h.days and bit != 0
                    IconToggleButton(on, { h = h.copy(days = h.days xor bit) }) {
                        Caption(label, if (on) Mint else Muted)
                    }
                }
            }
            Row {
                TextButton({
                    val time = h.reminder.ifEmpty { "08:00" }.split(":")
                    TimePickerDialog(context, { _, hour, minute ->
                        h = h.copy(reminder = String.format(Locale.ROOT, "%02d:%02d", hour, minute))
                    }, time[0].toInt(), time[1].toInt(), true).show()
                }) { Text("Reminder label  ·  " + h.reminder.ifEmpty { "Set time" }) }
                if (h.reminder.isNotEmpty()) TextButton({ h = h.copy(reminder = "") }) { Text("Remove") }
            }
            Button({
                vm.save(h.copy(name = h.name.trim(), goal = h.goal.trim()))
                close()
            }, Modifier.fillMaxWidth().height(52.dp), enabled = h.name.isNotBlank() && h.days != 0) {
                Text(if (editing) "Save changes" else "Create habit")
            }
            if (editing) TextButton({ delete = true }) { Text("Delete habit", color = MaterialTheme.colorScheme.error) }
        }
    }
    if (delete) AlertDialog(onDismissRequest = { delete = false },
        title = { Text("Delete ${original.name}?") },
        text = { Text("This removes its check-ins. Focus minutes will be kept.") },
        confirmButton = { TextButton({ vm.delete(original); close() }) { Text("Delete") } },
        dismissButton = { TextButton({ delete = false }) { Text("Cancel") } })
}
