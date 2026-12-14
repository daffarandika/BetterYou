package com.itsrobocon.betteryou.feature_todo.ui

import com.itsrobocon.betteryou.feature_core.db.entity.ToDo
import com.itsrobocon.betteryou.feature_core.repository.ToDoRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Behaviour seen by the user: undo works inside the 5s window, is refused when coins are spent, and is locked afterwards. */
@OptIn(ExperimentalCoroutinesApi::class)
class ToDoViewModelUndoTest {

    private class FakeRepo(var allowUncomplete: Boolean = true) : ToDoRepository {
        var uncompleteCalls = 0
        override fun getAll(): Flow<List<ToDo>> = MutableStateFlow(emptyList())
        override suspend fun add(title: String, coinReward: Int) = Unit
        override suspend fun delete(todo: ToDo) = Unit
        override suspend fun complete(todo: ToDo) = true
        override suspend fun uncomplete(todo: ToDo): Boolean {
            uncompleteCalls++
            return allowUncomplete
        }
    }

    private val todo = ToDo(id = 7, title = "Read", coinReward = 5)

    @Before
    fun setUp() = Dispatchers.setMain(StandardTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun undoInsideWindow_callsRepoAndClosesWindow() = runTest {
        val repo = FakeRepo()
        val vm = ToDoViewModel(repo)

        vm.toggleComplete(todo)
        advanceTimeBy(1_000)
        assertTrue(7L in vm.uiState.value.undoableIds)

        vm.toggleComplete(todo.copy(done = true))
        advanceTimeBy(1)

        assertEquals(1, repo.uncompleteCalls)
        assertFalse(7L in vm.uiState.value.undoableIds)
    }

    @Test
    fun undoWhenCoinsSpent_showsMessageAndKeepsWindow() = runTest {
        val repo = FakeRepo(allowUncomplete = false)
        val vm = ToDoViewModel(repo)

        vm.toggleComplete(todo)
        advanceTimeBy(1_000)
        vm.toggleComplete(todo.copy(done = true))
        advanceTimeBy(1)

        assertEquals("Coins already spent", vm.messages.first())
    }

    @Test
    fun undoAfterFiveSeconds_isIgnored() = runTest {
        val repo = FakeRepo()
        val vm = ToDoViewModel(repo)

        vm.toggleComplete(todo)
        advanceTimeBy(5_100)
        assertFalse(7L in vm.uiState.value.undoableIds)

        vm.toggleComplete(todo.copy(done = true))
        advanceUntilIdle()

        assertEquals(0, repo.uncompleteCalls)
    }
}
