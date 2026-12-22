package com.lastfootstep.ui.character

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.lastfootstep.game.Dir

/**
 * Nom: the player character. An original round dumpling-shaped critter with a leaf sprout,
 * stubby feet and a wide frog-like mouth that opens downward. Seen from a 3/4 top-down camera.
 */
enum class Mood { Neutral, Happy, Worried, Sad }

/** Hats unlocked with stars or a daily streak. The index is saved, so only add at the end. */
enum class Hat(val label: String, val starsNeeded: Int, val streakNeeded: Int = 0) {
    None("No hat", 0),
    Chef("Chef hat", 15),
    Party("Party hat", 40),
    Flower("Flower", 70),
    Bow("Bow", 100),
    Crown("Crown", 140),
    Beanie("Beanie", 190),
    TopHat("Top hat", 240),
    GoldenToque("Golden toque", 300),
    Leaf("Lucky leaf", 0, streakNeeded = 7),
    Candle("Candle", 0, streakNeeded = 30),
    Comet("Comet", 0, streakNeeded = 100),
    ;

    fun unlocked(stars: Int, bestStreak: Int): Boolean = stars >= starsNeeded && bestStreak >= streakNeeded

    /** Short label for a locked hat, e.g. "190★" or "7 days". */
    val price: String get() = if (streakNeeded > 0) "$streakNeeded days" else "$starsNeeded★"
}

data class NomPose(
    /** Positive squashes (wide, short), negative stretches. */
    val squash: Float = 0f,
    /** 0..1 height above the ground. */
    val hop: Float = 0f,
    val mouth: Float = 0f,
    val blink: Float = 0f,
    val lookX: Float = 0f,
    val lookY: Float = 0f,
    val facing: Dir = Dir.Down,
    /** 0..1, grows as the level is eaten. */
    val belly: Float = 0f,
    val mood: Mood = Mood.Neutral,
    /** -1..1 sideways shake (bonk). */
    val shake: Float = 0f,
    val sprout: Float = 0f,
    val hat: Hat = Hat.None,
)

private val Body = Color(0xFFFF8A65)
private val BodyLight = Color(0xFFFFB79F)
private val BodyDark = Color(0xFFD9603F)
private val NomInk = Color(0xFF2B2320)
private val Mouth = Color(0xFF5A1F1A)
private val Tongue = Color(0xFFFF6F7D)
private val Sprout = Color(0xFF4CAF50)
private val Blush = Color(0x66FF5C7A)

