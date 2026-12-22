package com.amir.focusforge.util

import com.amir.focusforge.data.*
import java.time.LocalDate
import kotlin.math.roundToInt

fun Long.date(): LocalDate = LocalDate.ofEpochDay(this)
fun Habit.due(day: Long) = day >= start && days and (1 shl (day.date().dayOfWeek.value - 1)) != 0
fun percentage(done: Int, total: Int) = if (total == 0) 0 else (100.0 * done / total).roundToInt()
fun Dashboard.rate(day: Long): Int {
    val due = habits.filter { it.due(day) }
    return percentage(due.count { CheckIn(it.id, day) in checks }, due.size)
}

data class Stats(val current: Int, val longest: Int, val rate: Int)
fun Dashboard.stats(h: Habit, through: Long): Stats {
    var run = 0
    var longest = 0
    var due = 0
    var done = 0
    for (day in h.start..through) {
        if (!h.due(day)) continue
        due++
        if (CheckIn(h.id, day) in checks) {
            done++
            longest = maxOf(longest, ++run)
        } else if (day != through) run = 0
    }
    return Stats(run, longest, percentage(done, due))
}
