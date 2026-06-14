package com.andarer.metabuilder.feature_builds

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import com.andarer.metabuilder.R
import com.andarer.metabuilder.core.model.*
import com.andarer.metabuilder.core.viewmodel.MainViewModel

@Composable
fun BuildCenterScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val projects by viewModel.filteredProjects.collectAsState()
    val builds by viewModel.allBuilds.collectAsState()

    var activeProjectForBuild by remember { mutableStateOf<ProjectEntity?>(null) }
    if (activeProjectForBuild == null && projects.isNotEmpty()) {
        activeProjectForBuild = projects.first()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("build_center_root")
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = stringResource(R.string.build_center_title),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            val languageMode by viewModel.languageState.collectAsState()
            val isRussian = languageMode == "ru"
            
            var selectedPlatform by remember { mutableStateOf("android-apk") }
            var showDevOpsYml by remember { mutableStateOf(false) }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = if (isRussian) "Параметры компиляции релиза" else "Build & Release Configuration Hub",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Text(
                        text = if (isRussian) "Шаг 1: Выберите целевую платформу выпуска" else "Step 1: Select compilation architecture target platform",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )

                    // Platform buttons row
                    val platforms = listOf(
                        Pair("android-apk", "Android APK"),
                        Pair("android-aab", "Android AAB"),
                        Pair("web-pwa", "Web (PWA)"),
                        Pair("cloud-sync", "Cloud Backup")
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        platforms.forEach { (id, label) ->
                            val isSelected = selectedPlatform == id
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedPlatform = id },
                                label = { Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                            )
                        }
                    }

                    val platformDesc = when (selectedPlatform) {
                        "android-apk" -> if (isRussian) "Компиляция отладочного и подписанного APK-сертификатом пакета для прямой установки на смартфоны." else "Android Direct Package (APK): Headless build of standard package ready for instant runtime emulator testing."
                        "android-aab" -> if (isRussian) "Генерация универсального Android App Bundle (AAB) для оптимизированной публикации в Google Play Store." else "Android App Bundle (AAB): Generates optimized bundles split by screen densities for Google Play Developer Console."
                        "web-pwa" -> if (isRussian) "Сборка PWA статического веб-расширения с Service Workers для хостинга в облаке или GitHub Pages." else "Web Progressive App (PWA): Bundles static Vite/React templates with automated Webpack / service workers mapping."
                        else -> if (isRussian) "Удаленный запуск бэкапа и синхронизации исходных кодов с серверами облачной инфраструктуры проекта." else "Cloud Workspace Sync: Automates background mirroring of workspace changes to persistent off-site staging clusters."
                    }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = platformDesc,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(10.dp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                    Text(
                        text = if (isRussian) "Шаг 2: Выберите исходный проект" else "Step 2: Select source project to trigger build",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )

                    if (projects.isEmpty()) {
                        Text(
                            text = if (isRussian) "У вас пока не настроено ни одного проекта. Перейдите во вкладку Проекты." else "No active projects configured yet. Navigate to Projects to create one.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    } else {
                        // Select default project if not set
                        if (activeProjectForBuild == null && projects.isNotEmpty()) {
                            activeProjectForBuild = projects.first()
                        }

                        activeProjectForBuild?.let { active ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Folder, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Text(active.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                }
                                SuggestionChip(onClick = {}, label = { Text(active.category) })
                            }
                        }

                        Button(
                            onClick = {
                                activeProjectForBuild?.let { active ->
                                    viewModel.runAppBuild(active.id, "[${selectedPlatform.uppercase()}] " + active.title)
                                    Toast.makeText(context, if (isRussian) "Сборка добавлена в очередь DevOps!" else "Build queued in DevOps Actions pipeline!", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.fillMaxWidth().testTag("compile_project_btn"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isRussian) "Запустить воркфлоу DevOps сборщика" else "Deploy Continuous Integration Actions")
                        }
                    }

                    // View YAML configs link
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isRussian) "Посмотреть GitHub build-workflow" else "Inspect declarative Actions workflow",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        IconButton(
                            onClick = { showDevOpsYml = !showDevOpsYml },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                if (showDevOpsYml) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }

                    if (showDevOpsYml) {
                        val yamlFileName = when (selectedPlatform) {
                            "android-apk", "android-aab" -> ".github/workflows/android-build.yml"
                            "web-pwa" -> ".github/workflows/web-build.yml"
                            else -> ".github/workflows/cloud-sync.yml"
                        }

                        val yamlCode = when (selectedPlatform) {
                            "android-apk", "android-aab" -> """name: Android Release Workflow
on: [push, workflow_dispatch]
jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - name: Setup Java JDK
        uses: actions/setup-java@v3
        with: { java-version: 17 }
      - name: Build APK & AAB Packages
        run: gradle assembleRelease bundleRelease"""
                            "web-pwa" -> """name: React Vite Frontend Build
on: [push]
jobs:
  deploy-github-pages:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - name: Setup NodeJS
        uses: actions/setup-node@v3
        with: { node-version: 18 }
      - name: Install & Compile Web PWA
        run: npm ci && npm run build
      - name: Upload Static Pages
        uses: actions/upload-pages-artifact@v2"""
                            else -> """name: Cloud Workspace Staging Backup
on:
  schedule:
    - cron: '0 0 * * *'
jobs:
  sync:
    runs-on: ubuntu-latest
    steps:
      - name: Synced mirror
        run: rsync -azv ./workspace backup-server:/dest"""
                        }

                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.Black),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(yamlFileName, style = MaterialTheme.typography.labelSmall, color = Color.LightGray, fontFamily = FontFamily.Monospace)
                                    val clipBoard = LocalClipboardManager.current
                                    IconButton(
                                        onClick = {
                                            clipBoard.setText(AnnotatedString(yamlCode))
                                            Toast.makeText(context, if (isRussian) "Скрипт воркфлоу скопирован!" else "Actions code copied to clipboard!", Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(Icons.Default.ContentCopy, contentDescription = "", tint = Color.LightGray, modifier = Modifier.size(14.dp))
                                    }
                                }
                                HorizontalDivider(color = Color.DarkGray)
                                Text(
                                    text = yamlCode,
                                    color = Color(0xFF00FF00),
                                    style = MaterialTheme.typography.bodySmall,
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

        item {
            Text("Compilation & Release History", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
        }

        if (builds.isEmpty()) {
            item {
                Text("No previous compilation attempts logged yet.")
            }
        } else {
            items(builds) { build ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Build #${build.id}: ${build.projectName}", fontWeight = FontWeight.Bold)
                                Text("Status: ${build.status}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                            }
                            if (build.status == "Success") {
                                Button(
                                    onClick = { Toast.makeText(context, "MetaBuilder downloaded ${build.projectName} compiled debug release package!", Toast.LENGTH_SHORT).show() },
                                    modifier = Modifier.height(36.dp).testTag("download_apk_btn")
                                ) {
                                    Text("APK")
                                }
                            }
                        }
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.Black)
                        ) {
                            Text(
                                text = build.log,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF00FF00),
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
