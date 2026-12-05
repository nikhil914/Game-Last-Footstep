package com.lastfootstep.ui.food

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.DrawStyle
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// Food art, drawn in code: flat colours, one highlight, a dark outline so each food reads by silhouette.
// Coordinates are in item units: the item spans -0.5..0.5 on both axes, y grows downward.

internal val FoodInk = Color(0xFF3A2A22)

internal sealed interface Sh
internal class C(val x: Float, val y: Float, val r: Float) : Sh
internal class O(val x: Float, val y: Float, val w: Float, val h: Float) : Sh
// Not named R: Android strips classes called R from libraries as resource classes, which crashed v0.4.0.
internal class RR(val x: Float, val y: Float, val w: Float, val h: Float, val r: Float = 0.06f) : Sh
internal class P(vararg val xy: Float) : Sh

/** Upper (or lower) half of an ellipse as a polygon. */
internal fun dome(x: Float, y: Float, rx: Float, ry: Float, upper: Boolean = true, n: Int = 18): P {
    val pts = FloatArray((n + 1) * 2)
    for (i in 0..n) {
        val a = PI + PI * i / n
        pts[i * 2] = x + (cos(a) * rx).toFloat()
        pts[i * 2 + 1] = y + (sin(a) * ry).toFloat() * (if (upper) 1f else -1f)
    }
    return P(*pts)
}

internal class Pen(private val ds: DrawScope, private val cx: Float, private val cy: Float, private val s: Float, val bg: Color, private val ink: Color) {
    private val ow = s * 0.045f

    private fun X(x: Float) = cx + x * s
    private fun Y(y: Float) = cy + y * s

    private fun path(p: P, close: Boolean = true) = Path().apply {
        moveTo(X(p.xy[0]), Y(p.xy[1]))
        var i = 2
        while (i < p.xy.size) {
            lineTo(X(p.xy[i]), Y(p.xy[i + 1]))
            i += 2
        }
        if (close) close()
    }

    private fun draw(sh: Sh, color: Color, style: DrawStyle) {
        when (sh) {
            is C -> ds.drawCircle(color, sh.r * s, Offset(X(sh.x), Y(sh.y)), style = style)
            is O -> ds.drawOval(color, Offset(X(sh.x - sh.w / 2), Y(sh.y - sh.h / 2)), Size(sh.w * s, sh.h * s), style = style)
            is RR -> ds.drawRoundRect(
                color, Offset(X(sh.x - sh.w / 2), Y(sh.y - sh.h / 2)), Size(sh.w * s, sh.h * s),
                CornerRadius(sh.r * s), style = style,
            )
            is P -> ds.drawPath(path(sh), color, style = style)
        }
    }

    /** Filled shapes sharing one outline (the outline of their union). */
    fun part(color: Color, vararg shapes: Sh) {
        val st = Stroke(ow * 2, cap = StrokeCap.Round, join = StrokeJoin.Round)
        shapes.forEach { draw(it, ink, st) }
        shapes.forEach { draw(it, color, Fill) }
    }

    /** Filled shapes without outline (details). */
    fun fill(color: Color, vararg shapes: Sh) = shapes.forEach { draw(it, color, Fill) }

