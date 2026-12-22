package com.lastfootstep.ui

import com.lastfootstep.data.Progress
import com.lastfootstep.ui.character.Hat
import com.lastfootstep.ui.theme.PlateStyle

/** Everything stars and streaks unlock. */
object Rewards {
    fun open(stars: Int, bestStreak: Int): Set<String> = buildSet {
        Hat.entries.filter { it != Hat.None && it.unlocked(stars, bestStreak) }.forEach { add(if (it.label.endsWith("hat")) it.label else "${it.label} hat") }
        PlateStyle.entries.filter { it.starsNeeded in 1..stars }.forEach { add("${it.label} plates") }
    }

    fun open(progress: Progress): Set<String> = open(progress.rewardStars, progress.dailyBest)
}
