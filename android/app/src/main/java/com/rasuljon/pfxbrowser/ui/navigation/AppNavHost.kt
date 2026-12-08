package com.rasuljon.pfxbrowser.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.rasuljon.pfxbrowser.ui.screens.VaultScreen
import com.rasuljon.pfxbrowser.ui.screens.BrowserScreen
import com.rasuljon.pfxbrowser.ui.screens.BookmarksScreen
import com.rasuljon.pfxbrowser.ui.screens.HistoryScreen
import com.rasuljon.pfxbrowser.ui.screens.SettingsScreen
import com.rasuljon.pfxbrowser.ui.screens.CertDetailScreen

object Routes {
    const val VAULT = "vault"
    const val BROWSER = "browser"
    const val BOOKMARKS = "bookmarks"
    const val HISTORY = "history"
    const val SETTINGS = "settings"
    const val CERT_DETAIL = "cert_detail/{id}"
    fun certDetail(id: String) = "cert_detail/$id"
}

@Composable
fun AppNavHost(navController: NavHostController, modifier: Modifier = Modifier) {
    NavHost(navController = navController, startDestination = Routes.VAULT, modifier = modifier) {
        composable(Routes.VAULT) { VaultScreen(navController) }
        composable(Routes.BROWSER) { BrowserScreen(navController) }
        composable(Routes.BOOKMARKS) { BookmarksScreen(navController) }
        composable(Routes.HISTORY) { HistoryScreen(navController) }
        composable(Routes.SETTINGS) { SettingsScreen(navController) }
        composable(Routes.CERT_DETAIL) { backStack ->
            val id = backStack.arguments?.getString("id") ?: return@composable
            CertDetailScreen(navController, id)
        }
    }
}