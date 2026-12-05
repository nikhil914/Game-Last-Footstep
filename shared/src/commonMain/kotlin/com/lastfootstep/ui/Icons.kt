package com.lastfootstep.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Line icons drawn in code (no icon library dependency). */
enum class Icon { Back, Undo, Restart, Hint, Settings, Lock, Star, StarOutline, Close, Play, Help, Share, Pantry, Calendar, Check }

@Composable
fun IconView(icon: Icon, tint: Color, size: Dp = 24.dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(size)) { drawIcon(icon, tint) }
}

fun DrawScope.drawIcon(icon: Icon, tint: Color) {
    val s = size.minDimension
    val c = Offset(size.width / 2, size.height / 2)
    val st = Stroke(s * 0.1f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    fun p(x: Float, y: Float) = Offset(c.x + x * s, c.y + y * s)
    fun poly(vararg xy: Float, close: Boolean = false) = Path().apply {
        moveTo(p(xy[0], xy[1]).x, p(xy[0], xy[1]).y)
        var i = 2
        while (i < xy.size) {
            val q = p(xy[i], xy[i + 1])
            lineTo(q.x, q.y)
            i += 2
        }
        if (close) close()
    }
    fun arcArrow(start: Float, sweep: Float, r: Float) {
        drawArc(tint, start, sweep, false, Offset(c.x - r * s, c.y - r * s), Size(r * 2 * s, r * 2 * s), style = st)
        val endA = (start + sweep) * PI / 180
        val tip = Offset(c.x + (cos(endA) * r * s).toFloat(), c.y + (sin(endA) * r * s).toFloat())
        val dir = if (sweep > 0) 1 else -1
        val tang = endA + dir * PI / 2
        val back = Offset(tip.x - (cos(tang) * s * 0.18).toFloat(), tip.y - (sin(tang) * s * 0.18).toFloat())
        val n1 = endA
        drawLine(tint, tip, Offset(back.x + (cos(n1) * s * 0.12).toFloat(), back.y + (sin(n1) * s * 0.12).toFloat()), s * 0.1f, StrokeCap.Round)
        drawLine(tint, tip, Offset(back.x - (cos(n1) * s * 0.12).toFloat(), back.y - (sin(n1) * s * 0.12).toFloat()), s * 0.1f, StrokeCap.Round)
    }
    fun star(fill: Boolean) {
        val path = Path().apply {
            for (k in 0 until 10) {
                val rad = if (k % 2 == 0) 0.46f else 0.2f
                val a = -PI / 2 + PI * k / 5
                val q = Offset(c.x + (cos(a) * rad * s).toFloat(), c.y + (sin(a) * rad * s).toFloat() + s * 0.03f)
                if (k == 0) moveTo(q.x, q.y) else lineTo(q.x, q.y)
            }
            close()
        }
        if (fill) drawPath(path, tint) else drawPath(path, tint, style = Stroke(s * 0.08f, join = StrokeJoin.Round))
    }
    when (icon) {
        Icon.Back -> drawPath(poly(0.12f, -0.3f, -0.18f, 0f, 0.12f, 0.3f), tint, style = st)
        Icon.Play -> drawPath(poly(-0.16f, -0.3f, 0.24f, 0f, -0.16f, 0.3f, close = true), tint)
        Icon.Undo -> arcArrow(330f, -250f, 0.3f)
        Icon.Restart -> arcArrow(-60f, 300f, 0.3f)
        Icon.Hint -> {
            drawCircle(tint, s * 0.24f, p(0f, -0.1f), style = st)
            drawLine(tint, p(-0.1f, 0.24f), p(0.1f, 0.24f), s * 0.1f, StrokeCap.Round)
            drawLine(tint, p(-0.07f, 0.38f), p(0.07f, 0.38f), s * 0.1f, StrokeCap.Round)
        }
        Icon.Settings -> {
            for (k in 0 until 8) {
                val a = PI * k / 4
                drawLine(
                    tint,
                    Offset(c.x + (cos(a) * s * 0.26).toFloat(), c.y + (sin(a) * s * 0.26).toFloat()),
                    Offset(c.x + (cos(a) * s * 0.42).toFloat(), c.y + (sin(a) * s * 0.42).toFloat()),
                    s * 0.13f, StrokeCap.Round,
                )
            }
            drawCircle(tint, s * 0.26f, c, style = st)
            drawCircle(tint, s * 0.08f, c)
        }
        Icon.Lock -> {
            drawRoundRect(tint, Offset(c.x - s * 0.3f, c.y - s * 0.04f), Size(s * 0.6f, s * 0.44f), androidx.compose.ui.geometry.CornerRadius(s * 0.08f))
            drawArc(tint, 180f, 180f, false, Offset(c.x - s * 0.18f, c.y - s * 0.36f), Size(s * 0.36f, s * 0.6f), style = st)
        }
        Icon.Star -> star(true)
        Icon.StarOutline -> star(false)
        Icon.Close -> {
            drawLine(tint, p(-0.25f, -0.25f), p(0.25f, 0.25f), s * 0.1f, StrokeCap.Round)
            drawLine(tint, p(0.25f, -0.25f), p(-0.25f, 0.25f), s * 0.1f, StrokeCap.Round)
        }
        Icon.Help -> {
            drawArc(tint, 180f, 250f, false, Offset(c.x - s * 0.2f, c.y - s * 0.38f), Size(s * 0.4f, s * 0.36f), style = st)
            drawLine(tint, p(0.04f, -0.04f), p(0f, 0.12f), s * 0.1f, StrokeCap.Round)
            drawCircle(tint, s * 0.06f, p(0f, 0.33f))
        }
        Icon.Share -> {
            drawPath(poly(-0.28f, 0.04f, -0.28f, 0.36f, 0.28f, 0.36f, 0.28f, 0.04f), tint, style = st)
            drawLine(tint, p(0f, 0.18f), p(0f, -0.38f), s * 0.1f, StrokeCap.Round)
            drawPath(poly(-0.16f, -0.24f, 0f, -0.4f, 0.16f, -0.24f), tint, style = st)
        }
        Icon.Pantry -> {
            drawRoundRect(tint, Offset(c.x - s * 0.32f, c.y - s * 0.38f), Size(s * 0.64f, s * 0.76f), androidx.compose.ui.geometry.CornerRadius(s * 0.06f), style = st)
            drawLine(tint, p(-0.32f, 0f), p(0.32f, 0f), s * 0.08f)
            drawCircle(tint, s * 0.05f, p(0.16f, -0.18f))
            drawCircle(tint, s * 0.05f, p(0.16f, 0.18f))
        }
        Icon.Calendar -> {
            drawRoundRect(tint, Offset(c.x - s * 0.36f, c.y - s * 0.28f), Size(s * 0.72f, s * 0.64f), androidx.compose.ui.geometry.CornerRadius(s * 0.08f), style = st)
            drawLine(tint, p(-0.36f, -0.08f), p(0.36f, -0.08f), s * 0.08f)
            drawLine(tint, p(-0.16f, -0.4f), p(-0.16f, -0.22f), s * 0.1f, StrokeCap.Round)
            drawLine(tint, p(0.16f, -0.4f), p(0.16f, -0.22f), s * 0.1f, StrokeCap.Round)
        }
        Icon.Check -> drawPath(poly(-0.28f, 0f, -0.08f, 0.22f, 0.3f, -0.22f), tint, style = st)
    }
}