    /** A polyline of width [w] (item units), optionally outlined. */
    fun line(color: Color, w: Float, vararg xy: Float, outline: Boolean = true) {
        val p = path(P(*xy), close = false)
        if (outline) ds.drawPath(p, ink, style = Stroke(w * s + ow * 2, cap = StrokeCap.Round, join = StrokeJoin.Round))
        ds.drawPath(p, color, style = Stroke(w * s, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }

    fun ring(color: Color, x: Float, y: Float, r: Float, w: Float, outline: Boolean = true) {
        if (outline) ds.drawCircle(ink, r * s, Offset(X(x), Y(y)), style = Stroke(w * s + ow * 2))
        ds.drawCircle(color, r * s, Offset(X(x), Y(y)), style = Stroke(w * s))
    }

    fun dots(color: Color, r: Float, vararg xy: Float) {
        var i = 0
        while (i < xy.size) {
            ds.drawCircle(color, r * s, Offset(X(xy[i]), Y(xy[i + 1])))
            i += 2
        }
    }

    fun shine(x: Float, y: Float, w: Float, h: Float) = fill(Color.White.copy(alpha = 0.5f), O(x, y, w, h))

    fun leaf(x: Float, y: Float, w: Float = 0.22f, h: Float = 0.11f, color: Color = LEAF) = part(color, O(x, y, w, h))
}

private fun c(v: Long) = Color(v)

private val LEAF = c(0xFF4CAF50)
private val LEAF_D = c(0xFF2E7D32)
private val STEM = c(0xFF7A4A2A)
private val CREAM = c(0xFFFFF4DC)
private val WHITE = c(0xFFFFFFFF)
private val RED = c(0xFFE8443A)
private val CHOC = c(0xFF5A2E17)

/** Draws [food] centred at [center], [size] px across. [bg] is the plate colour (for holes). */
fun DrawScope.drawFood(food: Food, center: Offset, size: Float, bg: Color = Color(0xFFFFFBF3), ink: Color = FoodInk) {
    with(Pen(this, center.x, center.y, size, bg, ink)) { art(food) }
}

private fun Pen.art(food: Food) {
    when (food) {
        Food.Apple -> {
            line(STEM, 0.06f, 0f, -0.26f, 0.04f, -0.44f)
            part(food.crumb, O(0f, 0.07f, 0.8f, 0.7f), C(-0.17f, -0.1f, 0.25f), C(0.17f, -0.1f, 0.25f))
            part(LEAF, P(0.04f, -0.36f, 0.2f, -0.47f, 0.36f, -0.42f, 0.2f, -0.32f))
            shine(-0.2f, -0.04f, 0.12f, 0.22f)
        }
        Food.Pear -> {
            line(STEM, 0.06f, 0f, -0.3f, 0.03f, -0.46f)
            part(food.crumb, C(0f, 0.16f, 0.31f), C(0f, -0.14f, 0.19f))
            leaf(0.15f, -0.4f)
            shine(-0.13f, 0.06f, 0.1f, 0.2f)
        }
        Food.Cherry -> {
            line(c(0xFF5C8A2E), 0.045f, -0.18f, 0.08f, -0.02f, -0.38f, 0.2f, 0.02f)
            leaf(0.1f, -0.38f)
            part(food.crumb, C(-0.18f, 0.2f, 0.2f))
            part(food.crumb, C(0.2f, 0.14f, 0.2f))
            shine(-0.24f, 0.14f, 0.07f, 0.1f)
            shine(0.14f, 0.08f, 0.07f, 0.1f)
        }
        Food.Strawberry -> {
            part(food.crumb, O(0f, -0.06f, 0.76f, 0.42f), P(-0.37f, -0.06f, 0.37f, -0.06f, 0.14f, 0.34f, 0f, 0.42f, -0.14f, 0.34f))
            dots(c(0xFFFFE08A), 0.025f, -0.18f, -0.02f, 0f, 0.02f, 0.18f, -0.02f, -0.1f, 0.14f, 0.1f, 0.14f, 0f, 0.28f, -0.24f, -0.12f, 0.24f, -0.12f)
            part(LEAF, P(-0.3f, -0.22f, -0.1f, -0.18f, 0f, -0.32f, 0.1f, -0.18f, 0.3f, -0.22f, 0.12f, -0.1f, 0f, -0.14f, -0.12f, -0.1f))
        }
        Food.Orange -> {
            part(food.crumb, C(0f, 0.04f, 0.37f))
            dots(c(0xFFE07F0A), 0.018f, -0.14f, 0.12f, 0.1f, 0.2f, 0.18f, -0.04f, -0.04f, -0.08f, -0.2f, -0.06f, 0.04f, 0.3f)
            leaf(0.12f, -0.36f)
            fill(LEAF_D, C(0f, -0.31f, 0.035f))
            shine(-0.18f, -0.08f, 0.12f, 0.18f)
        }
        Food.Banana -> {
            part(
                food.crumb,
                P(-0.42f, -0.14f, -0.3f, 0.12f, -0.08f, 0.27f, 0.2f, 0.26f, 0.4f, 0.1f, 0.45f, -0.04f, 0.32f, 0.02f, 0.12f, 0.12f, -0.1f, 0.12f, -0.27f, 0.02f, -0.36f, -0.16f),
            )
            line(STEM, 0.06f, -0.4f, -0.15f, -0.44f, -0.26f)
            fill(STEM, C(0.43f, -0.04f, 0.03f))
            line(c(0xFFE0B020), 0.025f, -0.26f, 0.08f, -0.06f, 0.2f, 0.18f, 0.19f, outline = false)
        }
        Food.Grapes -> {
            line(STEM, 0.05f, 0f, -0.28f, 0.04f, -0.44f)
            leaf(0.16f, -0.38f)
            val g = food.crumb
            part(g, C(-0.18f, -0.14f, 0.13f)); part(g, C(0.0f, -0.16f, 0.13f)); part(g, C(0.18f, -0.14f, 0.13f))
            part(g, C(-0.1f, 0.06f, 0.13f)); part(g, C(0.1f, 0.06f, 0.13f))
            part(g, C(0f, 0.26f, 0.13f))
            shine(-0.21f, -0.18f, 0.05f, 0.07f); shine(-0.13f, 0.02f, 0.05f, 0.07f)
        }
        Food.Peach -> {
            part(food.crumb, C(0f, 0.05f, 0.37f))
            line(c(0xFFE58A55), 0.03f, 0f, -0.28f, 0.07f, 0.02f, 0.0f, 0.34f, outline = false)
            leaf(0.14f, -0.36f)
            shine(-0.18f, -0.06f, 0.12f, 0.18f)
        }
        Food.Lemon -> {
            part(food.crumb, O(0f, 0f, 0.78f, 0.56f), C(-0.38f, 0f, 0.07f), C(0.38f, 0f, 0.07f))
            shine(-0.12f, -0.1f, 0.24f, 0.1f)
        }
        Food.Croissant -> {
            val g = food.crumb
            part(g, O(-0.36f, 0.14f, 0.2f, 0.22f)); part(g, O(0.36f, 0.14f, 0.2f, 0.22f))
            part(g, O(-0.22f, 0.06f, 0.3f, 0.36f)); part(g, O(0.22f, 0.06f, 0.3f, 0.36f))
            part(g, O(0f, 0.02f, 0.36f, 0.48f))
            shine(-0.05f, -0.08f, 0.12f, 0.08f)
        }
        Food.Cookie -> {
            part(food.crumb, C(0f, 0f, 0.38f))
            dots(CHOC, 0.05f, -0.15f, -0.12f, 0.14f, -0.16f, 0.02f, 0.06f, -0.18f, 0.16f, 0.18f, 0.14f)
        }
        Food.Donut -> {
            part(c(0xFFE0A35A), C(0f, 0f, 0.4f))
            fill(food.crumb, C(0f, -0.01f, 0.32f))
            part(bg, C(0f, 0f, 0.1f))
            line(c(0xFF4FC3F7), 0.03f, -0.2f, -0.16f, -0.14f, -0.2f, outline = false)
            line(c(0xFFFFEB3B), 0.03f, 0.16f, -0.2f, 0.22f, -0.14f, outline = false)
            line(WHITE, 0.03f, 0.2f, 0.12f, 0.14f, 0.18f, outline = false)
            line(c(0xFF66BB6A), 0.03f, -0.22f, 0.1f, -0.16f, 0.16f, outline = false)
        }
        Food.Cupcake -> {
            part(c(0xFF64B5F6), P(-0.28f, 0.04f, 0.28f, 0.04f, 0.2f, 0.42f, -0.2f, 0.42f))
            line(c(0xFF3F8FD6), 0.025f, -0.1f, 0.06f, -0.07f, 0.4f, outline = false)
            line(c(0xFF3F8FD6), 0.025f, 0.1f, 0.06f, 0.07f, 0.4f, outline = false)
            part(food.crumb, O(0f, 0f, 0.68f, 0.26f), O(0f, -0.14f, 0.5f, 0.24f), O(0f, -0.27f, 0.28f, 0.16f))
            part(RED, C(0f, -0.38f, 0.07f))
        }
        Food.Pretzel -> {
            ring(food.crumb, -0.15f, -0.05f, 0.17f, 0.1f)
            ring(food.crumb, 0.15f, -0.05f, 0.17f, 0.1f)
            line(food.crumb, 0.1f, -0.3f, 0.3f, 0.02f, 0.04f, 0.3f, 0.3f)
            dots(WHITE, 0.022f, -0.26f, -0.14f, -0.06f, -0.2f, 0.12f, -0.22f, 0.28f, -0.1f, -0.18f, 0.26f, 0.2f, 0.24f)
        }
        Food.Bread -> {
            part(food.crumb, RR(0f, 0.1f, 0.82f, 0.44f, 0.1f), O(0f, -0.06f, 0.82f, 0.5f))
            line(c(0xFFF2C68A), 0.04f, -0.24f, -0.16f, -0.14f, 0.02f, outline = false)
            line(c(0xFFF2C68A), 0.04f, -0.02f, -0.18f, 0.08f, 0.0f, outline = false)
            line(c(0xFFF2C68A), 0.04f, 0.2f, -0.16f, 0.28f, -0.02f, outline = false)
        }
        Food.Muffin -> {
            part(c(0xFFF3E0C0), P(-0.3f, 0.06f, 0.3f, 0.06f, 0.22f, 0.42f, -0.22f, 0.42f))
            part(c(0xFFC98A4A), O(0f, -0.06f, 0.8f, 0.48f))
            dots(food.crumb, 0.05f, -0.2f, -0.1f, 0.06f, -0.16f, 0.22f, -0.02f, -0.04f, 0.02f, -0.24f, 0.06f)
        }
        Food.Carrot -> {
            part(LEAF, O(-0.1f, -0.36f, 0.12f, 0.24f)); part(LEAF, O(0.1f, -0.36f, 0.12f, 0.24f)); part(LEAF, O(0f, -0.4f, 0.12f, 0.26f))
            part(food.crumb, P(-0.18f, -0.24f, 0.18f, -0.24f, 0.03f, 0.46f, -0.03f, 0.46f), O(0f, -0.24f, 0.36f, 0.1f))
            line(c(0xFFD96A0A), 0.025f, -0.1f, -0.06f, 0.0f, -0.06f, outline = false)
            line(c(0xFFD96A0A), 0.025f, 0.0f, 0.12f, 0.08f, 0.12f, outline = false)
        }
        Food.Broccoli -> {
            part(c(0xFFA5D66B), P(-0.1f, 0f, 0.1f, 0f, 0.14f, 0.42f, -0.14f, 0.42f))
            part(food.crumb, C(-0.2f, -0.06f, 0.17f), C(0.2f, -0.06f, 0.17f), C(0f, -0.2f, 0.2f), C(-0.06f, 0.04f, 0.16f), C(0.08f, 0.04f, 0.16f))
            dots(LEAF_D, 0.03f, -0.22f, -0.08f, 0.2f, -0.1f, 0f, -0.24f, 0.04f, 0.04f, -0.1f, 0.02f)
        }
        Food.Tomato -> {
            part(food.crumb, O(0f, 0.06f, 0.82f, 0.7f))
            part(LEAF, P(0f, -0.36f, 0.07f, -0.26f, 0.22f, -0.28f, 0.1f, -0.2f, 0.14f, -0.1f, 0f, -0.16f, -0.14f, -0.1f, -0.1f, -0.2f, -0.22f, -0.28f, -0.07f, -0.26f))
            shine(-0.2f, 0.0f, 0.12f, 0.18f)
        }
        Food.Corn -> {
            part(food.crumb, O(0f, -0.04f, 0.36f, 0.82f))
            for (row in 0..5) {
                val y = -0.3f + row * 0.11f
                dots(c(0xFFE0A800), 0.022f, -0.07f, y, 0.0f, y + 0.05f, 0.07f, y)
            }
            part(LEAF, P(-0.04f, 0.46f, -0.3f, 0.12f, -0.22f, -0.12f, -0.02f, 0.18f))
            part(LEAF, P(0.04f, 0.46f, 0.3f, 0.12f, 0.22f, -0.12f, 0.02f, 0.18f))
        }
        Food.PeaPod -> {
            part(c(0xFF5FA83A), P(-0.46f, 0.12f, -0.22f, -0.12f, 0.2f, -0.18f, 0.46f, -0.06f, 0.22f, 0.16f, -0.2f, 0.22f))
            part(food.crumb, C(-0.2f, 0.02f, 0.1f)); part(food.crumb, C(0f, -0.01f, 0.1f)); part(food.crumb, C(0.2f, -0.04f, 0.1f))
            line(STEM, 0.04f, 0.44f, -0.06f, 0.48f, -0.18f)
        }
        Food.Mushroom -> {
            part(CREAM, RR(0f, 0.2f, 0.28f, 0.38f, 0.1f))
            part(food.crumb, dome(0f, 0.04f, 0.44f, 0.4f))
            dots(WHITE, 0.055f, -0.2f, -0.08f, 0.06f, -0.2f, 0.24f, -0.04f)
            dots(WHITE, 0.035f, -0.04f, -0.02f, -0.3f, 0.0f)
        }
        Food.Eggplant -> {
            part(food.crumb, C(0.08f, 0.12f, 0.29f), C(-0.12f, -0.12f, 0.19f), O(-0.02f, 0f, 0.3f, 0.4f))
            part(LEAF, P(-0.34f, -0.3f, -0.16f, -0.32f, -0.06f, -0.2f, -0.12f, -0.12f, -0.24f, -0.18f))
            line(LEAF_D, 0.05f, -0.28f, -0.3f, -0.36f, -0.42f)
            shine(0.0f, 0.08f, 0.1f, 0.2f)
        }
        Food.Pepper -> {
            part(food.crumb, C(-0.16f, 0.06f, 0.24f), C(0.16f, 0.06f, 0.24f), O(0f, 0.14f, 0.46f, 0.6f))
            part(LEAF_D, RR(0f, -0.24f, 0.09f, 0.16f, 0.03f))
            shine(-0.2f, 0.02f, 0.08f, 0.2f)
        }
        Food.Candy -> {
            part(c(0xFFFFB3D1), P(-0.46f, -0.18f, -0.2f, 0f, -0.46f, 0.18f))
            part(c(0xFFFFB3D1), P(0.46f, -0.18f, 0.2f, 0f, 0.46f, 0.18f))
            part(food.crumb, O(0f, 0f, 0.5f, 0.4f))
            line(WHITE, 0.04f, -0.12f, -0.14f, -0.02f, 0.16f, outline = false)
            line(WHITE, 0.04f, 0.06f, -0.16f, 0.14f, 0.12f, outline = false)
        }
        Food.Lollipop -> {
            line(WHITE, 0.07f, 0f, 0.1f, 0f, 0.47f)
            part(food.crumb, C(0f, -0.1f, 0.31f))
            ring(WHITE, 0f, -0.1f, 0.2f, 0.05f, outline = false)
            ring(WHITE, 0f, -0.1f, 0.09f, 0.05f, outline = false)
        }
        Food.IceCream -> {
            part(c(0xFFE8B66A), P(-0.22f, -0.04f, 0.22f, -0.04f, 0f, 0.47f))
            line(c(0xFFC48A3C), 0.022f, -0.14f, 0.0f, 0.06f, 0.3f, outline = false)
            line(c(0xFFC48A3C), 0.022f, 0.14f, 0.0f, -0.06f, 0.3f, outline = false)
            part(food.crumb, C(0f, -0.18f, 0.26f), O(0f, -0.04f, 0.56f, 0.16f))
            part(RED, C(0.04f, -0.42f, 0.06f))
        }
        Food.Chocolate -> {
            part(food.crumb, RR(0f, 0.04f, 0.56f, 0.82f, 0.06f))
            for (r in 0..2) for (k in 0..1) fill(c(0xFF8A5131), RR(-0.13f + k * 0.26f, -0.22f + r * 0.26f, 0.2f, 0.2f, 0.03f))
            part(c(0xFFCFD6DE), P(0.28f, 0.12f, 0.28f, 0.45f, -0.28f, 0.45f, -0.28f, 0.22f))
        }
        Food.Macaron -> {
            part(food.crumb, O(0f, 0.14f, 0.72f, 0.3f))
            part(CREAM, RR(0f, 0f, 0.66f, 0.12f, 0.05f))
            part(food.crumb, O(0f, -0.13f, 0.72f, 0.3f))
            shine(-0.12f, -0.18f, 0.2f, 0.07f)
        }
        Food.Pizza -> {
            part(food.crumb, P(-0.36f, -0.26f, 0.36f, -0.26f, 0f, 0.46f))
            part(c(0xFFD38B3C), RR(0f, -0.3f, 0.82f, 0.15f, 0.07f))
            part(c(0xFFD84A3A), C(-0.1f, -0.08f, 0.07f)); part(c(0xFFD84A3A), C(0.12f, -0.12f, 0.06f)); part(c(0xFFD84A3A), C(0.01f, 0.14f, 0.06f))
        }
        Food.Burger -> {
            part(c(0xFFE8A955), RR(0f, 0.3f, 0.76f, 0.14f, 0.07f))
            part(food.crumb, RR(0f, 0.17f, 0.82f, 0.14f, 0.07f))
            part(c(0xFF7CC44A), RR(0f, 0.06f, 0.86f, 0.08f, 0.04f))
            part(c(0xFFE8A955), dome(0f, 0.02f, 0.4f, 0.36f))
            dots(CREAM, 0.022f, -0.14f, -0.16f, 0.04f, -0.22f, 0.18f, -0.12f, -0.02f, -0.08f)
        }
        Food.Taco -> {
            // folded shell seen from the side: lettuce frills, tomato and cheese peeking out of the fold
            part(c(0xFF6DBE45), P(-0.36f, 0.02f, -0.3f, -0.14f, -0.2f, -0.04f, -0.12f, -0.2f, -0.02f, -0.08f, 0.08f, -0.22f, 0.16f, -0.08f, 0.28f, -0.18f, 0.36f, 0.02f))
            part(RED, C(-0.14f, -0.04f, 0.06f)); part(RED, C(0.1f, -0.06f, 0.06f))
            line(c(0xFFFFD84A), 0.035f, -0.04f, -0.06f, 0.02f, -0.16f, outline = false)
            line(c(0xFFFFD84A), 0.035f, 0.2f, -0.04f, 0.24f, -0.12f, outline = false)
            part(food.crumb, dome(0f, 0.0f, 0.46f, 0.42f, upper = false))
            line(c(0xFFE0A93A), 0.03f, -0.34f, 0.04f, -0.2f, 0.2f, 0f, 0.27f, 0.2f, 0.2f, 0.34f, 0.04f, outline = false)
            dots(c(0xFFC98A1A), 0.025f, -0.26f, 0.16f, -0.04f, 0.3f, 0.2f, 0.22f, 0.32f, 0.08f, -0.36f, 0.04f)
        }
        Food.HotDog -> {
            part(c(0xFFE8B06A), O(0f, 0.06f, 0.86f, 0.38f))
            part(food.crumb, O(0f, 0f, 0.94f, 0.2f))
            line(c(0xFFFFD23F), 0.035f, -0.32f, 0f, -0.2f, -0.04f, -0.08f, 0.03f, 0.04f, -0.04f, 0.16f, 0.03f, 0.3f, -0.02f, outline = false)
        }
        Food.Dumpling -> {
            part(food.crumb, dome(0f, 0.22f, 0.42f, 0.5f))
            line(c(0xFFD8C6A3), 0.025f, -0.18f, -0.18f, -0.1f, 0.0f, outline = false)
            line(c(0xFFD8C6A3), 0.025f, 0f, -0.26f, 0f, -0.02f, outline = false)
            line(c(0xFFD8C6A3), 0.025f, 0.18f, -0.18f, 0.1f, 0.0f, outline = false)
            fill(c(0x33000000), RR(0f, 0.2f, 0.84f, 0.04f, 0.02f))
        }
        Food.Onigiri -> {
            part(food.crumb, P(0f, -0.38f, 0.39f, 0.3f, -0.39f, 0.3f))
            part(c(0xFF1E3B2F), RR(0f, 0.2f, 0.3f, 0.22f, 0.03f))
        }
        Food.Sushi -> {
            part(c(0xFF1E3B2F), C(0f, 0f, 0.39f))
            fill(WHITE, C(0f, 0f, 0.3f))
            part(food.crumb, C(-0.04f, 0f, 0.12f))
            part(c(0xFF7CC44A), C(0.12f, 0.08f, 0.05f))
        }
        Food.FriedEgg -> {
            part(WHITE, C(-0.08f, 0.04f, 0.3f), C(0.14f, -0.08f, 0.24f), C(0.12f, 0.16f, 0.2f))
            part(food.crumb, C(0.02f, 0.02f, 0.14f))
            shine(-0.02f, -0.03f, 0.06f, 0.05f)
        }
        Food.Cheese -> {
            part(food.crumb, P(-0.42f, 0.28f, 0.42f, 0.28f, 0.42f, -0.16f, -0.42f, 0.06f))
            fill(c(0xFFE0A800), C(0.12f, 0.08f, 0.08f), C(-0.16f, 0.16f, 0.06f), C(0.3f, 0.18f, 0.05f), C(0.26f, -0.04f, 0.04f))
        }
        Food.Pancakes -> {
            part(food.crumb, O(0f, 0.26f, 0.82f, 0.22f))
            part(food.crumb, O(0f, 0.12f, 0.8f, 0.22f))
            part(food.crumb, O(0f, -0.02f, 0.78f, 0.22f))
            part(c(0xFF9A5A1E), O(0f, -0.05f, 0.56f, 0.13f), RR(-0.18f, 0.06f, 0.06f, 0.16f, 0.03f))
            part(c(0xFFFFE57A), RR(0f, -0.12f, 0.16f, 0.1f, 0.02f))
        }
        Food.Watermelon -> {
            part(c(0xFF3E9E3E), dome(0f, -0.14f, 0.46f, 0.5f, upper = false))
            fill(c(0xFFB9E3A0), dome(0f, -0.14f, 0.4f, 0.44f, upper = false))
            fill(food.crumb, dome(0f, -0.14f, 0.36f, 0.4f, upper = false))
            dots(FoodInk, 0.025f, -0.16f, 0.0f, 0.0f, 0.06f, 0.16f, 0.0f, -0.06f, 0.16f, 0.08f, 0.16f)
        }
        Food.Pineapple -> {
            part(LEAF, P(-0.18f, -0.16f, -0.16f, -0.46f, -0.04f, -0.28f, 0f, -0.48f, 0.06f, -0.28f, 0.16f, -0.46f, 0.18f, -0.16f))
            part(food.crumb, O(0f, 0.12f, 0.56f, 0.68f))
            line(c(0xFFC98A1A), 0.02f, -0.2f, -0.06f, 0.16f, 0.36f, outline = false)
            line(c(0xFFC98A1A), 0.02f, 0.2f, -0.06f, -0.16f, 0.36f, outline = false)
            line(c(0xFFC98A1A), 0.02f, -0.26f, 0.16f, -0.04f, 0.42f, outline = false)
            line(c(0xFFC98A1A), 0.02f, 0.26f, 0.16f, 0.04f, 0.42f, outline = false)
        }
        Food.Avocado -> {
            part(c(0xFF3F6E2A), C(0f, 0.12f, 0.32f), C(0f, -0.16f, 0.22f))
            fill(c(0xFFD8EAA0), C(0f, 0.12f, 0.26f), C(0f, -0.15f, 0.16f))
            part(c(0xFF8A5532), C(0f, 0.12f, 0.13f))
        }
        Food.Coconut -> {
            part(food.crumb, C(0f, 0f, 0.38f))
            line(c(0xFF5C3B22), 0.02f, -0.24f, 0.2f, -0.1f, 0.3f, outline = false)
            line(c(0xFF5C3B22), 0.02f, 0.26f, 0.16f, 0.14f, 0.3f, outline = false)
            line(c(0xFF5C3B22), 0.02f, 0.3f, -0.1f, 0.22f, -0.24f, outline = false)
            dots(c(0xFF3A2214), 0.045f, -0.08f, -0.14f, 0.08f, -0.14f, 0f, 0.0f)
        }
        Food.Kiwi -> {
            part(c(0xFF8A6239), C(0f, 0f, 0.38f))
            fill(food.crumb, C(0f, 0f, 0.32f))
            fill(c(0xFFF3F7D8), C(0f, 0f, 0.1f))
            for (k in 0 until 10) {
                val a = 2 * PI * k / 10
                dots(FoodInk, 0.02f, (cos(a) * 0.18).toFloat(), (sin(a) * 0.18).toFloat())
            }
        }
        Food.Pumpkin -> {
            part(food.crumb, O(-0.2f, 0.06f, 0.38f, 0.62f), O(0.2f, 0.06f, 0.38f, 0.62f))
            part(food.crumb, O(0f, 0.06f, 0.42f, 0.66f))
            part(c(0xFF6E8A2E), RR(0f, -0.3f, 0.1f, 0.14f, 0.03f))
            shine(-0.06f, -0.06f, 0.07f, 0.2f)
        }
        Food.Honey -> {
            part(c(0xFFE09A2A), O(0f, 0.12f, 0.76f, 0.66f))
            part(c(0xFFC98A4A), RR(0f, -0.21f, 0.56f, 0.12f, 0.05f))
            part(food.crumb, P(-0.24f, -0.16f, 0.24f, -0.16f, 0.24f, -0.06f, 0.1f, -0.06f, 0.08f, 0.06f, 0.02f, -0.06f, -0.24f, -0.06f))
            fill(c(0xFFFFE6A0), RR(0f, 0.16f, 0.34f, 0.2f, 0.04f))
        }
        Food.Popcorn -> {
            part(food.crumb, C(-0.2f, -0.2f, 0.13f), C(0f, -0.3f, 0.14f), C(0.2f, -0.2f, 0.13f), C(-0.08f, -0.14f, 0.12f), C(0.1f, -0.14f, 0.12f))
            part(WHITE, P(-0.32f, -0.12f, 0.32f, -0.12f, 0.22f, 0.46f, -0.22f, 0.46f))
            fill(RED, P(-0.2f, -0.12f, -0.08f, -0.12f, -0.06f, 0.46f, -0.14f, 0.46f))
            fill(RED, P(0.08f, -0.12f, 0.2f, -0.12f, 0.14f, 0.46f, 0.06f, 0.46f))
        }
        Food.Waffle -> {
            part(food.crumb, RR(0f, 0f, 0.78f, 0.78f, 0.14f))
            for (k in 0..2) {
                val v = -0.18f + k * 0.18f
                line(c(0xFFB9772A), 0.035f, v, -0.34f, v, 0.34f, outline = false)
                line(c(0xFFB9772A), 0.035f, -0.34f, v, 0.34f, v, outline = false)
            }
            part(c(0xFFFFE57A), RR(0.04f, -0.04f, 0.16f, 0.12f, 0.03f))
        }
        Food.Pie -> {
            part(c(0xFFE8B66A), P(-0.38f, -0.26f, 0.38f, -0.26f, 0f, 0.46f))
            fill(food.crumb, P(-0.26f, -0.18f, 0.26f, -0.18f, 0f, 0.3f))
            line(c(0xFFE8B66A), 0.04f, -0.16f, -0.2f, 0.06f, 0.2f, outline = false)
            line(c(0xFFE8B66A), 0.04f, 0.16f, -0.2f, -0.06f, 0.2f, outline = false)
            part(c(0xFFD39A4A), RR(0f, -0.3f, 0.84f, 0.14f, 0.07f))
        }
        Food.Cake -> {
            line(c(0xFF64B5F6), 0.05f, 0f, -0.18f, 0f, -0.36f)
            part(c(0xFFFFC233), O(0f, -0.43f, 0.07f, 0.1f))
            part(c(0xFFF3D9A8), RR(0f, 0.12f, 0.76f, 0.5f, 0.05f))
            fill(food.crumb, RR(0f, 0.12f, 0.76f, 0.07f, 0.0f))
            part(food.crumb, RR(0f, -0.14f, 0.8f, 0.1f, 0.05f), C(-0.24f, -0.08f, 0.05f), C(0.08f, -0.08f, 0.05f))
        }
        Food.ApplePie -> {
            part(c(0xFFD39A4A), C(0f, 0f, 0.42f))
            fill(c(0xFFE8B66A), C(0f, 0f, 0.34f))
            for (k in -1..1) {
                line(c(0xFFC4843A), 0.05f, k * 0.15f, -0.3f, k * 0.15f, 0.3f, outline = false)
                line(c(0xFFC4843A), 0.05f, -0.3f, k * 0.15f, 0.3f, k * 0.15f, outline = false)
            }
        }
        Food.CreamPuff -> {
            part(food.crumb, C(-0.16f, 0.08f, 0.24f), C(0.16f, 0.08f, 0.24f), C(0f, -0.08f, 0.26f))
            part(CREAM, RR(0f, 0.08f, 0.72f, 0.1f, 0.05f))
            fill(WHITE.copy(alpha = 0.8f), C(-0.1f, -0.18f, 0.04f), C(0.08f, -0.22f, 0.03f), C(0.16f, -0.08f, 0.03f))
        }
        Food.CarrotCake -> {
            part(c(0xFFD98A3C), RR(0f, 0.12f, 0.78f, 0.5f, 0.05f))
            fill(CREAM, RR(0f, 0.12f, 0.78f, 0.07f, 0f))
            part(CREAM, RR(0f, -0.15f, 0.82f, 0.1f, 0.05f))
            part(c(0xFFFF8A1F), P(-0.06f, -0.22f, 0.06f, -0.22f, 0f, -0.04f))
            leaf(0f, -0.28f, 0.12f, 0.08f)
        }
        Food.Sundae -> {
            part(c(0xFFE0F2F7), P(-0.32f, -0.02f, 0.32f, -0.02f, 0.12f, 0.24f, -0.12f, 0.24f))
            part(c(0xFFE0F2F7), RR(0f, 0.34f, 0.08f, 0.2f, 0.02f), RR(0f, 0.44f, 0.34f, 0.06f, 0.03f))
            part(food.crumb, C(-0.12f, -0.12f, 0.15f), C(0.12f, -0.12f, 0.15f), C(0f, -0.24f, 0.15f))
            part(RED, C(0f, -0.42f, 0.06f))
        }
        Food.Churro -> {
            line(food.crumb, 0.16f, -0.36f, 0.32f, 0.34f, -0.34f)
            line(c(0xFF9A5A1E), 0.025f, -0.3f, 0.32f, 0.36f, -0.3f, outline = false)
            line(c(0xFF9A5A1E), 0.025f, -0.36f, 0.26f, 0.3f, -0.36f, outline = false)
            dots(WHITE, 0.02f, -0.2f, 0.14f, 0f, -0.02f, 0.16f, -0.18f)
        }
        Food.BirthdayCake -> {
            part(c(0xFFF6C1D9), RR(0f, 0.2f, 0.84f, 0.36f, 0.06f))
            part(c(0xFFFFF0F5), RR(0f, -0.08f, 0.6f, 0.26f, 0.06f))
            for (k in -1..1) {
                line(c(0xFF64B5F6), 0.04f, k * 0.18f, -0.22f, k * 0.18f, -0.36f)
                part(c(0xFFFFC233), O(k * 0.18f, -0.42f, 0.06f, 0.09f))
            }
            dots(c(0xFFE0457B), 0.03f, -0.3f, 0.2f, -0.1f, 0.24f, 0.1f, 0.2f, 0.3f, 0.24f)
        }
    }
}

/** Plate under every food. */
fun DrawScope.drawPlate(center: Offset, cell: Float, rim: Color, face: Color, alpha: Float = 1f) {
    val r = cell * 0.44f
    drawCircle(Color.Black.copy(alpha = 0.16f * alpha), r, center + Offset(0f, cell * 0.04f))
    drawCircle(rim.copy(alpha = alpha), r, center)
    drawCircle(face.copy(alpha = alpha), r * 0.8f, center)
    drawCircle(Color.White.copy(alpha = 0.35f * alpha), r * 0.8f, center, style = Stroke(r * 0.06f))
}

/**
 * Covered dessert dish on the exit. [lift] 0..1 raises and tilts the lid (ready / wiggle);
 * [open] 0..1 swings it away to reveal [dessert].
 */
fun DrawScope.drawCloche(center: Offset, cell: Float, lift: Float, open: Float, dessert: Food, ink: Color = FoodInk) {
    val gold = Color(0xFFF2B632)
    val goldDark = Color(0xFFC58A12)
    val r = cell * 0.44f
    drawCircle(Color.Black.copy(alpha = 0.16f), r, center + Offset(0f, cell * 0.04f))
    drawCircle(goldDark, r, center)
    drawCircle(gold, r * 0.82f, center)
    if (open > 0.05f) drawFood(dessert, center, cell * 0.6f * open.coerceAtMost(1f), gold, ink)
    if (open >= 0.99f) return
    val lidAlpha = 1f - open
    val dx = open * cell * 0.5f
    val dy = -lift * cell * 0.06f - open * cell * 0.5f
    val baseY = center.y + cell * 0.12f + dy
    val cx = center.x + dx
    val rx = cell * 0.36f
    val ry = cell * 0.4f
    val dome = Path().apply {
        moveTo(cx - rx, baseY)
        for (i in 0..18) {
            val a = PI + PI * i / 18
            lineTo(cx + (cos(a) * rx).toFloat(), baseY + (sin(a) * ry).toFloat())
        }
        close()
    }
    val outline = Stroke(cell * 0.035f, join = StrokeJoin.Round)
    drawPath(dome, ink.copy(alpha = lidAlpha), style = outline)
    drawPath(dome, Color(0xFFDDE3EC).copy(alpha = lidAlpha))
    drawOval(Color.White.copy(alpha = 0.6f * lidAlpha), Offset(cx - rx * 0.6f, baseY - ry * 0.75f), Size(rx * 0.35f, ry * 0.3f))
    drawRoundRect(Color(0xFF9AA3B2).copy(alpha = lidAlpha), Offset(cx - rx * 1.05f, baseY - cell * 0.02f), Size(rx * 2.1f, cell * 0.06f), CornerRadius(cell * 0.03f))
    drawCircle(ink.copy(alpha = lidAlpha), cell * 0.065f, Offset(cx, baseY - ry - cell * 0.02f))
    drawCircle(Color(0xFFB8C0CC).copy(alpha = lidAlpha), cell * 0.045f, Offset(cx, baseY - ry - cell * 0.02f))
    // star emblem, so the exit reads by shape, not colour
    val sr = cell * 0.07f
    val sc = Offset(cx, baseY - ry * 0.45f)
    val star = Path().apply {
        for (k in 0 until 10) {
            val rad = if (k % 2 == 0) sr else sr * 0.45f
            val a = -PI / 2 + PI * k / 5
            val p = Offset(sc.x + (cos(a) * rad).toFloat(), sc.y + (sin(a) * rad).toFloat())
            if (k == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y)
        }
        close()
    }
    drawPath(star, gold.copy(alpha = lidAlpha))
}
