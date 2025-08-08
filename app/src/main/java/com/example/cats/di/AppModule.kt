package com.example.cats.di

import com.example.cats.data.api.CatRetrofitClient
import com.example.cats.data.database.AppDatabase
import com.example.cats.data.datasource.local.CatsLocalDataSource
import com.example.cats.data.datasource.remote.CatsRemoteDataSource
import com.example.cats.data.datasource.remote.FavoritesRemoteDataSource
import com.example.cats.data.repository.CatsRepository
import com.example.cats.domain.GetCatsUseCase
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


    viewModel { HomeViewModel(get(), get()) }
    viewModel { CatDetailViewModel(get(), get()) }
    viewModel { FavoritesViewModel(get()) }
}
