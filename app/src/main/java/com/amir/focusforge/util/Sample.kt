package com.amir.focusforge.util

import com.amir.focusforge.data.*
import kotlin.random.Random

suspend fun sample(dao: TrackerDao, today: Long) {
    val random = Random(42)
    val names = listOf("Morning hydration", "Deep work", "Meditate", "Strength training", "Read a book", "Track spending")
    val goals = listOf("500 ml", "2 sessions", "10 min", "30 min", "20 pages", "Daily review")
    val categories = listOf("Health", "Coding", "Mindset", "Fitness", "Study", "Finance")
    names.forEachIndexed { i, name ->
        val id = dao.insert(Habit(name = name, goal = goals[i], category = categories[i],
            color = i, sample = true, start = today - 20, reminder = listOf("07:00", "09:30", "08:00", "17:30", "21:00", "20:00")[i]))
        for (offset in 20 downTo 0) {
            val completed = when {
                offset == 0 -> i < 4
                i == 0 -> offset < 11 || (offset > 11 && random.nextBoolean())
                else -> random.nextInt(100) < 88 - i * 6
            }
            if (completed) dao.check(CheckIn(id, today - offset))
            if (i == 1 && completed) repeat(if (offset == 0) 3 else random.nextInt(2, 5)) {
                dao.log(Session(today - offset, 25, id))
            }
        }
    }
}
