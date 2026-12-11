package com.itsrobocon.betteryou.feature_core.repository

import com.itsrobocon.betteryou.feature_core.db.dao.CoinTransactionDao
import com.itsrobocon.betteryou.feature_core.db.dao.RewardDao
import com.itsrobocon.betteryou.feature_core.db.entity.CoinTransaction
import com.itsrobocon.betteryou.feature_core.db.entity.Reward
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RedeemRewardTest {

    private class FakeCoinDao(val recorded: MutableList<CoinTransaction>) : CoinTransactionDao {
        override suspend fun balance(): Int = recorded.sumOf { it.amount }
        override suspend fun insertTransaction(transaction: CoinTransaction): Long {
            recorded += transaction
            return recorded.size.toLong()
        }

        override fun getAllTransactions() = TODO()
        override suspend fun getTransactionById(id: Long) = TODO()
        override fun getTotalBalance() = TODO()
    }

    private class UnusedRewardDao : RewardDao {
        override fun getAllRewards() = TODO()
        override suspend fun getRewardById(id: Long) = TODO()
        override suspend fun insertReward(reward: Reward) = TODO()
        override suspend fun updateReward(reward: Reward) = TODO()
        override suspend fun deleteReward(reward: Reward) = TODO()
        override suspend fun deleteRewardById(id: Long) = TODO()
    }

    private val reward = Reward(id = 7, name = "Movie", coinPrice = 10)

    @Test
    fun insufficientBalance_failsAndWritesNothing() = runBlocking {
        val recorded = mutableListOf(CoinTransaction(amount = 9))
        val repo = RewardRepositoryImpl(UnusedRewardDao(), FakeCoinDao(recorded))

        assertTrue(repo.redeemReward(reward).isFailure)
        assertEquals(1, recorded.size)
    }

    @Test
    fun exactBalance_succeedsAndRecordsSpend() = runBlocking {
        val recorded = mutableListOf(CoinTransaction(amount = 10))
        val repo = RewardRepositoryImpl(UnusedRewardDao(), FakeCoinDao(recorded))

        assertTrue(repo.redeemReward(reward).isSuccess)
        assertEquals(listOf(10, -10), recorded.map { it.amount })
        assertEquals(7L, recorded.last().sourceRewardId)
    }
}
