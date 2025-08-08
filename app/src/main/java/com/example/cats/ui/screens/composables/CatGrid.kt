package com.example.cats.ui.screens.composables

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.cats.R
import com.example.cats.data.model.CatModel
import com.example.cats.data.repository.CatsRepository
import com.example.cats.utils.SubIdProvider
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import retrofit2.HttpException

@Composable
fun CatGrid(
    modifier: Modifier = Modifier,
    cats: List<CatModel>,
    isLoading: Boolean,
    isLoadingMore: Boolean = false,
    hasMoreData: Boolean = true,
    searchQuery: String,
    showSearchBar: Boolean = true,
    onSearchQueryChanged: (String) -> Unit,
    onCatClicked: (CatModel) -> Unit,
    onLoadMore: () -> Unit = {},
) {
    val gridState = rememberLazyGridState()
    val keyboardController = LocalSoftwareKeyboardController.current

    Column(
        modifier = modifier.fillMaxSize()
    ) {
        if (showSearchBar) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChanged,
                label = { Text(stringResource(id = R.string.search_hint_breed)) },
                leadingIcon = {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = stringResource(id = R.string.search_cd_search)
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChanged("") }) {
                            Icon(
                                Icons.Default.Clear,
                                contentDescription = stringResource(id = R.string.search_cd_clear)
                            )
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { keyboardController?.hide() }),
                singleLine = true
            )
        }

        if (isLoading && cats.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CircularProgressIndicator()
                    Text(
                        text = stringResource(id = R.string.loading_cats),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                state = gridState,
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(cats, key = { it.id }) { cat ->
                    CatGridItem(
                        cat = cat, onCatClicked = { onCatClicked(cat) })
                }

                if (cats.isNotEmpty()) {
                    item(span = { GridItemSpan(3) }) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            when {
                                isLoadingMore -> {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(36.dp),
                                            strokeWidth = 4.dp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = stringResource(id = R.string.loading_more_cats),
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = stringResource(id = R.string.reached_last_item),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                !hasMoreData -> {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = stringResource(id = R.string.cats_no_more_items_title),
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = stringResource(id = R.string.cats_no_more_items_subtitle),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    LaunchedEffect(gridState) {
        snapshotFlow {
            gridState.firstVisibleItemIndex == 0 && gridState.firstVisibleItemScrollOffset == 0
        }.collect { isAtTop ->
            if (isAtTop) {
                keyboardController?.hide()
            }
        }
    }

    LaunchedEffect(gridState, hasMoreData, searchQuery, isLoading, isLoadingMore) {
        snapshotFlow {
            val layoutInfo = gridState.layoutInfo
            val visibleItemsInfo = layoutInfo.visibleItemsInfo

            if (visibleItemsInfo.isEmpty()) {
                Triple(0, 0, 0)
            } else {
                val firstVisibleItem = visibleItemsInfo.first().index
                val visibleItemCount = visibleItemsInfo.size
                val totalItemCount = layoutInfo.totalItemsCount

                Triple(firstVisibleItem, visibleItemCount, totalItemCount)
            }
        }.distinctUntilChanged().collect { (firstVisibleItem, visibleItemCount, totalItemCount) ->
            if (totalItemCount > 0) {
                val lastVisibleItemPlusOne = firstVisibleItem + visibleItemCount
                val endOfCatsIndexPlusOne = cats.size
                val isAtEndOfCats = lastVisibleItemPlusOne >= endOfCatsIndexPlusOne

                if (isAtEndOfCats && !isLoading && !isLoadingMore && hasMoreData && searchQuery.isBlank() && cats.isNotEmpty()) {
                    onLoadMore()
                }
            }
        }
    }

    LaunchedEffect(searchQuery) {
        gridState.scrollToItem(0)
    }
}

@Composable
fun CatGridItem(
    cat: CatModel, onCatClicked: () -> Unit, modifier: Modifier = Modifier
) {
    val repository = koinInject<CatsRepository>()
    val subIdProvider = SubIdProvider
    val scope = rememberCoroutineScope()
    val favoriteIdState = remember(cat.id) { mutableStateOf<Int?>(null) }
    val context = LocalContext.current

    // Do not hit network while scrolling. Use local mapping only.
    LaunchedEffect(cat.id) {
        runCatching {
            favoriteIdState.value = repository.getFavoriteIdForImage(cat.id)
        }
    }
    Card(
        modifier = modifier
            .height(140.dp)
            .clickable { onCatClicked() },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
            ) {
                AsyncImage(
                    model = cat.url,
                    contentDescription = stringResource(id = R.string.cd_cat_image),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp),
                    contentScale = ContentScale.Crop
                )

                IconButton(
                    onClick = {
                        scope.launch {
                            // optimistic UI: flip immediately
                            val previous = favoriteIdState.value
                            if (previous == null) {
                                favoriteIdState.value = -1 // temporary sentinel
                                runCatching {
                                    val newId =
                                        repository.addFavorite(cat.id, subIdProvider.getSubId())
                                    favoriteIdState.value = newId
                                }.onFailure { err ->
                                    // revert
                                    favoriteIdState.value = null
                                    if (err is HttpException && err.code() == 429) {
                                        Toast.makeText(
                                            context,
                                            R.string.toast_rate_limit,
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            } else {
                                // Resolve real favourite id before attempting remote delete
                                favoriteIdState.value = null
                                runCatching {
                                    var favId = previous
                                    if (favId <= 0) {
                                        favId = repository.getFavoriteIdForImage(cat.id)
                                            ?: run {
                                                // As a last resort, sync favourites then re-check
                                                repository.syncFavorites(subIdProvider.getSubId())
                                                repository.getFavoriteIdForImage(cat.id)
                                            } ?: throw IllegalStateException("Missing favourite id")
                                    }
                                    repository.removeFavorite(favId)
                                }.onFailure { err ->
                                    // revert
                                    favoriteIdState.value = previous
                                    if (err is HttpException && err.code() == 429) {
                                        Toast.makeText(
                                            context,
                                            R.string.toast_rate_limit,
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            }
                        }
                    }, modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    val isFav = favoriteIdState.value != null
                    Icon(
                        imageVector = if (isFav) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = if (isFav) stringResource(id = R.string.cd_fav_remove) else stringResource(
                            id = R.string.cd_fav_add
                        ),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Text(
                text = cat.breeds.firstOrNull()?.name
                    ?: stringResource(id = R.string.unknown_breed),
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}