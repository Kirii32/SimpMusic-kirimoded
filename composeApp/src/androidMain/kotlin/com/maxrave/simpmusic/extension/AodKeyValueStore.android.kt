package com.maxrave.simpmusic.extension

import android.content.Context
import coil3.PlatformContext

actual fun createAodKeyValueStore(context: PlatformContext): AodKeyValueStore {
    val prefs = context.getSharedPreferences("aod_settings", Context.MODE_PRIVATE)
    return object : AodKeyValueStore {
        override fun getBoolean(key: String, default: Boolean) = prefs.getBoolean(key, default)
        override fun putBoolean(key: String, value: Boolean) = prefs.edit().putBoolean(key, value).apply()
        override fun getInt(key: String, default: Int) = prefs.getInt(key, default)
        override fun putInt(key: String, value: Int) = prefs.edit().putInt(key, value).apply()
        override fun getFloat(key: String, default: Float) = prefs.getFloat(key, default)
        override fun putFloat(key: String, value: Float) = prefs.edit().putFloat(key, value).apply()
    }
}
