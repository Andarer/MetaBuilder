package com.andarer.metabuilder.core.di

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class AppContainer(private val context: Context) {
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    val databaseModule: DatabaseModule by lazy {
        DatabaseModule(context, applicationScope)
    }

    val repositoryModule: RepositoryModule by lazy {
        RepositoryModule(databaseModule.appDao)
    }

    val settingsModule: SettingsModule by lazy {
        SettingsModule(context)
    }
}
