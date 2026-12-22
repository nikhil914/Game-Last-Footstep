package com.lastfootstep.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.geometry.Rect
import com.lastfootstep.game.Level
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.lastfootstep.game.Dir
import com.lastfootstep.game.Game
import com.lastfootstep.game.Pos
import com.lastfootstep.game.Status
import com.lastfootstep.ui.character.Hat
import com.lastfootstep.ui.character.Mood
import com.lastfootstep.ui.character.NomPose
import com.lastfootstep.ui.character.drawNom
import com.lastfootstep.ui.board.Particles
import com.lastfootstep.ui.board.drawArrowMark
import com.lastfootstep.ui.board.drawCourse
import com.lastfootstep.ui.board.drawIcePlate
import com.lastfootstep.ui.board.drawLowerPlate
import com.lastfootstep.ui.food.Food
import com.lastfootstep.ui.food.drawCloche
import com.lastfootstep.ui.food.drawFood
import com.lastfootstep.ui.food.drawPlate
import com.lastfootstep.ui.theme.Ink
import com.lastfootstep.ui.theme.PlateStyle
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

/** Display options for the board. */
data class BoardLook(
    val showMoves: Boolean,
    val reduceMotion: Boolean,
    val highContrast: Boolean,
    val hat: Hat,
    val dessert: Food,
    val plates: PlateStyle = PlateStyle.Classic,
)

/**
 * The table: plates of [food], the covered dessert on the exit, and Nom.
 * Input: drag from Nom across plates (drag back onto the previous plate to undo), tap a plate,
 * or swipe anywhere: Nom walks one plate per plate of finger travel, turning with the finger.
 */
