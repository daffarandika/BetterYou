package com.itsrobocon.betteryou.feature_home.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.itsrobocon.betteryou.feature_core.UndoWindow
import com.itsrobocon.betteryou.feature_core.db.entity.ActiveTask
import com.itsrobocon.betteryou.feature_core.db.entity.Task
import com.itsrobocon.betteryou.feature_core.repository.CoinRepository
import com.itsrobocon.betteryou.feature_core.repository.TaskRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

internal fun newTaskNameError(name: String): String? =
    if (name.isBlank()) "Title cannot be empty" else null

internal fun newTaskDescriptionError(description: String): String? =
    if (description.isBlank()) "Description cannot be empty" else null

// Capped so that adding rewards cannot overflow the Int balance.
private const val MAX_COIN_REWARD = 1_000_000

internal fun newTaskCoinRewardError(coinReward: String): String? =
    if (coinReward.toIntOrNull() in 1..MAX_COIN_REWARD) null
    else "Coin amount must be a whole number from 1 to $MAX_COIN_REWARD"

/**
 * The device-local day (LocalDate.toEpochDay()), re-emitted when it changes.
 * Polled rather than scheduled for midnight so timezone/clock changes and device sleep are picked up too;
 * the Daily list can lag up to [checkEveryMs] behind midnight.
 */
internal fun todayEpochDays(
    today: () -> Long = { LocalDate.now().toEpochDay() },
    checkEveryMs: Long = 60_000,
): Flow<Long> = flow {
    while (true) {
        emit(today())
        delay(checkEveryMs)
    }
}.distinctUntilChanged()

@OptIn(ExperimentalCoroutinesApi::class) // flatMapLatest
class HomeScreenViewModel(
    private val coinRepository: CoinRepository,
    private val taskRepository: TaskRepository
): ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val undoWindow = UndoWindow()
    private val _messages = Channel<String>(Channel.BUFFERED)
    /** One-off messages (snackbar). */
    val messages: Flow<String> = _messages.receiveAsFlow()

    init {
        viewModelScope.launch {
            coinRepository.coinBalance.collect { coin ->
                _uiState.update {
                    it.copy(coin = coin)
                }
            }
        }

        viewModelScope.launch {
            undoWindow.ids.collect { ids ->
                _uiState.update { it.copy(undoableIds = ids) }
            }
        }

        viewModelScope.launch {
            todayEpochDays().flatMapLatest { taskRepository.getActiveTasksAsHomeTaskUi(it) }.collect { activeTasks ->
                _uiState.update {
                    it.copy(activeTasks = activeTasks)
                }
            }
        }

        viewModelScope.launch {
            taskRepository.getAllTasks().collect { tasks ->
                _uiState.update {
                    it.copy(tasks = tasks)
                }
            }
        }
    }

    fun onAddActiveTask(taskId: Long) {
        viewModelScope.launch {
            taskRepository.insertActiveTask(
                ActiveTask(
                    taskId = taskId,
                    done = false
                )
            )
        }
    }

    fun removeHabit(habit: Task) {
        viewModelScope.launch { taskRepository.deleteTask(habit) }
    }

    /** Coins already earned from it are kept. */
    fun removeActiveTask(task: HomeTaskUi) {
        viewModelScope.launch { taskRepository.deleteActiveTask(ActiveTask(id = task.activeTaskId)) }
    }

    fun toggleComplete(task: HomeTaskUi, isDone: Boolean = !task.done) {
        viewModelScope.launch {
            val activeTask = ActiveTask(
                id = task.activeTaskId,
                taskId = task.taskId,
                done = task.done
            )
            if (isDone) {
                if (taskRepository.completeActiveTask(activeTask = activeTask, taskName = task.name)) {
                    undoWindow.open(task.activeTaskId, viewModelScope)
                }
            } else if (task.activeTaskId in undoWindow.ids.value) {
                val undone = taskRepository.uncompleteActiveTask(activeTask = activeTask, taskName = task.name)
                if (undone) undoWindow.close(task.activeTaskId) else _messages.send("Coins already spent")
            }
        }
    }
}
