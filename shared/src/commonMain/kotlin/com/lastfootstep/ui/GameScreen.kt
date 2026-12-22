package com.lastfootstep.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import androidx.compose.ui.unit.sp
import com.lastfootstep.data.PlatformHooks
import com.lastfootstep.data.Progress
import com.lastfootstep.data.SavedWalk
import com.lastfootstep.data.Sfx
import com.lastfootstep.data.today
import com.lastfootstep.game.Attempt
import com.lastfootstep.game.Daily
import com.lastfootstep.game.Specials
import com.lastfootstep.game.Dir
import com.lastfootstep.game.FriendBoard
import com.lastfootstep.game.FriendBoards
import com.lastfootstep.game.Game
import com.lastfootstep.game.HintTier
import com.lastfootstep.game.Hints
import com.lastfootstep.game.Level
import com.lastfootstep.game.Levels
import com.lastfootstep.game.Stars
import com.lastfootstep.game.Status
import com.lastfootstep.game.Twist
import com.lastfootstep.game.lastGoodLength
import com.lastfootstep.game.leftBehind
import com.lastfootstep.game.strandedTiles
import com.lastfootstep.ui.board.TwistBadge
import com.lastfootstep.ui.character.Hat
import com.lastfootstep.ui.food.Food
import com.lastfootstep.ui.theme.Ink
import com.lastfootstep.ui.theme.PlateStyle
import com.lastfootstep.ui.theme.Worlds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class DailyDate(val day: Int, val year: Int, val month: Int, val dayOfMonth: Int)

private class WinResult(
    val stars: Int,
    val newFood: Boolean = false,
    val bonusHints: Int = 0,
    val worldDone: Boolean = false,
    val streak: Int = 0,
    val share: String? = null,
    val clean: Boolean = false,
    val unlocked: List<String> = emptyList(),
    /** How the player did against the friend who sent the board. */
    val versus: String? = null,
    val offerWidget: Boolean = false,
)

/** A friend board, and the result to beat unless the player made it. */
data class FriendPlay(val board: FriendBoard, val mine: Boolean)

