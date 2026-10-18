package com.itsrobocon.betteryou.feature_core.repository

import com.itsrobocon.betteryou.feature_core.datastore.DataStoreManager
import com.itsrobocon.betteryou.feature_core.db.dao.CoinTransactionDao
import com.itsrobocon.betteryou.feature_core.db.dao.RewardDao
import com.itsrobocon.betteryou.feature_core.db.entity.CoinTransaction
import com.itsrobocon.betteryou.feature_core.db.entity.Reward
import kotlinx.coroutines.flow.Flow

class RewardRepositoryImpl(
    private val rewardDao: RewardDao,
    private val coinTransactionDao: CoinTransactionDao,
    private val dataStoreManager: DataStoreManager,
) : RewardRepository {

    override fun getAllRewards(): Flow<List<Reward>> = rewardDao.getAllRewards()

    override suspend fun getRewardById(id: Long): Reward? = rewardDao.getRewardById(id)

    override suspend fun insertReward(reward: Reward): Long = rewardDao.insertReward(reward)

    override suspend fun updateReward(reward: Reward) = rewardDao.updateReward(reward)

    override suspend fun deleteReward(reward: Reward) = rewardDao.deleteReward(reward)

    override suspend fun redeemReward(reward: Reward): Result<Unit> {
        val success = dataStoreManager.subtractCoins(reward.coinPrice)
        return if (success) {
            coinTransactionDao.insertTransaction(
                CoinTransaction(
                    amount = -reward.coinPrice,
                    title = "Redeemed: ${reward.name}",
                    sourceRewardId = reward.id,
                ),
            )
            Result.success(Unit)
        } else {
            Result.failure(IllegalStateException("Insufficient coins to redeem ${reward.name}"))
        }
    }
}
