package com.itsrobocon.betteryou.feature_home.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.itsrobocon.betteryou.feature_core.datastore.DataStoreManager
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


}