package com.andarer.metabuilder.core.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val category: String, // Android, Website, Backend, Telegram Bot, AI Agent, CMS, SaaS, Utility, Other
    val tags: String, // Comma separated tags
    val repositoryUrl: String = "",
    val buildStatus: String = "Waiting", // Waiting, Building, Success, Failed
    val notes: String = "",
    val favorite: Boolean = false,
    val archived: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String,
    val category: String = "General",
    val tags: String = "",
    val favorite: Boolean = false,
    val pinned: Boolean = false,
    val archived: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "prompts")
data class PromptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String,
    val category: String, // Android, Web, AI Assistant, Bot, API, CMS, SaaS
    val favorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "templates")
data class TemplateEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val category: String,
    val isBuiltIn: Boolean = false,
    val structureJson: String = "{}",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "builds")
data class BuildEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val projectName: String,
    val status: String, // Waiting, Building, Success, Failed
    val log: String = "",
    val apkPath: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "settings")
data class SettingsEntity(
    @PrimaryKey val key: String,
    val value: String
)

@Entity(tableName = "github_repositories")
data class GithubRepositoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String = "",
    val visibility: String = "public", // public, private
    val url: String = "",
    val branchesJson: String = "[]",
    val commitsJson: String = "[]",
    val releasesJson: String = "[]",
    val workflowStatus: String = "Unknown"
)

@Entity(tableName = "providers")
data class ProviderEntity(
    @PrimaryKey val id: String, // e.g. "gemini", "openai", "ollama", "openrouter", "custom"
    val providerName: String,
    val apiKey: String,
    val baseUrl: String,
    val modelName: String,
    val isActive: Boolean = false
)
