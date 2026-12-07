package com.lastfootstep.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lastfootstep.data.Progress
import com.lastfootstep.data.today
import com.lastfootstep.game.Daily
import com.lastfootstep.game.Endless
import com.lastfootstep.game.Level
import com.lastfootstep.game.Levels
import com.lastfootstep.ui.theme.Ink
import com.lastfootstep.ui.theme.Worlds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

private val MonthNames = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")

/** Every daily plate since Daily #1, newest first. Old plates count for stars, not for the streak. */
@Composable
fun DailyArchiveScreen(progress: Progress) {
    val todayNumber = remember { today().let { (y, m, d) -> Daily.dayNumber(y, m, d) } }
    val days = remember(todayNumber) { (todayNumber downTo minOf(Daily.firstDay, todayNumber)).toList() }
    val cleared = days.count { (progress.dailyStars[it] ?: 0) > 0 || it == progress.dailyLastDay }
    Column(Modifier.fillMaxSize().background(Ink.paper).safeDrawingPadding()) {
        ScreenHeader("Past dailies") { Nav.back() }
        LazyVerticalGrid(
            columns = GridCells.Adaptive(96.dp),
            contentPadding = PaddingValues(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(Modifier.padding(4.dp)) {
                    Text(
                        "Play any day you missed. Streak ${progress.dailyStreak} (best ${progress.dailyBest}). " +
                            "Only today's plate counts for the streak.",
                        color = Ink.inkSoft, fontSize = 14.sp,
                    )
                    Text("$cleared of ${days.size} cleared", color = Ink.muted, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            items(days.size) { k ->
                val day = days[k]
                val (_, m, d) = remember(day) { Daily.date(day) }
                val stars = progress.dailyStars[day] ?: if (day == progress.dailyLastDay) 1 else 0
                val isToday = day == todayNumber
                Column(
                    Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isToday) Worlds.daily.cloth else Ink.card)
                        .border(2.dp, Ink.ink.copy(alpha = if (isToday) 0.8f else 0.15f), RoundedCornerShape(16.dp))
                        .clickable(role = Role.Button) { Nav.go(Screen.DailyPlate(day)) }
                        .semantics(mergeDescendants = true) {
                            contentDescription = "Daily ${Daily.number(day)}, ${MonthNames[m - 1]} $d. " +
                                if (stars > 0) "$stars stars." else "Not played."
                        }
                        .padding(vertical = 10.dp, horizontal = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text("#${Daily.number(day)}", color = Ink.ink, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                    Text(if (isToday) "Today" else "${MonthNames[m - 1]} $d", color = Ink.inkSoft, fontSize = 13.sp)
                    Spacer(Modifier.height(4.dp))
                    if (stars > 0) StarRow(stars, 14.dp) else IconView(Icon.Play, Ink.muted, 16.dp)
                }
            }
        }
    }
}

/** Map card under level 100: endless generated plates, open once level 100 is cleared. */
@Composable
fun EndlessCard(progress: Progress, onLocked: () -> Unit) {
    val open = progress.stars[Levels.all.lastIndex] > 0
    val next = Endless.FIRST_NUMBER + progress.endlessNext
    Row(
        Modifier
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .widthIn(max = 520.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .tablecloth(Worlds.all[Worlds.all.size - 5 + (progress.endlessNext / 10) % 5])
            .border(2.dp, Ink.ink.copy(alpha = 0.7f), RoundedCornerShape(22.dp))
            .clickable(role = Role.Button) { if (open) Nav.go(Screen.Endless(progress.endlessNext)) else onLocked() }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text("More plates", color = Ink.ink, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
            Text(
                if (open) "Fresh tables that never run out. Next: plate $next." else "Clear level 100 to open endless plates.",
                color = Ink.inkSoft, fontSize = 14.sp,
            )
            if (progress.endlessNext > 0) {
                Text("${progress.endlessNext} cleared", color = Ink.inkSoft, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        IconView(if (open) Icon.Play else Icon.Lock, Ink.ink, 22.dp)
    }
}

/** Builds the endless level off the UI thread (bigger boards take a moment to check), then plays it. */
@Composable
fun EndlessScreen(progress: Progress, index: Int) {
    val level by produceState<Level?>(null, index) {
        delay(16)
        value = withContext(Dispatchers.Default) { Endless.level(index) }
    }
    val ready = level
    if (ready == null) {
        Box(Modifier.fillMaxSize().background(Ink.paper), contentAlignment = Alignment.Center) {
            Text("Setting the table…", color = Ink.inkSoft, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        }
    } else {
        GameScreen(
            progress = progress,
            levelIndex = null,
            daily = null,
            endless = index,
            endlessLevel = ready,
            onNext = { Nav.replace(Screen.Endless(index + 1)) },
        )
    }
}
