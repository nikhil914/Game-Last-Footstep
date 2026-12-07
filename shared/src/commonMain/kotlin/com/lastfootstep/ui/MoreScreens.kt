package com.lastfootstep.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lastfootstep.data.Progress
import com.lastfootstep.data.Sfx
import com.lastfootstep.game.HintCodes
import com.lastfootstep.ui.character.Hat
import com.lastfootstep.ui.food.Food
import com.lastfootstep.ui.theme.Ink
import com.lastfootstep.ui.theme.Worlds

@Composable
fun SettingsScreen(progress: Progress) {
    var confirmReset by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().background(Ink.paper).safeDrawingPadding()) {
        ScreenHeader("Settings") { Nav.back() }
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).widthIn(max = 560.dp),
        ) {
            Section("Sound and touch")
            ToggleRow("Sound effects", "Chomps, chimes and plate drops.", progress.sound) {
                progress.edit { sound = it }
                Sfx.enabled = it
                if (it) Sfx.tap()
            }
            ToggleRow("Haptics", "Little taps when you move, win or bump.", progress.haptics) { progress.edit { haptics = it } }
            ToggleRow("Left-handed buttons", "Puts Hint on the left and Undo on the right.", progress.leftHanded) { progress.edit { leftHanded = it } }

            Section("Help while playing")
            ToggleRow("Highlight next plates", "Rings the plates you can step to. Always on in the Orchard.", progress.showMoves) { progress.edit { showMoves = it } }
            ToggleRow("Warn about stranded plates", "Circles plates your last move cut off.", progress.strandWarning) { progress.edit { strandWarning = it } }

            Section("Accessibility")
            ToggleRow("Reduce motion", "No hops, squash, confetti or wobble.", progress.reduceMotion) { progress.edit { reduceMotion = it } }
            ToggleRow("High-contrast plates", "White plates, black outlines.", progress.highContrast) { progress.edit { highContrast = it } }

            Section("Progress")
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                PillButton("Replay tips", {
                    progress.edit {
                        tips.clear()
                        tips += "started"
                    }
                }, Modifier.weight(1f), primary = false)
                PillButton(
                    if (confirmReset) "Tap again to erase" else "Reset progress",
                    {
                        if (confirmReset) {
                            progress.resetAll()
                            progress.markSeen("started")
                            confirmReset = false
                        } else {
                            confirmReset = true
                        }
                    },
                    Modifier.weight(1f),
                    primary = confirmReset,
                    color = Ink.danger,
                )
            }
            Section("Hint code")
            HintCodeRow(progress)
            Spacer(Modifier.height(20.dp))
            Section("About")
            Text(
                "Last Footstep. Every plate, drawing and sound is made in code, so there are no third-party assets to credit. " +
                    "Nom is an original character.",
                color = Ink.inkSoft, fontSize = 14.sp,
            )
            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun HintCodeRow(progress: Progress) {
    var code by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        BasicTextField(
            value = code,
            onValueChange = { v ->
                code = HintCodes.normalize(v).take(HintCodes.LENGTH)
                message = null
            },
            singleLine = true,
            textStyle = TextStyle(color = Ink.ink, fontSize = 18.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters, autoCorrectEnabled = false, keyboardType = KeyboardType.Ascii),
            decorationBox = { inner ->
                Box(
                    Modifier.clip(RoundedCornerShape(14.dp)).background(Ink.card).border(2.dp, Ink.inkSoft.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                ) {
                    if (code.isEmpty()) Text("9-character code", color = Ink.inkSoft, fontSize = 16.sp)
                    inner()
                }
            },
            modifier = Modifier.weight(1f).semantics { contentDescription = "Hint code" },
        )
        PillButton("Redeem", {
            message = when (progress.redeem(code)) {
                Progress.Redeem.Added -> {
                    Sfx.hint()
                    code = ""
                    "+${HintCodes.HINTS} hints added. You have ${progress.wallet}."
                }
                Progress.Redeem.AlreadyUsed -> "That code was already used on this device."
                Progress.Redeem.Unknown -> "That code doesn't match."
            }
        }, primary = code.length == HintCodes.LENGTH)
    }
    message?.let { Text(it, color = Ink.inkSoft, fontSize = 14.sp, modifier = Modifier.padding(top = 6.dp)) }
}

