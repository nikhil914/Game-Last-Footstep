package com.lastfootstep.android

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.OnBackPressedCallback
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
        // Back never closes the app on its own: a level asks before ending, other screens step back,
        // and the map asks before exiting. One always-on callback owns every back press, so it can't
        // fall through to the system the way a Compose BackHandler toggled by screen state could.
        Nav.exitApp = { finish() }
        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() = Nav.systemBack()
            },
        )
        setContent { App() }
    }

    override fun onDestroy() {
        if (isFinishing) Nav.confirmExit = false
        super.onDestroy()
    }
}
