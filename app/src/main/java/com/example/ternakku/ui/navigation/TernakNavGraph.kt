package com.example.ternakku.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.ui.components.LoadingBox
import com.example.ternakku.ui.screens.HewanDetailScreen
import com.example.ternakku.ui.screens.HewanFormScreen
import com.example.ternakku.ui.screens.HewanListScreen
import com.example.ternakku.ui.screens.LoginScreen
import com.example.ternakku.ui.screens.RegisterScreen
import com.example.ternakku.ui.viewmodel.AppViewModelProvider
import com.example.ternakku.ui.viewmodel.SessionState
import com.example.ternakku.ui.viewmodel.SessionViewModel
import kotlinx.coroutines.flow.Flow

@Composable
fun TernakNavGraph(
    sessionExpired: Flow<Unit>,
    navController: NavHostController = rememberNavController(),
    sessionViewModel: SessionViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val session by sessionViewModel.state.collectAsState()

    // Token ditolak server (kadaluarsa) -> paksa kembali ke Login.
    LaunchedEffect(Unit) {
        sessionExpired.collect { navController.goToLogin() }
    }

    if (session == SessionState.CHECKING) {
        LoadingBox()
        return
    }

    // Tujuan awal ditentukan sekali saja (auto-login bila token masih tersimpan).
    val startDestination = remember {
        if (session == SessionState.LOGGED_IN) Routes.HOME else Routes.LOGIN
    }

    NavHost(navController = navController, startDestination = startDestination) {
        composable(Routes.LOGIN) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onNavigateToRegister = { navController.navigate(Routes.REGISTER) },
            )
        }
        composable(Routes.REGISTER) {
            RegisterScreen(
                onBack = { navController.popBackStack() },
                onRegistered = { navController.popBackStack() },
            )
        }
        composable(Routes.HOME) {
            HewanListScreen(
                onAddClick = { navController.navigate(Routes.form()) },
                onItemClick = { navController.navigate(Routes.detail(it)) },
                onLoggedOut = { navController.goToLogin() },
            )
        }
        composable(
            Routes.DETAIL,
            arguments = listOf(navArgument(Routes.ARG_ID) { type = NavType.IntType }),
        ) {
            HewanDetailScreen(
                onBack = { navController.popBackStack() },
                onEdit = { navController.navigate(Routes.form(it)) },
            )
        }
        composable(
            Routes.FORM,
            arguments = listOf(navArgument(Routes.ARG_ID) { type = NavType.IntType; defaultValue = -1 }),
        ) {
            HewanFormScreen(
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() },
            )
        }
    }
}

private fun NavHostController.goToLogin() {
    if (currentDestination?.route == Routes.LOGIN) return
    navigate(Routes.LOGIN) {
        popUpTo(graph.id) { inclusive = true }
        launchSingleTop = true
    }
}
