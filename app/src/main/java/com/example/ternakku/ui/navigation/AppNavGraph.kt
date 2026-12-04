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
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ternakku.ui.ViewModelFactory
import com.example.ternakku.ui.auth.AuthViewModel
import com.example.ternakku.ui.auth.LoginScreen
import com.example.ternakku.ui.hewan.HewanListScreen
import com.example.ternakku.ui.hewan.HewanViewModel

object Routes {
    const val LOGIN = "login"
    const val LIST = "hewan_list"
}

@Composable
fun AppNavGraph(factory: ViewModelFactory) {
    val authViewModel: AuthViewModel = viewModel(factory = factory)
    val loggedIn by authViewModel.isLoggedIn.collectAsState()

    // Selama sesi masih diperiksa, tampilkan loading agar layar login tidak sempat berkedip
    if (loggedIn == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val navController = rememberNavController()
    val startDestination = remember { if (loggedIn == true) Routes.LIST else Routes.LOGIN }

    // Satu sumber kebenaran: status token menentukan layar yang tampil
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

    NavHost(navController = navController, startDestination = startDestination) {
        composable(Routes.LOGIN) {
            LoginScreen(viewModel = authViewModel)
        }
        composable(Routes.LIST) {
            val hewanViewModel: HewanViewModel = viewModel(factory = factory)
            HewanListScreen(
                viewModel = hewanViewModel,
                onAddClick = { /* TODO: ke layar form tambah (langkah berikutnya) */ },
                onItemClick = { /* TODO: ke layar detail (langkah berikutnya) */ },
                onLogout = { authViewModel.logout() }
            )
        }
    }
}