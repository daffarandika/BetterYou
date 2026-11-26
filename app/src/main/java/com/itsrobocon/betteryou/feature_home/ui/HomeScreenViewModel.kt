package com.itsrobocon.betteryou.feature_home.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.itsrobocon.betteryou.feature_core.datastore.DataStoreManager
import com.itsrobocon.betteryou.feature_core.db.entity.ActiveTask
import com.itsrobocon.betteryou.feature_core.db.entity.Task
import com.itsrobocon.betteryou.feature_core.repository.TaskRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeScreenViewModel(
    private val dataStoreManager: DataStoreManager,
    private val taskRepository: TaskRepository
): ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var tasksJob: Job? = null

    init {
        viewModelScope.launch {
            dataStoreManager.userCoin.collect { coin ->
                _uiState.update {
                    it.copy(coin = coin)
                }
            }
        }

        viewModelScope.launch {
            taskRepository.getAllActiveTasksAsHomeTaskUi().collect { activeTasks ->
                _uiState.update {
                    it.copy(activeTasks = activeTasks)
                }
            }
        }

    }

    fun loadTasks() {
        if (tasksJob?.isActive == true) return

        tasksJob = viewModelScope.launch {
            taskRepository.getAllTasks().collect { tasks ->
                _uiState.update {
                    it.copy(tasks = tasks)
                }
            }
        }
    }

    fun onNewTaskNameChange(value: String) {
        _uiState.update {
            it.copy(newTaskName = value)
        }
    }

    fun onNewTaskDescriptionChange(value: String) {
        _uiState.update {
            it.copy(newTaskDescription = value)
        }
    }

    fun onNewTaskCoinRewardChange(value: String) {
        _uiState.update {
            it.copy(newTaskCoinReward = value)
        }
    }

    private fun isFormValid(): Boolean{
        val nameError = if (uiState.value.newTaskName.isBlank()) {
            "Task name cannot be empty"
        } else null

        val descriptionError = if (uiState.value.newTaskDescription.isBlank()) {
            "Description cannot be empty"
        } else null

        val coinError = if (
            uiState.value.newTaskCoinReward.toIntOrNull() == null
        ) {
            "Please enter a valid coin reward"
        } else null

        _uiState.update {
            it.copy(
                newTaskNameError = nameError,
                newTaskDescriptionError = descriptionError,
                newTaskCoinRewardError = coinError
            )
        }

        return nameError == null && descriptionError == null && coinError == null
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

    fun onSubmit() {
        if (!isFormValid())  return
        val newTask = Task(
            name = _uiState.value.newTaskName.trim(),
            description = _uiState.value.newTaskDescription.trim(),
            coinReward = _uiState.value.newTaskCoinReward.toIntOrNull() ?: 0
        )

        viewModelScope.launch {
            taskRepository.insertTask(newTask)

            _uiState.update {
                it.copy(
                    newTaskName = "",
                    newTaskDescription = "",
                    newTaskCoinReward = "",
                    newTaskNameError = null,
                    newTaskDescriptionError = null,
                    newTaskCoinRewardError = null
                )
            }
        }
    }


}