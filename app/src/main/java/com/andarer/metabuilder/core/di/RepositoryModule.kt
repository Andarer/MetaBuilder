package com.andarer.metabuilder.core.di

import com.andarer.metabuilder.core.database.AppDao
import com.andarer.metabuilder.core.repository.AppRepository

class RepositoryModule(private val appDao: AppDao) {
    val appRepository: AppRepository by lazy {
        AppRepository(appDao)
    }
}
