package com.example.shopvisit.di

import androidx.room.Room
import com.example.shopvisit.data.local.RoomShopVisitLocalDataSource
import com.example.shopvisit.data.local.ShopVisitDatabase
import com.example.shopvisit.data.remote.ConnectivityObserver
import com.example.shopvisit.data.remote.FakeVisitRemoteApi
import com.example.shopvisit.data.remote.NetworkConnectivityObserver
import com.example.shopvisit.data.remote.VisitRemoteApi
import com.example.shopvisit.data.repository.VisitRepositoryImpl
import com.example.shopvisit.domain.repository.VisitRepository
import com.example.shopvisit.domain.usecase.GetTodaysVisitsUseCase
import com.example.shopvisit.domain.usecase.LogVisitUseCase
import com.example.shopvisit.domain.usecase.SetNetworkModeUseCase
import com.example.shopvisit.domain.usecase.SyncVisitsUseCase
import com.example.shopvisit.ui.screens.logvisit.LogVisitViewModel
import com.example.shopvisit.ui.screens.todaysvisits.TodaysVisitsViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val databaseModule = module {
    single {
        Room.databaseBuilder(
            androidContext(),
            ShopVisitDatabase::class.java,
            "shop_visits_room.db"
        ).fallbackToDestructiveMigration().build()
    }
    single { get<ShopVisitDatabase>().shopVisitDao() }
    single { RoomShopVisitLocalDataSource(get()) }
}

val networkModule = module {
    single<ConnectivityObserver> { NetworkConnectivityObserver(androidContext()) }
    single<VisitRemoteApi> { FakeVisitRemoteApi() }
}

val repositoryModule = module {
    single<VisitRepository> { VisitRepositoryImpl(get(), get(), get()) }
}

val useCaseModule = module {
    factoryOf(::LogVisitUseCase)
    factoryOf(::GetTodaysVisitsUseCase)
    factoryOf(::SyncVisitsUseCase)
    factoryOf(::SetNetworkModeUseCase)
}

val viewModelModule = module {
    viewModelOf(::TodaysVisitsViewModel)
    viewModelOf(::LogVisitViewModel)
}

val appModules = listOf(
    databaseModule,
    networkModule,
    repositoryModule,
    useCaseModule,
    viewModelModule
)