@Composable
fun GameScreen(
    progress: Progress,
    levelIndex: Int?,
    daily: DailyDate?,
    special: Int? = null,
    endless: Int? = null,
    friend: FriendPlay? = null,
    built: Level? = null,
    onNext: () -> Unit,
) {
    val level = remember(levelIndex, special, built) {
        when {
            built != null -> built
            special != null -> Specials.all[special]
            else -> Levels.all[levelIndex ?: 0]
        }
    }
    val boardKey = when {
        endless != null -> "E$endless"
        friend != null -> "F${friend.board.seed}"
        daily != null -> "D${daily.day}"
        special != null -> "S$special"
        else -> "L${levelIndex ?: 0}"
    }
    val food = when {
        friend != null -> Food.levelFoods[friend.board.seed.mod(Food.levelFoods.size)]
        endless != null -> Food.levelFoods[(endless * 17 + 11).mod(Food.levelFoods.size)]
        daily != null -> Food.levelFoods[daily.day.mod(Food.levelFoods.size)]
        special != null -> Food.levelFoods[(special * 5 + 2).mod(Food.levelFoods.size)]
        else -> Food.forLevel(levelIndex ?: 0)
    }
    val world = when {
        endless != null -> Worlds.all[Worlds.all.size - 5 + (endless / 10) % 5]
        daily != null -> Worlds.daily
        special != null || friend != null -> Worlds.specials
        else -> Worlds.of(levelIndex ?: 0)
    }
    val isFirstLevel = levelIndex == 0

    val resumed = remember(level) {
        Nav.takePaused() ?: progress.walkOn(boardKey, level)?.let {
            PausedWalk(it.path, it.attempt, it.fails, note = "Picked up where you left off.", showLesson = false)
        }
    }
    var game by remember(level) { mutableStateOf(if (resumed != null) Game(level, resumed.path) else Game(level)) }
    var attempt by remember(level) { mutableStateOf(resumed?.attempt ?: Attempt()) }
    var hintTile by remember(level) { mutableStateOf(resumed?.hintTile) }
    var hintGlow by remember(level) { mutableStateOf(resumed?.hintGlow ?: emptySet()) }
    var hintTrail by remember(level) { mutableStateOf(resumed?.hintTrail ?: emptyList()) }
    var pickHint by remember(level) { mutableStateOf(false) }
    var thinking by remember(level) { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    var note by remember(level) { mutableStateOf(resumed?.note) }
    var bonk by remember(level) { mutableIntStateOf(0) }
    var fails by remember(level) { mutableIntStateOf(resumed?.fails ?: 0) }
    var showLesson by remember(level) { mutableStateOf(resumed?.showLesson ?: true) }
    var result by remember(level) { mutableStateOf<WinResult?>(null) }
    var showHelp by remember { mutableStateOf(false) }
    var confirmLeave by remember(level) { mutableStateOf(false) }
    var askReview by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current
    val focus = remember { FocusRequester() }

    LaunchedEffect(levelIndex) {
        if (levelIndex != null) progress.edit { lastLevel = levelIndex }
    }

    fun buzz(t: HapticFeedbackType) {
        if (progress.haptics) haptic.performHapticFeedback(t)
    }

    fun score(): WinResult {
        val stars = Stars.of(attempt)
        if (daily != null) {
            val isToday = daily.day == today().let { (y, m, d) -> Daily.dayNumber(y, m, d) }
            val before = progress.dailyStars[daily.day] ?: 0
            if (stars > before) progress.edit { dailyStars[daily.day] = stars }
            val first = isToday && progress.dailyLastDay != daily.day
            if (first) {
                progress.edit {
                    val week = daily.day / 7
                    dailyStreak = when {
                        dailyLastDay == daily.day - 1 -> dailyStreak + 1
                        dailyLastDay == daily.day - 2 && dailyFreezeWeek != week -> {
                            dailyFreezeWeek = week
                            dailyStreak + 1
                        }
                        else -> 1
                    }
                    dailyLastDay = daily.day
                    if (dailyStreak > dailyBest) dailyBest = dailyStreak
                }
                progress.addHints(1)
            }
            val streak = if (isToday) progress.dailyStreak else 0
            val share = Daily.shareText(level, daily.day, stars, attempt, if (isToday) streak else null)
            // Offered once, when the daily has become a habit.
            val offer = first && PlatformHooks.pinWidget != null && !progress.seen("widget") && progress.dailyStars.size >= 3
            if (offer) progress.markSeen("widget")
            return WinResult(stars, bonusHints = if (first) 1 else 0, streak = streak, share = share, offerWidget = offer)
        }
        if (endless != null) {
            progress.recordEndless(endless, stars)
            askReview = shouldAskReview(progress, stars)
            return WinResult(stars)
        }
        if (friend != null) {
            val versus = when {
                friend.mine -> null
                FriendBoards.beats(attempt, friend.board) -> "You beat your friend's ${FriendBoards.result(friend.board)}!"
                FriendBoards.ties(attempt, friend.board) -> "A tie: you both took ${FriendBoards.result(friend.board)}."
                else -> "Your friend still leads with ${FriendBoards.result(friend.board)}."
            }
            return WinResult(stars, share = FriendBoards.shareText(FriendBoard(friend.board.seed, attempt.undos, attempt.hints)), versus = versus)
        }
        if (special != null) {
            val best = progress.specialStars[special]
            if (stars > best) progress.edit { specialStars[special] = stars }
            return WinResult(stars)
        }
        val idx = levelIndex ?: 0
        if (attempt.clean) progress.recordClean(idx)
        val w = Worlds.of(idx)
        val worldWasDone = w.levels.all { progress.stars[it] > 0 }
        val newFood = progress.stars[idx] == 0
        var bonus = progress.recordClear(idx, stars)
        val worldDone = !worldWasDone && w.levels.all { progress.stars[it] > 0 }
        if (worldDone) {
            progress.addHints(2)
            bonus += 2
        }
        askReview = shouldAskReview(progress, stars)
        return WinResult(stars, newFood, bonus, worldDone)
    }

    fun onWin() {
        val before = Rewards.open(progress)
        val r = score()
        result = WinResult(
            r.stars, r.newFood, r.bonusHints, r.worldDone, r.streak, r.share,
            clean = attempt.clean,
            unlocked = (Rewards.open(progress) - before).toList(),
            versus = r.versus,
            offerWidget = r.offerWidget,
        )
    }

    fun keepWalk() {
        val open = game.status != Status.Won
        progress.saveWalk(boardKey, if (open) SavedWalk(level.rows.hashCode(), game.path, attempt, fails) else null)
    }

    fun commit(next: Game, undo: Boolean = false) {
        if (next == game) return
        val forward = next.path.size > game.path.size
        val added = next.path.drop(game.path.size)
        game = next
        if (forward && hintTrail.take(added.size) == added) {
            hintTrail = hintTrail.drop(added.size)
            hintTile = hintTrail.firstOrNull()
        } else {
            hintTrail = emptyList()
            hintTile = null
        }
        hintGlow = if (forward) hintGlow - added.toSet() else emptySet()
        note = null
        if (isFirstLevel) progress.markSeen("drag")
        if (forward) {
            Sfx.chomp(next.path.size - 2)
            buzz(HapticFeedbackType.SegmentTick)
        } else if (undo) {
            Sfx.undo()
            buzz(HapticFeedbackType.GestureThresholdActivate)
        }
        when (next.status) {
            Status.Won -> {
                Sfx.win()
                buzz(HapticFeedbackType.Confirm)
                onWin()
            }
            Status.Stuck, Status.EarlyExit -> {
                fails++
                Sfx.fail()
                buzz(HapticFeedbackType.Reject)
                if (fails >= 3 && progress.wallet == 0) {
                    progress.addHints(1)
                    note = "Here's a free hint for this one."
                }
            }
            Status.Playing -> Unit
        }
        keepWalk()
    }

    fun invalid() {
        bonk++
        Sfx.bonk()
        buzz(HapticFeedbackType.Reject)
    }

    /** Returns true if Nom moved. */
    fun step(d: Dir): Boolean {
        if (result != null || confirmLeave) return false
        val next = game.move(d)
        if (next == game) {
            if (game.status == Status.Playing) invalid()
            return false
        }
        commit(next)
        return true
    }

    fun undo() {
        if (game.path.size <= 1 || result != null) return
        attempt = attempt.copy(undos = attempt.undos + 1)
        commit(game.undo(), undo = true)
    }

    fun restart() {
        if (game.path.size <= 1 || result != null) return
        attempt = attempt.copy(restarts = attempt.restarts + 1)
        Sfx.drop()
        commit(game.restart())
    }

    fun tapTile(i: Int) {
        if (result != null) return
        val p = game.path
        when {
            i in game.moves -> commit(game.moveTo(i))
            p.size >= 2 && i == game.undo().current -> undo()
            i == game.current -> Unit
            game.status == Status.Playing -> invalid()
        }
    }

    fun dragTo(i: Int) {
        if (result != null) return
        val p = game.path
        when {
            i in game.moves -> commit(game.moveTo(i))
            p.size >= 2 && i == game.undo().current -> undo()
            game.status == Status.Playing -> {
                // A fast finger can skip plates or cut a corner: fill in a straight run or a one-plate corner.
                val from = level.tiles[game.current]
                val to = level.tiles.getOrNull(i) ?: return
                val dx = to.x - from.x
                val dy = to.y - from.y
                val hx = if (dx > 0) Dir.Right else Dir.Left
                val vy = if (dy > 0) Dir.Down else Dir.Up
                val routes = when {
                    dy == 0 -> listOf(List(abs(dx)) { hx })
                    dx == 0 -> listOf(List(abs(dy)) { vy })
                    abs(dx) == 1 && abs(dy) == 1 -> listOf(listOf(hx, vy), listOf(vy, hx))
                    else -> emptyList()
                }
                for (r in routes) {
                    val walk = r.runningFold(game) { g, d -> g.move(d) }.distinct().drop(1)
                    if (walk.lastOrNull()?.current == i) {
                        walk.forEach { commit(it) }
                        return
                    }
                }
            }
        }
    }

    fun hint() {
        if (result != null) return
        if (game.status != Status.Playing) {
            // After a loss the hint button rewinds to the last step that still leads somewhere.
            val k = game.lastGoodLength()
            attempt = attempt.copy(undos = attempt.undos + (game.path.size - k))
            commit(game.copy(path = game.path.take(k)), undo = true)
            note = "Rewound to your last good step."
            return
        }
        if (!thinking) pickHint = true
    }

    fun useHint(tier: HintTier) {
        pickHint = false
        if (progress.wallet < tier.cost) {
            note = "Not enough hints. Earn them with 3-star clears and the daily plate."
            Sfx.bonk()
            return
        }
        val asked = game
        thinking = true
        note = "Thinking..."
        scope.launch {
            val h = withContext(Dispatchers.Default) { Hints.make(asked, tier) }
            thinking = false
            if (game != asked || result != null) return@launch
            if (h == null) {
                val k = game.lastGoodLength()
                attempt = attempt.copy(undos = attempt.undos + (game.path.size - k))
                commit(game.copy(path = game.path.take(k)), undo = true)
                note = "That path strands a plate. Rewound to your last good step. No hint used."
                return@launch
            }
            progress.addHints(-tier.cost)
            attempt = attempt.copy(hints = attempt.hints + 1, full = attempt.full + if (tier == HintTier.Full) 1 else 0)
            hintTile = h.next
            hintGlow = h.glow
            hintTrail = h.trail
            note = h.text
            Sfx.hint()
            keepWalk()
        }
    }

    fun openSettings() {
        val walk = PausedWalk(game.path, attempt, fails, hintTile, hintGlow, hintTrail, if (thinking) null else note, showLesson)
        Nav.openSettings(if (result == null) walk else null)
    }

    // A stray back press mid-level asks first instead of throwing the walk away.
    DisposableEffect(Unit) {
        val interceptor: () -> Boolean = {
            when {
                confirmLeave -> {
                    confirmLeave = false
                    true
                }
                pickHint -> {
                    pickHint = false
                    true
                }
                showHelp -> {
                    showHelp = false
                    true
                }
                result == null -> {
                    confirmLeave = true
                    true
                }
                else -> false
            }
        }
        Nav.backInterceptor = interceptor
        onDispose { if (Nav.backInterceptor === interceptor) Nav.backInterceptor = null }
    }

    LaunchedEffect(Unit) {
        try {
            focus.requestFocus()
        } catch (_: IllegalStateException) {
        }
    }

    // Stars ping one by one on the win sheet.
    LaunchedEffect(result) {
        val r = result ?: return@LaunchedEffect
        delay(900)
        for (s in 1..r.stars) {
            Sfx.star(s)
            buzz(HapticFeedbackType.Confirm)
            delay(260)
        }
    }

    val stranded = remember(game, progress.strandWarning) {
        when {
            game.status == Status.Stuck || game.status == Status.EarlyExit -> game.leftBehind().toSet()
            progress.strandWarning -> game.strandedTiles()
            else -> emptySet()
        }
    }
    val ghostTarget = remember(game) {
        if (isFirstLevel && !progress.seen("drag") && game.path.size == 1) game.hint() else null
    }
    val showMoves = progress.showMoves || (levelIndex != null && (levelIndex < 9 || levelIndex in TwistIntros))

    val statusText = note ?: when (game.status) {
        Status.Playing -> "${game.remaining} ${servings(level, game.remaining)} left" + if (game.nextCourse > 0) " · next number ${game.nextCourse}" else ""
        Status.Won -> "Clean plate!"
        Status.Stuck -> "Stuck. ${game.remaining} ${servings(level, game.remaining)} left."
        Status.EarlyExit -> "Dessert's for clean plates. ${game.remaining} left."
    }

    Box(
        Modifier
            .fillMaxSize()
            .tablecloth(world)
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
                    Key.M -> progress.edit { sound = !sound; Sfx.enabled = sound }
                    Key.Escape -> Nav.systemBack()
                    Key.N, Key.Enter -> if (result != null) onNext() else return@onPreviewKeyEvent false
                    else -> return@onPreviewKeyEvent false
                }
                true
            }
            .safeDrawingPadding(),
    ) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val wide = maxWidth >= 640.dp && maxWidth > maxHeight
            val board: @Composable (Modifier) -> Unit = { m ->
                Board(
                    game = game,
                    food = food,
                    look = BoardLook(showMoves, progress.reduceMotion, progress.highContrast, Hat.entries[progress.hat.coerceIn(0, Hat.entries.lastIndex)], world.dessert, PlateStyle.entries[progress.plates.coerceIn(0, PlateStyle.entries.lastIndex)]),
                    hintTile = hintTile,
                    hintGlow = hintGlow,
                    hintTrail = hintTrail,
                    marked = stranded,
                    bonk = bonk,
                    ghostTarget = ghostTarget,
                    onTap = ::tapTile,
                    onDragTo = ::dragTo,
                    onSwipe = ::step,
                    a11yLabel = "Table with ${level.size} plates of ${food.label}. You are on plate ${game.walked}. $statusText",
                    a11yActions = listOf(
                        "Move up" to { step(Dir.Up) },
                        "Move down" to { step(Dir.Down) },
                        "Move left" to { step(Dir.Left) },
                        "Move right" to { step(Dir.Right) },
                        "Undo" to { undo() },
                        "Small hint" to { useHint(HintTier.Nudge) },
                    ),
                    modifier = m,
                )
            }
            val title = when {
                daily != null -> "Daily #${Daily.number(daily.day)}"
                special != null || endless != null || friend != null -> level.name
                else -> "${(levelIndex ?: 0) + 1} · ${level.name}"
            }
            val chip = if (endless != null) {
                "More plates · ${world.name}"
            } else if (friend != null) {
                if (friend.mine) "A table for a friend" else "Beat ${FriendBoards.result(friend.board)}"
            } else if (special != null) {
                "Specials · ${special + 1}/${Specials.all.size}"
            } else if (daily != null) {
                "${daily.year}-${daily.month.toString().padStart(2, '0')}-${daily.dayOfMonth.toString().padStart(2, '0')}" + (Daily.label(daily.day)?.let { " · $it" } ?: "")
            } else {
                val w = Worlds.of(levelIndex ?: 0)
                "${w.name} · ${(levelIndex ?: 0) - w.levels.first + 1}/${w.levels.count()}"
            }
            val controls: @Composable () -> Unit = {
                val buttons = listOf<@Composable () -> Unit>(
                    { RoundButton(Icon.Undo, "Undo", ::undo, enabled = game.path.size > 1 && result == null) },
                    { RoundButton(Icon.Restart, "Restart", ::restart, enabled = game.path.size > 1 && result == null) },
                    {
                        val lost = game.status == Status.Stuck || game.status == Status.EarlyExit
                        RoundButton(
                            if (lost) Icon.Undo else Icon.Hint,
                            if (lost) "Rewind" else "Hint",
                            ::hint,
                            enabled = result == null,
                            badge = if (lost) null else progress.wallet.toString(),
                            highlight = levelIndex == 4 && !progress.seen("hint"),
                        )
                    },
                )
                Row(horizontalArrangement = Arrangement.spacedBy(22.dp), verticalAlignment = Alignment.Top) {
                    (if (progress.leftHanded) buttons.reversed() else buttons).forEach { it() }
                }
            }
            val header: @Composable () -> Unit = {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    SmallIconButton(Icon.Back, "Back to map") { Nav.systemBack() }
                    Box(
                        Modifier.clip(RoundedCornerShape(14.dp)).background(Ink.card.copy(alpha = 0.85f)).padding(horizontal = 10.dp, vertical = 4.dp),
                    ) { Text(chip, color = Ink.inkSoft, fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
                    Spacer(Modifier.weight(1f))
                    SmallIconButton(Icon.Help, "How to play") { showHelp = true }
                    SmallIconButton(Icon.Settings, "Settings") { openSettings() }
                }
                Text(
                    title, color = Ink.ink, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(top = 2.dp).clickable { showLesson = !showLesson },
                )
                AnimatedVisibility(showLesson && result == null) {
                    SpeechBubble(level.lesson, Modifier.padding(top = 6.dp)) { showLesson = false }
                }
            }
            val progressRow: @Composable () -> Unit = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        statusText,
                        color = if (note != null) Ink.inkSoft else Ink.ink,
                        fontSize = 17.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    )
                    Spacer(Modifier.height(6.dp))
                    BellyMeter(game.walked.toFloat() / level.steps, food.crumb, Modifier.widthIn(max = 280.dp).fillMaxWidth())
                }
            }

            if (wide) {
                Row(Modifier.fillMaxSize().padding(12.dp)) {
                    board(Modifier.weight(1f).fillMaxHeight())
                    Column(
                        Modifier.width(320.dp).fillMaxHeight().padding(start = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) { header() }
                        progressRow()
                        controls()
                    }
                }
            } else {
                Column(
                    Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    header()
                    board(Modifier.weight(1f).fillMaxWidth().padding(vertical = 8.dp))
                    progressRow()
                    Spacer(Modifier.height(12.dp))
                    controls()
                    Spacer(Modifier.height(10.dp))
                }
            }
        }

        val lost = game.status == Status.Stuck || game.status == Status.EarlyExit
        Sheet(visible = result != null || lost) {
            val r = result
            if (r != null) {
                WinSheet(r, food, daily, levelIndex, special, endless != null, friend != null, onNext = onNext, onReplay = {
                    result = null
                    attempt = Attempt()
                    game = Game(level)
                }, onMap = { Nav.back() })
            } else if (lost) {
                FailSheet(
                    early = game.status == Status.EarlyExit,
                    left = game.remaining,
                    noun = servings(level, game.remaining),
                    firstEarly = game.status == Status.EarlyExit && !progress.seen("early"),
                    onUndo = {
                        if (game.status == Status.EarlyExit) progress.markSeen("early")
                        undo()
                    },
                    onRewind = { hint() },
                    onRestart = { restart() },
                )
            }
        }

        if (showHelp) HelpOverlay(level.twists) { showHelp = false }
        if (pickHint && result == null) HintPicker(progress.wallet, onPick = ::useHint, onClose = { pickHint = false })
        if (confirmLeave && result == null) {
            // The board takes no moves until the player picks.
            ConfirmOverlay(
                title = "Leave this table?",
                body = if (game.path.size > 1) "Your walk is saved. Come back any time and carry on from here." else "You haven't started this one yet.",
                confirmLabel = "Leave",
                cancelLabel = "Keep playing",
                onConfirm = {
                    confirmLeave = false
                    Nav.back()
                },
                onCancel = { confirmLeave = false },
            )
        }
    }

    LaunchedEffect(askReview) {
        if (askReview) {
            // Let the stars land first, then ask once at a happy moment.
            delay(2200)
            progress.markSeen("review")
            PlatformHooks.requestReview?.invoke()
        }
    }

    LaunchedEffect(levelIndex) {
        if (levelIndex == 4) {
            delay(4000)
            progress.markSeen("hint")
        }
    }
}

