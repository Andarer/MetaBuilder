package com.andarer.metabuilder.feature_dashboard

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.andarer.metabuilder.R
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import com.andarer.metabuilder.core.model.*
import com.andarer.metabuilder.core.navigation.Screen
import com.andarer.metabuilder.core.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: MainViewModel,
    onNavigate: (Screen) -> Unit
) {
    val context = LocalContext.current
    val projects by viewModel.filteredProjects.collectAsState()
    val builds by viewModel.allBuilds.collectAsState()
    
    // Calculations for stats representing real repository-driven data
    val totalProjsCount = projects.size
    val activeProjsCount = projects.filter { it.buildStatus == "Building" || it.buildStatus == "Waiting" }.size
    val successfulBuildsCount = builds.filter { it.status == "Success" }.size
    
    var showCreateDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("dashboard_screen_root")
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // App header banner
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = stringResource(R.string.slogan),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                }
            }
        }

        // Stats Row Widget Grid
        item {
            Text(
                text = "Stats Overhead",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatCard(
                    title = stringResource(R.string.total_projects),
                    value = "$totalProjsCount",
                    icon = Icons.Default.Folder,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = stringResource(R.string.active_projects),
                    value = "$activeProjsCount",
                    icon = Icons.Default.Category,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = stringResource(R.string.build_statistics),
                    value = "$successfulBuildsCount",
                    icon = Icons.Default.Build,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Quick Actions Scroll
        item {
            Text(
                text = stringResource(R.string.quick_actions),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickActionItem(
                    label = stringResource(R.string.create_project_action),
                    icon = Icons.Default.Add,
                    testTag = "action_create_project",
                    modifier = Modifier.weight(1f)
                ) { showCreateDialog = true }
                QuickActionItem(
                    label = stringResource(R.string.open_builder_action),
                    icon = Icons.Default.AutoAwesome,
                    testTag = "action_open_builder",
                    modifier = Modifier.weight(1f)
                ) { onNavigate(Screen.AIBuilder) }
                QuickActionItem(
                    label = stringResource(R.string.start_build_action),
                    icon = Icons.Default.PlayArrow,
                    testTag = "action_start_build",
                    modifier = Modifier.weight(1f)
                ) { onNavigate(Screen.BuildCenter) }
            }
        }

        // Ecosystem Explorer Widget
        item {
            val languageMode by viewModel.languageState.collectAsState()
            val isRussian = languageMode == "ru"
            
            var selectedEcoTab by remember { mutableStateOf("shared") }
            var showCodePreview by remember { mutableStateOf(false) }

            Text(
                text = if (isRussian) "Экосистема MetaBuilder" else "MetaBuilder Ecosystem Explorer",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 8.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = if (isRussian) "Исследуйте исходный код проекта и архитектуру прямо на смартфоне:" else "Inspect actual ecosystem structures & files directly on hand:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                    )

                    // Horizontal tab list
                    val tabs = listOf(
                        Triple("shared", "shared/", Icons.Default.Share),
                        Triple("devops", ".github/", Icons.Default.Build),
                        Triple("agents", "agents/", Icons.Default.Face),
                        Triple("marketplace", "market/", Icons.Default.ShoppingBag),
                        Triple("website", "website/", Icons.Default.Language)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        tabs.forEach { (id, label, icon) ->
                            FilterChip(
                                selected = selectedEcoTab == id,
                                onClick = {
                                    selectedEcoTab = id
                                    showCodePreview = false
                                },
                                label = { Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(12.dp)) },
                                shape = RoundedCornerShape(8.dp)
                            )
                        }
                    }

                    // Selected Tab Content Display
                    val title = when (selectedEcoTab) {
                        "shared" -> if (isRussian) "Общий слой контрактов (Shared DTO)" else "Shared Network Contracts Schema"
                        "devops" -> if (isRussian) "CI/CD воркфлоу сборщика пакетов" else "DevOps Build Pipelines & Configs"
                        "agents" -> if (isRussian) "Конфигурация поведения AI Агентов" else "AI Agent Profiles & Prompts"
                        "marketplace" -> if (isRussian) "Загружаемый плагин кастомизации тем" else "Dynamic Marketplace Widgets"
                        else -> if (isRussian) "Веб-интерфейс metabuilder.dev" else "Vite PWA Frontend Portal"
                    }

                    val description = when (selectedEcoTab) {
                        "shared" -> if (isRussian) "Единый DTO-слой и сетевые контракты JSON Schema для 100% согласованности между Android-приложением и Веб-клиентом." else "Unifies JSON schemas, endpoints & models to securely sync Android and web structures."
                        "devops" -> if (isRussian) "Автоматический запуск сборки Gradle APK, тестирования Robolectric и деплоя на хостинг GitHub Pages при любом коммите." else "Declares GitHub Actions workflows to compile Android packages and bundle static Vite bundles."
                        "agents" -> if (isRussian) "Специализированные профили агентов (Архитектор, Компилятор, Тестировщик) с индивидуальными системными инструкциями LLM." else "Declarative directives and strict task-oriented behaviors for AI automation agents."
                        "marketplace" -> if (isRussian) "Пример подключаемого плагинами UI-модуля для изменения цветовых палитр, шрифтов и кастомных плагинов конструктора." else "Allows extending MetaBuilder visually via dynamic themes, widgets and AI plugin integrations."
                        else -> if (isRussian) "Разметка главной страницы веб-портала экосистемы для скачивания пакетов, чтения логов сборок и просмотра вебинары." else "Fast responsive SPA web layout providing visual widgets, analytics dashboard and docs."
                    }

                    val fileName = when (selectedEcoTab) {
                        "shared" -> "shared/models/UnifiedProjectContract.json"
                        "devops" -> ".github/workflows/android-build.yml"
                        "agents" -> "agents/profiles/architect-agent.conf"
                        "marketplace" -> "marketplace/plugins/premium-theme.js"
                        else -> "website/src/pages/Landing.tsx"
                    }

                    val fileCode = when (selectedEcoTab) {
                        "shared" -> """{
  "${'$'}schema": "http://json-schema.org/draft-07/schema#",
  "title": "UnifiedProjectContract",
  "type": "object",
  "properties": {
    "id": { "type": "string", "format": "uuid" },
    "title": { "type": "string" },
    "category": { "type": "string" },
    "buildStatus": { "type": "string" }
  },
  "required": ["id", "title", "category"]
}"""
                        "devops" -> """name: Headless Gradle Assembly
on:
  push:
    branches: [ "main" ]
jobs:
  assemble:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - name: JDK Setup
        uses: actions/setup-java@v3
        with:
          java-version: 17
      - name: Compile Release Package
        run: gradle assembleDebug"""
                        "agents" -> """[AgentProfile]
id = "architect-agent"
role = "Software Architecture Blueprinting"
instructions = "Enforce clean MVVM structures. Match DTO validation rules with shared schemas. Minimize composition overhead."
temperature = 0.2"""
                        "marketplace" -> """export default {
  id: "nebula-dark",
  name: "Nebula Dark Premium Theme",
  colors: {
    primary: "#6200EE",
    secondary: "#03DAC6",
    background: "#121212"
  },
  experimentalFeaturesEnabled: true
}"""
                        else -> """import React from 'react';
export const LandingHero = () => {
  return (
    <div className="bg-slate-900 text-white min-h-screen">
      <h1>Code with MetaBuilder on Hand</h1>
      <p>Continuous deployment directly from your smartphone.</p>
    </div>
  );
};"""
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                        Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "File: $fileName",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        )
                        Button(
                            onClick = { showCodePreview = !showCodePreview },
                            modifier = Modifier.height(32.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp)
                        ) {
                            Icon(
                                if (showCodePreview) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (showCodePreview) (if (isRussian) "Скрыть" else "Hide") else (if (isRussian) "Просмотр" else "Preview"), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Code Viewer Code Block
                    if (showCodePreview) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.Black),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = fileName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.LightGray,
                                        fontFamily = FontFamily.Monospace
                                    )
                                    val clipBoard = LocalClipboardManager.current
                                    val context = LocalContext.current
                                    IconButton(
                                        onClick = {
                                            clipBoard.setText(AnnotatedString(fileCode))
                                            Toast.makeText(context, if (isRussian) "Код скопирован!" else "Code copied!", Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.ContentCopy,
                                            contentDescription = "Copy code",
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                HorizontalDivider(color = Color.DarkGray)
                                Text(
                                    text = fileCode,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF00FF00),
                                    fontFamily = FontFamily.Monospace,
                                    lineHeight = 16.sp,
                                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
                                )
                            }
                        }
                    }
                }
            }
        }

        // Search options
        item {
            var searchStr by remember { mutableStateOf("") }
            OutlinedTextField(
                value = searchStr,
                onValueChange = {
                    searchStr = it
                    viewModel.updateProjectSearch(it)
                },
                modifier = Modifier.fillMaxWidth().testTag("dashboard_search"),
                placeholder = { Text(stringResource(R.string.search_placeholder)) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search icon") },
                shape = RoundedCornerShape(12.dp)
            )
        }

        // Generated Project Status & Deployments Board
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Project Status & Deployment Board",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                TextButton(onClick = { onNavigate(Screen.Projects) }) {
                    Text("View All")
                }
            }
        }

        if (projects.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Box(modifier = Modifier.padding(24.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text("No projects yet. Click Quick Action to produce one!", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        } else {
            items(projects) { item ->
                ProjectStatusCard(
                    project = item,
                    viewModel = viewModel,
                    onTriggerBuild = {
                        viewModel.runAppBuild(item.id, item.title)
                    }
                )
            }
        }
    }

    if (showCreateDialog) {
        var pTitle by remember { mutableStateOf("") }
        var pDesc by remember { mutableStateOf("") }
        var pCat by remember { mutableStateOf("Android") }
        var pTags by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text(stringResource(R.string.create_project_action)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = pTitle,
                        onValueChange = { pTitle = it },
                        label = { Text("Title") },
                        modifier = Modifier.fillMaxWidth().testTag("dialog_title_input")
                    )
                    OutlinedTextField(
                        value = pDesc,
                        onValueChange = { pDesc = it },
                        label = { Text("Description") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = pTags,
                        onValueChange = { pTags = it },
                        label = { Text("Tags") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Select Category", style = MaterialTheme.typography.labelMedium)
                    val categories = listOf("Android", "Website", "Backend")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        categories.forEach { cat ->
                            FilterChip(
                                selected = pCat == cat,
                                onClick = { pCat = cat },
                                label = { Text(cat, fontSize = 11.sp) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (pTitle.isNotBlank()) {
                            viewModel.createProject(pTitle, pDesc, pCat, pTags)
                            showCreateDialog = false
                            Toast.makeText(context, "Project Created!", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.testTag("dialog_confirm_btn")
                ) {
                    Text(stringResource(R.string.confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}

@Composable
fun ProjectStatusCard(
    project: ProjectEntity,
    viewModel: MainViewModel,
    onTriggerBuild: () -> Unit
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val token by viewModel.githubTokenState.collectAsState()
    var isPushing by remember { mutableStateOf(false) }
    var showRepoDialog by remember { mutableStateOf(false) }
    var repoUrlInput by remember { mutableStateOf(project.repositoryUrl) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("project_status_card_${project.id}")
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
        ),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = when (project.buildStatus) {
                "Building" -> MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                "Success" -> Color(0xFF2E7D32).copy(alpha = 0.3f)
                "Failed" -> MaterialTheme.colorScheme.error.copy(alpha = 0.3f)
                else -> MaterialTheme.colorScheme.outlineVariant
            }
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = project.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = project.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                
                Spacer(modifier = Modifier.width(8.dp))
                
                SuggestionChip(
                    onClick = {},
                    label = { Text(project.category, fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    modifier = Modifier.height(28.dp),
                    colors = SuggestionChipDefaults.suggestionChipColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        labelColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    val statusLabel = when (project.buildStatus) {
                        "Waiting", "Generation" -> stringResource(R.string.status_generation)
                        "Building", "Compilation" -> stringResource(R.string.status_compilation)
                        "Success", "Ready" -> stringResource(R.string.status_ready)
                        else -> stringResource(R.string.status_failed)
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = when (project.buildStatus) {
                                "Success", "Ready" -> Icons.Default.CheckCircle
                                "Building", "Compilation" -> Icons.Default.Sync
                                "Failed" -> Icons.Default.Error
                                else -> Icons.Default.Build
                            },
                            contentDescription = "Build status icon",
                            tint = when (project.buildStatus) {
                                "Success", "Ready" -> Color(0xFF2E7D32)
                                "Building", "Compilation" -> MaterialTheme.colorScheme.primary
                                "Failed" -> MaterialTheme.colorScheme.error
                                else -> Color.Gray
                            },
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Status: $statusLabel",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = when (project.buildStatus) {
                                "Success", "Ready" -> Color(0xFF2E7D32)
                                "Building", "Compilation" -> MaterialTheme.colorScheme.primary
                                "Failed" -> MaterialTheme.colorScheme.error
                                else -> Color.Gray
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    if (project.buildStatus == "Building") {
                        Column {
                            LinearProgressIndicator(
                                modifier = Modifier
                                    .fillMaxWidth(0.9f)
                                    .height(4.dp)
                                    .testTag("build_progress_indicator"),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Compiling and assembling APK package...",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                            )
                        }
                    } else {
                        Text(
                            text = when (project.buildStatus) {
                                "Success" -> "Package fully built. Ready to deploy!"
                                "Failed" -> "Compilation failed. Check logs in Build Center."
                                else -> "Queue ready. Trigger compilation to deploy as a release package."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        )
                    }
                }

                if (project.buildStatus == "Building") {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.primary
                    )
                } else {
                    IconButton(
                        onClick = onTriggerBuild,
                        modifier = Modifier
                            .testTag("trigger_build_${project.id}")
                            .background(
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(12.dp)
                            )
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Trigger Gradle Build",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Link,
                        contentDescription = "Repository URL icon",
                        tint = if (project.repositoryUrl.isNotBlank() || isPushing) MaterialTheme.colorScheme.primary else Color.Gray,
                        modifier = Modifier.size(18.dp)
                    )
                    
                    if (isPushing) {
                        Text(
                            text = "Pushing to GitHub...",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    } else if (project.repositoryUrl.isNotBlank()) {
                        Text(
                            text = project.repositoryUrl,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.clickable {
                                try {
                                    uriHandler.openUri(project.repositoryUrl)
                                    Toast.makeText(context, "Opening Repository...", Toast.LENGTH_SHORT).show()
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Cannot open: ${e.message}", Toast.LENGTH_SHORT).show()
                                }
                            }
                        )
                    } else {
                        Text(
                            text = if (token.isNotBlank()) "Ready to push codebase" else "No GitHub Repository linked",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray,
                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (project.repositoryUrl.isNotBlank() && !isPushing) {
                        IconButton(
                            onClick = {
                                try {
                                    uriHandler.openUri(project.repositoryUrl)
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Invalid link: ${project.repositoryUrl}", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowForward,
                                contentDescription = "Open repository link",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    if (token.isNotBlank() && project.repositoryUrl.isBlank() && !isPushing) {
                        TextButton(
                            onClick = {
                                isPushing = true
                                viewModel.pushProjectToGithub(project.id, project.title, project.description) { url ->
                                    isPushing = false
                                    Toast.makeText(context, "Codebase successfully pushed! Remote repository configured.", Toast.LENGTH_LONG).show()
                                }
                            },
                            modifier = Modifier
                                .testTag("push_codebase_btn_${project.id}")
                                .height(32.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CloudUpload,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Push Codebase",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    TextButton(
                        onClick = {
                            repoUrlInput = project.repositoryUrl
                            showRepoDialog = true
                        },
                        modifier = Modifier
                            .testTag("configure_repo_btn_${project.id}")
                            .height(32.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (project.repositoryUrl.isBlank()) "Link Repo" else "Edit",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    if (showRepoDialog) {
        AlertDialog(
            onDismissRequest = { showRepoDialog = false },
            title = {
                Text(
                    text = "Configure GitHub Repository link",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Enter a repository URL or click auto-generate to produce a simulated remote path.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                    OutlinedTextField(
                        value = repoUrlInput,
                        onValueChange = { repoUrlInput = it },
                        label = { Text("Repository URL") },
                        placeholder = { Text("https://github.com/org/repo") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dialog_repo_url_input"),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                    Button(
                        onClick = {
                            val cleanName = project.title.lowercase().replace(Regex("[^a-z0-9]"), "-").replace(Regex("-+"), "-")
                            repoUrlInput = "https://github.com/myawesomeorg/$cleanName"
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Sync,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "Auto-Generate GitHub Link",
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            fontSize = 12.sp
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updateProject(project.copy(repositoryUrl = repoUrlInput))
                        showRepoDialog = false
                        Toast.makeText(context, "Repository configuration saved!", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.testTag("dialog_repo_confirm_btn")
                ) {
                    Text("Save Link")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRepoDialog = false }) {
                    Text("Dismiss")
                }
            }
        )
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.height(100.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp).fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Column {
                Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                Text(title, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
fun QuickActionItem(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .testTag(testTag)
            .clickable { onClick() }
            .height(84.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier.padding(8.dp).fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = label, tint = MaterialTheme.colorScheme.onSecondaryContainer)
            Spacer(modifier = Modifier.height(4.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, maxLines = 1)
        }
    }
}
