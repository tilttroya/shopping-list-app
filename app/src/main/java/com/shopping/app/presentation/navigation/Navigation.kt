package com.shopping.app.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.shopping.app.presentation.screens.auth.LoginScreen
import com.shopping.app.presentation.screens.auth.RegisterScreen
import com.shopping.app.presentation.screens.items.ItemsScreen
import com.shopping.app.presentation.screens.lists.ListsScreen

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val LISTS = "lists"
    const val ITEMS = "items/{listId}/{listName}"

    fun items(listId: Int, listName: String) = "items/$listId/$listName"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.LOGIN) {

        composable(Routes.LOGIN) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Routes.LISTS) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onNavigateToRegister = { navController.navigate(Routes.REGISTER) }
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                onRegisterSuccess = {
                    navController.navigate(Routes.LISTS) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onNavigateToLogin = { navController.popBackStack() }
            )
        }

        composable(Routes.LISTS) {
            ListsScreen(
                onNavigateToItems = { listId, listName ->
                    navController.navigate(Routes.items(listId, listName))
                },
                onLogout = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.LISTS) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Routes.ITEMS,
            arguments = listOf(
                navArgument("listId") { type = NavType.IntType },
                navArgument("listName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            ItemsScreen(
                listId = backStackEntry.arguments?.getInt("listId") ?: 0,
                listName = backStackEntry.arguments?.getString("listName") ?: "",
                onBack = { navController.popBackStack() }
            )
        }
    }
}
