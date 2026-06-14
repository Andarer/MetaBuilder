package com.andarer.metabuilder.core.navigation

sealed class Screen(val route: String) {
    object Dashboard : Screen("dashboard")
    object Projects : Screen("projects")
    object AIBuilder : Screen("ai_builder")
    object BuildCenter : Screen("build_center")
    object Notes : Screen("notes")
    object Templates : Screen("templates")
    object GitHub : Screen("github")
    object Settings : Screen("settings")
    object About : Screen("about")
}
