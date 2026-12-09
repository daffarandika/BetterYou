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
    private class FakeDao(var done: Boolean) : ActiveTaskDao {
        val recorded = mutableListOf<CoinTransaction>()

        override suspend fun updateDoneStatus(id: Long, isDone: Boolean): Int =
            if (done == isDone) 0 else { done = isDone; 1 }

        override suspend fun insertCoinTransaction(transaction: CoinTransaction): Long {
            recorded += transaction
            return recorded.size.toLong()
        }

        override fun getAllActiveTasks() = TODO()
        override suspend fun getActiveTaskById(id: Long) = TODO()
        override fun getActiveTasksByTaskId(taskId: Long) = TODO()
        override suspend fun insertActiveTask(activeTask: ActiveTask) = TODO()
        override suspend fun updateActiveTask(activeTask: ActiveTask) = TODO()
        override suspend fun deleteActiveTask(activeTask: ActiveTask) = TODO()
        override suspend fun deleteActiveTaskById(id: Long) = TODO()
    }

    @Test
    fun completingTwice_recordsOneTransaction() = runBlocking {
        val dao = FakeDao(done = false)
        val reward = CoinTransaction(amount = 5, title = "Completed: Solat")

        assertTrue(dao.setDoneAndRecord(1, true, reward))
        assertFalse(dao.setDoneAndRecord(1, true, reward))

        assertEquals(listOf(reward), dao.recorded)
    }

    @Test
    fun uncompletingTaskThatIsNotDone_recordsNothing() = runBlocking {
        val dao = FakeDao(done = false)

        assertFalse(dao.setDoneAndRecord(1, false, CoinTransaction(amount = -5)))

        assertTrue(dao.recorded.isEmpty())
    }
}
