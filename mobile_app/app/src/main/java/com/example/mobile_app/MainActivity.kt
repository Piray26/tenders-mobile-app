package com.example.mobile_app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import com.example.mobile_app.data.AuthApi
import com.example.mobile_app.ui.theme.screens.FavoritesScreen
import com.example.mobile_app.ui.theme.screens.HomeScreen
import com.example.mobile_app.ui.theme.screens.LoginScreen
import com.example.mobile_app.ui.theme.screens.MyTendersScreen
import com.example.mobile_app.ui.theme.screens.NotificationsScreen
import com.example.mobile_app.ui.theme.screens.ProfileScreen
import com.example.mobile_app.ui.theme.screens.RegisterScreen
import com.example.mobile_app.ui.theme.screens.StatsScreen
import com.example.mobile_app.ui.theme.screens.SubscriptionsScreen
import com.example.mobile_app.ui.theme.screens.TenderDetailScreen
import com.example.mobile_app.ui.theme.TenderHubTheme
import com.example.mobile_app.viewmodel.TenderViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: TenderViewModel = viewModel()
            val session by vm.session.collectAsState()
            val darkOverride by vm.darkMode.collectAsState()
            val dark = darkOverride ?: isSystemInDarkTheme()

            TenderHubTheme(darkTheme = dark) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    val activeSession = session
                    key(activeSession != null) {
                        val nav = rememberNavController()
                        NavHost(navController = nav, startDestination = if (activeSession == null) "login" else "home") {
                            if (activeSession == null) {
                                composable("login") {
                                    LoginScreen(
                                        onGoRegister = { nav.navigate("register") },
                                        onLogin = { email, password ->
                                            vm.signIn(AuthApi.login(email, password))
                                        }
                                    )
                                }
                                composable("register") {
                                    RegisterScreen(
                                        onGoLogin = { nav.popBackStack() },
                                        onRegister = { profile, password ->
                                            AuthApi.register(profile, password)
                                            nav.popBackStack()
                                        }
                                    )
                                }
                            } else {
                                composable("home") { HomeScreen(nav, vm) }
                                composable("favorites") { FavoritesScreen(nav, vm) }
                                composable("profile") { ProfileScreen(nav, vm, activeSession.profile) }
                                composable("stats") { StatsScreen(nav, vm) }
                                composable("subscriptions") { SubscriptionsScreen(nav, vm) }
                                composable("mytenders") { MyTendersScreen(nav, vm) }
                                composable("notifications") { NotificationsScreen(nav, vm) }
                                composable(
                                    route = "detail/{tenderId}",
                                    arguments = listOf(navArgument("tenderId") { type = NavType.IntType })
                                ) { backStack ->
                                    TenderDetailScreen(nav, vm, backStack.arguments?.getInt("tenderId") ?: 0)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
