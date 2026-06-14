package com.andarer.metabuilder

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.andarer.metabuilder.core.localization.LocalizedApp
import com.andarer.metabuilder.core.navigation.Screen
import com.andarer.metabuilder.core.theme.MyApplicationTheme
import com.andarer.metabuilder.core.viewmodel.MainViewModel
import com.andarer.metabuilder.feature_dashboard.DashboardScreen
import com.andarer.metabuilder.feature_projects.ProjectsScreen
import com.andarer.metabuilder.feature_builder.AIBuilderScreen
import com.andarer.metabuilder.feature_builds.BuildCenterScreen
import com.andarer.metabuilder.feature_notes.NotesIdeasScreen
import com.andarer.metabuilder.feature_notes.TemplatesScreen
import com.andarer.metabuilder.feature_github.GitHubScreen
import com.andarer.metabuilder.feature_settings.SettingsScreen
import com.andarer.metabuilder.feature_settings.AboutScreen
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // Instantiate our MainViewModel
            val mainViewModel: MainViewModel = viewModel()
            
            val themeMode by mainViewModel.themeState.collectAsState()
            val languageMode by mainViewModel.languageState.collectAsState()

            val isDark = when (themeMode) {
                "LIGHT" -> false
                "DARK" -> true
                else -> isSystemInDarkTheme()
            }

            // Wrap in runtime localizer
            LocalizedApp(languageCode = languageMode) {
                MyApplicationTheme(darkTheme = isDark) {
                    MainAppShell(viewModel = mainViewModel)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppShell(viewModel: MainViewModel) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Dashboard) }

    // Navigation Drawer items
    val drawerItems = listOf(
        NavigationItem(Screen.Dashboard, stringResource(R.string.nav_dashboard), Icons.Default.Dashboard),
        NavigationItem(Screen.Projects, stringResource(R.string.nav_projects), Icons.Default.Folder),
        NavigationItem(Screen.AIBuilder, stringResource(R.string.nav_ai_builder), Icons.Default.AutoAwesome),
        NavigationItem(Screen.BuildCenter, stringResource(R.string.nav_build_center), Icons.Default.Build),
        NavigationItem(Screen.Notes, stringResource(R.string.nav_notes), Icons.Default.Book),
        NavigationItem(Screen.Templates, stringResource(R.string.nav_templates), Icons.Default.Category),
        NavigationItem(Screen.GitHub, stringResource(R.string.nav_github), Icons.Default.Cloud),
        NavigationItem(Screen.Settings, stringResource(R.string.nav_settings), Icons.Default.Settings),
        NavigationItem(Screen.About, stringResource(R.string.nav_about), Icons.Default.Info)
    )

    // Bottom Navigation items (Top 5 primary categories as described by user specification)
    val bottomItems = listOf(
        NavigationItem(Screen.Dashboard, stringResource(R.string.nav_dashboard), Icons.Default.Dashboard),
        NavigationItem(Screen.Projects, stringResource(R.string.nav_projects), Icons.Default.Folder),
        NavigationItem(Screen.AIBuilder, stringResource(R.string.nav_ai_builder), Icons.Default.AutoAwesome),
        NavigationItem(Screen.GitHub, stringResource(R.string.nav_github), Icons.Default.Cloud),
        NavigationItem(Screen.Settings, stringResource(R.string.nav_settings), Icons.Default.Settings)
    )

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "MetaBuilder Drawer",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.titleLarge
                )
                HorizontalDivider()
                Spacer(modifier = Modifier.height(12.dp))
                drawerItems.forEach { item ->
                    NavigationDrawerItem(
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) },
                        selected = currentScreen == item.screen,
                        onClick = {
                            currentScreen = item.screen
                            scope.launch { drawerState.close() }
                        },
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                            .testTag("drawer_item_${item.screen.route}")
                    )
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = when (currentScreen) {
                                Screen.Dashboard -> stringResource(R.string.nav_dashboard)
                                Screen.Projects -> stringResource(R.string.nav_projects)
                                Screen.AIBuilder -> stringResource(R.string.nav_ai_builder)
                                Screen.BuildCenter -> stringResource(R.string.nav_build_center)
                                Screen.Notes -> stringResource(R.string.nav_notes)
                                Screen.Templates -> stringResource(R.string.nav_templates)
                                Screen.GitHub -> stringResource(R.string.nav_github)
                                Screen.Settings -> stringResource(R.string.nav_settings)
                                Screen.About -> stringResource(R.string.nav_about)
                            },
                            style = MaterialTheme.typography.titleMedium
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = { scope.launch { drawerState.open() } },
                            modifier = Modifier.testTag("drawer_hamburger_trigger")
                        ) {
                            Icon(Icons.Default.Menu, contentDescription = "Open Navigation Menu")
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(3.dp)
                    )
                )
            },
            bottomBar = {
                // Bottom bar manages the top 5 primary shortcuts as requested
                NavigationBar(
                    modifier = Modifier.fillMaxWidth().testTag("app_bottom_bar")
                ) {
                    bottomItems.forEach { item ->
                        val isSelected = currentScreen == item.screen
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { currentScreen = item.screen },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label, maxLines = 1) },
                            modifier = Modifier.testTag("bottom_tab_${item.screen.route}")
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // Main Switchboard Screen Layout Routing
                when (currentScreen) {
                    Screen.Dashboard -> DashboardScreen(viewModel = viewModel, onNavigate = { currentScreen = it })
                    Screen.Projects -> ProjectsScreen(viewModel = viewModel)
                    Screen.AIBuilder -> AIBuilderScreen(viewModel = viewModel)
                    Screen.BuildCenter -> BuildCenterScreen(viewModel = viewModel)
                    Screen.Notes -> NotesIdeasScreen(viewModel = viewModel)
                    Screen.Templates -> TemplatesScreen(viewModel = viewModel)
                    Screen.GitHub -> GitHubScreen(viewModel = viewModel)
                    Screen.Settings -> SettingsScreen(viewModel = viewModel)
                    Screen.About -> AboutScreen()
                }
            }
        }
    }
}

// Data holder for items
data class NavigationItem(
    val screen: Screen,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)
