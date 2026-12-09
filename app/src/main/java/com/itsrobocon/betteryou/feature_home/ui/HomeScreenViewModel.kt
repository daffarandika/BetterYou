package com.itsrobocon.betteryou.feature_home.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.itsrobocon.betteryou.feature_core.datastore.DataStoreManager
import com.itsrobocon.betteryou.feature_core.db.entity.ActiveTask
import com.itsrobocon.betteryou.feature_core.db.entity.Task
import com.itsrobocon.betteryou.feature_core.repository.TaskRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

internal fun newTaskNameError(name: String): String? =
    if (name.isBlank()) "Title cannot be empty" else null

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
    private val dataStoreManager: DataStoreManager,
    private val taskRepository: TaskRepository
): ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            dataStoreManager.userCoin.collect { coin ->
                _uiState.update {
                    it.copy(coin = coin)
                }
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

    fun onNewTaskNameChange(value: String) {
        _uiState.update {
            it.copy(newTaskName = value, newTaskNameError = null)
        }
    }

    fun onNewTaskCoinRewardChange(value: String) {
        _uiState.update {
            it.copy(newTaskCoinReward = value, newTaskCoinRewardError = null)
        }
    }

    fun resetNewTaskForm() {
        _uiState.update {
            it.copy(
                newTaskName = "",
                newTaskCoinReward = "",
                newTaskNameError = null,
                newTaskCoinRewardError = null
            )
        }
    }

    private fun isFormValid(): Boolean {
        val nameError = newTaskNameError(uiState.value.newTaskName)
        val coinError = newTaskCoinRewardError(uiState.value.newTaskCoinReward)

        _uiState.update {
            it.copy(
                newTaskNameError = nameError,
                newTaskCoinRewardError = coinError
            )
        }

        return nameError == null && coinError == null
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

    fun toggleComplete(task: HomeTaskUi, isDone: Boolean = !task.done) {
        viewModelScope.launch {
            val activeTask = ActiveTask(
                id = task.activeTaskId,
                taskId = task.taskId,
                done = task.done
            )
            if (isDone) {
                taskRepository.completeActiveTask(
                    activeTask = activeTask,
                    taskName = task.name,
                    coinReward = task.coinReward
                )
            } else {
                taskRepository.uncompleteActiveTask(
                    activeTask = activeTask,
                    taskName = task.name,
                    coinReward = task.coinReward
                )
            }
        }
    }

    fun onSubmit(): Boolean {
        if (!isFormValid()) return false
        val newTask = Task(
            name = _uiState.value.newTaskName.trim(),
            coinReward = _uiState.value.newTaskCoinReward.toInt()
        )

        viewModelScope.launch {
            taskRepository.insertTask(newTask)
            resetNewTaskForm()
        }
        return true
    }


}