package com.amir.focusforge

import com.amir.focusforge.data.*
import com.amir.focusforge.util.*
import org.junit.Assert.*
import org.junit.Test

class TestForge {
    @Test fun customDaysRespectStartAndExcludeUnscheduledChecks() {
        val monday = Habit(id = 1, days = 1, start = 4)
        val daily = Habit(id = 2, start = 4)
        val data = Dashboard(listOf(monday, daily), setOf(CheckIn(1, 4), CheckIn(1, 5)))
        assertFalse(monday.due(-3))
        assertTrue(monday.due(4))
        assertEquals(50, data.rate(4))
        assertEquals(0, data.rate(5))
        assertEquals(1, data.stats(monday, 10).current)
        assertEquals(0, data.stats(monday, 12).current)
    }

    @Test fun resetPreservesModeAndLink() {
        val timer = Timer(mode = 1, total = 300000, habit = 42)
        val running = timer.press(100)
        assertEquals(timer, running.tick(200).reset())
        assertEquals(Phase.Finished, running.press(300100).phase)
    }

    @Test fun percentages() {
        assertEquals(0, percentage(0, 0))
        assertEquals(67, percentage(4, 6))
        assertEquals(100, percentage(6, 6))
    }

    @Test fun scheduleAndGracePeriod() {
        val h = Habit(id = 1, start = 0, days = 31) // Thursday, 1970-01-01
        val d = Dashboard(listOf(h), setOf(CheckIn(1, 0), CheckIn(1, 1), CheckIn(1, 5)))
        assertEquals(2, d.stats(h, 4).current)
        assertEquals(Stats(1, 2, 75), d.stats(h, 5))
        assertEquals(0, d.rate(2))
        assertEquals(100, d.rate(1))
    }

    @Test fun pauseResumeAndFinish() {
        val initial = Timer(total = 1000)
        val running = initial.press(50)
        assertEquals(Phase.Running, running.phase)
        val paused = running.press(300)
        assertEquals(Phase.Paused, paused.phase)
        assertEquals(750L, paused.tick(9000).left)
        val resumed = paused.press(9000)
        assertEquals(1L, resumed.tick(9749).left)
        val finished = resumed.tick(9800)
        assertEquals(Phase.Finished, finished.phase)
        assertEquals(finished, finished.tick(9900))
        assertEquals(initial, finished.reset())
        assertEquals(1000L, finished.press(9999).left)
    }
}
