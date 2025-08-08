package com.example.cats.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.example.cats.R
import com.example.cats.ui.components.AppScaffold
import com.example.cats.ui.screens.catdetail.CatDetailScreen
import com.example.cats.ui.screens.catdetail.CatDetailViewModel
import com.example.cats.ui.screens.catdetail.DetailsFavoriteAction
import com.example.cats.ui.screens.favorites.FavoritesScreen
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
    navigation<Graphs.AppGraph>(startDestination = Screens.CatsList) {
        fun navigateToDetails(
            id: String,
            imageUrl: String,
            breedName: String,
            breedDescription: String,
            temperament: String,
            origin: String,
            lifeSpan: String,
            weight: String,
            isFavorite: Boolean
        ) {
            navController.navigate(
                Screens.CatDetails(
                    id = id,
                    imageUrl = imageUrl,
                    breedName = breedName,
                    breedDescription = breedDescription,
                    temperament = temperament,
                    origin = origin,
                    lifeSpan = lifeSpan,
                    weight = weight,
                    isFavorite = isFavorite
                )
            )
        }
        composable<Screens.CatsList> {
            AppScaffold(
                navController = navController,
                title = stringResource(id = R.string.title_cats)
            ) { paddingModifier ->
                Box(modifier = paddingModifier) {
                    HomeScreen(
                        viewModel = koinViewModel<HomeViewModel>(),
                        onNavigateToCatDetails = { id, imageUrl, breedName, breedDescription, temperament, origin, lifeSpan, weight ->
                            navigateToDetails(
                                id = id,
                                imageUrl = imageUrl,
                                breedName = breedName,
                                breedDescription = breedDescription,
                                temperament = temperament,
                                origin = origin,
                                lifeSpan = lifeSpan,
                                weight = weight,
                                isFavorite = false
                            )
                        }
                    )
                }
            }
        }

        composable<Screens.Favorites> {
            AppScaffold(
                navController = navController,
                title = stringResource(id = R.string.title_favourites)
            ) { paddingModifier ->
                Box(modifier = paddingModifier) {
                    FavoritesScreen(
                        onCatClicked = { cat ->
                            val breed = cat.breeds.firstOrNull()
                            navigateToDetails(
                                id = cat.id,
                                imageUrl = cat.url,
                                breedName = breed?.name ?: "Unknown Breed",
                                breedDescription = breed?.description ?: "",
                                temperament = breed?.temperament ?: "",
                                origin = breed?.origin ?: "",
                                lifeSpan = breed?.life_span ?: "",
                                weight = breed?.weight?.metric ?: "",
                                isFavorite = true
                            )
                        }
                    )
                }
            }
        }

        composable<Screens.CatDetails> {
            val vm = koinViewModel<CatDetailViewModel>()
            AppScaffold(
                navController = navController,
                title = vm.viewData.breedName.collectAsStateWithLifecycle().value,
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            androidx.compose.material.icons.Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(id = R.string.cd_back)
                        )
                    }
                },
                actions = {
                    DetailsFavoriteAction(vm)
                },
                showBottomBar = false
            ) { paddingModifier ->
                Box(modifier = paddingModifier) {
                    CatDetailScreen(
                        viewModel = vm,
                        navController = navController
                    )
                }
            }
        }
    }
}