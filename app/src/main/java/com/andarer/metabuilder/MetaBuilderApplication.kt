package com.andarer.metabuilder

import android.app.Application
import com.andarer.metabuilder.core.di.AppContainer

class MetaBuilderApplication : Application() {
    lateinit var appContainer: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        appContainer = AppContainer(this)
    }
}