/** Lets the player pick how much a hint gives away. */
@Composable
private fun HintPicker(wallet: Int, onPick: (HintTier) -> Unit, onClose: () -> Unit) {
    Box(
        Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.35f)).clickable(remember { MutableInteractionSource() }, null, onClick = onClose),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier
                .widthIn(max = 420.dp)
                .padding(20.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Ink.paper)
                .border(2.dp, Ink.ink, RoundedCornerShape(24.dp))
                .clickable(remember { MutableInteractionSource() }, null) {}
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("How much help?", color = Ink.ink, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
            Text("You have $wallet hint${plural(wallet)}. A full hint makes this a 1-star clear, the others 2 stars.", color = Ink.inkSoft, fontSize = 14.sp)
            HintTier.entries.forEach { tier ->
                val ok = wallet >= tier.cost
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (ok) Ink.card else Ink.card.copy(alpha = 0.5f))
                        .border(2.dp, Ink.ink.copy(alpha = 0.25f), RoundedCornerShape(18.dp))
                        .clickable(enabled = ok, role = Role.Button) { onPick(tier) }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(tier.title, color = Ink.ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        Text(tier.detail, color = Ink.inkSoft, fontSize = 13.sp)
                    }
                    IconView(Icon.Hint, if (ok) Ink.ink else Ink.inkSoft, 18.dp)
                    Text(" ${tier.cost}", color = if (ok) Ink.ink else Ink.inkSoft, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                }
            }
            PillButton("Not now", onClose, Modifier.fillMaxWidth(), primary = false)
        }
    }
}

