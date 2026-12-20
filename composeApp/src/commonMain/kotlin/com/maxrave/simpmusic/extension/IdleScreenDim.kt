package com.maxrave.simpmusic.extension

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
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
        val windows = listOfNotNull(
            (view.parent as? DialogWindowProvider)?.window,
            view.context.findHostActivity()?.window,
        )
        if (!active || windows.isEmpty()) return@DisposableEffect onDispose { }

        val previous = windows.map { it.attributes.screenBrightness }
        windows.forEach { w ->
            w.attributes = w.attributes.apply { screenBrightness = brightness }
            WindowCompat.getInsetsController(w, w.decorView)
                .hide(WindowInsetsCompat.Type.statusBars())
        }
        onDispose {
            windows.forEachIndexed { i, w ->
                w.attributes = w.attributes.apply { screenBrightness = previous[i] }
                WindowCompat.getInsetsController(w, w.decorView)
                    .show(WindowInsetsCompat.Type.statusBars())
            }
        }
    }
}
