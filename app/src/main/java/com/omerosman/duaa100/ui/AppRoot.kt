package com.omerosman.duaa100.ui

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.omerosman.duaa100.AppContainer
import com.omerosman.duaa100.data.Settings
import com.omerosman.duaa100.reminder.ReminderScheduler
import com.omerosman.duaa100.ui.components.Backgrounds
import com.omerosman.duaa100.ui.components.BackdropHost
import com.omerosman.duaa100.ui.screens.AboutScreen
import com.omerosman.duaa100.ui.screens.FavoritesScreen
import com.omerosman.duaa100.ui.screens.HomeScreen
import com.omerosman.duaa100.ui.screens.ReaderScreen
import com.omerosman.duaa100.ui.screens.SearchScreen
import com.omerosman.duaa100.ui.screens.SectionScreen
import com.omerosman.duaa100.ui.screens.SettingsScreen

object Routes {
    const val HOME = "home"
    const val FAVORITES = "favorites"
    const val SEARCH = "search"
    const val SETTINGS = "settings"
    const val ABOUT = "about"
    fun section(id: Int) = "section/$id"

    /** src: all | fav | s{رقم الباب} */
    fun reader(src: String, start: Int) = "reader/$src/$start"
}

@Composable
fun AppRoot(container: AppContainer, pendingDua: Int?, onPendingConsumed: () -> Unit) {
    val settings by container.prefs.settings.collectAsState(initial = null)
    val s = settings ?: Settings()
    val nav = rememberNavController()
    val context = LocalContext.current
    val navTo: (String) -> Unit = { route -> nav.navigate(route) { launchSingleTop = true } }

    LaunchedEffect(pendingDua) {
        if (pendingDua != null) {
            nav.navigate(Routes.reader("all", pendingDua)) { launchSingleTop = true }
            onPendingConsumed()
        }
    }
    // التأكد من جدولة التذكير بعد التحديث أو إعادة التثبيت
    LaunchedEffect(settings?.reminder) {
        val cur = settings ?: return@LaunchedEffect
        if (cur.reminder) ReminderScheduler.schedule(context, cur.reminderHour, cur.reminderMinute, replace = false)
    }

    BackdropHost(bg = Backgrounds.resolve(s.background), dim = s.glassDim) {
        NavHost(
            navController = nav,
            startDestination = Routes.HOME,
            enterTransition = { fadeIn(tween(260)) },
            exitTransition = { fadeOut(tween(200)) },
            popEnterTransition = { fadeIn(tween(260)) },
            popExitTransition = { fadeOut(tween(200)) },
        ) {
            composable(Routes.HOME) {
                HomeScreen(container, s, navTo)
            }
            composable(
                "section/{id}",
                arguments = listOf(navArgument("id") { type = NavType.IntType }),
            ) { entry ->
                SectionScreen(
                    container, s,
                    sectionId = entry.arguments?.getInt("id") ?: 1,
                    navigate = navTo,
                    onBack = { nav.popBackStack() },
                )
            }
            composable(
                "reader/{src}/{start}",
                arguments = listOf(
                    navArgument("src") { type = NavType.StringType },
                    navArgument("start") { type = NavType.IntType },
                ),
            ) { entry ->
                ReaderScreen(
                    container, s,
                    src = entry.arguments?.getString("src") ?: "all",
                    startId = entry.arguments?.getInt("start") ?: 1,
                    onBack = { nav.popBackStack() },
                )
            }
            composable(Routes.FAVORITES) {
                FavoritesScreen(container, s, navTo) { nav.popBackStack() }
            }
            composable(Routes.SEARCH) {
                SearchScreen(container, s, navTo) { nav.popBackStack() }
            }
            composable(Routes.SETTINGS) {
                SettingsScreen(container, s) { nav.popBackStack() }
            }
            composable(Routes.ABOUT) {
                AboutScreen(container) { nav.popBackStack() }
            }
        }
    }
}
