package com.ofppt.istak.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState

sealed class FormateurBottomNavItem(val route: String, val title: String, val icon: ImageVector) {
    object Dashboard : FormateurBottomNavItem("formateur_dashboard", "Accueil", Icons.Default.Home)
    object Schedule : FormateurBottomNavItem("formateur_schedule", "Emploi", Icons.Default.DateRange)
    object Profile : FormateurBottomNavItem("formateur_profile", "Profil", Icons.Default.Person)
}

@Composable
fun FormateurBottomNavigationBar(navController: NavController) {
    val items = listOf(
        FormateurBottomNavItem.Dashboard,
        FormateurBottomNavItem.Schedule,
        FormateurBottomNavItem.Profile
    )

    NavigationBar {
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route

        items.forEach { item ->
            NavigationBarItem(
                icon = { Icon(item.icon, contentDescription = item.title) },
                label = { Text(item.title) },
                selected = currentRoute == item.route,
                onClick = {
                    navController.navigate(item.route) {
                        navController.graph.startDestinationRoute?.let { route ->
                            popUpTo(route) {
                                saveState = true
                            }
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    }
}
