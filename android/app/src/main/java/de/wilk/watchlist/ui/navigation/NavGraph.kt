package de.wilk.watchlist.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import de.wilk.watchlist.data.UserSession
import de.wilk.watchlist.ui.addtitle.AddTitleScreen
import de.wilk.watchlist.ui.detail.WatchlistDetailScreen
import de.wilk.watchlist.ui.home.HomeScreen
import de.wilk.watchlist.ui.overview.WatchlistOverviewScreen
import de.wilk.watchlist.ui.profile.ProfileSelectScreen

@Composable
fun WatchlistNavGraph(navController: NavHostController = rememberNavController()) {
    val startDestination = if (UserSession.userId != null) Routes.HOME else Routes.PROFILE_SELECT

    NavHost(navController = navController, startDestination = startDestination) {

        composable(Routes.PROFILE_SELECT) {
            ProfileSelectScreen(
                onSelected = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.PROFILE_SELECT) { inclusive = true }
                    }
                },
            )
        }

        composable(Routes.HOME) {
            HomeScreen(
                onNavigateToOverview = { category -> navController.navigate(Routes.overview(category)) },
                onNavigateToAdd = { category -> navController.navigate(Routes.addTitle(category)) },
                onSwitchProfile = {
                    UserSession.userId = null
                    navController.navigate(Routes.PROFILE_SELECT) {
                        popUpTo(Routes.HOME) { inclusive = true }
                    }
                },
            )
        }

        composable(
            route = Routes.OVERVIEW,
            arguments = listOf(navArgument("category") { type = NavType.StringType }),
        ) { backStackEntry ->
            val category = backStackEntry.arguments?.getString("category") ?: return@composable
            WatchlistOverviewScreen(
                category = category,
                onBack = { navController.popBackStack(Routes.HOME, inclusive = false) },
                onOpenList = { watchlistId, watchlistName ->
                    navController.navigate(Routes.detail(category, watchlistId, watchlistName))
                },
            )
        }

        composable(
            route = Routes.DETAIL,
            arguments = listOf(
                navArgument("category") { type = NavType.StringType },
                navArgument("watchlistId") { type = NavType.StringType },
                navArgument("watchlistName") { type = NavType.StringType },
            ),
        ) { backStackEntry ->
            val category = backStackEntry.arguments?.getString("category") ?: return@composable
            val rawId = backStackEntry.arguments?.getString("watchlistId")
            val watchlistId = rawId?.takeIf { it != Routes.NO_LIST }?.toLongOrNull()
            val watchlistName = backStackEntry.arguments?.getString("watchlistName")
                ?.let { android.net.Uri.decode(it) } ?: ""
            WatchlistDetailScreen(
                category = category,
                watchlistId = watchlistId,
                watchlistName = watchlistName,
                onBack = { navController.popBackStack(Routes.overview(category), inclusive = false) },
            )
        }

        composable(
            route = Routes.ADD_TITLE,
            arguments = listOf(navArgument("category") { type = NavType.StringType }),
        ) { backStackEntry ->
            val category = backStackEntry.arguments?.getString("category") ?: return@composable
            AddTitleScreen(
                initialCategory = category,
                onBack = { navController.popBackStack(Routes.HOME, inclusive = false) },
            )
        }
    }
}
