package com.lastfootstep.ui.board

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import com.lastfootstep.game.Dir
import com.lastfootstep.game.Twist
import com.lastfootstep.ui.food.Food
import com.lastfootstep.ui.food.drawFood
import com.lastfootstep.ui.food.drawPlate
import com.lastfootstep.ui.theme.Ink

private val IceRim = Color(0xFF6FB7DA)
private val IceRimDark = Color(0xFF1F6F99)
private val IceFace = Color(0xFFDDF3FC)

internal fun DrawScope.drawIcePlate(center: Offset, cell: Float, highContrast: Boolean, alpha: Float = 1f) {
    drawPlate(center, cell, if (highContrast) IceRimDark else IceRim, IceFace, alpha)
    for (k in 0..1) {
        val o = center + Offset(cell * (-0.2f + 0.11f * k), cell * (-0.16f + 0.03f * k))
        drawLine(Color.White.copy(alpha = alpha), o + Offset(0f, cell * 0.1f), o + Offset(cell * 0.1f, 0f), cell * 0.035f, StrokeCap.Round)
    }
}

/** Second plate peeking out underneath, so two servings read at a glance. */
internal fun DrawScope.drawLowerPlate(center: Offset, cell: Float, rim: Color, face: Color, alpha: Float = 1f) {
    drawPlate(center + Offset(cell * 0.05f, cell * 0.07f), cell, rim, face, alpha)
    drawCircle(Ink.ink.copy(alpha = 0.25f * alpha), cell * 0.44f, center + Offset(cell * 0.05f, cell * 0.07f), style = Stroke(cell * 0.02f))
}

/** Arrow head on the plate's edge, pointing the only way off it. */
internal fun DrawScope.drawArrowMark(center: Offset, cell: Float, dir: Dir, alpha: Float = 1f) {
    val f = Offset(dir.dx.toFloat(), dir.dy.toFloat())
    val side = Offset(-f.y, f.x)
    val tip = center + f * (cell * 0.47f)
    val back = center + f * (cell * 0.27f)
    val head = Path().apply {
        val a = back + side * (cell * 0.2f)
        val b = back - side * (cell * 0.2f)
        moveTo(tip.x, tip.y)
        lineTo(a.x, a.y)
        lineTo(b.x, b.y)
        close()
    }
    drawPath(head, Ink.danger.copy(alpha = alpha))
    drawPath(head, Color.White.copy(alpha = alpha), style = Stroke(cell * 0.03f))
}

/** Number badge on a course plate. The next one to eat is bright, later ones are grey. */
internal fun DrawScope.drawCourse(center: Offset, cell: Float, number: Int, next: Boolean, text: TextMeasurer, alpha: Float = 1f) {
    val c = center + Offset(cell * 0.24f, -cell * 0.24f)
    val r = cell * 0.17f
    drawCircle(Color.White.copy(alpha = alpha), r * 1.15f, c)
    drawCircle((if (next) Ink.coralDark else Ink.muted).copy(alpha = alpha), r, c)
    val label = text.measure(number.toString(), TextStyle(color = Color.White, fontSize = (r * 1.45f).toSp(), fontWeight = FontWeight.ExtraBold))
    drawText(label, topLeft = c - Offset(label.size.width / 2f, label.size.height / 2f), alpha = alpha)
}

/** A sample of a special plate for the help card. */
@Composable
internal fun TwistBadge(twist: Twist, size: Dp) {
    val text = rememberTextMeasurer()
    Canvas(Modifier.size(size)) {
        val cell = this.size.minDimension
        val c = Offset(this.size.width / 2, this.size.height / 2)
        when (twist) {
            Twist.Ice -> drawIcePlate(c, cell, highContrast = false)
            Twist.Double -> {
                drawLowerPlate(c, cell * 0.9f, Ink.plateRim, Ink.plate)
                drawPlate(c, cell * 0.9f, Ink.plateRim, Ink.plate)
            }
            else -> drawPlate(c, cell, Ink.plateRim, Ink.plate)
        }
        if (twist == Twist.Double) {
            drawFood(Food.Cookie, c + Offset(-cell * 0.11f, -cell * 0.05f), cell * 0.36f, Ink.plate)
            drawFood(Food.Cookie, c + Offset(cell * 0.11f, cell * 0.06f), cell * 0.36f, Ink.plate)
        } else {
            drawFood(Food.Cookie, c, cell * 0.5f, if (twist == Twist.Ice) IceFace else Ink.plate)
        }
        if (twist == Twist.OneWay) drawArrowMark(c, cell, Dir.Right)
        if (twist == Twist.Numbers) drawCourse(c, cell, 1, next = true, text = text)
    }
}
