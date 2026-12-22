package com.amir.focusforge.util

enum class Phase { Ready, Running, Paused, Finished }

data class Timer(
    val mode: Int = 0,
    val total: Long = 1_500_000,
    val left: Long = total,
    val phase: Phase = Phase.Ready,
    val deadline: Long = 0,
    val habit: Long? = null
) {
    fun tick(now: Long): Timer {
        if (phase != Phase.Running) return this
        val remaining = (deadline - now).coerceAtLeast(0)
        return copy(left = remaining, phase = if (remaining == 0L) Phase.Finished else Phase.Running)
    }
    fun press(now: Long): Timer = when (phase) {
        Phase.Running -> tick(now).let { if (it.left > 0) it.copy(phase = Phase.Paused) else it }
        Phase.Finished -> reset().press(now)
        else -> copy(phase = Phase.Running, deadline = now + left)
    }
    fun reset() = Timer(mode, total, habit = habit)
}
