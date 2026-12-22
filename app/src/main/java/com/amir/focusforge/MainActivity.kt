package com.amir.focusforge

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.sp
import com.amir.focusforge.data.*
import com.amir.focusforge.util.*
import com.amir.focusforge.ui.theme.*
import com.amir.focusforge.ui.components.*
import com.amir.focusforge.viewmodel.ForgeViewModel
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.SystemBarStyle
import androidx.activity.viewModels
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.amir.focusforge.ui.screens.*

class MainActivity : ComponentActivity() {
    private val vm by viewModels<ForgeViewModel>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.rgb(20, 20, 24))
        )
        setContent { ForgeTheme { ForgeApp(vm) } }
    }
}

@Composable
fun ForgeApp(vm: ForgeViewModel) {
    val d by vm.data.collectAsStateWithLifecycle()
    val today by vm.day.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var editor by remember { mutableStateOf<Habit?>(null) }
    val tabs = listOf("Today" to Icons.Rounded.Today, "Focus" to Icons.Rounded.Timelapse,
        "Analytics" to Icons.Rounded.BarChart, "Settings" to Icons.Rounded.Settings)
    Scaffold(bottomBar = {
        NavigationBar(containerColor = Panel) {
            tabs.forEachIndexed { i, (label, icon) ->
                NavigationBarItem(tab == i, { tab = i }, { Icon(icon, null) },
                    label = { Text(label, maxLines = 1, fontSize = 11.sp) })
            }
        }
    }) { padding ->
        Box(Modifier.padding(padding)) {
            when (tab) {
                0 -> TodayScreen(d, today, vm) { editor = it }
                1 -> FocusScreen(d, today, vm)
                2 -> AnalyticsScreen(d, today)
                else -> SettingsScreen(d, vm)
            }
        }
    }
    editor?.let { HabitFormSheet(it, vm) { editor = null } }
}
