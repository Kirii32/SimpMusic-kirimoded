package com.maxrave.simpmusic.extension

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import coil3.PlatformContext
import coil3.compose.LocalPlatformContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

internal data class AodConfig(
    val enabled: Boolean = true,
    val timeoutSec: Int = 30,
    val brightness: Float = 0.05f,
    val pixelShift: Boolean = true,
    val alwaysShowControls: Boolean = true,
)

interface AodKeyValueStore {
    fun getBoolean(key: String, default: Boolean): Boolean
    fun putBoolean(key: String, value: Boolean)
    fun getInt(key: String, default: Int): Int
    fun putInt(key: String, value: Int)
    fun getFloat(key: String, default: Float): Float
    fun putFloat(key: String, value: Float)
}

expect fun createAodKeyValueStore(context: PlatformContext): AodKeyValueStore

internal object AodSettings {
    private var store: AodKeyValueStore? = null
    private val _config = MutableStateFlow(AodConfig())
    val config: StateFlow<AodConfig> = _config.asStateFlow()

    fun init(context: PlatformContext) {
        if (store != null) return
        val s = createAodKeyValueStore(context)
        store = s
        _config.value =
            AodConfig(
                enabled = s.getBoolean("enabled", true),
                timeoutSec = s.getInt("timeout_sec", 30),
                brightness = s.getFloat("brightness", 0.05f),
                pixelShift = s.getBoolean("pixel_shift", true),
                alwaysShowControls = s.getBoolean("always_show_controls", true),
            )
    }

    fun update(transform: (AodConfig) -> AodConfig) {
        val next = transform(_config.value)
        _config.value = next
        store?.let { s ->
            s.putBoolean("enabled", next.enabled)
            s.putInt("timeout_sec", next.timeoutSec)
            s.putFloat("brightness", next.brightness)
            s.putBoolean("pixel_shift", next.pixelShift)
            s.putBoolean("always_show_controls", next.alwaysShowControls)
        }
    }
}

@Composable
internal fun rememberAodConfig(): AodConfig {
    AodSettings.init(LocalPlatformContext.current)
    val config by AodSettings.config.collectAsState()
    return config
}
