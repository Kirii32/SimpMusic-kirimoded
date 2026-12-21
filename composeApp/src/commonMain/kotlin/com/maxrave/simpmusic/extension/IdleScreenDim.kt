package com.maxrave.simpmusic.extension

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.Window
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat

private tailrec fun Context.findHostActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findHostActivity()
    else -> null
}

@Composable
actual fun IdleScreenDim(active: Boolean, brightness: Float) {
    val view = LocalView.current
    DisposableEffect(active, brightness) {
        if (!active) return@DisposableEffect onDispose { }

        val restore = mutableListOf<() -> Unit>()

        fun dimWindow(window: Window) {
            val old = window.attributes.screenBrightness
            window.attributes = window.attributes.apply { screenBrightness = brightness }
            val controller = WindowCompat.getInsetsController(window, window.decorView)
            controller.hide(WindowInsetsCompat.Type.statusBars())
            restore.add {
                window.attributes = window.attributes.apply { screenBrightness = old }
                controller.show(WindowInsetsCompat.Type.statusBars())
            }
        }

        (view.parent as? DialogWindowProvider)?.window?.let { dimWindow(it) }
        view.context.findHostActivity()?.window?.let { dimWindow(it) }

        // A bottom sheet can live in a window of its own that neither of the above reaches.
        val root = view.rootView
        val params = root.layoutParams as? WindowManager.LayoutParams
        val wm = view.context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
        if (params != null && wm != null) {
            val old = params.screenBrightness
            runCatching {
                params.screenBrightness = brightness
                wm.updateViewLayout(root, params)
            }
            restore.add {
                runCatching {
                    params.screenBrightness = old
                    wm.updateViewLayout(root, params)
                }
            }
        }

        onDispose { restore.asReversed().forEach { it() } }
    }
}