/** Draws Nom standing on the tile centred at [center]; [cell] is the tile size in px. */
fun DrawScope.drawNom(center: Offset, cell: Float, p: NomPose) {
    val sq = p.squash.coerceIn(-0.3f, 0.3f)
    val w = cell * 0.62f * (1f + p.belly * 0.1f) * (1f + sq * 0.8f)
    val h = cell * 0.54f * (1f + p.belly * 0.05f) * (1f - sq)
    val ground = center.y + cell * 0.24f
    val x = center.x + p.shake * cell * 0.06f
    val lift = p.hop * cell * 0.22f
    val cy = ground - h / 2f - lift
    val outline = Stroke(cell * 0.035f)

    // shadow
    val sw = w * 0.95f * (1f - p.hop * 0.35f)
    drawOval(Color.Black.copy(alpha = 0.22f * (1f - p.hop * 0.5f)), Offset(x - sw / 2, ground - cell * 0.04f), Size(sw, cell * 0.1f))

    // feet
    for (side in listOf(-1f, 1f)) {
        val fo = Offset(x + side * w * 0.22f - w * 0.11f, ground - lift - h * 0.12f)
        drawOval(NomInk, fo - Offset(cell * 0.015f, cell * 0.015f), Size(w * 0.22f + cell * 0.03f, h * 0.18f + cell * 0.03f))
        drawOval(BodyDark, fo, Size(w * 0.22f, h * 0.18f))
    }

    val top = cy - h / 2f
    val faceDx = p.facing.dx * w * 0.1f + p.lookX * w * 0.03f
    val faceDy = p.facing.dy * h * 0.05f + (if (p.facing == Dir.Up) -h * 0.08f else 0f)

    fun sprout() {
        val base = Offset(x - faceDx * 0.5f, top + cell * 0.01f)
        val tip = Offset(base.x + p.sprout * cell * 0.05f, base.y - cell * 0.1f)
        drawLine(NomInk, base, tip, cell * 0.05f, cap = StrokeCap.Round)
        drawLine(Sprout, base, tip, cell * 0.025f, cap = StrokeCap.Round)
        rotate(-30f + p.sprout * 12f, tip) {
            drawOval(NomInk, Offset(tip.x - cell * 0.015f, tip.y - cell * 0.05f), Size(cell * 0.17f, cell * 0.1f))
            drawOval(Sprout, Offset(tip.x, tip.y - cell * 0.035f), Size(cell * 0.14f, cell * 0.07f))
        }
    }

    if (p.hat == Hat.None) sprout()

    // body
    val bodyTopLeft = Offset(x - w / 2f, top)
    drawOval(NomInk, bodyTopLeft, Size(w, h), style = outline)
    drawOval(Body, bodyTopLeft, Size(w, h))
    drawOval(BodyLight, Offset(x - w * 0.3f + faceDx * 0.5f, cy + h * 0.02f), Size(w * 0.6f, h * 0.42f))
    drawOval(Color.White.copy(alpha = 0.35f), Offset(x - w * 0.32f, top + h * 0.1f), Size(w * 0.2f, h * 0.14f))

    // face
    val eyeY = cy - h * 0.1f + faceDy
    val eyeW = w * 0.2f
    val eyeH = h * 0.27f * (1f - p.blink.coerceIn(0f, 1f) * 0.9f)
    val happyEyes = p.mood == Mood.Happy && p.mouth < 0.1f
    for (side in listOf(-1f, 1f)) {
        val ex = x + faceDx + side * w * 0.17f
        if (happyEyes) {
            val arc = Path().apply {
                moveTo(ex - eyeW * 0.45f, eyeY + eyeH * 0.1f)
                quadraticTo(ex, eyeY - eyeH * 0.5f, ex + eyeW * 0.45f, eyeY + eyeH * 0.1f)
            }
            drawPath(arc, NomInk, style = Stroke(cell * 0.03f, cap = StrokeCap.Round))
        } else {
            drawOval(NomInk, Offset(ex - eyeW / 2 - cell * 0.012f, eyeY - eyeH / 2 - cell * 0.012f), Size(eyeW + cell * 0.024f, eyeH + cell * 0.024f))
            drawOval(Color.White, Offset(ex - eyeW / 2, eyeY - eyeH / 2), Size(eyeW, eyeH))
            if (p.blink < 0.6f) {
                val px = ex + p.lookX * eyeW * 0.22f + p.facing.dx * eyeW * 0.1f
                val py = eyeY + p.lookY * eyeH * 0.2f + p.facing.dy * eyeH * 0.1f
                drawCircle(NomInk, w * 0.06f, Offset(px, py))
                drawCircle(Color.White, w * 0.02f, Offset(px - w * 0.02f, py - w * 0.02f))
            }
        }
        // brows for moods
        if (p.mood == Mood.Worried || p.mood == Mood.Sad) {
            val inner = if (p.mood == Mood.Worried) -1f else 1f
            drawLine(
                NomInk,
                Offset(ex - side * eyeW * 0.5f, eyeY - eyeH * 0.75f + inner * cell * 0.02f),
                Offset(ex + side * eyeW * 0.5f, eyeY - eyeH * 0.75f - inner * cell * 0.02f),
                cell * 0.025f, cap = StrokeCap.Round,
            )
        }
        drawOval(Blush, Offset(ex - eyeW * 0.4f + side * w * 0.06f, eyeY + eyeH * 0.55f), Size(eyeW * 0.8f, h * 0.08f))
    }

    // mouth (hidden when facing away)
    if (p.facing != Dir.Up) {
        val mx = x + faceDx
        val my = cy + h * 0.16f + faceDy * 0.5f
        val open = p.mouth.coerceIn(0f, 1f)
        if (open < 0.06f) {
            val smile = Path().apply {
                val curve = when (p.mood) {
                    Mood.Sad, Mood.Worried -> -h * 0.07f
                    Mood.Happy -> h * 0.12f
                    Mood.Neutral -> h * 0.07f
                }
                moveTo(mx - w * 0.14f, my)
                quadraticTo(mx, my + curve, mx + w * 0.14f, my)
            }
            drawPath(smile, NomInk, style = Stroke(cell * 0.03f, cap = StrokeCap.Round))
        } else {
            val mw = w * (0.34f + 0.1f * open)
            val mh = h * (0.06f + 0.32f * open)
            val tl = Offset(mx - mw / 2, my - mh * 0.35f)
            drawOval(NomInk, tl - Offset(cell * 0.015f, cell * 0.015f), Size(mw + cell * 0.03f, mh + cell * 0.03f))
            drawOval(Mouth, tl, Size(mw, mh))
            if (open > 0.3f) {
                drawOval(Tongue, Offset(mx - mw * 0.3f, tl.y + mh * 0.55f), Size(mw * 0.6f, mh * 0.4f))
                drawRoundRect(Color.White, Offset(mx - mw * 0.28f, tl.y), Size(mw * 0.16f, mh * 0.18f), CornerRadius(cell * 0.01f))
                drawRoundRect(Color.White, Offset(mx + mw * 0.12f, tl.y), Size(mw * 0.16f, mh * 0.18f), CornerRadius(cell * 0.01f))
            }
        }
    }

    if (p.mood == Mood.Worried) {
        // sweat drop
        val d = Offset(x + w * 0.42f, top + h * 0.2f)
        val drop = Path().apply {
            moveTo(d.x, d.y - cell * 0.07f)
            quadraticTo(d.x + cell * 0.05f, d.y, d.x, d.y + cell * 0.03f)
            quadraticTo(d.x - cell * 0.05f, d.y, d.x, d.y - cell * 0.07f)
        }
        drawPath(drop, Color(0xFF7FC8F8))
        drawPath(drop, NomInk, style = Stroke(cell * 0.015f))
    }

    drawHat(p.hat, Offset(x - faceDx * 0.3f, top), w, cell)
}