/** The store rating prompt shows once ever: after a 2+ star win, once 10 levels are cleared. */
private fun shouldAskReview(progress: Progress, stars: Int): Boolean =
    PlatformHooks.requestReview != null && !progress.seen("review") && stars >= 2 && progress.stars.count { it > 0 } >= 10

@Composable
private fun BellyMeter(fraction: Float, color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier
            .height(14.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(Ink.card.copy(alpha = 0.8f))
            .border(2.dp, Ink.ink.copy(alpha = 0.7f), RoundedCornerShape(7.dp)),
    ) {
        Box(Modifier.fillMaxHeight().fillMaxWidth(fraction.coerceIn(0f, 1f)).background(color))
    }
}

@Composable
private fun Sheet(visible: Boolean, content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize()) {
        AnimatedVisibility(visible, enter = fadeIn(tween(200)), exit = fadeOut(tween(150))) {
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.18f)).clickable(remember { MutableInteractionSource() }, null) {})
        }
        AnimatedVisibility(
            visible,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = slideInVertically(tween(320, delayMillis = 450)) { it } + fadeIn(tween(200, delayMillis = 450)),
            exit = slideOutVertically(tween(200)) { it } + fadeOut(tween(150)),
        ) {
            Box(
                Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .safeDrawingPadding()
                    .padding(10.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(Ink.paper)
                    .border(2.dp, Ink.ink.copy(alpha = 0.85f), RoundedCornerShape(28.dp))
                    .padding(20.dp),
            ) { content() }
        }
    }
}

