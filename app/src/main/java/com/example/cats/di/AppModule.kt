package com.example.cats.di

import com.example.cats.data.api.CatRetrofitClient
import com.example.cats.data.database.AppDatabase
import com.example.cats.data.datasource.local.CatsLocalDataSource
import com.example.cats.data.datasource.remote.CatsRemoteDataSource
import com.example.cats.data.datasource.remote.FavoritesRemoteDataSource
import com.example.cats.data.repository.CatsRepository
import com.example.cats.domain.AddFavoriteUseCase
import com.example.cats.domain.GetCatsUseCase
import com.example.cats.domain.GetFavoriteIdForImageUseCase
import com.example.cats.domain.ObserveFavoriteCatsUseCase
import com.example.cats.domain.RemoveFavoriteUseCase
import com.example.cats.domain.SyncFavoritesUseCase
import com.example.cats.ui.screens.catdetail.CatDetailViewModel
import com.example.cats.ui.screens.favorites.FavoritesViewModel
import com.example.cats.ui.screens.home.HomeViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single { AppDatabase.getDatabase(androidContext()) }

    single { get<AppDatabase>().catDao() }
    single { get<AppDatabase>().favoriteDao() }

    single { CatRetrofitClient.catApi }

    single { CatsLocalDataSource(get(), get()) }
    single { CatsRemoteDataSource(get()) }
    single { FavoritesRemoteDataSource(get()) }

    single { CatsRepository(get(), get(), get()) }

    single { GetCatsUseCase(get()) }
    single { AddFavoriteUseCase(get()) }
    single { RemoveFavoriteUseCase(get()) }
    single { GetFavoriteIdForImageUseCase(get()) }
    single { SyncFavoritesUseCase(get()) }
    single { ObserveFavoriteCatsUseCase(get()) }


    viewModel { HomeViewModel(get(), get()) }
    viewModel { CatDetailViewModel(get(), get(), get(), get(), get()) }
    viewModel { FavoritesViewModel(get(), get()) }
}
