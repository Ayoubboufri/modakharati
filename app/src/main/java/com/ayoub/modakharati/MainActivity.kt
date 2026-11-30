package com.ayoub.modakharati

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.ayoub.modakharati.ui.MainViewModel
import com.ayoub.modakharati.ui.screens.DivisionScreen
import com.ayoub.modakharati.ui.screens.ExpensesScreen
import com.ayoub.modakharati.ui.screens.HomeScreen
import com.ayoub.modakharati.ui.screens.IncomeScreen
import com.ayoub.modakharati.ui.screens.PlannerScreen
import com.ayoub.modakharati.ui.screens.SettingsScreen
import com.ayoub.modakharati.ui.theme.ModakharatiTheme

object Routes {
    const val HOME = "home"
    const val INCOME = "income"
    const val DIVISION = "division"
    const val PLANNER = "planner"
    const val EXPENSES = "expenses"
    const val SETTINGS = "settings"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ModakharatiTheme {
                val vm: MainViewModel = viewModel()
                val language by vm.language.collectAsState()

                // Apply the chosen app language (Arabic RTL / English LTR).
                LaunchedEffect(language) {
                    val current = AppCompatDelegate.getApplicationLocales().toLanguageTags()
                    if (current != language) {
                        AppCompatDelegate.setApplicationLocales(
                            LocaleListCompat.forLanguageTags(language)
                        )
                    }
                }

                ModakharatiApp(vm)
            }
        }
    }
}

@Composable
fun ModakharatiApp(vm: MainViewModel) {
    val navController = rememberNavController()
    Scaffold(
        bottomBar = { ModakharatiBottomBar(navController) }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(padding)
        ) {
            composable(Routes.HOME) { HomeScreen(vm, navController) }
            composable(Routes.INCOME) { IncomeScreen(vm) }
            composable(Routes.DIVISION) { DivisionScreen(vm) }
            composable(Routes.PLANNER) { PlannerScreen(vm) }
            composable(Routes.EXPENSES) { ExpensesScreen(vm) }
            composable(Routes.SETTINGS) { SettingsScreen(vm) }
        }
    }
}

@Composable
fun ModakharatiBottomBar(navController: NavHostController) {
    val items = listOf(
        Triple(Routes.HOME, R.string.nav_home, "🏠"),
        Triple(Routes.DIVISION, R.string.nav_division, "🪙"),
        Triple(Routes.PLANNER, R.string.nav_planner, "📅"),
        Triple(Routes.EXPENSES, R.string.nav_expenses, "🧾"),
        Triple(Routes.SETTINGS, R.string.nav_settings, "⚙️")
    )
    val backStack by navController.currentBackStackEntryAsState()
    val current = backStack?.destination?.route
    NavigationBar {
        items.forEach { (route, labelRes, emoji) ->
            NavigationBarItem(
                selected = current == route,
                onClick = {
                    navController.navigate(route) {
                        popUpTo(Routes.HOME) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = { Text(text = emoji) },
                label = { Text(stringResource(labelRes)) }
            )
        }
    }
}
