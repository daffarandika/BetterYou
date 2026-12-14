package com.itsrobocon.betteryou.feature_core.repository

import com.itsrobocon.betteryou.feature_core.db.dao.ToDoDao
import com.itsrobocon.betteryou.feature_core.db.entity.CoinTransaction
import com.itsrobocon.betteryou.feature_core.db.entity.ToDo
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ToDoRepositoryTest {

    private class FakeDao(val reward: Int, var done: Boolean = false) : ToDoDao {
        val recorded = mutableListOf<CoinTransaction>()

        override suspend fun updateDoneStatus(id: Long, isDone: Boolean): Int =
            if (done == isDone) 0 else { done = isDone; 1 }

        override suspend fun getById(id: Long) = ToDo(id = id, title = "Read", coinReward = reward, done = done)
        override suspend fun getBalance(): Int = recorded.sumOf { it.amount }

        override suspend fun insertCoinTransaction(transaction: CoinTransaction): Long {
            recorded += transaction
            return recorded.size.toLong()
        }

        override fun getAll() = TODO()
        override suspend fun insert(todo: ToDo) = TODO()
        override suspend fun delete(todo: ToDo) = TODO()
    }

    @Test
    fun completeRewardedTodo_raisesBalanceByReward() = runBlocking {
        val dao = FakeDao(reward = 10)
        val repo = ToDoRepositoryImpl(dao)

        assertTrue(repo.complete(ToDo(id = 1, title = "Read", coinReward = 10)))

        assertEquals(10, dao.getBalance())
        assertEquals("Completed: Read", dao.recorded.single().title)
    }

    @Test
    fun completeZeroRewardTodo_leavesBalanceUnchanged() = runBlocking {
        val dao = FakeDao(reward = 0)
        val repo = ToDoRepositoryImpl(dao)

        assertTrue(repo.complete(ToDo(id = 1, title = "Read", coinReward = 0)))

        assertTrue(dao.done)
        assertEquals(0, dao.getBalance())
        assertTrue(dao.recorded.isEmpty())
    }

    @Test
    fun uncompleteRewardedTodo_refundsAndRefusesWhenCoinsSpent() = runBlocking {
        val todo = ToDo(id = 1, title = "Read", coinReward = 10)
        val dao = FakeDao(reward = 10)
        val repo = ToDoRepositoryImpl(dao)
        repo.complete(todo)

        assertTrue(repo.uncomplete(todo))
        assertEquals(0, dao.getBalance())

        val spent = FakeDao(reward = 10, done = true).also {
            it.recorded += CoinTransaction(amount = 3)
        }
        assertFalse(ToDoRepositoryImpl(spent).uncomplete(todo))
        assertEquals(1, spent.recorded.size)
    }

    @Test
    fun completeUsesDbReward_notTheStaleUiObject() = runBlocking {
        val dao = FakeDao(reward = 10)
        val repo = ToDoRepositoryImpl(dao)

        assertTrue(repo.complete(ToDo(id = 1, title = "Read", coinReward = 999)))

        assertEquals(10, dao.getBalance())
    }
}
