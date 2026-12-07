package com.lastfootstep

import androidx.compose.ui.window.ComposeUIViewController
import com.lastfootstep.data.PlatformHooks
import com.lastfootstep.ui.App
import platform.StoreKit.SKStoreReviewController
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIViewController

@Suppress("FunctionName", "unused")
fun MainViewController(): UIViewController {
    val controller = ComposeUIViewController { App() }
    @Suppress("DEPRECATION")
    PlatformHooks.requestReview = { SKStoreReviewController.requestReview() }
    PlatformHooks.shareText = { text ->
        val sheet = UIActivityViewController(listOf(text), null)
        // iPad shows the sheet as a popover, which needs an anchor.
        sheet.popoverPresentationController?.sourceView = controller.view
        controller.presentViewController(sheet, true, null)
        true
    }
    return controller
}
