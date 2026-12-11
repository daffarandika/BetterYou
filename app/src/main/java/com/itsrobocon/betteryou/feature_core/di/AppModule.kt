package com.itsrobocon.betteryou.feature_core.di

import com.itsrobocon.betteryou.feature_core.datastore.DataStoreManager
import com.itsrobocon.betteryou.feature_habits.ui.HabitsViewModel
import com.itsrobocon.betteryou.feature_home.ui.HomeScreenViewModel
import com.itsrobocon.betteryou.feature_reward.ui.RewardViewModel
import com.itsrobocon.betteryou.feature_setup.ui.SetupScreenViewModel
import com.itsrobocon.betteryou.feature_splash.ui.SplashScreenViewModel
import com.itsrobocon.betteryou.feature_todo.ui.ToDoViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val appModule = module {
    single { DataStoreManager(get()) }
    viewModelOf(::SplashScreenViewModel)
    viewModelOf(::SetupScreenViewModel)
    viewModelOf(::HomeScreenViewModel)
    viewModelOf(::HabitsViewModel)
    viewModelOf(::RewardViewModel)
    viewModelOf(::ToDoViewModel)
}
