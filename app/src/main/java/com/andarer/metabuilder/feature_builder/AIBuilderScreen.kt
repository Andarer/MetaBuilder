package com.andarer.metabuilder.feature_builder

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.andarer.metabuilder.R
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import com.andarer.metabuilder.core.model.*
import com.andarer.metabuilder.core.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AIBuilderScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val isGenerating by viewModel.aiGenerationLoading.collectAsState()
    val specResult by viewModel.aiSpecResult.collectAsState()
    val providers by viewModel.providers.collectAsState()
    
    var ideaText by remember { mutableStateOf("") }
    val activeProvider = providers.firstOrNull { it.isActive } ?: ProviderEntity(id = "gemini", providerName = "Gemini", apiKey = "", baseUrl = "", modelName = "gemini-1.5-flash", isActive = true)

    var showConfigDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("ai_builder_root")
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // AI Builder Title
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.ai_builder_title),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                IconButton(
                    onClick = { showConfigDialog = true },
                    modifier = Modifier.testTag("provider_config_btn")
                ) {
                    Icon(Icons.Default.Settings, contentDescription = "Provider settings")
                }
            }
        }

        // Active Provider Badge
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Active LLM Model: ${activeProvider.providerName} (${activeProvider.modelName})",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }

        // AI Agents Segment
        item {
            val languageMode by viewModel.languageState.collectAsState()
            val isRussian = languageMode == "ru"
            
            var selectedAgent by remember { mutableStateOf("architect") }
            var selectedTarget by remember { mutableStateOf("spec") }

            Text(
                text = if (isRussian) "Выберите AI Агента для работы:" else "Select Active AI Specialist Agent:",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 4.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))

            // Scrollable row of agents
            val agents = listOf(
                Triple("architect", if (isRussian) "Архитектор" else "Architect", Icons.Default.Face),
                Triple("developer", if (isRussian) "Разработчик" else "Developer", Icons.Default.Code),
                Triple("qa", if (isRussian) "QA Инженер" else "QA / Tester", Icons.Default.CheckCircle),
                Triple("docs", if (isRussian) "Документация" else "Writer / Docs", Icons.Default.List),
                Triple("release", if (isRussian) "Релиз-Агент" else "Deployer", Icons.Default.Build),
                Triple("research", if (isRussian) "Аналитик" else "Research Agent", Icons.Default.Search)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                agents.forEach { (id, label, icon) ->
                    val isSelected = selectedAgent == id
                    Card(
                        modifier = Modifier
                            .width(130.dp)
                            .height(84.dp)
                            .clickable { selectedAgent = id },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        ),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(8.dp).fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                icon,
                                contentDescription = null,
                                tint = if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Agent description label
            val agentDesc = when (selectedAgent) {
                "architect" -> if (isRussian) "Разрабатывает архитектурные планы, DTO схемы и структуры баз данных Room SQLite." else "Architect Agent: Formulates technical blueprints, DTO schemas, and SQLite database relational layouts."
                "developer" -> if (isRussian) "Генерирует готовые шаблоны кода, компоненты Jetpack Compose и Vite/React страницы." else "Developer Agent: Autocompiles complete code templates, Jetpack Compose UI structures, and React bundles."
                "qa" -> if (isRussian) "Создает модульные тесты JUnit/Robolectric и отчеты о покрытии кода тестами." else "QA Agent: Packages unit tests, edge-case assertions, JUnit validation, and bug scanning scenarios."
                "docs" -> if (isRussian) "Создает подробные Markdown описания, разделы README и полноценные API контракты." else "Documentation Agent: Prepares beautiful technical Markdown, full README tutorials, and API endpoint specs."
                "release" -> if (isRussian) "Занимается сборкой дистрибутивов, DevOps сценариями и интеграцией с GitHub Actions." else "Release Agent: Architectures CI/CD Gradle workflows, deployment pipelines, and GitHub Actions scripts."
                else -> if (isRussian) "Сравнивает LLM бенчмарки, анализирует новые фичи и подготавливает тренды развития." else "Research Agent: Inspects model benchmarks, parses complex requirements, and tracks dev milestones."
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(agentDesc, style = MaterialTheme.typography.bodySmall, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = if (isRussian) "Цель генерации:" else "Target Artifact Output Type:",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))

            // Horizontal Scroll of Targets
            val targets = listOf(
                Pair("spec", if (isRussian) "Спецификация" else "Technical ТЗ"),
                Pair("arch", if (isRussian) "Архитектура" else "Architecture Map"),
                Pair("roadmap", if (isRussian) "Дорожная Карта" else "RoadMap"),
                Pair("structure", if (isRussian) "Структура Папок" else "Folder Tree")
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                targets.forEach { (id, label) ->
                    val isSelected = selectedTarget == id
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            selectedTarget = id
                            // Auto populate prompt base on selections!
                            val currentSpecDesc = if (ideaText.isNotBlank()) {
                                // If already contains a prompt, replace the prefix, or just set it
                                ideaText.substringAfter(": ")
                            } else {
                                if (isRussian) "Мое новое мобильное приложение трекера расходов" else "My new Expense Tracker mobile application"
                            }
                            val p = when (id) {
                                "spec" -> if (isRussian) "Разработай детальное техническое задание (ТЗ) для приложения: $currentSpecDesc" else "Generate a complete end-to-end technical specification for app idea: $currentSpecDesc"
                                "arch" -> if (isRussian) "Опиши программную архитектуру, Room SQLite таблицы и DTO схемы для: $currentSpecDesc" else "Detail a production-ready software architecture map including Room SQLite tables & DTO schemas for: $currentSpecDesc"
                                "roadmap" -> if (isRussian) "Создай пошаговую дорожную карту разработки (Roadmap) на 4 спринта для: $currentSpecDesc" else "Create a strict chronological 4-week development roadmap and sprints structure for: $currentSpecDesc"
                                else -> if (isRussian) "Выведи рекомендуемую структуру каталогов репозитория для: $currentSpecDesc" else "Outline the complete modular directory tree structure of repositories for: $currentSpecDesc"
                            }
                            ideaText = p
                        },
                        label = { Text(label, fontSize = 11.sp) }
                    )
                }
            }
        }

        // Main prompt input field
        item {
            OutlinedTextField(
                value = ideaText,
                onValueChange = { ideaText = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .testTag("prompt_input_field"),
                placeholder = { Text(stringResource(R.string.ai_input_placeholder)) },
                shape = RoundedCornerShape(12.dp),
                maxLines = 6
            )
        }

        // Action trigger button
        item {
            Button(
                onClick = {
                    if (ideaText.isNotBlank()) {
                        viewModel.generateProjectSpecification(ideaText)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("generate_spec_btn"),
                enabled = !isGenerating,
                shape = RoundedCornerShape(12.dp)
            ) {
                if (isGenerating) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Analyzing requirements...")
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.generate_spec_btn))
                    }
                }
            }
        }

        // Result Specs Container
        if (specResult.isNotBlank() || isGenerating) {
            item {
                Text(
                    text = "Application Artifacts & Plan",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Technical Specification Output", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            val clipBoard = LocalClipboardManager.current
                            IconButton(onClick = {
                                clipBoard.setText(AnnotatedString(specResult))
                                Toast.makeText(context, "Artifacts copied!", Toast.LENGTH_SHORT).show()
                            }) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Copy text")
                            }
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                        Text(
                            text = specResult,
                            style = MaterialTheme.typography.bodyMedium,
                            fontFamily = FontFamily.Monospace,
                            lineHeight = 20.sp
                        )
                    }
                }
            }
        }
    }

    if (showConfigDialog) {
        var pName by remember { mutableStateOf(activeProvider.providerName) }
        var apiKeyInput by remember { mutableStateOf(activeProvider.apiKey) }
        var endpointInput by remember { mutableStateOf(activeProvider.baseUrl) }
        var activeModel by remember { mutableStateOf(activeProvider.modelName) }

        AlertDialog(
            onDismissRequest = { showConfigDialog = false },
            title = { Text(stringResource(R.string.provider_config)) },
            text = {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = pName,
                            onValueChange = { pName = it },
                            label = { Text("Provider Name") },
                            modifier = Modifier.fillMaxWidth().testTag("prov_name_input")
                        )
                        OutlinedTextField(
                            value = apiKeyInput,
                            onValueChange = { apiKeyInput = it },
                            label = { Text("API Key") },
                            modifier = Modifier.fillMaxWidth().testTag("prov_key_input")
                        )
                        OutlinedTextField(
                            value = endpointInput,
                            onValueChange = { endpointInput = it },
                            label = { Text("Base URL endpoint") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = activeModel,
                            onValueChange = { activeModel = it },
                            label = { Text("Model Name") },
                            modifier = Modifier.fillMaxWidth().testTag("prov_model_input")
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val toSave = activeProvider.copy(
                            providerName = pName,
                            apiKey = apiKeyInput,
                            baseUrl = endpointInput,
                            modelName = activeModel,
                            isActive = true
                        )
                        viewModel.saveProvider(toSave)
                        showConfigDialog = false
                        Toast.makeText(context, "Provider preferences locked in Keystore!", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.testTag("save_config_btn")
                ) {
                    Text(stringResource(R.string.save))
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfigDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}
