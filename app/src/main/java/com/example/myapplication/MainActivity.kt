package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.*
import com.example.myapplication.data.UserSession
import com.example.myapplication.ui.screens.*
import com.example.myapplication.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val context = LocalContext.current
                val navController = rememberNavController()
                val userSession = remember { UserSession(context) }

                // Decidimos el destino inicial considerando el rol de Admin
                val startDest = when {
                    userSession.isAdmin() -> "admin_panel"
                    userSession.isUserLoggedIn() -> "welcome_splash"
                    else -> "splash"
                }

                NavHost(
                    navController = navController,
                    startDestination = startDest
                ) {
                    composable("splash") {
                        SplashScreen(
                            onNavigateToLogin = {
                                navController.navigate("login") {
                                    popUpTo("splash") { inclusive = true }
                                }
                            },
                            onNavigateToMain = {
                                if (userSession.isAdmin()) {
                                    navController.navigate("admin_panel") {
                                        popUpTo("splash") { inclusive = true }
                                    }
                                } else {
                                    navController.navigate("welcome_splash") {
                                        popUpTo("splash") { inclusive = true }
                                    }
                                }
                            }
                        )
                    }

                    composable("welcome_splash") {
                        WelcomeSplashScreen(onFinished = {
                            navController.navigate("main_container") {
                                popUpTo("welcome_splash") { inclusive = true }
                            }
                        })
                    }

                    // VISTA DE ADMIN: Totalmente aislada (Sin barra de navegación inferior)
                    composable("admin_panel") {
                        AdminDashboardScreen(onLogout = {
                            userSession.logout()
                            navController.navigate("login") {
                                popUpTo("admin_panel") { inclusive = true }
                            }
                        })
                    }

                    composable("login") {
                        LoginScreen(
                            onNavigateToMap = {
                                // Redirige según el rol detectado en el login
                                if (userSession.isAdmin()) {
                                    navController.navigate("admin_panel") {
                                        popUpTo("login") { inclusive = true }
                                    }
                                } else {
                                    navController.navigate("welcome_splash") {
                                        popUpTo("login") { inclusive = true }
                                    }
                                }
                            },
                            onNavigateToRegister = { navController.navigate("register") },
                            onNavigateToForgot = { navController.navigate("forgot") }
                        )
                    }

                    composable("register") {
                        RegisterScreen(
                            onBack = { navController.popBackStack() },
                            onNavigateToMap = {
                                navController.navigate("welcome_splash") {
                                    popUpTo("register") { inclusive = true }
                                }
                            }
                        )
                    }

                    composable("forgot") {
                        ForgotPasswordScreen(onBack = { navController.popBackStack() })
                    }

                    composable("main_container") {
                        MainContainerScreen(onLogout = {
                            navController.navigate("login") {
                                popUpTo(0) { inclusive = true }
                            }
                        })
                    }
                }
            }
        }
    }
}
