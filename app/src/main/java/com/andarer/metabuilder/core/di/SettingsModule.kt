package com.andarer.metabuilder.core.di

import android.content.Context
import com.andarer.metabuilder.core.secure.SettingsManager

class SettingsModule(private val context: Context) {
    val settingsManager: SettingsManager by lazy {
        SettingsManager(context)
    }
}
