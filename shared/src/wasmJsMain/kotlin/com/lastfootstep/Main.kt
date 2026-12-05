package com.lastfootstep

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import com.lastfootstep.ui.App

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    ComposeViewport("root") { App() }
}
