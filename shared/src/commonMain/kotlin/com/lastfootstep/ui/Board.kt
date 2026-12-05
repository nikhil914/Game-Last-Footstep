package com.lastfootstep.ui

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lastfootstep.game.Dir
import com.lastfootstep.game.Game
import com.lastfootstep.game.Pos
import kotlin.math.abs

/** Stepping stones on dark water. Tiles you leave sink; the player token glides between stones. */
@Composable
internal fun Board(game: Game, hintTile: Int?, onStep: (Dir) -> Unit, onTapTile: (Int) -> Unit) {
    val level = game.level
    val step by rememberUpdatedState(onStep)
    val tap by rememberUpdatedState(onTapTile)
    val currentLevel by rememberUpdatedState(level)

    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        val cell: Dp = minOf(maxWidth / level.width, maxHeight / level.height, 110.dp)

        Box(
            Modifier
                .size(cell * level.width, cell * level.height)
                .pointerInput(level, cell) {
                    var total = Offset.Zero
                    detectDragGestures(
                        onDragStart = { total = Offset.Zero },
                        onDrag = { change, amount ->
                            change.consume()
                            total += amount
                        },
                        onDragEnd = {
                            val threshold = 24.dp.toPx()
                            if (abs(total.x) < threshold && abs(total.y) < threshold) return@detectDragGestures
                            step(
                                if (abs(total.x) > abs(total.y)) {
                                    if (total.x > 0) Dir.Right else Dir.Left
                                } else {
                                    if (total.y > 0) Dir.Down else Dir.Up
                                },
                            )
                        },
                    )
                }
                .pointerInput(level, cell) {
                    val cellPx = cell.toPx()
                    detectTapGestures { o ->
                        val p = Pos((o.x / cellPx).toInt(), (o.y / cellPx).toInt())
                        currentLevel.indexAt(p)?.let(tap)
                    }
                },
        ) {
            level.tiles.forEachIndexed { i, p ->
                key(level.number, i) {
                    Tile(
                        x = cell * p.x,
                        y = cell * p.y,
                        size = cell,
                        gone = game.isGone(i),
                        isExit = i == level.exit,
                        isStart = i == level.start,
                        isHint = i == hintTile,
                    )
                }
            }
            val here = level.tiles[game.current]
            Player(cell * here.x, cell * here.y, cell)
        }
    }
}

@Composable
private fun Tile(x: Dp, y: Dp, size: Dp, gone: Boolean, isExit: Boolean, isStart: Boolean, isHint: Boolean) {
    val sink by animateFloatAsState(if (gone) 1f else 0f, tween(380))
    if (sink >= 0.999f) return
    Canvas(
        Modifier
            .offset(x, y)
            .size(size)
            .graphicsLayer {
                alpha = 1f - sink
                scaleX = 1f - 0.35f * sink
                scaleY = 1f - 0.35f * sink
                translationY = size.toPx() * 0.25f * sink
            },
    ) {
        val pad = this.size.width * 0.06f
        val w = this.size.width - pad * 2
        val side = w * 0.09f
        val top = w - side
        val r = CornerRadius(w * 0.16f)
        val face = if (isExit) Palette.exit else Palette.stone
        val dark = if (isExit) Palette.exitSide else Palette.stoneSide
        // shadow on the water
        drawRoundRect(Palette.waterDeep.copy(alpha = 0.55f), Offset(pad + side * 0.6f, pad + side * 1.6f), Size(w, top), r)
        // stone side, then the top face with a light edge
        drawRoundRect(dark, Offset(pad, pad + side), Size(w, top), r)
        drawRoundRect(face, Offset(pad, pad), Size(w, top), r)
        drawRoundRect(
            if (isExit) Palette.exit.copy(alpha = 0.6f) else Palette.stoneEdge,
            Offset(pad + 2f, pad + 2f), Size(w - 4f, top * 0.5f), r,
            alpha = 0.45f,
        )
        if (isExit) {
            // doorway arch
            val dw = w * 0.36f
            val dh = top * 0.5f
            val dx = pad + (w - dw) / 2
            val dy = pad + top * 0.24f
            drawRoundRect(Palette.player, Offset(dx, dy), Size(dw, dh), CornerRadius(dw / 2, dw / 2))
            drawRect(Palette.player, Offset(dx, dy + dw / 2), Size(dw, dh - dw / 2))
        }
        if (isStart) {
            drawCircle(Palette.stoneSide, radius = w * 0.1f, center = Offset(pad + w / 2, pad + top / 2), style = Stroke(w * 0.035f))
        }
        if (isHint) {
            drawRoundRect(Palette.hint, Offset(pad, pad), Size(w, top), r, style = Stroke(w * 0.07f))
        }
    }
}

@Composable
private fun Player(x: Dp, y: Dp, size: Dp) {
    val ax by animateDpAsState(x, tween(140))
    val ay by animateDpAsState(y, tween(140))
    Canvas(Modifier.offset(ax, ay).size(size)) {
        val w = this.size.width
        val c = Offset(w / 2, w * 0.44f)
        drawOval(Palette.waterDeep.copy(alpha = 0.35f), Offset(w * 0.3f, w * 0.6f), Size(w * 0.4f, w * 0.12f))
        drawCircle(Palette.player, radius = w * 0.2f, center = c)
        drawCircle(Palette.ink, radius = w * 0.2f, center = c, style = Stroke(w * 0.04f))
        drawCircle(Palette.ink, radius = w * 0.045f, center = c + Offset(-w * 0.06f, -w * 0.05f))
        drawCircle(Palette.ink, radius = w * 0.045f, center = c + Offset(w * 0.06f, -w * 0.05f))
    }
}
