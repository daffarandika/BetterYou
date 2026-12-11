package com.itsrobocon.betteryou.feature_core.repository

import kotlinx.coroutines.flow.Flow

interface CoinRepository {
    val coinBalance: Flow<Int>
    val userName: Flow<String>
    suspend fun saveUserName(name: String)
}
