package com.itsrobocon.betteryou.feature_core.db.dao

import com.itsrobocon.betteryou.feature_core.db.entity.ActiveTask
import com.itsrobocon.betteryou.feature_core.db.entity.CoinTransaction
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SetDoneAndRecordTest {

    // Mirrors the SQL guard: a row is only counted as updated when its done flag actually changes.
    // [reward] stands in for the habit's coinReward in the tasks table.
    private class FakeDao(var done: Boolean, var reward: Int = 5, private val startBalance: Int = 0) : ActiveTaskDao {
        val recorded = mutableListOf<CoinTransaction>()
        override suspend fun coinBalance(): Int = startBalance + recorded.sumOf { it.amount }

        override suspend fun getActiveTaskById(id: Long) = ActiveTask(id = id, taskId = 7, done = done)
        override suspend fun getCoinReward(id: Long): Int? = reward

        override suspend fun updateDoneStatus(id: Long, isDone: Boolean): Int =
            if (done == isDone) 0 else { done = isDone; 1 }

        override suspend fun insertCoinTransaction(transaction: CoinTransaction): Long {
            recorded += transaction
            return recorded.size.toLong()
        }

        override fun getAllActiveTasks() = TODO()
        override fun getActiveTasksByTaskId(taskId: Long) = TODO()
        override suspend fun insertActiveTask(activeTask: ActiveTask) = TODO()
        override suspend fun updateActiveTask(activeTask: ActiveTask) = TODO()
        override suspend fun deleteActiveTask(activeTask: ActiveTask) = TODO()
        override suspend fun deleteActiveTaskById(id: Long) = TODO()
    }

    @Test
    fun completingTwice_recordsOneTransaction() = runBlocking {
        val dao = FakeDao(done = false)

        assertTrue(dao.setDoneAndRecord(1, true, "Completed: Solat"))
        assertFalse(dao.setDoneAndRecord(1, true, "Completed: Solat"))

        val tx = dao.recorded.single()
        assertEquals(5, tx.amount)
        assertEquals("Completed: Solat", tx.title)
        assertEquals(7L, tx.sourceTaskId)
    }

    @Test
    fun amountComesFromDbReward_notFromCaller() = runBlocking {
        val dao = FakeDao(done = false, reward = 5)
        dao.reward = 12 // habit edited after the UI loaded its card

        assertTrue(dao.setDoneAndRecord(1, true, "Completed: Solat"))

        assertEquals(12, dao.recorded.single().amount)
    }

    @Test
    fun uncompletingTaskThatIsNotDone_succeedsAndRecordsNothing() = runBlocking {
        val dao = FakeDao(done = false)

        assertTrue(dao.setDoneAndRecord(1, false, "Unchecked: Solat"))

        assertTrue(dao.recorded.isEmpty())
    }

    @Test
    fun uncompletingWithInsufficientBalance_returnsFalseAndWritesNothing() = runBlocking {
        val dao = FakeDao(done = true, startBalance = 4)

        assertFalse(dao.setDoneAndRecord(1, false, "Unchecked: Solat"))

        assertTrue(dao.done)
        assertTrue(dao.recorded.isEmpty())
    }

    @Test
    fun uncompletingWithEnoughBalance_flipsAndRecords() = runBlocking {
        val dao = FakeDao(done = true, startBalance = 5)

        assertTrue(dao.setDoneAndRecord(1, false, "Unchecked: Solat"))

        assertFalse(dao.done)
        assertEquals(-5, dao.recorded.single().amount)
    }
}
