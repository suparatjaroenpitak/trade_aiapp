package com.aitrade.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import com.aitrade.app.presentation.auth.LoginScreen
import com.aitrade.app.presentation.auth.RegisterScreen

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Routes.AUTH_GRAPH,
    ) {
        navigation(
            route = Routes.AUTH_GRAPH,
            startDestination = Routes.LOGIN,
        ) {
            composable(Routes.LOGIN) {
                LoginScreen(
                    onNavigateToRegister = {
                        navController.navigate(Routes.REGISTER)
                    },
                    onLoginSuccess = {
                        navController.navigate(Routes.MAIN_GRAPH) {
                            popUpTo(Routes.AUTH_GRAPH) { inclusive = true }
                        }
                    },
                )
            }
            composable(Routes.REGISTER) {
                RegisterScreen(
                    onNavigateToLogin = {
                        navController.popBackStack()
                    },
                    onRegisterSuccess = {
                        navController.popBackStack()
                    },
                )
            }
        }

        navigation(
            route = Routes.MAIN_GRAPH,
            startDestination = Routes.DASHBOARD,
        ) {
            composable(Routes.DASHBOARD) {
                // Placeholder - Phase 2
            }
        }
    }
}
