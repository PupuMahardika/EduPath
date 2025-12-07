package com.example.edupath.navigation

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.NavType
import com.example.edupath.screens.*
import com.example.edupath.viewmodel.ExploreViewModel
import com.example.edupath.viewmodel.MyMaterialsViewModel

@Composable
fun NavGraph(
    navController: NavHostController
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf(0) }
    var capturedImageUri by remember { mutableStateOf<String?>(null) }

    NavHost(
        navController = navController,
        startDestination = Screen.Onboarding.route
    ) {
        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Login.route) {
            LoginScreen(
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route)
                },
                onNavigateToDashboard = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Dashboard.route) {
            LaunchedEffect(Unit) {
                selectedTab = 0
            }

            DashboardScreen(
                onNavigateToExplore = {
                    navController.navigate(Screen.Explore.route)
                },
                onNavigateToMyMaterials = {
                    navController.navigate(Screen.MyMaterials.route)
                },
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it }
            )
        }

        composable(Screen.Explore.route) {
            val exploreViewModel = remember { ExploreViewModel(context) }

            ExploreScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToUpload = {
                    capturedImageUri = null
                    navController.navigate(Screen.Upload.route)
                },
                onNavigateToViewMaterial = { materialId ->
                    navController.navigate(Screen.ViewMaterial.createRoute(materialId))
                },
                viewModel = exploreViewModel
            )
        }

        composable(Screen.MyMaterials.route) {
            LaunchedEffect(Unit) {
                selectedTab = 2
            }

            val myMaterialsViewModel = remember { MyMaterialsViewModel(context) }

            MyMaterialsScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToViewMaterial = { materialId ->
                    navController.navigate(Screen.ViewMaterial.createRoute(materialId))
                },
                onNavigateToUpload = {
                    capturedImageUri = null
                    navController.navigate(Screen.Upload.route)
                },
                viewModel = myMaterialsViewModel
            )
        }

        composable(Screen.Upload.route) {
            UploadScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToCamera = {
                    navController.navigate(Screen.UploadCamera.route)
                },
                capturedImageUri = capturedImageUri
            )
        }

        composable(Screen.UploadCamera.route) {
            UploadCameraScreen(
                onNavigateBack = { imageUri ->
                    capturedImageUri = imageUri
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Screen.ViewMaterial.route,
            arguments = listOf(
                navArgument("materialId") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val materialId = backStackEntry.arguments?.getString("materialId") ?: ""
            ViewMaterialScreen(
                materialId = materialId,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}