package com.lastfootstep.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.lastfootstep.data.PlatformHooks
import com.lastfootstep.data.Progress
import com.lastfootstep.data.Sfx
import com.lastfootstep.game.Attempt
import com.lastfootstep.game.Daily
import com.lastfootstep.game.Endless
import com.lastfootstep.game.FriendBoards
import com.lastfootstep.game.Specials
import com.lastfootstep.game.Levels
import com.lastfootstep.ui.theme.Ink

sealed interface Screen {
    data object Map : Screen
    data class Play(val level: Int) : Screen
    /** A daily plate by day number: today's from the map, older ones from the archive. */
    data class DailyPlate(val day: Int) : Screen
    data object DailyArchive : Screen
    data class Endless(val index: Int) : Screen
    data object Settings : Screen
    data object Pantry : Screen
    data object SpecialsList : Screen
    data class Special(val index: Int) : Screen
    data object FriendTable : Screen
    data class Friend(val play: FriendPlay) : Screen
}

/** An unfinished walk, set aside while the settings screen covers the board. */
data class PausedWalk(
    val path: List<Int>,
    val attempt: Attempt,
    val fails: Int = 0,
    val hintRoute: List<Int> = emptyList(),
    val hintGlow: Set<Int> = emptySet(),
    val note: String? = null,
    val showLesson: Boolean = true,
    /** The daily plate was opened on its own day. */
    val openedOnDay: Boolean = false,
)

/** App navigation: a small back stack. Android's back button calls [back]. */
object Nav {
    var stack by mutableStateOf(listOf<Screen>(Screen.Map))
        private set
    val current: Screen get() = stack.last()
    val canGoBack: Boolean get() = stack.size > 1

    fun go(s: Screen) {
        stack = stack + s
    }

    private var paused: PausedWalk? = null

    /** Straight to a daily plate, for the home screen widget. Back leads to the map. */
    fun openDaily(day: Int) {
        val target = listOf(Screen.Map, Screen.DailyPlate(day))
        if (stack == target) return
        paused = null
        confirmExit = false
        stack = target
    }

    /** Opens settings on top of a level. The level leaves the screen meanwhile, so its walk is kept here. */
    fun openSettings(walk: PausedWalk?) {
        paused = walk
        go(Screen.Settings)
    }

    /** The walk to carry on with after settings, handed out once. */
    fun takePaused(): PausedWalk? = paused.also { paused = null }

    fun replace(s: Screen) {
        paused = null
        stack = stack.dropLast(1) + s
    }

    fun back() {
        // Leaving the level itself drops its walk; coming back from settings doesn't.
        if (current != Screen.Settings) paused = null
        if (stack.size > 1) stack = stack.dropLast(1)
    }

    /**
     * The screen on top can claim the system back press (Android back, Esc) by returning true,
     * e.g. to ask "leave this level?" instead of dropping progress by accident.
     */
    var backInterceptor: (() -> Boolean)? = null

    /** Home screen "exit the app?" dialog. Shown only where the platform can close the app. */
    var confirmExit by mutableStateOf(false)

    /** Closes the app. Set by the platform (Android finishes the activity); null where there is no app to close. */
    var exitApp: (() -> Unit)? = null

    /**
     * Every system back press (Android back button or gesture, Esc) lands here, so back never closes the app by surprise:
     * the screen on top may claim it, any other screen goes back one step, and the home screen asks before exiting.
     */
    fun systemBack() {
        when {
            backInterceptor?.invoke() == true -> Unit
            canGoBack -> back()
            confirmExit -> confirmExit = false
            exitApp != null -> confirmExit = true
        }
    }
}

