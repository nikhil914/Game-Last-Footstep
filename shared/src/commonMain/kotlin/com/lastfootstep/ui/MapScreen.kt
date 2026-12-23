package com.lastfootstep.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lastfootstep.data.DailyStatus
import com.lastfootstep.data.Progress
import com.lastfootstep.data.Sfx
import com.lastfootstep.game.Daily
import com.lastfootstep.game.Levels
import com.lastfootstep.ui.character.Hat
import com.lastfootstep.ui.food.Food
import com.lastfootstep.ui.theme.Ink
import com.lastfootstep.ui.theme.World
import com.lastfootstep.ui.theme.Worlds
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlin.math.sin

private sealed interface MapItem {
    data class Header(val world: World) : MapItem
    data class Node(val index: Int) : MapItem
}

private fun nodeShift(i: Int): Float = sin(i * 0.95f) * 0.28f

@Composable
fun MapScreen(progress: Progress) {
    val unlocked = progress.unlocked
    val current = remember(progress.stars.toList()) {
        val firstOpen = progress.stars.indices.firstOrNull { progress.stars[it] == 0 && unlocked[it] }
        firstOpen ?: progress.lastLevel
    }
    val items = remember {
        buildList {
            Worlds.all.forEach { w ->
                add(MapItem.Header(w))
                w.levels.forEach { add(MapItem.Node(it)) }
            }
        }
    }
    val listState = rememberLazyListState()
    val density = LocalDensity.current
    var toast by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) {
        val at = items.indexOfFirst { it is MapItem.Node && it.index == current }
        if (at < 0) return@LaunchedEffect
        // The current level goes in the middle of what the cards leave free.
        val height = snapshotFlow { listState.layoutInfo.viewportSize.height }.first { it > 0 }
        listState.scrollToItem(at, -((height - with(density) { NodeHeight.roundToPx() }) / 2).coerceAtLeast(0))
    }
    LaunchedEffect(toast) {
        if (toast != null) {
            delay(2200)
            toast = null
        }
    }
    val todayNumber = rememberToday()
    val hat = Hat.entries[progress.hat.coerceIn(0, Hat.entries.lastIndex)]

    Box(Modifier.fillMaxSize().background(Ink.paper).safeDrawingPadding()) {
        Column(Modifier.fillMaxSize()) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 26.dp, bottomEnd = 26.dp))
                    .tablecloth(Worlds.of(current))
                    .padding(bottom = 4.dp),
            ) {
            Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp, top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Last Footstep", color = Ink.ink, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconView(Icon.Star, Ink.gold, 16.dp)
                        Text(" ${progress.totalStars} / ${Levels.all.size * 3}", color = Ink.inkSoft, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.width(12.dp))
                        IconView(Icon.Hint, Ink.inkSoft, 16.dp)
                        Text(" ${progress.wallet} hints", color = Ink.inkSoft, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                SmallIconButton(Icon.Pantry, "Pantry") { Nav.go(Screen.Pantry) }
                SmallIconButton(Icon.Settings, "Settings") { Nav.go(Screen.Settings) }
            }
            DailyCard(progress, todayNumber) { Nav.go(Screen.DailyPlate(todayNumber)) }
            SpecialsCard(progress)
            }
            LazyColumn(state = listState, modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                items(items.size) { k ->
                    when (val it = items[k]) {
                        is MapItem.Header -> WorldHeader(it.world, progress)
                        is MapItem.Node -> LevelNode(
                            index = it.index,
                            stars = progress.stars[it.index],
                            clean = it.index in progress.cleanRuns,
                            unlocked = unlocked[it.index],
                            isCurrent = it.index == current,
                            hat = hat,
                            first = k > 0 && items[k - 1] is MapItem.Header,
                            last = k == items.lastIndex || items[k + 1] is MapItem.Header,
                        ) {
                            if (unlocked[it.index]) {
                                Sfx.tap()
                                Nav.go(Screen.Play(it.index))
                            } else {
                                Sfx.bonk()
                                toast = "Clear an earlier level to open this one."
                            }
                        }
                    }
                }
                item {
                    EndlessCard(progress) {
                        Sfx.bonk()
                        toast = "Clear level 100 to open more plates."
                    }
                }
                item { Spacer(Modifier.height(40.dp)) }
            }
        }
        val t = toast
        if (t != null) {
            Box(Modifier.align(Alignment.BottomCenter).padding(24.dp)) {
                SpeechBubble(t)
            }
        }
    }
}

