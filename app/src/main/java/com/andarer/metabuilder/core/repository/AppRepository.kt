package com.andarer.metabuilder.core.repository

import com.andarer.metabuilder.core.database.AppDao
import com.andarer.metabuilder.core.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AppRepository(private val appDao: AppDao) {

    // --- Projects ---
    fun getProjectsFlow(includeArchived: Boolean): Flow<List<ProjectEntity>> {
        return if (includeArchived) {
            appDao.getAllProjectsIncludingArchivedFlow()
        } else {
            appDao.getAllProjectsFlow()
        }
    }

    suspend fun getProjectById(id: Long): ProjectEntity? = withContext(Dispatchers.IO) {
        appDao.getProjectById(id)
    }

    suspend fun saveProject(project: ProjectEntity): Long = withContext(Dispatchers.IO) {
        if (project.id == 0L) {
            appDao.insertProject(project)
        } else {
            appDao.updateProject(project)
            project.id
        }
    }

    suspend fun deleteProject(project: ProjectEntity) = withContext(Dispatchers.IO) {
        appDao.deleteProject(project)
    }

    // --- Notes ---
    fun getNotesFlow(): Flow<List<NoteEntity>> = appDao.getAllNotesFlow()

    suspend fun getNoteById(id: Long): NoteEntity? = withContext(Dispatchers.IO) {
        appDao.getNoteById(id)
    }

    suspend fun saveNote(note: NoteEntity): Long = withContext(Dispatchers.IO) {
        if (note.id == 0L) {
            appDao.insertNote(note)
        } else {
            appDao.updateNote(note)
            note.id
        }
    }

    suspend fun deleteNote(note: NoteEntity) = withContext(Dispatchers.IO) {
        appDao.deleteNote(note)
    }

    // --- Prompts ---
    fun getPromptsFlow(): Flow<List<PromptEntity>> = appDao.getAllPromptsFlow()

    suspend fun savePrompt(prompt: PromptEntity): Long = withContext(Dispatchers.IO) {
        if (prompt.id == 0L) {
            appDao.insertPrompt(prompt)
        } else {
            appDao.updatePrompt(prompt)
            prompt.id
        }
    }

    suspend fun deletePrompt(prompt: PromptEntity) = withContext(Dispatchers.IO) {
        appDao.deletePrompt(prompt)
    }

    // --- Templates ---
    fun getTemplatesFlow(): Flow<List<TemplateEntity>> = appDao.getAllTemplatesFlow()

    suspend fun saveTemplate(template: TemplateEntity): Long = withContext(Dispatchers.IO) {
        appDao.insertTemplate(template)
    }

    suspend fun deleteTemplate(template: TemplateEntity) = withContext(Dispatchers.IO) {
        appDao.deleteTemplate(template)
    }

    // --- Builds ---
    fun getBuildsFlow(): Flow<List<BuildEntity>> = appDao.getAllBuildsFlow()

    suspend fun saveBuild(build: BuildEntity): Long = withContext(Dispatchers.IO) {
        if (build.id == 0L) {
            appDao.insertBuild(build)
        } else {
            appDao.updateBuild(build)
            build.id
        }
    }

    suspend fun clearBuilds() = withContext(Dispatchers.IO) {
        appDao.clearBuilds()
    }

    // --- Settings ---
    suspend fun saveSetting(key: String, value: String) = withContext(Dispatchers.IO) {
        appDao.insertSetting(SettingsEntity(key, value))
    }

    suspend fun getSetting(key: String): String? = withContext(Dispatchers.IO) {
        appDao.getSetting(key)?.value
    }

    // --- GitHub ---
    fun getGithubRepositoriesFlow(): Flow<List<GithubRepositoryEntity>> = appDao.getAllGithubRepositoriesFlow()

    suspend fun saveGithubRepository(repo: GithubRepositoryEntity): Long = withContext(Dispatchers.IO) {
        appDao.insertGithubRepository(repo)
    }

    suspend fun deleteGithubRepository(repo: GithubRepositoryEntity) = withContext(Dispatchers.IO) {
        appDao.deleteGithubRepository(repo)
    }

    suspend fun clearGithubRepositories() = withContext(Dispatchers.IO) {
        appDao.clearGithubRepositories()
    }

    // --- Providers ---
    fun getProvidersFlow(): Flow<List<ProviderEntity>> = appDao.getAllProvidersFlow()

    suspend fun getProviderById(id: String): ProviderEntity? = withContext(Dispatchers.IO) {
        appDao.getProviderById(id)
    }

    suspend fun getActiveProvider(): ProviderEntity? = withContext(Dispatchers.IO) {
        appDao.getActiveProvider()
    }

    suspend fun updateProvider(provider: ProviderEntity) = withContext(Dispatchers.IO) {
        appDao.insertProvider(provider)
    }
}
