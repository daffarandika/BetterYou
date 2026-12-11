package com.itsrobocon.betteryou.feature_core.repository

import com.itsrobocon.betteryou.feature_core.db.dao.CoinTransactionDao
import com.itsrobocon.betteryou.feature_core.db.dao.RewardDao
import com.itsrobocon.betteryou.feature_core.db.entity.CoinTransaction
import com.itsrobocon.betteryou.feature_core.db.entity.Reward
import kotlinx.coroutines.flow.Flow

class RewardRepositoryImpl(
    private val rewardDao: RewardDao,
    private val coinTransactionDao: CoinTransactionDao,
) : RewardRepository {

    override fun getAllRewards(): Flow<List<Reward>> = rewardDao.getAllRewards()

    override suspend fun getRewardById(id: Long): Reward? = rewardDao.getRewardById(id)

    override suspend fun insertReward(reward: Reward): Long = rewardDao.insertReward(reward)

    override suspend fun updateReward(reward: Reward) = rewardDao.updateReward(reward)

    override suspend fun deleteReward(reward: Reward) = rewardDao.deleteReward(reward)

    override suspend fun redeemReward(reward: Reward): Result<Unit> {
        val spent = coinTransactionDao.spendIfAffordable(
            CoinTransaction(
                amount = -reward.coinPrice,
                title = "Redeemed: ${reward.name}",
                sourceRewardId = reward.id,
            ),
        )
        return if (spent) {
            Result.success(Unit)
        } else {
            Result.failure(IllegalStateException("Insufficient coins to redeem ${reward.name}"))
        }
    }
}
