package com.lastfootstep.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lastfootstep.game.Dir
import com.lastfootstep.game.Game
import com.lastfootstep.game.Levels
import com.lastfootstep.game.Solver
import com.lastfootstep.game.Status

internal object Palette {
    val water = Color(0xFF13303B)
    val waterDeep = Color(0xFF0B1F27)
    val ink = Color(0xFFF4EEE2)
    val muted = Color(0xFF9FB8BF)
    val stone = Color(0xFFE6D2A6)
    val stoneSide = Color(0xFFA88A5B)
    val stoneEdge = Color(0xFFF7EBCF)
    val exit = Color(0xFFFF6B57)
    val exitSide = Color(0xFFB8402F)
    val player = Color(0xFF1C1A17)
    val hint = Color(0xFFFFD166)
}

/** Solver results per level, computed once so the screen can show them. */
private val verification: List<Pair<Boolean, Int>> by lazy {
    Levels.all.map { Solver.parityOk(it) to Solver.countSolutions(it) }
}

@Composable
fun App() {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Palette.stone,
            onPrimary = Palette.player,
            background = Palette.water,
            surface = Palette.waterDeep,
            onSurface = Palette.ink,
        ),
    ) {
        GameScreen()
    }
}

@Composable
private fun GameScreen() {
    var levelIndex by remember { mutableStateOf(0) }
    val level = Levels.all[levelIndex]
    var game by remember(levelIndex) { mutableStateOf(Game(level)) }
    var hintTile by remember(levelIndex) { mutableStateOf<Int?>(null) }
    var note by remember(levelIndex) { mutableStateOf<String?>(null) }
    val cleared = remember { mutableStateListOf<Int>() }
    val focus = remember { FocusRequester() }

    fun update(next: Game) {
        if (next != game) {
            game = next
            hintTile = null
            note = null
            if (next.status == Status.Won && levelIndex !in cleared) cleared += levelIndex
        }
    }
    fun step(d: Dir) = update(game.move(d))
    fun undo() = update(game.undo())
    fun restart() = update(game.restart())
    fun hint() {
        if (game.status != Status.Playing) return
        val h = game.hint()
        hintTile = h
        note = if (h == null) "No route from here leaves nothing behind. Undo a step." else null
    }
    fun goTo(i: Int) {
        if (i in Levels.all.indices) levelIndex = i
    }

    LaunchedEffect(Unit) {
        try {
            focus.requestFocus()
        } catch (_: IllegalStateException) {
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Palette.water, Palette.waterDeep)))
            .focusRequester(focus)
            .focusable()
            .onPreviewKeyEvent { e ->
                if (e.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                when (e.key) {
                    Key.DirectionUp, Key.W -> step(Dir.Up)
                    Key.DirectionDown, Key.S -> step(Dir.Down)
                    Key.DirectionLeft, Key.A -> step(Dir.Left)
                    Key.DirectionRight, Key.D -> step(Dir.Right)
                    Key.Z, Key.U, Key.Backspace -> undo()
                    Key.R -> restart()
                    Key.H -> hint()
                    Key.N, Key.Enter -> if (game.status == Status.Won) goTo(levelIndex + 1) else return@onPreviewKeyEvent false
                    else -> return@onPreviewKeyEvent false
                }
                true
            }
            .safeDrawingPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            Modifier.widthIn(max = 560.dp).fillMaxSize().padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Header(levelIndex, level.name, level.lesson, onPrev = { goTo(levelIndex - 1) }, onNext = { goTo(levelIndex + 1) })
            Spacer(Modifier.height(8.dp))
            LevelDots(levelIndex, cleared, onPick = ::goTo)

            Box(Modifier.weight(1f).fillMaxWidth().padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                Board(
                    game = game,
                    hintTile = hintTile,
                    onStep = ::step,
                    onTapTile = { update(game.moveTo(it)) },
                )
                EndCard(
                    game = game,
                    isLast = levelIndex == Levels.all.lastIndex,
                    onUndo = ::undo,
                    onRestart = ::restart,
                    onNext = { goTo(levelIndex + 1) },
                )
            }

            StatusLine(game, note)
            Spacer(Modifier.height(10.dp))
            Controls(canUndo = game.path.size > 1, onUndo = ::undo, onRestart = ::restart, onHint = ::hint)
            Spacer(Modifier.height(8.dp))
            val (parity, routes) = verification[levelIndex]
            Text(
                "Solver: ${if (parity) "parity ok" else "parity fails"}, $routes winning route${if (routes == 1) "" else "s"}",
                color = Palette.muted,
                fontSize = 13.sp,
            )
            Text("Swipe, tap a tile next to you, or use arrow keys.", color = Palette.muted, fontSize = 13.sp)
        }
    }
}

