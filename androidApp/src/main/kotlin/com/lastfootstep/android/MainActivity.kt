package com.lastfootstep.android

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.google.android.play.core.review.ReviewManagerFactory
import com.lastfootstep.data.PlatformHooks
import com.lastfootstep.data.initPlatform
import com.lastfootstep.data.today
import com.lastfootstep.game.Daily
import com.lastfootstep.ui.App
import com.lastfootstep.ui.Nav

class MainActivity : ComponentActivity() {
    private lateinit var updates: InAppUpdates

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
        PlatformHooks.requestReview = {
            val manager = ReviewManagerFactory.create(this)
            manager.requestReviewFlow().addOnCompleteListener { task ->
                if (task.isSuccessful && !isFinishing) manager.launchReviewFlow(this, task.result)
            }
        }
        PlatformHooks.shareText = { text ->
            val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
            runCatching { startActivity(Intent.createChooser(send, null)) }.isSuccess
        }
        val app = applicationContext
        PlatformHooks.progressSaved = { DailyWidget.refresh(app) }
        PlatformHooks.pinWidget = if (DailyWidget.canPin(app)) ({ DailyWidget.pin(app) }) else null
        if (savedInstanceState == null) openFromWidget(intent)
        updates = InAppUpdates(this)
        updates.start()
        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() = Nav.systemBack()
            },
        )
        setContent { App() }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        openFromWidget(intent)
    }

    /** The day is worked out on the tap, so a widget drawn yesterday still opens today's plate. */
    private fun openFromWidget(intent: Intent?) {
        if (intent?.getBooleanExtra(EXTRA_DAILY, false) != true) return
        val (y, m, d) = today()
        Nav.openDaily(Daily.dayNumber(y, m, d))
    }

    override fun onResume() {
        super.onResume()
        updates.resume()
    }

    override fun onDestroy() {
        if (isFinishing) Nav.confirmExit = false
        updates.stop()
        PlatformHooks.requestReview = null
        PlatformHooks.shareText = null
        super.onDestroy()
    }

    companion object {
        const val EXTRA_DAILY = "daily"
    }
}
