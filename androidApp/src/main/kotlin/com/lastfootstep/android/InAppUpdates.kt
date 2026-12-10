package com.lastfootstep.android

import android.app.Activity
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import com.lastfootstep.data.PlatformHooks
import com.lastfootstep.data.UpdatePolicy

/**
 * Play In-App Updates. Only does anything on builds installed from Google Play; elsewhere the
 * update check fails and is ignored. Every failure is silent: the game never depends on it.
 */
class InAppUpdates(private val activity: ComponentActivity) {
    private val manager = AppUpdateManagerFactory.create(activity)
    private var offeredVersion = 0

    private val launcher = activity.registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
        if (result.resultCode != Activity.RESULT_OK && offeredVersion != 0) {
            UpdatePolicy.saveDeclined(UpdatePolicy.Declined(offeredVersion, today()))
        }
    }

    private val listener = InstallStateUpdatedListener { state ->
        if (state.installStatus() == InstallStatus.DOWNLOADED) PlatformHooks.updateReady = true
    }

    fun start() {
        manager.registerListener(listener)
        PlatformHooks.installUpdate = { runCatching { manager.completeUpdate() } }
        withInfo { info ->
            if (info.installStatus() == InstallStatus.DOWNLOADED) {
                PlatformHooks.updateReady = true
                return@withInfo
            }
            val flow = UpdatePolicy.choose(
                available = info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE,
                versionCode = info.availableVersionCode(),
                priority = info.updatePriority(),
                flexibleAllowed = info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE),
                immediateAllowed = info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE),
                declined = UpdatePolicy.loadDeclined(),
                today = today(),
            )
            when (flow) {
                UpdatePolicy.Flow.Flexible -> launch(info, AppUpdateType.FLEXIBLE)
                UpdatePolicy.Flow.Immediate -> launch(info, AppUpdateType.IMMEDIATE)
                UpdatePolicy.Flow.None -> Unit
            }
        }
    }

    /** Back in the foreground: show the restart prompt again, or pick up a critical update the player left. */
    fun resume() {
        withInfo { info ->
            if (info.installStatus() == InstallStatus.DOWNLOADED) {
                PlatformHooks.updateReady = true
            } else if (
                info.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS &&
                info.updatePriority() >= UpdatePolicy.CRITICAL_PRIORITY &&
                info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)
            ) {
                launch(info, AppUpdateType.IMMEDIATE)
            }
        }
    }

    fun stop() {
        manager.unregisterListener(listener)
        PlatformHooks.installUpdate = null
    }

    private fun withInfo(block: (AppUpdateInfo) -> Unit) {
        runCatching {
            manager.appUpdateInfo.addOnSuccessListener { info ->
                if (!activity.isFinishing) runCatching { block(info) }
            }
        }
    }

    private fun launch(info: AppUpdateInfo, type: Int) {
        offeredVersion = if (type == AppUpdateType.FLEXIBLE) info.availableVersionCode() else 0
        manager.startUpdateFlowForResult(info, launcher, AppUpdateOptions.newBuilder(type).build())
    }

    private fun today(): Int = (System.currentTimeMillis() / 86_400_000L).toInt()
}