@Composable
private fun Header(index: Int, name: String, lesson: String, onPrev: () -> Unit, onNext: () -> Unit) {
    Text("Last Footstep", color = Palette.muted, fontSize = 15.sp, fontWeight = FontWeight.Medium)
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        TextButton(onClick = onPrev, enabled = index > 0, modifier = Modifier.size(48.dp)) {
            Text("‹", fontSize = 28.sp, color = if (index > 0) Palette.ink else Palette.muted.copy(alpha = 0.3f))
        }
        Text(
            "${index + 1}. $name",
            color = Palette.ink,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f),
        )
        val hasNext = index < Levels.all.lastIndex
        TextButton(onClick = onNext, enabled = hasNext, modifier = Modifier.size(48.dp)) {
            Text("›", fontSize = 28.sp, color = if (hasNext) Palette.ink else Palette.muted.copy(alpha = 0.3f))
        }
    }
    Text(lesson, color = Palette.ink.copy(alpha = 0.85f), fontSize = 16.sp, textAlign = TextAlign.Center)
}

@Composable
private fun LevelDots(current: Int, cleared: List<Int>, onPick: (Int) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Levels.all.indices.forEach { i ->
            val done = i in cleared
            Box(
                Modifier
                    .size(if (i == current) 14.dp else 10.dp)
                    .background(
                        when {
                            i == current -> Palette.ink
                            done -> Palette.stone
                            else -> Palette.muted.copy(alpha = 0.35f)
                        },
                        CircleShape,
                    )
                    .focusable(false),
            )
        }
    }
}

@Composable
private fun StatusLine(game: Game, note: String?) {
    val text = note ?: when (game.status) {
        Status.Playing -> "${game.walked} of ${game.level.size} tiles walked"
        Status.Won -> "Every tile walked. Level clear."
        Status.Stuck -> "Stuck with ${game.remaining} tile${plural(game.remaining)} left."
        Status.EarlyExit -> "Exit reached with ${game.remaining} tile${plural(game.remaining)} left behind."
    }
    Text(text, color = if (note != null) Palette.hint else Palette.ink, fontSize = 16.sp, textAlign = TextAlign.Center)
}

@Composable
private fun Controls(canUndo: Boolean, onUndo: () -> Unit, onRestart: () -> Unit, onHint: () -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedButton(onClick = onUndo, enabled = canUndo) { Text("Undo") }
        OutlinedButton(onClick = onRestart, enabled = canUndo) { Text("Restart") }
        OutlinedButton(onClick = onHint) { Text("Hint") }
    }
}

@Composable
private fun EndCard(game: Game, isLast: Boolean, onUndo: () -> Unit, onRestart: () -> Unit, onNext: () -> Unit) {
    val show = game.status != Status.Playing
    val a by animateFloatAsState(if (show) 1f else 0f, tween(250))
    if (a == 0f) return
    val won = game.status == Status.Won
    Column(
        Modifier
            .widthIn(max = 320.dp)
            .background(Palette.waterDeep.copy(alpha = 0.94f * a), RoundedCornerShape(20.dp))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            when (game.status) {
                Status.Won -> if (isLast) "All levels clear" else "Nothing left behind"
                Status.Stuck -> "Stuck"
                Status.EarlyExit -> "Too early"
                Status.Playing -> ""
            },
            color = Palette.ink.copy(alpha = a),
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            when (game.status) {
                Status.Won -> "You walked all ${game.level.size} tiles and finished on the exit."
                Status.Stuck -> "No tile next to you is left. ${game.remaining} tile${plural(game.remaining)} still waiting."
                Status.EarlyExit -> "The exit only counts once every tile is walked. ${game.remaining} left behind."
                Status.Playing -> ""
            },
            color = Palette.ink.copy(alpha = 0.85f * a),
            fontSize = 16.sp,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (won) {
                OutlinedButton(onClick = onRestart) { Text("Replay") }
                if (!isLast) Button(onClick = onNext, colors = ButtonDefaults.buttonColors(containerColor = Palette.exit)) {
                    Text("Next level", color = Palette.player)
                }
            } else {
                OutlinedButton(onClick = onUndo) { Text("Undo") }
                Button(onClick = onRestart) { Text("Restart") }
            }
        }
    }
}

internal fun plural(n: Int) = if (n == 1) "" else "s"
