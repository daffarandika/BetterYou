package com.itsrobocon.betteryou.feature_core.repository

import com.itsrobocon.betteryou.feature_core.db.entity.Reward
import kotlinx.coroutines.flow.Flow

interface RewardRepository {
    fun getAllRewards(): Flow<List<Reward>>
    suspend fun getRewardById(id: Long): Reward?
    suspend fun insertReward(reward: Reward): Long
    suspend fun updateReward(reward: Reward)
    suspend fun deleteReward(reward: Reward)
    suspend fun redeemReward(reward: Reward): Result<Unit>
}
