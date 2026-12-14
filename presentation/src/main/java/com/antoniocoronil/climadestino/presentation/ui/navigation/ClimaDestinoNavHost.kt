package com.antoniocoronil.climadestino.presentation.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.antoniocoronil.climadestino.presentation.ui.detail.DetailRoute
import com.antoniocoronil.climadestino.presentation.ui.search.SearchRoute
import kotlinx.serialization.Serializable

@Serializable
data object SearchDestination

@Serializable
data class DetailDestination(val id: Long)

@Composable
fun ClimaDestinoNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = SearchDestination,
        modifier = modifier,
    ) {
        composable<SearchDestination> {
            SearchRoute(
                onLocationClick = { id -> navController.navigate(DetailDestination(id)) },
            )
        }
        composable<DetailDestination> {
            DetailRoute(
                onBack = { navController.popBackStack() },
            )
        }
    }
}
