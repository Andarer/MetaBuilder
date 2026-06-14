package com.andarer.metabuilder.feature_projects

import androidx.compose.runtime.*
import com.andarer.metabuilder.core.model.ProjectEntity
import com.andarer.metabuilder.core.viewmodel.MainViewModel

sealed interface ProjectSubRoute {
    object List : ProjectSubRoute
    class Details(val project: ProjectEntity) : ProjectSubRoute
    object Create : ProjectSubRoute
    class Edit(val project: ProjectEntity) : ProjectSubRoute
}

@Composable
fun ProjectsScreen(viewModel: MainViewModel) {
    var currentSubRoute by remember { mutableStateOf<ProjectSubRoute>(ProjectSubRoute.List) }
    
    // Retrieve the actual live state list to auto-refresh details screens reactively from Room DB
    val rawProjects by viewModel.allProjects.collectAsState()

    when (val route = currentSubRoute) {
        is ProjectSubRoute.List -> {
            ProjectListScreen(
                viewModel = viewModel,
                onProjectClick = { currentSubRoute = ProjectSubRoute.Details(it) },
                onCreateClick = { currentSubRoute = ProjectSubRoute.Create }
            )
        }
        is ProjectSubRoute.Details -> {
            // Hot refresh from active flow mapping
            val liveProject = rawProjects.find { it.id == route.project.id } ?: route.project
            ProjectDetailsScreen(
                project = liveProject,
                viewModel = viewModel,
                onBack = { currentSubRoute = ProjectSubRoute.List },
                onEdit = { currentSubRoute = ProjectSubRoute.Edit(liveProject) }
            )
        }
        is ProjectSubRoute.Create -> {
            CreateProjectScreen(
                viewModel = viewModel,
                onBack = { currentSubRoute = ProjectSubRoute.List }
            )
        }
        is ProjectSubRoute.Edit -> {
            // Hot refresh from active flow mapping
            val liveProject = rawProjects.find { it.id == route.project.id } ?: route.project
            EditProjectScreen(
                project = liveProject,
                viewModel = viewModel,
                onBack = { currentSubRoute = ProjectSubRoute.Details(liveProject) }
            )
        }
    }
}
