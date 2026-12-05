package com.lastfootstep.ui.board

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/** Crumbs, sparkles and confetti. Positions are in cell units so they survive resizes. Pooled, capped. */
class Particles {
    private class P(
        var x: Float, var y: Float, var vx: Float, var vy: Float,
        var life: Float, val max: Float, val color: Color, val size: Float, val square: Boolean, var spin: Float,
    )

    private val list = ArrayList<P>()
    private var running = false

    /** Read in the draw phase; bumping it redraws the board. */
    var tick by mutableLongStateOf(0L)
        private set

    fun crumbs(scope: CoroutineScope, x: Float, y: Float, color: Color, n: Int = 8) {
        repeat(n) {
            val a = Random.nextFloat() * 2f * PI.toFloat()
            val sp = 1.2f + Random.nextFloat() * 1.6f
            add(P(x, y - 0.05f, cos(a) * sp, sin(a) * sp - 1.4f, 0f, 0.45f + Random.nextFloat() * 0.2f, color, 0.035f + Random.nextFloat() * 0.03f, Random.nextBoolean(), 0f))
        }
        start(scope)
    }

    fun sparkles(scope: CoroutineScope, x: Float, y: Float, n: Int = 6) {
        repeat(n) {
            val a = Random.nextFloat() * 2f * PI.toFloat()
            add(P(x, y, cos(a) * 0.9f, sin(a) * 0.9f - 0.4f, 0f, 0.4f, Color(0xFFFFE27A), 0.04f, false, 0f))
        }
        start(scope)
    }

    fun confetti(scope: CoroutineScope, width: Int, height: Int, colors: List<Color>, n: Int = 42) {
        repeat(n) {
            val x = Random.nextFloat() * width
            add(P(x, -0.3f - Random.nextFloat() * 1.5f, (Random.nextFloat() - 0.5f) * 1.2f, 1.5f + Random.nextFloat() * 2f, 0f, 1.6f + Random.nextFloat() * 0.6f, colors.random(), 0.07f, true, Random.nextFloat() * 360f))
        }
        start(scope)
    }

    private fun add(p: P) {
        if (list.size >= MAX) list.removeAt(0)
        list += p
    }

    private fun start(scope: CoroutineScope) {
        if (running) return
        running = true
        scope.launch {
            var last = 0L
            try {
                while (list.isNotEmpty()) {
                    withFrameNanos { t ->
                        val dt = if (last == 0L) 0.016f else ((t - last) / 1e9f).coerceAtMost(0.05f)
                        last = t
                        val it = list.iterator()
                        while (it.hasNext()) {
                            val p = it.next()
                            p.life += dt
                            if (p.life >= p.max) {
                                it.remove()
                                continue
                            }
                            p.vy += 6f * dt * (if (p.square && p.max > 1f) 0.15f else 1f)
                            p.x += p.vx * dt
                            p.y += p.vy * dt
                            p.spin += 360f * dt
                        }
                        tick = t
                    }
                }
            } finally {
                running = false
                tick++
            }
        }
    }

    fun draw(scope: DrawScope, origin: Offset, cell: Float) {
        for (p in list) {
            val a = (1f - p.life / p.max).coerceIn(0f, 1f)
            val c = Offset(origin.x + p.x * cell, origin.y + p.y * cell)
            val r = p.size * cell
            if (p.square) {
                scope.rotate(p.spin, c) {
                    drawRect(p.color.copy(alpha = a), Offset(c.x - r, c.y - r * 0.6f), androidx.compose.ui.geometry.Size(r * 2, r * 1.2f))
                }
            } else {
                scope.drawCircle(p.color.copy(alpha = a), r, c)
            }
        }
    }

    companion object {
        const val MAX = 96
    }
}
