package com.example.cats.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.cats.R
import com.example.cats.navigation.Graphs
import com.example.cats.navigation.Screens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppScaffold(
    navController: NavHostController,
    title: String,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable () -> Unit = {},
    showBottomBar: Boolean = true,
    content: @Composable (Modifier) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = navigationIcon,
                actions = { actions() })
        },
        bottomBar = {
            if (!showBottomBar) {
                return@Scaffold
            }
            val backStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = backStackEntry?.destination?.route
            NavigationBar {
                NavigationBarItem(
                    selected = currentRoute == Screens.CatsList.toString(),
                    onClick = {
                        navController.navigate(Screens.CatsList) {
                            launchSingleTop = true
                            restoreState = true
                            popUpTo(Graphs.AppGraph) {
                                saveState = true
                            }
                        }
                    },
                    icon = {
                        Icon(
                            Icons.Filled.Home,
                            contentDescription = stringResource(id = R.string.nav_all_cd)
                        )
                    },
                    label = { Text(stringResource(id = R.string.nav_all_label)) }
                )
                NavigationBarItem(
                    selected = currentRoute == Screens.Favorites.toString(),
                    onClick = {
                        navController.navigate(Screens.Favorites) {
                            launchSingleTop = true
                            restoreState = true
                            popUpTo(Graphs.AppGraph) {
                                saveState = true
                            }
                        }
                    },
                    icon = {
                        Icon(
                            Icons.Filled.Favorite,
                            contentDescription = stringResource(id = R.string.nav_favourites_cd)
                        )
                    },
                    label = { Text(stringResource(id = R.string.nav_favourites_label)) }
                )
            }
        }
    ) { innerPadding ->
        content(Modifier.padding(innerPadding))
    }
}


