package com.lastfootstep.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.runtime.remember
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lastfootstep.data.todayNumber
import com.lastfootstep.ui.character.Hat
import com.lastfootstep.ui.character.NomPose
import com.lastfootstep.ui.character.drawNom
import com.lastfootstep.ui.food.Food
import com.lastfootstep.ui.food.drawFood
import com.lastfootstep.ui.food.drawPlate
import com.lastfootstep.ui.theme.Ink
import com.lastfootstep.ui.theme.Pattern
import com.lastfootstep.ui.theme.World
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.sin

/** Tablecloth background for a world: base colour plus a faint pattern. */
fun Modifier.tablecloth(world: World): Modifier = background(world.cloth).drawBehind {
    val step = 28.dp.toPx()
    val a = 0.28f
    when (world.patternKind) {
        Pattern.Gingham -> {
            var x = 0f
            while (x < size.width) {
                drawRect(world.pattern.copy(alpha = a * 0.6f), Offset(x, 0f), Size(step / 2, size.height))
                x += step
            }
            var y = 0f
            while (y < size.height) {
                drawRect(world.pattern.copy(alpha = a * 0.6f), Offset(0f, y), Size(size.width, step / 2))
                y += step
            }
        }
        Pattern.Dots -> {
            var y = step / 2
            var row = 0
            while (y < size.height) {
                var x = if (row % 2 == 0) step / 2 else step
                while (x < size.width) {
                    drawCircle(world.pattern.copy(alpha = a * 1.6f), step * 0.1f, Offset(x, y))
                    x += step
                }
                y += step * 0.8f
                row++
            }
        }
        Pattern.Stripes -> {
            var x = 0f
            while (x < size.width) {
                drawRect(world.pattern.copy(alpha = a), Offset(x, 0f), Size(step * 0.35f, size.height))
                x += step
            }
        }
        Pattern.Checks -> {
            val cell = step / 2
            var y = 0f
            var row = 0
            while (y < size.height) {
                var x = if (row % 2 == 0) 0f else cell
                while (x < size.width) {
                    drawRect(world.pattern.copy(alpha = a), Offset(x, y), Size(cell, cell))
                    x += step
                }
                y += cell
                row++
            }
        }
        Pattern.Diagonal -> {
            val w = step * 0.3f
            var x = -size.height
            while (x < size.width) {
                drawLine(world.pattern.copy(alpha = a), Offset(x, size.height), Offset(x + size.height, 0f), w)
                x += step
            }
        }
        Pattern.Scallops -> {
            val r = step / 2
            var y = r
            var row = 0
            while (y < size.height + r) {
                var x = if (row % 2 == 0) 0f else r
                while (x < size.width + r) {
                    drawCircle(world.pattern.copy(alpha = a), r * 0.9f, Offset(x, y), style = Stroke(r * 0.18f))
                    x += step
                }
                y += r
                row++
            }
        }
    }
}

@Composable
fun PillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = true,
    color: Color = Ink.coral,
    enabled: Boolean = true,
    icon: Icon? = null,
) {
    val bg = when {
        !enabled -> Ink.locked.copy(alpha = 0.5f)
        primary -> color
        else -> Ink.card
    }
    val fg = if (primary) Ink.ink else Ink.ink
    Row(
        modifier
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(bg)
            .border(2.dp, Ink.ink.copy(alpha = if (primary) 0.9f else 0.25f), RoundedCornerShape(26.dp))
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 22.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (icon != null) {
            IconView(icon, fg, 20.dp)
            Spacer(Modifier.width(8.dp))
        }
        Text(text, color = fg, fontSize = 17.sp, fontWeight = FontWeight.Bold)
    }
}