@Composable
private fun DailyCard(progress: Progress, todayNumber: Int, onOpen: () -> Unit) {
    val status = DailyStatus.of(progress.dailyLastDay, progress.dailyStreak, progress.dailyFreezeWeek, todayNumber)
    val done = status.done
    val bonus = if (progress.wallet < Progress.MAX_HINTS) " +1 hint." else ""
    Row(
        Modifier
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .widthIn(max = 520.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Worlds.daily.cloth)
            .border(2.dp, Ink.ink.copy(alpha = 0.8f), RoundedCornerShape(20.dp))
            .clickable(role = Role.Button, onClick = onOpen)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FoodBadge(Food.levelFoods[todayNumber.mod(Food.levelFoods.size)], 52.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("Daily plate" + (Daily.label(todayNumber)?.let { " · $it" } ?: ""), color = Ink.ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(
                when {
                    done -> "Done today. Streak ${progress.dailyStreak}. New table tomorrow."
                    status.streak > 0 -> "Keep your ${status.streak}-day streak going.$bonus"
                    else -> "A fresh table every day.$bonus"
                },
                color = Ink.inkSoft, fontSize = 14.sp,
            )
        }
        SmallIconButton(Icon.Calendar, "Past dailies") { Nav.go(Screen.DailyArchive) }
        IconView(if (done) Icon.Check else Icon.Play, Ink.ink, 22.dp)
    }
}

@Composable
private fun WorldHeader(world: World, progress: Progress) {
    val cleared = world.levels.count { progress.stars[it] > 0 }
    val stars = world.levels.sumOf { progress.stars[it] }
    val done = cleared == world.levels.count()
    Row(
        Modifier
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .widthIn(max = 520.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .tablecloth(world)
            .border(2.dp, Ink.ink.copy(alpha = 0.7f), RoundedCornerShape(22.dp))
            .padding(14.dp)
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text("World ${world.index + 1}", color = world.accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text(world.name, color = Ink.ink, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
            Text(world.blurb, color = Ink.inkSoft, fontSize = 14.sp)
            Spacer(Modifier.height(4.dp))
            Text("$cleared/${world.levels.count()} cleared · $stars/${world.levels.count() * 3} stars", color = Ink.inkSoft, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
        FoodBadge(world.dessert, 56.dp, silhouette = !done)
    }
}

private val NodeHeight: Dp = 104.dp
private val NodeSize: Dp = 70.dp

@Composable
private fun LevelNode(index: Int, stars: Int, clean: Boolean, unlocked: Boolean, isCurrent: Boolean, hat: Hat, first: Boolean, last: Boolean, onClick: () -> Unit) {
    val pulse = rememberInfiniteTransition()
    val ring by pulse.animateFloat(1f, 1.12f, infiniteRepeatable(tween(900), RepeatMode.Reverse))
    BoxWithConstraints(Modifier.widthIn(max = 520.dp).fillMaxWidth().height(NodeHeight)) {
        val w = maxWidth
        val x = w * (0.5f + nodeShift(index)) - NodeSize / 2
        // dashed path to the neighbours
        Canvas(Modifier.fillMaxSize()) {
            val dash = PathEffect.dashPathEffect(floatArrayOf(10.dp.toPx(), 8.dp.toPx()))
            val cx = size.width * (0.5f + nodeShift(index))
            val cy = NodeSize.toPx() / 2 + 4.dp.toPx()
            val color = Ink.ink.copy(alpha = 0.22f)
            if (!first) {
                val px = size.width * (0.5f + (nodeShift(index - 1) + nodeShift(index)) / 2)
                drawLine(color, Offset(px, 0f), Offset(cx, cy), 5.dp.toPx(), pathEffect = dash)
            }
            if (!last) {
                val nx = size.width * (0.5f + (nodeShift(index) + nodeShift(index + 1)) / 2)
                drawLine(color, Offset(cx, cy), Offset(nx, size.height), 5.dp.toPx(), pathEffect = dash)
            }
        }
        Column(
            Modifier.offset(x = x).padding(top = 4.dp).width(NodeSize),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                Modifier
                    .size(NodeSize)
                    .scale(if (isCurrent) ring else 1f)
                    .clip(CircleShape)
                    .then(if (isCurrent) Modifier.background(Ink.coral.copy(alpha = 0.35f)).border(3.dp, Ink.coral, CircleShape) else Modifier)
                    .clickable(role = Role.Button, onClick = onClick)
                    .semantics {
                        contentDescription = "Level ${index + 1}, ${Levels.all[index].name}. " +
                            if (!unlocked) "Locked." else if (stars > 0) "$stars stars." + (if (clean) " Clean run." else "") else "Not cleared."
                    },
                contentAlignment = Alignment.Center,
            ) {
                FoodBadge(Food.forLevel(index), NodeSize - 6.dp, locked = !unlocked)
                if (!unlocked) IconView(Icon.Lock, Ink.ink.copy(alpha = 0.7f), 20.dp, Modifier.offset(y = 16.dp))
            }
            if (stars > 0) StarRow(stars, 14.dp) else Text("${index + 1}", color = Ink.inkSoft, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
        if (stars > 0) {
            Text(
                "${index + 1}", color = Ink.ink, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.offset(x = x + NodeSize - 14.dp, y = 2.dp).clip(CircleShape).background(if (clean) Ink.gold else Ink.card).padding(horizontal = 6.dp, vertical = 1.dp),
            )
        }
        if (isCurrent) {
            NomBadge(54.dp, hat, Modifier.offset(x = x - 40.dp, y = 22.dp))
        }
    }
}