@Composable
private fun WinSheet(r: WinResult, food: Food, daily: DailyDate?, levelIndex: Int?, special: Int?, endless: Boolean, friend: Boolean, onNext: () -> Unit, onReplay: () -> Unit, onMap: () -> Unit) {
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }
    var shown by remember { mutableIntStateOf(0) }
    LaunchedEffect(r) {
        delay(900)
        for (s in 1..r.stars) {
            shown = s
            delay(260)
        }
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Text(if (r.worldDone) "World cleared!" else "Clean plate!", color = Ink.ink, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(8.dp))
        StarRow(shown, 40.dp)
        Spacer(Modifier.height(6.dp))
        Text(
            when (r.stars) {
                3 -> if (r.clean) "Clean run: no hints, no undos, no restarts." else "Three stars: no hints."
                2 -> "Two stars. Clear it without a hint for three."
                else -> "One star. Try it without the full hint for more."
            },
            color = Ink.muted, fontSize = 14.sp, textAlign = TextAlign.Center,
        )
        if (r.versus != null) {
            Spacer(Modifier.height(8.dp))
            Text(r.versus, color = Ink.ink, fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        }
        if (r.unlocked.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text("New in the pantry: ${r.unlocked.joinToString()}", color = Ink.success, fontSize = 15.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        }
        if (r.newFood || r.bonusHints > 0 || daily != null) {
            Spacer(Modifier.height(12.dp))
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Ink.card).padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FoodBadge(food, 52.dp)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    if (daily != null && r.streak == 0) {
                        Text("Daily #${Daily.number(daily.day)} cleared", color = Ink.ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    } else if (daily != null) {
                        Text("Daily streak: ${r.streak}", color = Ink.ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    } else if (r.newFood) {
                        Text("Added to your pantry: ${food.label}", color = Ink.ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(food.line, color = Ink.muted, fontSize = 13.sp)
                    }
                    if (r.bonusHints > 0) Text("+${r.bonusHints} hint${plural(r.bonusHints)}", color = Ink.success, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        if (daily != null || friend) {
            PillButton(if (copied) "Copied!" else if (friend) "Send to a friend" else "Share result", {
                val text = r.share ?: return@PillButton
                if (PlatformHooks.shareText?.invoke(text) != true) {
                    clipboard.setText(AnnotatedString(text))
                    copied = true
                }
            }, Modifier.fillMaxWidth(), icon = Icon.Share)
            Spacer(Modifier.height(10.dp))
            if (r.offerWidget) {
                PillButton("Put Nom on your home screen", { PlatformHooks.pinWidget?.invoke() }, Modifier.fillMaxWidth(), primary = false)
                Spacer(Modifier.height(10.dp))
            }
            if (friend) {
                PillButton("Replay", onReplay, Modifier.fillMaxWidth(), primary = false, icon = Icon.Restart)
            } else {
                PillButton("Past dailies", { Nav.replace(Screen.DailyArchive) }, Modifier.fillMaxWidth(), primary = false, icon = Icon.Calendar)
            }
            Spacer(Modifier.height(10.dp))
            PillButton(if (friend) "Back" else "Back to map", onMap, Modifier.fillMaxWidth(), primary = false)
        } else {
            val last = when {
                endless -> false
                special != null -> special == Specials.all.lastIndex
                else -> false
            }
            val label = when {
                last -> "Back to map"
                endless -> "Next plate"
                levelIndex == Levels.all.lastIndex -> "More plates"
                else -> "Next level"
            }
            PillButton(label, if (last) onMap else onNext, Modifier.fillMaxWidth(), icon = if (last) null else Icon.Play)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                PillButton("Replay", onReplay, Modifier.weight(1f), primary = false)
                PillButton("Map", onMap, Modifier.weight(1f), primary = false)
            }
        }
    }
}

@Composable
private fun FailSheet(early: Boolean, left: Int, noun: String, firstEarly: Boolean, onUndo: () -> Unit, onRewind: () -> Unit, onRestart: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Text(if (early) "Dessert before dinner!" else "Stuck!", color = Ink.ink, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(6.dp))
        Text(
            if (early) {
                if (firstEarly) {
                    "The covered dish only opens once every plate is eaten. $left $noun still waiting. Plan a route that saves the dish for last."
                } else {
                    "$left $noun left behind. The dish opens last."
                }
            } else {
                "There's nowhere left to step. The circled plates still have food on them."
            },
            color = Ink.inkSoft, fontSize = 15.sp, textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(16.dp))
        PillButton("Undo last move", onUndo, Modifier.fillMaxWidth(), icon = Icon.Undo)
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            PillButton("Rewind", onRewind, Modifier.weight(1f), primary = false)
            PillButton("Restart", onRestart, Modifier.weight(1f), primary = false)
        }
    }
}

@Composable
private fun HelpOverlay(twists: Set<Twist>, onClose: () -> Unit) {
    Box(
        Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.35f)).clickable(remember { MutableInteractionSource() }, null, onClick = onClose),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier
                .widthIn(max = 460.dp)
                .padding(20.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Ink.paper)
                .border(2.dp, Ink.ink, RoundedCornerShape(24.dp))
                .clickable(remember { MutableInteractionSource() }, null) {}
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("How to play", color = Ink.ink, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                SmallIconButton(Icon.Close, "Close", onClick = onClose)
            }
            twists.forEach { HelpRow({ TwistBadge(it, 48.dp) }, it.title, it.lesson) }
            HelpRow(Food.Apple, "Eat every plate", "Walk to a plate next to you (up, down, left or right) and Nom eats it.")
            HelpRow(Food.Cookie, "Plates fall behind you", "The plate you leave drops off the table. There's no way back.")
            HelpRow(Food.BirthdayCake, "Dessert last", "Finish on the covered dish, and only after every plate is eaten.")
            Spacer(Modifier.height(10.dp))
            Text("Controls", color = Ink.ink, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            Text(
                "Swipe anywhere and Nom keeps walking as your finger moves, turning when you turn. Drag from Nom across plates, tap the next plate, or flick. Drag back onto the last plate to undo.\n" +
                    "Keys: arrows or WASD move, Z undo, R restart, H hint, M mute, Esc map.",
                color = Ink.inkSoft, fontSize = 14.sp,
            )
            Spacer(Modifier.height(10.dp))
            Text("Stars", color = Ink.ink, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            Text("3 stars with no hint, 2 with a small hint or an idea, 1 with a full hint. Undo and restart are always free. A clean run uses none of them.", color = Ink.inkSoft, fontSize = 14.sp)
            Spacer(Modifier.height(10.dp))
            Text("Accessibility", color = Ink.ink, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            Text(
                "Settings has reduce motion, high-contrast plates, left-handed buttons, and switches for sound and haptics. " +
                    "Screen readers get move, undo and hint actions on the table.",
                color = Ink.inkSoft, fontSize = 14.sp,
            )
        }
    }
}

@Composable
private fun HelpRow(food: Food, title: String, body: String) = HelpRow({ FoodBadge(food, 48.dp) }, title, body)

@Composable
private fun HelpRow(picture: @Composable () -> Unit, title: String, body: String) {
    Row(Modifier.padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        picture()
        Spacer(Modifier.width(12.dp))
        Column {
            Text(title, color = Ink.ink, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            Text(body, color = Ink.inkSoft, fontSize = 14.sp)
        }
    }
}

/** The first level of each world that brings a new plate; next steps are ringed there. */
private val TwistIntros = setOf(16, 29, 50, 70)

private fun servings(level: Level, n: Int): String = (if (Twist.Double in level.twists) "serving" else "plate") + plural(n)

internal fun plural(n: Int) = if (n == 1) "" else "s"
