package com.lastfootstep.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.lastfootstep.ui.food.Food

/** Base colours shared by every screen. Text colours keep at least 4.5:1 contrast on paper and cloths. */
object Ink {
    val ink = Color(0xFF2B2320)
    val inkSoft = Color(0xFF5A4C44)
    val paper = Color(0xFFFFF6E9)
    val card = Color(0xFFFFFFFF)
    val muted = Color(0xFF6E5F55)
    val coral = Color(0xFFFF7A59)
    val coralDark = Color(0xFFD9603F)
    val success = Color(0xFF2E8B57)
    val warn = Color(0xFFFFB020)
    val danger = Color(0xFFD7373F)
    val gold = Color(0xFFF2B632)
    val goldDark = Color(0xFFC58A12)
    val plate = Color(0xFFFFFBF3)
    val plateRim = Color(0xFFE8D9C0)
    val plateShadow = Color(0x33000000)
    val silver = Color(0xFFD9DEE6)
    val silverDark = Color(0xFF9AA3B2)
    val hint = Color(0xFFFFC233)
    val locked = Color(0xFFBFB3A6)
}

object Space {
    val xs = 4.dp
    val s = 8.dp
    val m = 12.dp
    val l = 16.dp
    val xl = 24.dp
    val xxl = 32.dp
}

object Motion {
    const val FAST = 120
    const val BASE = 220
    const val SLOW = 400
    val enter = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
    val exit = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)
}

enum class Pattern { Gingham, Dots, Stripes }

/** A world groups levels that teach one idea, with its own tablecloth and dessert. */
class World(
    val index: Int,
    val name: String,
    val levels: IntRange,
    val cloth: Color,
    val pattern: Color,
    val patternKind: Pattern,
    val accent: Color,
    val dessert: Food,
    val blurb: String,
)

object Worlds {
    val all = listOf(
        World(0, "Orchard", 0..8, Color(0xFFDDEFD3), Color(0xFF9CCB8A), Pattern.Gingham, Color(0xFF3F8A30), Food.ApplePie, "Learn to leave nothing behind"),
        World(1, "Bakery", 9..15, Color(0xFFF6E7CF), Color(0xFFE0C49A), Pattern.Dots, Color(0xFFA86B22), Food.CreamPuff, "Cross the bridges last"),
        World(2, "Garden", 16..23, Color(0xFFEDE3D3), Color(0xFFC9B394), Pattern.Stripes, Color(0xFF6E5236), Food.CarrotCake, "Loops have a way in and a way out"),
        World(3, "Sweet shop", 24..28, Color(0xFFFBE1EC), Color(0xFFF2A7C3), Pattern.Stripes, Color(0xFFB83A72), Food.Sundae, "Big rooms, tempting shortcuts"),
        World(4, "Street food", 29..38, Color(0xFFFBE3DA), Color(0xFFEFA48F), Pattern.Gingham, Color(0xFFB8402B), Food.Churro, "Open floors: plan from the exit"),
        World(5, "Grand feast", 39..49, Color(0xFFDCE3F5), Color(0xFFA8B7E2), Pattern.Dots, Color(0xFF34509A), Food.BirthdayCake, "Every plate, every time"),
    )

    fun of(levelIndex: Int): World = all.firstOrNull { levelIndex in it.levels } ?: all.last()

    /** Theme for the daily puzzle. */
    val daily = World(6, "Daily plate", 0..0, Color(0xFFFFF0D6), Color(0xFFF5C98A), Pattern.Gingham, Color(0xFFB8651B), Food.BirthdayCake, "A fresh table every day")
}
