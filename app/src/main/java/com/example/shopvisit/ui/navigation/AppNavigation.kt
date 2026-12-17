package com.example.shopvisit.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.shopvisit.ui.screens.logvisit.LogVisitScreen
import com.example.shopvisit.ui.screens.logvisit.LogVisitViewModel
import com.example.shopvisit.ui.screens.todaysvisits.TodaysVisitsScreen
import com.example.shopvisit.ui.screens.todaysvisits.TodaysVisitsViewModel
import org.koin.androidx.compose.koinViewModel

object Destinations {
    const val TODAYS_VISITS = "todays_visits"
    const val LOG_VISIT = "log_visit"
}

@Composable
fun AppNavigation(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Destinations.TODAYS_VISITS,
        modifier = modifier
    ) {
        composable(Destinations.TODAYS_VISITS) {
            val viewModel: TodaysVisitsViewModel = koinViewModel()
            TodaysVisitsScreen(
                viewModel = viewModel,
                onNavigateToLogVisit = {
                    navController.navigate(Destinations.LOG_VISIT)
                }
            )
        }

        composable(Destinations.LOG_VISIT) {
            val viewModel: LogVisitViewModel = koinViewModel()
            LogVisitScreen(
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
