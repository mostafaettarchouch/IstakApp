package com.ofppt.istak

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.getValue
import androidx.navigation.compose.currentBackStackEntryAsState
import com.ofppt.istak.ui.screens.auth.LoginScreen
import com.ofppt.istak.ui.screens.formateur.FormateurDashboardScreen
import com.ofppt.istak.ui.screens.stagiaire.StagiaireDashboardScreen
import com.ofppt.istak.ui.theme.IstakTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.foundation.layout.Box
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            IstakTheme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation(viewModel: com.ofppt.istak.viewmodel.SplashViewModel = androidx.hilt.navigation.compose.hiltViewModel()) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    
    val startDestination by viewModel.startDestination.collectAsState()

    if (startDestination == null) {
        // Show Loading/Splash Screen
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    } else {
        // Determine which BottomBar to show
        val isStagiaireRoute = currentRoute in listOf("stagiaire_dashboard", "schedule", "news", "exams", "profile")
        val isFormateurRoute = currentRoute in listOf("formateur_dashboard", "formateur_schedule", "formateur_profile", "absence_entry")

        androidx.compose.material3.Scaffold(
            bottomBar = {
                if (isStagiaireRoute) {
                    com.ofppt.istak.ui.components.BottomNavigationBar(navController = navController)
                } else if (isFormateurRoute) {
                    com.ofppt.istak.ui.components.FormateurBottomNavigationBar(navController = navController)
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = startDestination!!,
                modifier = androidx.compose.ui.Modifier.padding(innerPadding)
            ) {
                composable("login") {
                    LoginScreen(onLoginSuccess = { role ->
                        if (role == "stagiaire") {
                            navController.navigate("stagiaire_dashboard") {
                                popUpTo("login") { inclusive = true }
                            }
                        } else if (role == "formateur") {
                            navController.navigate("formateur_dashboard") {
                                popUpTo("login") { inclusive = true }
                            }
                        }
                    })
                }
                
                // Stagiaire Routes
                composable("stagiaire_dashboard") {
                    StagiaireDashboardScreen(
                        onNavigateToSchedule = { navController.navigate("schedule") }
                    )
                }
                composable("schedule") {
                    com.ofppt.istak.ui.screens.stagiaire.ScheduleScreen()
                }
                composable("news") {
                    com.ofppt.istak.ui.screens.news.NewsScreen()
                }
                composable("exams") {
                    com.ofppt.istak.ui.screens.exams.ExamScheduleScreen()
                }
                composable("profile") {
                    com.ofppt.istak.ui.screens.profile.ProfileScreen(
                        onLogout = {
                            navController.navigate("login") {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    )
                }

                // Formateur Routes
                composable("formateur_dashboard") {
                    // This is now the main Home/Absence Entry screen
                    com.ofppt.istak.ui.screens.formateur.FormateurDashboardScreen(
                        onNavigateToAbsenceEntry = { /* No longer needed as separate screen */ }
                    )
                }
                composable("formateur_schedule") {
                    com.ofppt.istak.ui.screens.formateur.FormateurScheduleScreen()
                }
                composable("formateur_profile") {
                    com.ofppt.istak.ui.screens.formateur.FormateurProfileScreen(
                        onLogout = {
                            navController.navigate("login") {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    )
                }
            }
        }
    }
}
