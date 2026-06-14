package com.andarer.metabuilder.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.andarer.metabuilder.core.model.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        ProjectEntity::class,
        NoteEntity::class,
        PromptEntity::class,
        TemplateEntity::class,
        BuildEntity::class,
        SettingsEntity::class,
        GithubRepositoryEntity::class,
        ProviderEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appDao(): AppDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "metabuilder_database"
                )
                .addCallback(DatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateDatabase(database.appDao())
                }
            }
        }

        private suspend fun populateDatabase(dao: AppDao) {
            // Pre-populate Built-in Technical Templates (Functional architecture outlines)
            dao.insertTemplate(
                TemplateEntity(
                    title = "Notes App",
                    description = "A standard offline-first note-taking app with Room storage and modern Jetpack Compose UI.",
                    category = "Android",
                    isBuiltIn = true,
                    structureJson = "{\"features\":[\"Offline notes\",\"Markdown preview\",\"Tagging support\"],\"architecture\":\"MVVM\"}"
                )
            )
            dao.insertTemplate(
                TemplateEntity(
                    title = "Diary App",
                    description = "Personal logging application with local SQLite encryption, calendar integration, and mood tracking.",
                    category = "Android",
                    isBuiltIn = true,
                    structureJson = "{\"features\":[\"Daily logging\",\"Mood analytics\",\"Calendar grid\"],\"architecture\":\"Clean\"}"
                )
            )
            dao.insertTemplate(
                TemplateEntity(
                    title = "Calculator",
                    description = "Material 3 utility calculator supporting scientific equations and immediate calculation history.",
                    category = "Utility",
                    isBuiltIn = true,
                    structureJson = "{\"features\":[\"Scientific mode\",\"History logs\",\"Theme customization\"]}"
                )
            )
            dao.insertTemplate(
                TemplateEntity(
                    title = "AI Assistant App",
                    description = "Custom chat client using Gemini models for reasoning, translation, and localized summarization.",
                    category = "AI Agent",
                    isBuiltIn = true,
                    structureJson = "{\"features\":[\"Gemini integration\",\"History lists\",\"Context injection\"]}"
                )
            )
            dao.insertTemplate(
                TemplateEntity(
                    title = "Telegram Bot Client",
                    description = "Unified management app to send broadcasts, configure commands, and observe telemetry of custom Telegram bots.",
                    category = "Telegram Bot",
                    isBuiltIn = true,
                    structureJson = "{\"features\":[\"Bot commands configuration\",\"Realtime broadcast\",\"Webhooks tracking\"]}"
                )
            )
            dao.insertTemplate(
                TemplateEntity(
                    title = "Portfolio Website",
                    description = "Highly responsive personal static webpage built with Tailwind CSS and React portfolio components.",
                    category = "Website",
                    isBuiltIn = true,
                    structureJson = "{\"features\":[\"Responsive layout\",\"Animations\",\"Contact form API\"]}"
                )
            )

            // Pre-populate Help System Prompts
            dao.insertPrompt(
                PromptEntity(
                    title = "Android Offline App spec",
                    content = "Create a complete modular product specification for an offline-first Android application. Use MVVM, Kotlin, Jetpack Compose, Room Database, and Hilt. Outline exact package folder structure and entity models.",
                    category = "Android"
                )
            )
            dao.insertPrompt(
                PromptEntity(
                    title = "REST API Backend spec",
                    content = "Generate a production-ready system architecture for a high-performance REST API. Detail technology stack (Ktor/Koa/FastAPI), SQL database model, authentication layers, Docker files, and deployment plans.",
                    category = "Backend"
                )
            )
            dao.insertPrompt(
                PromptEntity(
                    title = "Telegam Broadcast Bot workflow",
                    content = "Create logic specifications for a Telegram Broadcast Bot in Python. Handle subscriber registrations in sqlite, broadcast message queuing, rate-limiting, and error fallback handlers.",
                    category = "AI Assistant"
                )
            )

            // Pre-populate Default AI Provider Configuration
            dao.insertProvider(
                ProviderEntity(
                    id = "gemini",
                    providerName = "Gemini",
                    apiKey = "", // Loaded from BuildConfig at runtime if blank
                    baseUrl = "https://generativelanguage.googleapis.com/",
                    modelName = "gemini-3.5-flash",
                    isActive = true
                )
            )
            dao.insertProvider(
                ProviderEntity(
                    id = "openai",
                    providerName = "OpenAI",
                    apiKey = "",
                    baseUrl = "https://api.openai.com/v1/",
                    modelName = "gpt-4o-mini",
                    isActive = false
                )
            )
            dao.insertProvider(
                ProviderEntity(
                    id = "ollama",
                    providerName = "Ollama (Local)",
                    apiKey = "",
                    baseUrl = "http://localhost:11434/v1/",
                    modelName = "llama3",
                    isActive = false
                )
            )

            // Dynamic Demo content has been completely removed.
            // There are no mock project entities, build entities, or note entities preloaded.
            // That guarantees a clean starting repository-driven environment.
        }
    }
}