@Composable
fun App() {
    MaterialTheme(colorScheme = lightColorScheme(primary = Ink.coral, onPrimary = Ink.ink, background = Ink.paper, surface = Ink.card, onSurface = Ink.ink)) {
        val progress = remember { Progress.load() }
        LaunchedEffect(Unit) {
            Sfx.load()
            // First launch goes straight into level 1: no menus before the first bite.
            if (progress.firstLaunch) {
                progress.markSeen("started")
                Nav.go(Screen.Play(0))
            }
        }
        Box(Modifier.fillMaxSize()) {
            AnimatedContent(
                targetState = Nav.current,
                transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                contentKey = {
                    it::class.simpleName + when (it) {
                        is Screen.Play -> it.level
                        is Screen.Special -> it.index
                        is Screen.DailyPlate -> it.day
                        is Screen.Endless -> it.index
                        is Screen.Friend -> it.play.board.seed
                        else -> ""
                    }
                },
            ) { screen ->
                when (screen) {
                    Screen.Map -> MapScreen(progress)
                    is Screen.Play -> GameScreen(
                        progress = progress,
                        levelIndex = screen.level,
                        daily = null,
                        onNext = { Nav.replace(if (screen.level < Levels.all.lastIndex) Screen.Play(screen.level + 1) else Screen.Endless(progress.endlessNext)) },
                    )
                    is Screen.DailyPlate -> {
                        val (y, m, d) = remember(screen.day) { Daily.date(screen.day) }
                        BuiltBoard(screen.day, { Daily.level(screen.day) }) { level ->
                            GameScreen(progress = progress, levelIndex = null, daily = DailyDate(screen.day, y, m, d), built = level, onNext = { Nav.back() })
                        }
                    }
                    Screen.DailyArchive -> DailyArchiveScreen(progress)
                    is Screen.Endless -> BuiltBoard(screen.index, { Endless.level(screen.index) }) { level ->
                        GameScreen(
                            progress = progress,
                            levelIndex = null,
                            daily = null,
                            endless = screen.index,
                            built = level,
                            onNext = { Nav.replace(Screen.Endless(screen.index + 1)) },
                        )
                    }
                    Screen.FriendTable -> FriendTableScreen()
                    is Screen.Friend -> BuiltBoard(screen.play.board.seed, { FriendBoards.level(screen.play.board.seed) }) { level ->
                        GameScreen(progress = progress, levelIndex = null, daily = null, friend = screen.play, built = level, onNext = { Nav.back() })
                    }
                    Screen.Settings -> SettingsScreen(progress)
                    Screen.Pantry -> PantryScreen(progress)
                    Screen.SpecialsList -> SpecialsScreen(progress)
                    is Screen.Special -> GameScreen(
                        progress = progress,
                        levelIndex = null,
                        daily = null,
                        special = screen.index,
                        onNext = { if (screen.index < Specials.all.lastIndex) Nav.replace(Screen.Special(screen.index + 1)) else Nav.back() },
                    )
                }
            }
            if (Nav.confirmExit && Nav.current == Screen.Map) {
                ConfirmOverlay(
                    title = "Leave Last Footstep?",
                    body = "Are you sure you want to exit?",
                    confirmLabel = "Exit",
                    cancelLabel = "Stay",
                    onConfirm = {
                        Nav.confirmExit = false
                        Nav.exitApp?.invoke()
                    },
                    onCancel = { Nav.confirmExit = false },
                )
            }
            // Only on the map, so a downloaded update never interrupts a plate in progress.
            // "Later" hides it until the app comes back to the foreground.
            if (PlatformHooks.updateReady && PlatformHooks.installUpdate != null && Nav.current == Screen.Map && !Nav.confirmExit) {
                ConfirmOverlay(
                    title = "Fresh batch ready",
                    body = "A new version of Last Footstep has downloaded. Restart now to dig in? Your progress stays.",
                    confirmLabel = "Restart",
                    cancelLabel = "Later",
                    onConfirm = {
                        PlatformHooks.updateReady = false
                        PlatformHooks.installUpdate?.invoke()
                    },
                    onCancel = { PlatformHooks.updateReady = false },
                )
            }
        }
    }
}
