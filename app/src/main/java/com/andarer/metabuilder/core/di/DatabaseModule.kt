package com.andarer.metabuilder.core.di

import android.content.Context
import com.andarer.metabuilder.core.database.AppDao
import com.andarer.metabuilder.core.database.AppDatabase
import kotlinx.coroutines.CoroutineScope

class DatabaseModule(private val context: Context, private val applicationScope: CoroutineScope) {
    val database: AppDatabase by lazy {
        AppDatabase.getDatabase(context, applicationScope)
    }

    val appDao: AppDao by lazy {
        database.appDao()
    }
}
