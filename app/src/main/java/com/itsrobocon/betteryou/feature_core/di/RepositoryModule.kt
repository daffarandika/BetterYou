package com.itsrobocon.betteryou.feature_core.di

import com.itsrobocon.betteryou.feature_core.repository.CoinRepository
import com.itsrobocon.betteryou.feature_core.repository.CoinRepositoryImpl
import com.itsrobocon.betteryou.feature_core.repository.RewardRepository
import com.itsrobocon.betteryou.feature_core.repository.RewardRepositoryImpl
import com.itsrobocon.betteryou.feature_core.repository.TaskRepository
import com.itsrobocon.betteryou.feature_core.repository.TaskRepositoryImpl
import org.koin.dsl.module

val repositoryModule = module {
    single<TaskRepository> { TaskRepositoryImpl(get(), get(), get(), get()) }
    single<RewardRepository> { RewardRepositoryImpl(get(), get(), get()) }
    single<CoinRepository> { CoinRepositoryImpl(get(), get()) }
}
