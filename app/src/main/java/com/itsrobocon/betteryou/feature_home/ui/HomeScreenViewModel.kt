package com.itsrobocon.betteryou.feature_home.ui

import androidx.lifecycle.ViewModel
import com.itsrobocon.betteryou.feature_core.datastore.DataStoreManager

class HomeScreenViewModel(
    private val dataStoreManager: DataStoreManager
): ViewModel() {

    val coin = dataStoreManager.userCoin

}