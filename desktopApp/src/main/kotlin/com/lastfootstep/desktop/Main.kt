package com.lastfootstep.desktop

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.lastfootstep.ui.App

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Last Footstep",
        state = rememberWindowState(width = 420.dp, height = 820.dp),
    ) {
        App()
    }
}
