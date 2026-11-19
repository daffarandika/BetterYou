package com.itsrobocon.betteryou.feature_home.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.itsrobocon.betteryou.feature_core.datastore.DataStoreManager
import com.itsrobocon.betteryou.feature_core.db.dao.ActiveTaskDao
import com.itsrobocon.betteryou.feature_core.db.dao.TaskDao
import com.itsrobocon.betteryou.feature_core.repository.TaskRepository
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

    init {
        viewModelScope.launch {
            dataStoreManager.userCoin.collect { coin ->
                _uiState.update {
                    it.copy(coin = coin)
                }
            }

            viewModelScope.launch {
                taskRepository.getAllActiveTasksAsHomeTaskUi().collect { homeTasks ->
                    _uiState.update {
                        it.copy(tasks = homeTasks)
                    }
                }
            }
        }

    }


}