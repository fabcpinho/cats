package com.example.cats.ui.screens.favorites

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.cats.R
import com.example.cats.data.model.CatModel
import com.example.cats.ui.screens.composables.CatGrid
import com.example.cats.ui.theme.LocalSpacing
import org.koin.androidx.compose.koinViewModel

@Composable
fun FavoritesScreen(
    onCatClicked: (CatModel) -> Unit,
    viewModel: FavoritesViewModel = koinViewModel()
) {
    val viewData = viewModel.viewData
    val isLoading = viewData.showLoading.collectAsStateWithLifecycle()
    val favoriteCats = viewData.cats.collectAsStateWithLifecycle()
    val avgLifespan = viewData.avgLifespanYears.collectAsStateWithLifecycle()
    val showRateLimit = viewData.showRateLimitMessage.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize()) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(LocalSpacing.current.md),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(LocalSpacing.current.md),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (avgLifespan.value != null) {
                        stringResource(id = R.string.avg_lifespan_value, avgLifespan.value!!)
                    } else {
                        stringResource(id = R.string.avg_lifespan_na)
                    },
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }

        if (favoriteCats.value.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(LocalSpacing.current.lg),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(id = R.string.no_favourites_message),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            CatGrid(
                cats = favoriteCats.value,
                isLoading = isLoading.value,
                isLoadingMore = false,
                hasMoreData = false,
                searchQuery = "",
                showSearchBar = false,
                onSearchQueryChanged = {},
                onCatClicked = onCatClicked,
                onLoadMore = {}
            )
        }
    }

    LaunchedEffect(showRateLimit.value) {
        if (showRateLimit.value) {
            Toast.makeText(context, R.string.toast_rate_limit, Toast.LENGTH_SHORT).show()
            viewModel.viewData.presentShowRateLimitMessage(false)
        }
    }
}
