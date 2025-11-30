package com.example.edupath.navigation

sealed class Screen(val route: String) {
    object Onboarding : Screen("onboarding")
    object Login : Screen("login")
    object Register : Screen("register")
    object Dashboard : Screen("dashboard")
    object Explore : Screen("explore")
    object MyMaterials : Screen("my_materials")
    object Upload : Screen("upload")
    object UploadCamera : Screen("upload_camera")
    object ViewMaterial : Screen("view_material/{materialId}") {
        fun createRoute(materialId: String) = "view_material/$materialId"
    }
}