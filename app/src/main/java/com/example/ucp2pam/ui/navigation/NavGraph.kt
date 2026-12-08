package com.example.ucp2pam.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ucp2pam.data.ServiceLocator
import com.example.ucp2pam.ui.screens.KatalogFormScreen
import com.example.ucp2pam.ui.screens.KatalogListScreen
import com.example.ucp2pam.ui.screens.LoginScreen
import com.example.ucp2pam.ui.screens.RegisterScreen
import kotlinx.coroutines.flow.first

object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val LIST = "katalog"
    const val FORM = "form?id={id}"
    fun form(id: String? = null) = if (id == null) "form" else "form?id=$id"
}

@Composable
fun AppNavGraph() {
    val nav = rememberNavController()

    fun toLogin() = nav.navigate(Routes.LOGIN) {
        popUpTo(nav.graph.id) { inclusive = true }
    }

    NavHost(navController = nav, startDestination = Routes.SPLASH) {
        composable(Routes.SPLASH) {
            LaunchedEffect(Unit) {
                val token = ServiceLocator.tokenStore.token.first()
                val dest = if (token.isNullOrBlank()) Routes.LOGIN else Routes.LIST
                nav.navigate(dest) { popUpTo(Routes.SPLASH) { inclusive = true } }
            }
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        composable(Routes.LOGIN) {
            LoginScreen(
                onLoggedIn = {
                    nav.navigate(Routes.LIST) { popUpTo(Routes.LOGIN) { inclusive = true } }
                },
                onRegister = { nav.navigate(Routes.REGISTER) }
            )
        }
        composable(Routes.REGISTER) {
            RegisterScreen(
                onRegistered = { nav.popBackStack() },
                onBack = { nav.popBackStack() }
            )
        }
        composable(Routes.LIST) {
            KatalogListScreen(
                onAdd = { nav.navigate(Routes.form()) },
                onEdit = { id -> nav.navigate(Routes.form(id)) },
                onLogout = { toLogin() }
            )
        }
        composable(
            route = Routes.FORM,
            arguments = listOf(navArgument("id") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            })
        ) { entry ->
            KatalogFormScreen(
                editId = entry.arguments?.getString("id"),
                onBack = { nav.popBackStack() }
            )
        }
    }
}