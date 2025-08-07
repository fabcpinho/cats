package com.example.cats.di

import androidx.room.Room
import com.example.cats.data.api.CatRetrofitClient
import com.example.cats.data.database.AppDatabase
import com.example.cats.data.datasource.local.CatsLocalDataSource
import com.example.cats.data.datasource.remote.CatsRemoteDataSource
import com.example.cats.data.repository.CatsRepository
import com.example.cats.domain.GetCatsUseCase
import com.example.cats.ui.viewmodel.CatsViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single {
        Room.databaseBuilder(
            androidContext(), AppDatabase::class.java, "cats_database"
        ).build()
    }

    single { get<AppDatabase>().catDao() }

    single { CatRetrofitClient.catApi }

    single { CatsLocalDataSource(get()) }
    single { CatsRemoteDataSource(get()) }

    single { CatsRepository(get(), get()) }

    single { GetCatsUseCase(get()) }

    viewModel { CatsViewModel(get()) }
}
