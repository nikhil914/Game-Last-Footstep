package com.lastfootstep.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lastfootstep.data.Progress
import com.lastfootstep.game.Level
import com.lastfootstep.game.Specials
import com.lastfootstep.ui.theme.Ink
import com.lastfootstep.ui.theme.Worlds

/** Map card that opens the special picture plates. */
@Composable
fun SpecialsCard(progress: Progress) {
    val cleared = progress.specialStars.count { it > 0 }
    Row(
        Modifier
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .widthIn(max = 520.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Worlds.specials.cloth)
            .border(2.dp, Ink.ink.copy(alpha = 0.8f), RoundedCornerShape(20.dp))
            .clickable(role = Role.Button) { Nav.go(Screen.SpecialsList) }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LevelShape(Specials.all[2], 52.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("Specials", color = Ink.ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text("${Specials.all.size} picture plates. $cleared cleared.", color = Ink.inkSoft, fontSize = 14.sp)
        }
        IconView(Icon.Play, Ink.ink, 22.dp)
    }
}

@Composable
fun SpecialsScreen(progress: Progress) {
    Column(Modifier.fillMaxSize().background(Ink.paper).safeDrawingPadding()) {
        ScreenHeader("Specials") { Nav.back() }
        LazyColumn(
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize(),
        ) {
            item {
                Text(
                    "Picture-shaped plates. Same rule: eat every plate, finish on the dessert.",
                    color = Ink.inkSoft, fontSize = 14.sp, modifier = Modifier.widthIn(max = 520.dp).padding(4.dp),
                )
            }
            item {
                Row(
                    Modifier
                        .widthIn(max = 520.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Worlds.specials.cloth)
                        .border(2.dp, Ink.ink.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
                        .clickable(role = Role.Button) { Nav.go(Screen.FriendTable) }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Friend's table", color = Ink.ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text("Send a board to a friend, or play theirs with a code.", color = Ink.inkSoft, fontSize = 14.sp)
                    }
                    IconView(Icon.Share, Ink.ink, 22.dp)
                }
            }
            items(Specials.all.size) { i ->
                val level = Specials.all[i]
                val stars = progress.specialStars.getOrElse(i) { 0 }
                Row(
                    Modifier
                        .widthIn(max = 520.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Ink.card)
                        .border(2.dp, Ink.ink.copy(alpha = 0.15f), RoundedCornerShape(18.dp))
                        .clickable(role = Role.Button) { Nav.go(Screen.Special(i)) }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    LevelShape(level, 64.dp)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(level.name, color = Ink.ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text(level.lesson, color = Ink.inkSoft, fontSize = 14.sp)
                        Text("${level.size} plates", color = Ink.muted, fontSize = 13.sp)
                    }
                    StarRow(stars, 18.dp)
                }
            }
        }
    }
}

/** Small silhouette of a level's board, for list rows. */
@Composable
private fun LevelShape(level: Level, size: androidx.compose.ui.unit.Dp) {
    Canvas(Modifier.size(size)) {
        val cell = minOf(this.size.width / level.width, this.size.height / level.height)
        val ox = (this.size.width - cell * level.width) / 2
        val oy = (this.size.height - cell * level.height) / 2
        level.tiles.forEachIndexed { i, p ->
            val color = when (i) {
                level.exit -> Worlds.specials.accent
                level.start -> Ink.ink
                else -> Ink.ink.copy(alpha = 0.35f)
            }
            drawRoundRect(
                color,
                Offset(ox + p.x * cell + cell * 0.08f, oy + p.y * cell + cell * 0.08f),
                Size(cell * 0.84f, cell * 0.84f),
                CornerRadius(cell * 0.2f),
            )
        }
    }
}
