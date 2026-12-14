package com.itsrobocon.betteryou.feature_habits.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.itsrobocon.betteryou.feature_core.db.entity.Task
import com.itsrobocon.betteryou.feature_core.repository.TaskRepository
import com.itsrobocon.betteryou.feature_home.ui.newTaskCoinRewardError
import com.itsrobocon.betteryou.feature_home.ui.newTaskDescriptionError
import com.itsrobocon.betteryou.feature_home.ui.newTaskNameError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Habit = entity Task (template).
data class HabitsUiState(
    val habits: List<Task> = emptyList(),
    val name: String = "",
    val description: String = "",
    val coinReward: String = "",
    val nameError: String? = null,
    val descriptionError: String? = null,
    val coinRewardError: String? = null,
)

class HabitsViewModel(
    private val taskRepository: TaskRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(HabitsUiState())
    val uiState: StateFlow<HabitsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            taskRepository.getAllTasks().collect { habits ->
                _uiState.update { it.copy(habits = habits) }
            }
        }
    }

    fun onNameChange(value: String) = _uiState.update { it.copy(name = value, nameError = null) }
    fun onDescriptionChange(value: String) =
        _uiState.update { it.copy(description = value, descriptionError = null) }
    fun onCoinRewardChange(value: String) =
        _uiState.update { it.copy(coinReward = value, coinRewardError = null) }

    /** Drops the draft and its errors (sheet closed). */
    fun resetForm() = _uiState.update {
        it.copy(
            name = "", description = "", coinReward = "",
            nameError = null, descriptionError = null, coinRewardError = null,
        )
    }

    fun remove(habit: Task) {
        viewModelScope.launch { taskRepository.deleteTask(habit) }
    }

    /** Returns true when the form was valid and the insert was started; the sheet may close. */
    fun onSubmit(): Boolean {
        val s = _uiState.value
        val nameError = newTaskNameError(s.name)
        val descriptionError = newTaskDescriptionError(s.description)
        val coinError = newTaskCoinRewardError(s.coinReward)
        if (nameError != null || descriptionError != null || coinError != null) {
            _uiState.update {
                it.copy(nameError = nameError, descriptionError = descriptionError, coinRewardError = coinError)
            }
            return false
        }
        val habit = Task(
            name = s.name.trim(),
            description = s.description.trim(),
            coinReward = s.coinReward.toInt(),
        )
        resetForm()
        viewModelScope.launch { taskRepository.insertTask(habit) }
        return true
    }
}
