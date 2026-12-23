package com.lastfootstep.data

import com.lastfootstep.game.Daily

/** Today's day number in local time. */
fun todayNumber(): Int = today().let { (y, m, d) -> Daily.dayNumber(y, m, d) }

/** The daily streak as saved: last day counted, length, best length, and the week whose missed day was forgiven. */
data class Streak(val lastDay: Int, val count: Int, val best: Int, val freezeWeek: Int) {
    /**
     * The streak after clearing [day]'s plate, or null when that day already counted.
     * A last day one ahead of [day] means the date moved back (flying west), so it counted too.
     */
    fun cleared(day: Int): Streak? {
        if (lastDay == day || lastDay == day + 1) return null
        val week = day / 7
        val forgiven = lastDay == day - 2 && freezeWeek != week
        val next = if (lastDay == day - 1 || forgiven) count + 1 else 1
        return Streak(day, next, maxOf(best, next), if (forgiven) week else freezeWeek)
    }

    companion object {
        /** True when a clear of [day]'s plate counts: on the day, or just past midnight if it was [openedOnDay]. */
        fun counts(day: Int, today: Int, openedOnDay: Boolean): Boolean = today == day || (openedOnDay && today == day + 1)
    }
}

/** Where the daily streak stands on a given day. Shared by the map card and the home screen widget. */
data class DailyStatus(val done: Boolean, val streak: Int) {
    companion object {
        /** [streak] reads 0 once it has lapsed. One missed day a week is forgiven, as in the streak rules. */
        fun of(lastDay: Int, streak: Int, freezeWeek: Int, today: Int): DailyStatus {
            val alive = lastDay in today - 1..today + 1 || (lastDay == today - 2 && freezeWeek != today / 7)
            return DailyStatus(done = lastDay == today || lastDay == today + 1, streak = if (alive) streak else 0)
        }

        /** From the saved "lf.daily" string: last day, streak, best, freeze week. */
        fun parse(saved: String?, today: Int): DailyStatus {
            val n = saved?.split(",")?.map { it.toIntOrNull() }.orEmpty()
            return of(n.getOrNull(0) ?: -1, n.getOrNull(1) ?: 0, n.getOrNull(3) ?: -1, today)
        }
    }
}
