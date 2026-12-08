package com.rasuljon.pfxbrowser.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.rasuljon.pfxbrowser.ui.theme.Gold
import com.rasuljon.pfxbrowser.ui.theme.Charcoal

@Composable
fun MainScreen() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    val items = listOf(
        Triple(Routes.VAULT, "Vault", Icons.Filled.Key),
        Triple(Routes.BROWSER, "Browser", Icons.Filled.Language),
        Triple(Routes.BOOKMARKS, "Bookmarks", Icons.Filled.Bookmarks),
        Triple(Routes.HISTORY, "History", Icons.Filled.History),
        Triple(Routes.SETTINGS, "Settings", Icons.Filled.Settings)
    )

    Scaffold(
        containerColor = Charcoal,
        bottomBar = {
            NavigationBar(containerColor = Color(0xFF1C1C1E)) {
                items.forEach { (route, label, icon) ->
                    val selected = currentDestination?.hierarchy?.any { it.route == route } == true
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Gold,
                            selectedTextColor = Gold,
                            unselectedIconColor = Color.Gray,
                            unselectedTextColor = Color.Gray,
                            indicatorColor = Gold.copy(alpha = 0.15f)
                        )
                    )
                }
            }
        }
    ) { padding ->
        AppNavHost(navController = navController)
    }
}