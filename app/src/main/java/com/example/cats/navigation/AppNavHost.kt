package com.example.cats.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.example.cats.ui.screens.catdetail.CatDetailScreen
import com.example.cats.ui.screens.catdetail.CatDetailViewModel
import com.example.cats.ui.screens.home.HomeScreen
import com.example.cats.ui.screens.home.HomeViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun AppNavHost(
    navController: NavHostController
) {
    NavHost(
        navController = navController,
        startDestination = Graphs.AppGraph
    ) {
        startGraph(navController)
    }
}

private fun NavGraphBuilder.startGraph(
    navController: NavHostController
) {
    navigation<Graphs.AppGraph>(Screens.Home) {
        composable<Screens.Home> {
            HomeScreen(
                viewModel = koinViewModel<HomeViewModel>(),
                onNavigateToCatDetails = { id, imageUrl, breedName, breedDescription, temperament, origin, lifeSpan, weight ->
                    navController.navigate(
                        Screens.CatDetails(
                            id = id,
                            imageUrl = imageUrl,
                            breedName = breedName,
                            breedDescription = breedDescription,
                            temperament = temperament,
                            origin = origin,
                            lifeSpan = lifeSpan,
                            weight = weight
                        )
                    )
                }
            )
        }

        composable<Screens.CatDetails> {
            CatDetailScreen(
                viewModel = koinViewModel<CatDetailViewModel>(),
                navController = navController
            )
        }
    }
}