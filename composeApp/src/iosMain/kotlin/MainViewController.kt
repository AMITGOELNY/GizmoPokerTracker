@file:Suppress("FunctionName")

import androidx.compose.ui.window.ComposeUIViewController
import com.ghn.poker.tracker.di.initStandaloneKoin
import com.ghn.poker.tracker.ui.App
import platform.UIKit.UIViewController

fun MainViewController(): UIViewController {
    initStandaloneKoin()
    return ComposeUIViewController {
        App()
    }
}
