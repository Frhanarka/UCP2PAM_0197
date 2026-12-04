package com.example.ternakku.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.ui.ViewModelFactory
import com.example.ternakku.ui.auth.AuthViewModel
import com.example.ternakku.ui.auth.LoginScreen
import com.example.ternakku.ui.hewan.HewanDetailScreen
import com.example.ternakku.ui.hewan.HewanDetailViewModel
import com.example.ternakku.ui.hewan.HewanFormScreen
import com.example.ternakku.ui.hewan.HewanFormViewModel
import com.example.ternakku.ui.hewan.HewanListScreen
import com.example.ternakku.ui.hewan.HewanViewModel

object Routes {
    const val LOGIN = "login"
    const val LIST = "hewan_list"
    const val ADD = "hewan_add"
    const val EDIT = "hewan_edit/{id}"
    const val DETAIL = "hewan_detail/{id}"

    fun edit(id: Int) = "hewan_edit/$id"
    fun detail(id: Int) = "hewan_detail/$id"
}

@Composable
fun AppNavGraph(factory: ViewModelFactory) {
    val authViewModel: AuthViewModel = viewModel(factory = factory)
    val loggedIn by authViewModel.isLoggedIn.collectAsState()

    if (loggedIn == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val navController = rememberNavController()
    val startDestination = remember { if (loggedIn == true) Routes.LIST else Routes.LOGIN }

    LaunchedEffect(loggedIn) {
        val current = navController.currentDestination?.route
        if (loggedIn == true && current == Routes.LOGIN) {
            navController.navigate(Routes.LIST) {
                popUpTo(Routes.LOGIN) { inclusive = true }
            }
        } else if (loggedIn == false && current != null && current != Routes.LOGIN) {
            navController.navigate(Routes.LOGIN) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    val idArg = listOf(navArgument("id") { type = NavType.IntType })

    NavHost(navController = navController, startDestination = startDestination) {

        composable(Routes.LOGIN) {
            LoginScreen(viewModel = authViewModel)
        }

        composable(Routes.LIST) {
            val hewanViewModel: HewanViewModel = viewModel(factory = factory)
            HewanListScreen(
                viewModel = hewanViewModel,
                onAddClick = { navController.navigate(Routes.ADD) },
                onItemClick = { id -> navController.navigate(Routes.detail(id)) },
                onLogout = { authViewModel.logout() }
            )
        }

        composable(Routes.ADD) {
            val formViewModel: HewanFormViewModel = viewModel(factory = factory)
            HewanFormScreen(
                viewModel = formViewModel,
                hewanId = null,
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() },
                onLogout = { authViewModel.logout() }
            )
        }

        composable(Routes.EDIT, arguments = idArg) { entry ->
            val id = entry.arguments?.getInt("id") ?: return@composable
            val formViewModel: HewanFormViewModel = viewModel(factory = factory)
            HewanFormScreen(
                viewModel = formViewModel,
                hewanId = id,
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() },
                onLogout = { authViewModel.logout() }
            )
        }

        composable(Routes.DETAIL, arguments = idArg) { entry ->
            val id = entry.arguments?.getInt("id") ?: return@composable
            val detailViewModel: HewanDetailViewModel = viewModel(factory = factory)
            HewanDetailScreen(
                viewModel = detailViewModel,
                hewanId = id,
                onBack = { navController.popBackStack() },
                onEdit = { navController.navigate(Routes.edit(id)) },
                onDeleted = { navController.popBackStack() },
                onLogout = { authViewModel.logout() }
            )
        }
    }
}