@Composable
internal fun Board(
    game: Game,
    food: Food,
    look: BoardLook,
    hintTile: Int?,
    hintGlow: Set<Int>,
    hintTrail: List<Int>,
    marked: Set<Int>,
    bonk: Int,
    ghostTarget: Int?,
    onTap: (Int) -> Unit,
    onDragTo: (Int) -> Unit,
    onSwipe: (Dir) -> Boolean,
    a11yLabel: String,
    a11yActions: List<Pair<String, () -> Unit>>,
    modifier: Modifier = Modifier,
) {
    val level = game.level
    val tap by rememberUpdatedState(onTap)
    val dragTo by rememberUpdatedState(onDragTo)
    val swipe by rememberUpdatedState(onSwipe)
    val latestGame by rememberUpdatedState(game)
    val scope = rememberCoroutineScope()
    val particles = remember(level) { Particles() }
    val textMeasurer = rememberTextMeasurer()
    val reduce = look.reduceMotion

    // --- Nom animation state -------------------------------------------------------------
    val startPos = level.tiles[game.current]
    val px = remember(level) { Animatable(startPos.x.toFloat()) }
    val py = remember(level) { Animatable(startPos.y.toFloat()) }
    val hop = remember(level) { Animatable(0f) }
    val drop = remember(level) { Animatable(if (reduce) 0f else 1f) }
    // Plates pop onto the table in a diagonal wave when a level opens.
    val intro = remember(level) { Animatable(if (reduce) 1f else 0f) }
    val squash = remember(level) { Animatable(0f) }
    val mouth = remember(level) { Animatable(0f) }
    val shake = remember(level) { Animatable(0f) }
    var facing by remember(level) { mutableStateOf(Dir.Down) }
    var blink by remember { mutableFloatStateOf(0f) }
    val prev = remember(level) { arrayOf(game.path) }

    // Entry: Nom drops onto the start plate.
    LaunchedEffect(level) {
        if (!reduce) launch { intro.animateTo(1f, tween(INTRO_MS, easing = LinearEasing)) }
        if (!reduce) {
            drop.animateTo(0f, tween(320, easing = FastOutSlowInEasing))
            squash.animateTo(0.18f, tween(60))
            squash.animateTo(0f, spring(0.4f, 500f))
        }
    }

    LaunchedEffect(game.path) {
        val old = prev[0]
        val now = game.path
        prev[0] = now
        if (old == now) return@LaunchedEffect
        val to = level.tiles[now.last()]
        val from = level.tiles[old.last()]
        val dir = when {
            to.x > from.x -> Dir.Right
            to.x < from.x -> Dir.Left
            to.y > from.y -> Dir.Down
            to.y < from.y -> Dir.Up
            else -> facing
        }
        val forward = now.size > old.size && now.subList(0, old.size) == old && inLine(level, now.subList(old.size - 1, now.size))
        val back = now.size < old.size && old.subList(0, now.size) == now && inLine(level, old.subList(now.size - 1, old.size))
        if (forward) facing = dir else if (back) facing = when (dir) {
            Dir.Up -> Dir.Down
            Dir.Down -> Dir.Up
            Dir.Left -> Dir.Right
            Dir.Right -> Dir.Left
        }
        // Plates crossed: more than one when Nom slides on ice.
        val crossed = abs(now.size - old.size)
        val travel = if (crossed > 1) 90 * crossed else 130
        coroutineScope {
            if (reduce || !(forward || back)) {
                launch { px.animateTo(to.x.toFloat(), tween(if (forward || back) 110 else 200)) }
                launch { py.animateTo(to.y.toFloat(), tween(if (forward || back) 110 else 200)) }
                hop.snapTo(0f)
                squash.snapTo(0f)
                if (forward && !reduce) launch { mouth.animateTo(1f, tween(60)); mouth.animateTo(0f, tween(80)) }
                return@coroutineScope
            }
            if (forward) {
                launch {
                    squash.animateTo(0.12f, tween(40))
                    squash.animateTo(-0.1f, tween(70))
                    squash.animateTo(0.15f, tween(60))
                    squash.animateTo(0f, spring(0.45f, 600f))
                }
                launch { delay(40); px.animateTo(to.x.toFloat(), tween(travel, easing = FastOutSlowInEasing)) }
                launch { delay(40); py.animateTo(to.y.toFloat(), tween(travel, easing = FastOutSlowInEasing)) }
                launch {
                    hop.snapTo(0f)
                    delay(40)
                    hop.animateTo(1f, tween(130, easing = LinearEasing))
                    hop.snapTo(0f)
                }
                launch {
                    delay(170)
                    for (t in now.drop(old.size)) {
                        val p = level.tiles[t]
                        if (t != level.exit) particles.crumbs(scope, p.x + 0.5f, p.y + 0.5f, food.crumb)
                    }
                    mouth.animateTo(1f, tween(60))
                    mouth.animateTo(0f, tween(60))
                    mouth.animateTo(0.6f, tween(50))
                    mouth.animateTo(0f, tween(70))
                }
            } else {
                val left = level.tiles[old.last()]
                launch { px.animateTo(to.x.toFloat(), tween(110, easing = FastOutSlowInEasing)) }
                launch { py.animateTo(to.y.toFloat(), tween(110, easing = FastOutSlowInEasing)) }
                launch { hop.snapTo(0f); hop.animateTo(0.6f, tween(110, easing = LinearEasing)); hop.snapTo(0f) }
                launch { delay(60); particles.sparkles(scope, left.x + 0.5f, left.y + 0.5f) }
            }
        }
    }

    LaunchedEffect(bonk) {
        if (bonk == 0) return@LaunchedEffect
        if (reduce) return@LaunchedEffect
        for (v in listOf(1f, -1f, 0.7f, -0.7f, 0.3f, 0f)) shake.animateTo(v, tween(30))
    }

    // Blink every few seconds.
    LaunchedEffect(Unit) {
        while (true) {
            delay(2500L + Random.nextLong(3500L))
            blink = 1f
            delay(110)
            blink = 0f
        }
    }

    val infinite = rememberInfiniteTransition()
    val breathe by infinite.animateFloat(0f, 1f, infiniteRepeatable(tween(2400, easing = LinearEasing)))
    val pulse by infinite.animateFloat(0.25f, 0.6f, infiniteRepeatable(tween(900), RepeatMode.Reverse))
    val ghost by infinite.animateFloat(0f, 1f, infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing)))

    val status = game.status
    val won = status == Status.Won
    val lidOpen by animateFloatAsState(if (won) 1f else 0f, tween(if (won) 520 else 0, delayMillis = if (won) 120 else 0))
    val dessertReady = !won && game.remaining == 1 && level.exit in game.moves

    // Per-plate animation: food eaten when Nom lands, plate drops when Nom leaves.
    val eaten = level.tiles.indices.map { i ->
        animateFloatAsState(
            1f - game.servingsLeft(i).toFloat() / level.servings[i],
            if (i in game.path) tween(150, delayMillis = if (reduce) 0 else 160) else spring(0.5f, 400f),
        )
    }
    val gone = level.tiles.indices.map { i ->
        animateFloatAsState(if (game.isGone(i)) 1f else 0f, tween(if (game.isGone(i)) 340 else 200, delayMillis = if (game.isGone(i) && !reduce) 60 else 0))
    }

    LaunchedEffect(won) {
        if (won && !reduce) {
            delay(500)
            particles.confetti(scope, level.width, level.height, listOf(food.crumb, look.dessert.crumb, Ink.coral, Ink.gold, Color(0xFF5C9DFF)))
        }
    }

    val mood = when (status) {
        Status.Won -> Mood.Happy
        Status.Stuck -> Mood.Worried
        Status.EarlyExit -> Mood.Sad
        Status.Playing -> if (dessertReady) Mood.Happy else Mood.Neutral
    }

    val density = LocalDensity.current
    val geometry = remember { FloatArray(3) }
    BoxWithConstraints(modifier.fillMaxSize()) {
        val maxCell = with(density) { 120.dp.toPx() }
        val wPx = with(density) { maxWidth.toPx() }
        val hPx = with(density) { maxHeight.toPx() }
        val cell = minOf(wPx / level.width, hPx / level.height, maxCell)
        val origin = Offset((wPx - cell * level.width) / 2f, (hPx - cell * level.height) / 2f)
        // The gesture reads the latest geometry, so a layout change mid-drag doesn't restart it.
        geometry[0] = cell
        geometry[1] = origin.x
        geometry[2] = origin.y

        fun cellOf(o: Offset, strict: Boolean): Int? {
            val cell = geometry[0]
            val fx = (o.x - geometry[1]) / cell
            val fy = (o.y - geometry[2]) / cell
            val x = floor(fx).toInt()
            val y = floor(fy).toInt()
            if (strict && hypot(fx - x - 0.5f, fy - y - 0.5f) > 0.42f) return null
            return level.indexAt(Pos(x, y))
        }

        val mat = remember(level, cell, origin) { placemat(level, cell, origin) }
        val matPaint = remember(level, cell) {
            Paint().apply {
                color = Color.White.copy(alpha = 0.55f)
                pathEffect = PathEffect.cornerPathEffect(cell * 0.24f)
            }
        }
        val shadowPaint = remember(level, cell) {
            Paint().apply {
                color = Color.Black.copy(alpha = 0.07f)
                pathEffect = PathEffect.cornerPathEffect(cell * 0.24f)
            }
        }
        Canvas(
            Modifier
                .fillMaxSize()
                .semantics {
                    contentDescription = a11yLabel
                    customActions = a11yActions.map { (label, act) -> CustomAccessibilityAction(label) { act(); true } }
                }
                .pointerInput(level) {
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        val start = down.position
                        var last = start
                        var lastCell = cellOf(start, strict = false)
                        // Starting on Nom: Nom follows the finger plate by plate (drag back to undo).
                        // Starting anywhere else: a swipe. Nom walks one plate per plate the finger
                        // travels and turns when the finger turns, so one long swipe can cross the table.
                        val follow = lastCell != null && lastCell == latestGame.current
                        var dragging = false
                        var moved = false
                        var anchor = start
                        var steps = 0
                        var blocked: Dir? = null
                        val slop = viewConfiguration.touchSlop
                        while (true) {
                            val event = awaitPointerEvent()
                            val ch = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (!ch.pressed) break
                            val pos = ch.position
                            if (!dragging && (pos - start).getDistance() > slop) dragging = true
                            if (dragging && follow) {
                                // walk along the segment so fast drags don't skip plates
                                val n = ((pos - last).getDistance() / (geometry[0] * 0.2f)).toInt().coerceAtLeast(1)
                                for (k in 1..n) {
                                    val q = last + (pos - last) * (k.toFloat() / n)
                                    val c = cellOf(q, strict = true)
                                    if (c != null && c != lastCell) {
                                        lastCell = c
                                        moved = true
                                        dragTo(c)
                                    }
                                }
                                ch.consume()
                            } else if (dragging) {
                                // The first plate comes quickly (a flick); each later one needs most of a plate of travel.
                                while (true) {
                                    val need = geometry[0] * (if (steps == 0) 0.35f else 0.75f)
                                    val d = pos - anchor
                                    val horizontal = abs(d.x) >= abs(d.y)
                                    val along = if (horizontal) abs(d.x) else abs(d.y)
                                    if (along < need) break
                                    val dir = if (horizontal) (if (d.x > 0) Dir.Right else Dir.Left) else (if (d.y > 0) Dir.Down else Dir.Up)
                                    // Re-centre across the travel axis so a turn starts fresh.
                                    anchor = if (horizontal) {
                                        Offset(anchor.x + (if (d.x > 0) need else -need), pos.y)
                                    } else {
                                        Offset(pos.x, anchor.y + (if (d.y > 0) need else -need))
                                    }
                                    if (dir == blocked) {
                                        // Keep pushing into a wall: stay put quietly until the finger turns.
                                        anchor = pos
                                        break
                                    }
                                    steps++
                                    moved = true
                                    if (swipe(dir)) {
                                        blocked = null
                                    } else {
                                        blocked = dir
                                        anchor = pos
                                        break
                                    }
                                }
                                ch.consume()
                            }
                            last = pos
                        }
                        if (!dragging) {
                            cellOf(start, strict = false)?.let { tap(it) }
                        } else if (!moved) {
                            val d = last - start
                            if (maxOf(abs(d.x), abs(d.y)) > geometry[0] * 0.3f) {
                                swipe(if (abs(d.x) > abs(d.y)) (if (d.x > 0) Dir.Right else Dir.Left) else (if (d.y > 0) Dir.Down else Dir.Up))
                            }
                        }
                    }
                },
        ) {
            particles.tick // redraw while particles move
            val plateFace = if (look.highContrast) Color.White else look.plates.face
            val plateRim = if (look.highContrast) Ink.ink else look.plates.rim
            val ink = if (look.highContrast) Color.Black else com.lastfootstep.ui.food.FoodInk
            val moves = game.moves.toSet()
            val nextCourse = game.nextCourse

            fun centerOf(i: Int): Offset {
                val p = level.tiles[i]
                return Offset(origin.x + (p.x + 0.5f) * cell, origin.y + (p.y + 0.5f) * cell)
            }

            // placemat: the room's shape, so the table reads as one piece and holes stand out
            drawIntoCanvas { it.drawPath(mat.first, shadowPaint) }
            drawIntoCanvas { it.drawPath(mat.second, matPaint) }

            // plates and food
            val introMs = intro.value * INTRO_MS
            val span = (level.width + level.height).coerceAtLeast(1)
            for (i in level.tiles.indices) {
                val g = gone[i].value
                if (g >= 0.999f) continue
                val t = level.tiles[i]
                val pop = ((introMs - (t.x + t.y) * (INTRO_MS - 260f) / span) / 260f).coerceIn(0f, 1f)
                if (pop <= 0f) continue
                val popScale = backOut(pop)
                val c = centerOf(i) + Offset(0f, cell * 0.22f * g)
                val scale = (1f - 0.4f * g) * popScale
                val alpha = 1f - g
                if (i == level.exit) {
                    val wiggle = if (dessertReady && !reduce) 0.5f + 0.5f * sin(breathe * 2 * PI.toFloat() * 3) else 0f
                    drawCloche(c, cell * scale, if (dessertReady) 1f + wiggle else 0f, lidOpen, look.dessert, ink)
                } else {
                    val double = level.servings[i] > 1
                    if (double && eaten[i].value < 0.75f) drawLowerPlate(c, cell * scale, plateRim, plateFace, alpha)
                    if (level.ice[i]) drawIcePlate(c, cell * scale, look.highContrast, alpha) else drawPlate(c, cell * scale, plateRim, plateFace, alpha)
                    val bob = if (reduce) 0f else sin((breathe + i * 0.13f) * 2 * PI.toFloat()) * cell * 0.012f
                    for (s in 0 until level.servings[i]) {
                        // On a double plate the first visit eats serving 0, the second serving 1.
                        val e = (eaten[i].value * level.servings[i] - s).coerceIn(0f, 1f)
                        if (e >= 0.999f) continue
                        val pop = if (e < 0.4f) 1f + e * 0.4f else (1f - e) * 1.6f
                        val at = if (double) Offset((s - 0.5f) * cell * 0.24f, (s - 0.5f) * cell * 0.12f) else Offset.Zero
                        drawFood(food, c + at + Offset(0f, bob), cell * (if (double) 0.42f else 0.62f) * scale * pop.coerceAtLeast(0f), plateFace, ink)
                    }
                    level.arrow[i]?.let { drawArrowMark(c, cell * scale, it, alpha) }
                    if (level.course[i] > 0 && game.servingsLeft(i) > 0) {
                        drawCourse(c, cell * scale, level.course[i], level.course[i] == nextCourse, textMeasurer, alpha)
                    }
                }
                if (look.showMoves && i in moves && status == Status.Playing && i != hintTile) {
                    drawCircle(Ink.coral.copy(alpha = pulse), cell * 0.46f, c, style = Stroke(cell * 0.05f))
                }
                if (i == hintTile) {
                    drawCircle(Ink.hint.copy(alpha = 0.35f), cell * 0.5f, c)
                    drawCircle(Ink.hint, cell * 0.46f, c, style = Stroke(cell * 0.07f))
                }
                if (i in hintGlow && g < 0.5f) {
                    drawCircle(Ink.hint.copy(alpha = 0.25f + 0.2f * pulse), cell * 0.5f, c)
                    drawCircle(
                        Ink.hint, cell * 0.47f, c,
                        style = Stroke(cell * 0.06f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(cell * 0.1f, cell * 0.07f))),
                    )
                }
                if (i in marked && g < 0.5f) {
                    drawCircle(
                        Ink.danger, cell * 0.47f, c,
                        style = Stroke(cell * 0.06f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(cell * 0.12f, cell * 0.08f))),
                    )
                }
            }

            // full hint: a dotted trail along the rest of the route
            if (hintTrail.size > 1) {
                hintTrail.zipWithNext().forEach { (from, to) ->
                    val a = centerOf(from)
                    val b = centerOf(to)
                    for (k in 0..2) drawCircle(Ink.hint, cell * 0.05f, a + (b - a) * (k / 3f))
                }
                drawCircle(Ink.hint, cell * 0.09f, centerOf(hintTrail.last()))
            }

            // hint footprints from Nom to the hinted plate
            if (hintTile != null) {
                val a = centerOf(game.current)
                val b = centerOf(hintTile)
                for (k in 1..3) {
                    val t = k / 4f
                    drawCircle(Ink.hint, cell * 0.04f, a + (b - a) * t - Offset(0f, sin(t * PI.toFloat()) * cell * 0.15f))
                }
            }

            // Nom
            val hopZ = sin(hop.value * PI.toFloat()).coerceAtLeast(0f)
            val nomCenter = Offset(origin.x + (px.value + 0.5f) * cell, origin.y + (py.value + 0.5f) * cell)
            val idleSquash = if (reduce) 0f else sin(breathe * 2 * PI.toFloat()) * 0.025f
            val look2 = hintTile?.let {
                val t = level.tiles[it]
                val here = level.tiles[game.current]
                (t.x - here.x).toFloat() to (t.y - here.y).toFloat()
            } ?: (0f to 0f)
            drawNom(
                nomCenter, cell,
                NomPose(
                    squash = squash.value + idleSquash,
                    hop = maxOf(hopZ, drop.value),
                    mouth = mouth.value,
                    blink = blink,
                    lookX = look2.first,
                    lookY = look2.second,
                    facing = facing,
                    belly = game.walked.toFloat() / level.steps,
                    mood = mood,
                    shake = shake.value,
                    sprout = sin(breathe * 2 * PI.toFloat()),
                    hat = look.hat,
                ),
            )

            // ghost hand: shows the drag on the first level
            if (ghostTarget != null && status == Status.Playing) {
                val a = centerOf(game.current)
                val b = centerOf(ghostTarget)
                val t = ghost.coerceIn(0f, 1f)
                val pos = a + (b - a) * t + Offset(cell * 0.12f, cell * 0.18f)
                val alpha = if (t < 0.1f) t * 10f else if (t > 0.85f) (1f - t) / 0.15f else 1f
                drawLine(Color.White.copy(alpha = 0.5f * alpha), a + Offset(cell * 0.12f, cell * 0.18f), pos, cell * 0.08f)
                drawCircle(Color.White.copy(alpha = 0.9f * alpha), cell * 0.13f, pos)
                drawCircle(Ink.ink.copy(alpha = 0.8f * alpha), cell * 0.13f, pos, style = Stroke(cell * 0.025f))
            }

            particles.draw(this, origin, cell)
        }
    }
}

private const val INTRO_MS = 520

/** True when the tiles form one straight run, so Nom can glide along it. */
private fun inLine(level: Level, tiles: List<Int>): Boolean {
    val p = tiles.map { level.tiles[it] }
    return tiles.size == 2 || p.all { it.x == p[0].x } || p.all { it.y == p[0].y }
}

private fun backOut(t: Float): Float {
    val c1 = 1.70158f
    val c3 = c1 + 1f
    val u = t - 1f
    return 1f + c3 * u * u * u + c1 * u * u
}

/** Union of all tile squares (slightly padded), plus a copy shifted down for the shadow. */
private fun placemat(level: Level, cell: Float, origin: Offset): Pair<Path, Path> {
    val pad = cell * 0.04f
    var union = Path()
    for (p in level.tiles) {
        val r = Path().apply {
            addRect(Rect(origin.x + p.x * cell - pad, origin.y + p.y * cell - pad, origin.x + (p.x + 1) * cell + pad, origin.y + (p.y + 1) * cell + pad))
        }
        union = Path.combine(PathOperation.Union, union, r)
    }
    val shadow = Path().apply { addPath(union, Offset(0f, cell * 0.06f)) }
    return shadow to union
}