private fun DrawScope.drawHat(hat: Hat, top: Offset, w: Float, cell: Float) {
    val o = Stroke(cell * 0.025f)
    when (hat) {
        Hat.None -> Unit
        Hat.Chef, Hat.GoldenToque -> {
            val cloth = if (hat == Hat.Chef) Color.White else Color(0xFFF2B632)
            val base = Offset(top.x - w * 0.22f, top.y - cell * 0.06f)
            drawRoundRect(cloth, base, Size(w * 0.44f, cell * 0.08f), CornerRadius(cell * 0.02f))
            drawRoundRect(NomInk, base, Size(w * 0.44f, cell * 0.08f), CornerRadius(cell * 0.02f), style = o)
            for (k in -1..1) {
                val c = Offset(top.x + k * w * 0.14f, top.y - cell * 0.12f - (if (k == 0) cell * 0.03f else 0f))
                drawCircle(NomInk, cell * 0.085f, c)
                drawCircle(cloth, cell * 0.07f, c)
            }
        }
        Hat.Party -> {
            val tri = Path().apply {
                moveTo(top.x - w * 0.16f, top.y + cell * 0.02f)
                lineTo(top.x + w * 0.16f, top.y + cell * 0.02f)
                lineTo(top.x, top.y - cell * 0.24f)
                close()
            }
            drawPath(tri, Color(0xFF5C9DFF))
            drawPath(tri, NomInk, style = o)
            drawCircle(Color(0xFFFFC233), cell * 0.04f, Offset(top.x, top.y - cell * 0.25f))
        }
        Hat.Flower -> {
            val c = Offset(top.x + w * 0.18f, top.y + cell * 0.02f)
            for (k in 0 until 5) {
                rotate(k * 72f, c) {
                    drawCircle(Color(0xFFFF7EB6), cell * 0.04f, Offset(c.x, c.y - cell * 0.05f))
                }
            }
            drawCircle(Color(0xFFFFD23F), cell * 0.03f, c)
        }
        Hat.Bow -> {
            val c = Offset(top.x, top.y + cell * 0.01f)
            for (side in listOf(-1f, 1f)) {
                val wing = Path().apply {
                    moveTo(c.x, c.y)
                    lineTo(c.x + side * cell * 0.13f, c.y - cell * 0.07f)
                    lineTo(c.x + side * cell * 0.13f, c.y + cell * 0.07f)
                    close()
                }
                drawPath(wing, Color(0xFFE0457B))
                drawPath(wing, NomInk, style = o)
            }
            drawCircle(Color(0xFFE0457B), cell * 0.035f, c)
        }
        Hat.Crown -> {
            val crown = Path().apply {
                val l = top.x - w * 0.2f
                val r = top.x + w * 0.2f
                val b = top.y + cell * 0.03f
                val t = top.y - cell * 0.13f
                moveTo(l, b); lineTo(l, t); lineTo(l + (r - l) * 0.25f, b - cell * 0.07f)
                lineTo(top.x, t - cell * 0.02f); lineTo(l + (r - l) * 0.75f, b - cell * 0.07f)
                lineTo(r, t); lineTo(r, b); close()
            }
            drawPath(crown, Color(0xFFF2B632))
            drawPath(crown, NomInk, style = o)
        }
        Hat.Beanie -> {
            val dome = Path().apply {
                moveTo(top.x - w * 0.24f, top.y + cell * 0.02f)
                cubicTo(top.x - w * 0.22f, top.y - cell * 0.2f, top.x + w * 0.22f, top.y - cell * 0.2f, top.x + w * 0.24f, top.y + cell * 0.02f)
                close()
            }
            drawPath(dome, Color(0xFF3FA7A0))
            drawPath(dome, NomInk, style = o)
            val band = Offset(top.x - w * 0.26f, top.y - cell * 0.02f)
            drawRoundRect(Color(0xFFFFF1C9), band, Size(w * 0.52f, cell * 0.06f), CornerRadius(cell * 0.03f))
            drawRoundRect(NomInk, band, Size(w * 0.52f, cell * 0.06f), CornerRadius(cell * 0.03f), style = o)
            drawCircle(Color(0xFFFFF1C9), cell * 0.045f, Offset(top.x, top.y - cell * 0.15f))
            drawCircle(NomInk, cell * 0.045f, Offset(top.x, top.y - cell * 0.15f), style = o)
        }
        Hat.TopHat -> {
            val felt = Color(0xFF4A3F6B)
            drawRoundRect(felt, Offset(top.x - w * 0.17f, top.y - cell * 0.22f), Size(w * 0.34f, cell * 0.22f), CornerRadius(cell * 0.02f))
            drawRect(Color(0xFFFF7A59), Offset(top.x - w * 0.17f, top.y - cell * 0.07f), Size(w * 0.34f, cell * 0.045f))
            drawRoundRect(NomInk, Offset(top.x - w * 0.17f, top.y - cell * 0.22f), Size(w * 0.34f, cell * 0.22f), CornerRadius(cell * 0.02f), style = o)
            drawRoundRect(felt, Offset(top.x - w * 0.28f, top.y - cell * 0.025f), Size(w * 0.56f, cell * 0.05f), CornerRadius(cell * 0.025f))
            drawRoundRect(NomInk, Offset(top.x - w * 0.28f, top.y - cell * 0.025f), Size(w * 0.56f, cell * 0.05f), CornerRadius(cell * 0.025f), style = o)
        }
        Hat.Leaf -> {
            val c = Offset(top.x, top.y - cell * 0.06f)
            for (k in 0 until 4) {
                rotate(45f + k * 90f, c) {
                    drawCircle(NomInk, cell * 0.055f, Offset(c.x, c.y - cell * 0.055f))
                    drawCircle(Color(0xFF4CAF50), cell * 0.043f, Offset(c.x, c.y - cell * 0.055f))
                }
            }
            drawCircle(Color(0xFFA5E0A0), cell * 0.02f, c)
        }
        Hat.Candle -> {
            val stick = Offset(top.x - cell * 0.035f, top.y - cell * 0.15f)
            drawRect(Color(0xFFFFF6E9), stick, Size(cell * 0.07f, cell * 0.16f))
            for (k in 0..1) drawRect(Color(0xFFFF6FA8), Offset(stick.x, stick.y + cell * (0.03f + 0.06f * k)), Size(cell * 0.07f, cell * 0.025f))
            drawRect(NomInk, stick, Size(cell * 0.07f, cell * 0.16f), style = o)
            drawCircle(Color(0xFFFF9A1F), cell * 0.045f, Offset(top.x, top.y - cell * 0.2f))
            drawCircle(Color(0xFFFFE14D), cell * 0.025f, Offset(top.x, top.y - cell * 0.19f))
        }
        Hat.Comet -> {
            val c = Offset(top.x + w * 0.08f, top.y - cell * 0.12f)
            for (k in -1..1) {
                drawLine(Color(0xFF5C9DFF), c, Offset(c.x - w * 0.36f, c.y + cell * (0.05f + 0.045f * k)), cell * 0.03f)
            }
            val star = Path().apply {
                for (k in 0 until 10) {
                    val r = if (k % 2 == 0) cell * 0.095f else cell * 0.045f
                    val a = (-90f + k * 36f) * kotlin.math.PI.toFloat() / 180f
                    val p = Offset(c.x + r * kotlin.math.cos(a), c.y + r * kotlin.math.sin(a))
                    if (k == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y)
                }
                close()
            }
            drawPath(star, Color(0xFFFFD23F))
            drawPath(star, NomInk, style = o)
        }
    }
}
