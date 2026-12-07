package com.lastfootstep.android

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.lastfootstep.data.initPlatform
import com.lastfootstep.ui.App
import com.lastfootstep.ui.Nav

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Light tablecloths everywhere, so always use dark system bar icons.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        initPlatform(this)
        setContent {
            // Back goes to the map first (a level asks before leaving), then leaves the app.
            BackHandler(enabled = Nav.canGoBack) { Nav.systemBack() }
            App()
        }
    }
}
