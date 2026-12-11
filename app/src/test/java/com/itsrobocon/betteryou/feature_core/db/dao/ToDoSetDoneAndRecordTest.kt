package com.itsrobocon.betteryou.feature_core.db.dao

import com.itsrobocon.betteryou.feature_core.db.entity.CoinTransaction
import com.itsrobocon.betteryou.feature_core.db.entity.ToDo
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ToDoSetDoneAndRecordTest {

    private class FakeDao(var reward: Int, var done: Boolean = false, var balance: Int = 0) : ToDoDao {
        val recorded = mutableListOf<CoinTransaction>()

        override suspend fun updateDoneStatus(id: Long, isDone: Boolean): Int =
            if (done == isDone) 0 else { done = isDone; 1 }

        override suspend fun getById(id: Long) = ToDo(id = id, title = "Todo", coinReward = reward, done = done)
        override suspend fun getBalance(): Int = balance

        override suspend fun insertCoinTransaction(transaction: CoinTransaction): Long {
            recorded += transaction
            balance += transaction.amount
            return recorded.size.toLong()
        }

        override fun getAll() = TODO()
        override suspend fun insert(todo: ToDo) = TODO()
        override suspend fun delete(todo: ToDo) = TODO()
    }

    @Test
    fun zeroReward_flipsButWritesNoTransaction() = runBlocking {
        val dao = FakeDao(reward = 0)

        assertTrue(dao.setDoneAndRecord(1, true))

        assertTrue(dao.done)
        assertTrue(dao.recorded.isEmpty())
    }

    @Test
    fun completingTwice_recordsOneTransaction() = runBlocking {
        val dao = FakeDao(reward = 5)

        assertTrue(dao.setDoneAndRecord(1, true))
        assertFalse(dao.setDoneAndRecord(1, true))

        val tx = dao.recorded.single()
        assertEquals(5, tx.amount)
        assertEquals("Completed: Todo", tx.title)
    }

    @Test
    fun undoWhenAlreadyNotDone_succeedsWithoutWrites() = runBlocking {
        val dao = FakeDao(reward = 5, done = false, balance = 0)

        assertTrue(dao.setDoneAndRecord(1, false))

        assertTrue(dao.recorded.isEmpty())
    }

    @Test
    fun undoWithInsufficientBalance_isRefusedWithoutWrites() = runBlocking {
        val dao = FakeDao(reward = 5, done = true, balance = 3)

        assertFalse(dao.setDoneAndRecord(1, false))

        assertTrue(dao.done)
        assertTrue(dao.recorded.isEmpty())
    }

    @Test
    fun undoWithEnoughBalance_flipsAndRecords() = runBlocking {
        val dao = FakeDao(reward = 5, done = true, balance = 5)

        assertTrue(dao.setDoneAndRecord(1, false))

        assertFalse(dao.done)
        assertEquals(-5, dao.recorded.single().amount)
    }
}