/** Round icon button with a label under it. [badge] shows a small count. */
@Composable
fun RoundButton(
    icon: Icon,
    label: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    badge: String? = null,
    highlight: Boolean = false,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box {
            Box(
                Modifier
                    .size(58.dp)
                    .clip(CircleShape)
                    .background(if (highlight) Ink.hint else Ink.card.copy(alpha = if (enabled) 1f else 0.5f))
                    .border(2.dp, Ink.ink.copy(alpha = if (enabled) 0.85f else 0.25f), CircleShape)
                    .clickable(enabled = enabled, role = Role.Button, onClickLabel = label, onClick = onClick)
                    .semantics { contentDescription = label },
                contentAlignment = Alignment.Center,
            ) {
                IconView(icon, Ink.ink.copy(alpha = if (enabled) 1f else 0.35f), 26.dp)
            }
            if (badge != null) {
                Box(
                    Modifier
                        .align(Alignment.TopEnd)
                        .defaultMinSize(22.dp, 22.dp)
                        .clip(CircleShape)
                        .background(Ink.coral)
                        .border(1.5.dp, Ink.ink, CircleShape)
                        .padding(horizontal = 5.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(badge, color = Ink.ink, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Spacer(Modifier.size(4.dp))
        Text(label, color = Ink.ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun SmallIconButton(icon: Icon, label: String, tint: Color = Ink.ink, onClick: () -> Unit) {
    Box(
        Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClickLabel = label, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        IconView(icon, tint, 24.dp)
    }
}

@Composable
fun StarRow(stars: Int, size: Dp = 16.dp, max: Int = 3) {
    Row(horizontalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.semantics { contentDescription = "$stars of $max stars" }) {
        repeat(max) { i ->
            IconView(if (i < stars) Icon.Star else Icon.StarOutline, if (i < stars) Ink.gold else Ink.ink.copy(alpha = 0.3f), size)
        }
    }
}

/** A plate with its food, for the map and the pantry. Locked shows the covered dish. */
@Composable
fun FoodBadge(food: Food, size: Dp, locked: Boolean = false, silhouette: Boolean = false, modifier: Modifier = Modifier) {
    Canvas(
        modifier
            .size(size)
            .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen),
    ) {
        val cell = this.size.minDimension
        val c = Offset(this.size.width / 2, this.size.height / 2)
        if (locked || silhouette) {
            // Greyed plate with the food as a silhouette: you can see what's coming, not taste it yet.
            drawPlate(c, cell, Color(0xFFD8CFC4), Color(0xFFEDE7DF))
            drawIntoCanvas { it.saveLayer(Rect(Offset.Zero, this.size), Paint()) }
            drawFood(food, c, cell * 0.62f)
            drawRect(Color(0xFFC2B6A8), blendMode = BlendMode.SrcAtop)
            drawIntoCanvas { it.restore() }
        } else {
            drawPlate(c, cell, Ink.plateRim, Ink.plate)
            drawFood(food, c, cell * 0.62f)
        }
    }
}

/** Nom on its own, gently breathing (map marker, settings preview). */
@Composable
fun NomBadge(size: Dp, hat: Hat, modifier: Modifier = Modifier) {
    val t = rememberInfiniteTransition()
    val b by t.animateFloat(0f, 1f, infiniteRepeatable(tween(2400, easing = LinearEasing)))
    Canvas(modifier.size(size)) {
        val cell = this.size.minDimension
        drawNom(
            Offset(this.size.width / 2, this.size.height / 2), cell,
            NomPose(squash = sin(b * 2 * PI.toFloat()) * 0.03f, sprout = sin(b * 2 * PI.toFloat()), hat = hat),
        )
    }
}

@Composable
fun Card(modifier: Modifier = Modifier, color: Color = Ink.card, content: @Composable () -> Unit) {
    Box(
        modifier
            .clip(RoundedCornerShape(20.dp))
            .background(color)
            .border(2.dp, Ink.ink.copy(alpha = 0.12f), RoundedCornerShape(20.dp))
            .padding(16.dp),
    ) { content() }
}

@Composable
fun ToggleRow(title: String, detail: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(role = Role.Switch) { onChange(!checked) }
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = Ink.ink, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            Text(detail, color = Ink.muted, fontSize = 14.sp)
        }
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(checkedTrackColor = Ink.coral, checkedThumbColor = Color.White),
        )
    }
}

@Composable
fun SpeechBubble(text: String, modifier: Modifier = Modifier, onClose: (() -> Unit)? = null) {
    Row(
        modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Ink.card)
            .border(2.dp, Ink.ink.copy(alpha = 0.8f), RoundedCornerShape(18.dp))
            .padding(start = 14.dp, end = if (onClose != null) 2.dp else 14.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text, color = Ink.ink, fontSize = 16.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Start, modifier = Modifier.weight(1f, fill = false))
        if (onClose != null) SmallIconButton(Icon.Close, "Hide tip", Ink.muted, onClose)
    }
}

@Composable
fun ScreenHeader(title: String, onBack: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        SmallIconButton(Icon.Back, "Back", onClick = onBack)
        Text(title, color = Ink.ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
    }
}

/** Today's day number, kept current while the screen stays open past midnight. */
@Composable
fun rememberToday(): Int {
    var day by remember { mutableIntStateOf(todayNumber()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            day = todayNumber()
        }
    }
    return day
}

/** A yes/no card over a dimmed screen. Tapping outside the card cancels. */
@Composable
fun ConfirmOverlay(title: String, body: String, confirmLabel: String, cancelLabel: String, onConfirm: () -> Unit, onCancel: () -> Unit) {
    Box(
        Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.35f)).clickable(remember { MutableInteractionSource() }, null, onClick = onCancel),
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
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(title, color = Ink.ink, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
            Spacer(Modifier.height(6.dp))
            Text(body, color = Ink.inkSoft, fontSize = 15.sp, textAlign = TextAlign.Center)
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                PillButton(cancelLabel, onCancel, Modifier.weight(1f))
                PillButton(confirmLabel, onConfirm, Modifier.weight(1f), primary = false)
            }
        }
    }
}