@Composable
private fun Section(title: String) {
    Text(title, color = Ink.coralDark, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 18.dp, bottom = 2.dp))
}

@Composable
fun PantryScreen(progress: Progress) {
    var selected by remember { mutableStateOf<Food?>(null) }
    val eaten: (Food) -> Boolean = { f ->
        if (f.isDessert) {
            val w = Worlds.all.firstOrNull { it.dessert == f }
            w != null && w.levels.all { progress.stars[it] > 0 }
        } else {
            progress.stars.getOrElse(Food.levelFoods.indexOf(f)) { 0 } > 0
        }
    }
    val count = Food.entries.count(eaten)
    Column(Modifier.fillMaxSize().background(Ink.paper).safeDrawingPadding()) {
        ScreenHeader("Pantry  $count/${Food.entries.size}") { Nav.back() }
        LazyVerticalGrid(
            columns = GridCells.Adaptive(96.dp),
            contentPadding = PaddingValues(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                HatPicker(progress)
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                val f = selected
                if (f != null && eaten(f)) {
                    Card(Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            FoodBadge(f, 64.dp)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(f.label, color = Ink.ink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                Text(f.line, color = Ink.inkSoft, fontSize = 14.sp)
                                val where = if (f.isDessert) "World dessert" else "Level ${Food.levelFoods.indexOf(f) + 1}"
                                Text(where, color = Ink.muted, fontSize = 13.sp)
                            }
                        }
                    }
                } else {
                    Text("Clear a level to add its food. Clear a whole world for its dessert.", color = Ink.inkSoft, fontSize = 14.sp, modifier = Modifier.padding(4.dp))
                }
            }
            items(Food.entries.size) { i ->
                val f = Food.entries[i]
                val has = eaten(f)
                Column(
                    Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(Ink.card)
                        .border(if (selected == f) 2.dp else 1.dp, Ink.ink.copy(alpha = if (selected == f) 0.8f else 0.12f), RoundedCornerShape(16.dp))
                        .clickable(role = Role.Button) { selected = f }
                        .padding(8.dp)
                        .semantics { contentDescription = if (has) f.label else "Unknown food" },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    FoodBadge(f, 60.dp, silhouette = !has)
                    Text(if (has) f.label else "?", color = Ink.ink, fontSize = 12.sp, textAlign = TextAlign.Center, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun HatPicker(progress: Progress) {
    Card(Modifier.fillMaxWidth()) {
        Column {
            Text("Nom's hats", color = Ink.ink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text("Unlock hats with stars. You have ${progress.totalStars}.", color = Ink.inkSoft, fontSize = 14.sp)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                Hat.entries.forEach { hat ->
                    val open = progress.totalStars >= hat.starsNeeded
                    val chosen = progress.hat == hat.ordinal
                    Column(
                        Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (chosen) Ink.coral.copy(alpha = 0.3f) else Ink.paper)
                            .clickable(enabled = open, role = Role.Button) { progress.edit { this.hat = hat.ordinal } }
                            .padding(vertical = 6.dp)
                            .semantics { contentDescription = hat.label + if (open) "" else ", needs ${hat.starsNeeded} stars" },
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            NomBadge(44.dp, if (open) hat else Hat.None)
                            if (!open) IconView(Icon.Lock, Ink.ink.copy(alpha = 0.6f), 16.dp)
                        }
                        Text(if (open) hat.label else "${hat.starsNeeded}★", color = Ink.ink, fontSize = 11.sp, maxLines = 1)
                    }
                }
            }
        }
    }
}
