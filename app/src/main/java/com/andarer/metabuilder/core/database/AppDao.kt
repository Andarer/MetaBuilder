package com.andarer.metabuilder.core.database

import androidx.room.*
import com.andarer.metabuilder.core.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // --- Projects ---
    @Query("SELECT * FROM projects WHERE archived = 0 ORDER BY updatedAt DESC")
    fun getAllProjectsFlow(): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM projects ORDER BY updatedAt DESC")
    fun getAllProjectsIncludingArchivedFlow(): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM projects WHERE id = :id")
    suspend fun getProjectById(id: Long): ProjectEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: ProjectEntity): Long

    @Update
    suspend fun updateProject(project: ProjectEntity)

    @Delete
    suspend fun deleteProject(project: ProjectEntity)

    // --- Notes ---
    @Query("SELECT * FROM notes ORDER BY pinned DESC, updatedAt DESC")
    fun getAllNotesFlow(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE id = :id")
    suspend fun getNoteById(id: Long): NoteEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: NoteEntity): Long

    @Update
    suspend fun updateNote(note: NoteEntity)

    @Delete
    suspend fun deleteNote(note: NoteEntity)

    // --- Prompts ---
    @Query("SELECT * FROM prompts ORDER BY updatedAt DESC")
    fun getAllPromptsFlow(): Flow<List<PromptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrompt(prompt: PromptEntity): Long

    @Update
    suspend fun updatePrompt(prompt: PromptEntity)

    @Delete
    suspend fun deletePrompt(prompt: PromptEntity)

    // --- Templates ---
    @Query("SELECT * FROM templates ORDER BY title ASC")
    fun getAllTemplatesFlow(): Flow<List<TemplateEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTemplate(template: TemplateEntity): Long

    @Delete
    suspend fun deleteTemplate(template: TemplateEntity)

    // --- Builds ---
    @Query("SELECT * FROM builds ORDER BY createdAt DESC")
    fun getAllBuildsFlow(): Flow<List<BuildEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBuild(build: BuildEntity): Long

    @Update
    suspend fun updateBuild(build: BuildEntity)

    @Query("DELETE FROM builds")
    suspend fun clearBuilds()

    // --- Settings ---
    @Query("SELECT * FROM settings WHERE `key` = :key")
    suspend fun getSetting(key: String): SettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSetting(setting: SettingsEntity)

    // --- GitHub ---
    @Query("SELECT * FROM github_repositories ORDER BY name ASC")
    fun getAllGithubRepositoriesFlow(): Flow<List<GithubRepositoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGithubRepository(repo: GithubRepositoryEntity): Long

    @Delete
    suspend fun deleteGithubRepository(repo: GithubRepositoryEntity)

    @Query("DELETE FROM github_repositories")
    suspend fun clearGithubRepositories()

    // --- Providers ---
    @Query("SELECT * FROM providers")
    fun getAllProvidersFlow(): Flow<List<ProviderEntity>>

    @Query("SELECT * FROM providers WHERE id = :id")
    suspend fun getProviderById(id: String): ProviderEntity?

    @Query("SELECT * FROM providers WHERE isActive = 1 LIMIT 1")
    suspend fun getActiveProvider(): ProviderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProvider(provider: ProviderEntity)
}
