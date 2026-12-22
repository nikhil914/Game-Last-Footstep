package com.lastfootstep.data

/** Where the daily streak stands on a given day. Shared by the map card and the home screen widget. */
data class DailyStatus(val done: Boolean, val streak: Int) {
    companion object {
        /** [streak] reads 0 once it has lapsed. One missed day a week is forgiven, as in the streak rules. */
        fun of(lastDay: Int, streak: Int, freezeWeek: Int, today: Int): DailyStatus {
            val alive = lastDay >= today - 1 || (lastDay == today - 2 && freezeWeek != today / 7)
            return DailyStatus(done = lastDay == today, streak = if (alive) streak else 0)
        }

        /** From the saved "lf.daily" string: last day, streak, best, freeze week. */
        fun parse(saved: String?, today: Int): DailyStatus {
            val n = saved?.split(",")?.map { it.toIntOrNull() }.orEmpty()
            return of(n.getOrNull(0) ?: -1, n.getOrNull(1) ?: 0, n.getOrNull(3) ?: -1, today)
        }
    }
}
