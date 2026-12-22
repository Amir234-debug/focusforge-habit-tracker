package com.amir.focusforge.viewmodel

import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.amir.focusforge.data.*
import com.amir.focusforge.util.*
import java.time.LocalDate
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class ForgeViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = Repository(ForgeDatabase.get(app))
    val data = repo.dashboard.stateIn(viewModelScope, SharingStarted.Eagerly, Dashboard())
    val day = MutableStateFlow(LocalDate.now().toEpochDay())
    val timer = MutableStateFlow(Timer())
    private var ticker: Job? = null

    init {
        viewModelScope.launch {
            while (isActive) {
                day.value = LocalDate.now().toEpochDay()
                delay(5000)
            }
        }
        viewModelScope.launch {
            data.collect { d ->
                val t = timer.value
                if (t.habit != null && d.habits.none { it.id == t.habit })
                    timer.value = t.copy(habit = null)
                if (t.phase == Phase.Ready) mode(t.mode)
            }
        }
    }

    fun mode(index: Int) {
        ticker?.cancel()
        timer.value = Timer(index, data.value.preferences.durations()[index] * 60000L,
            habit = timer.value.habit)
    }
    fun link(id: Long?) { timer.value = timer.value.copy(habit = id) }
    private fun transition(next: Timer) {
        val old = timer.value
        timer.value = next
        if (old.phase == Phase.Running && next.phase == Phase.Finished && next.mode == 0) {
            val end = java.time.ZonedDateTime.now().minusNanos(
                (SystemClock.elapsedRealtime() - next.deadline).coerceAtLeast(0) * 1000000)
            viewModelScope.launch {
                repo.log(Session(end.toLocalDate().toEpochDay(), (next.total / 60000).toInt(), next.habit))
            }
        }
    }
    fun press() {
        ticker?.cancel()
        val t = timer.value
        if (t.phase == Phase.Finished) mode(t.mode)
        transition(timer.value.press(SystemClock.elapsedRealtime()))
        if (timer.value.phase == Phase.Running) ticker = viewModelScope.launch {
            while (timer.value.phase == Phase.Running) {
                delay(100)
                transition(timer.value.tick(SystemClock.elapsedRealtime()))
            }
        }
    }
    fun save(h: Habit) = viewModelScope.launch { repo.save(h) }
    fun delete(h: Habit) = viewModelScope.launch { repo.delete(h.id) }
    fun settings(p: Preferences) = viewModelScope.launch { repo.save(p) }
    fun toggle(h: Habit, date: Long) = viewModelScope.launch { repo.toggle(CheckIn(h.id, date)) }
    fun seed() = viewModelScope.launch { repo.seed(day.value) }
    fun clear() {
        ticker?.cancel()
        timer.value = Timer()
        viewModelScope.launch { repo.clear() }
    }
}
