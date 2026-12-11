package com.itsrobocon.betteryou.feature_todo.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.itsrobocon.betteryou.feature_core.UndoWindow
import com.itsrobocon.betteryou.feature_core.db.entity.ToDo
import com.itsrobocon.betteryou.feature_core.repository.ToDoRepository
import com.itsrobocon.betteryou.feature_home.ui.newTaskCoinRewardError
import com.itsrobocon.betteryou.feature_home.ui.newTaskNameError
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Empty = no reward (valid); otherwise same rule as a task's coin amount. */
internal fun toDoCoinRewardError(coinReward: String): String? =
    if (coinReward.isEmpty()) null else newTaskCoinRewardError(coinReward)

internal fun toDoCoinRewardOrZero(coinReward: String): Int = coinReward.toIntOrNull() ?: 0

data class ToDoUiState(
    val todos: List<ToDo> = emptyList(),
    val undoableIds: Set<Long> = emptySet(),
    val title: String = "",
    val coinReward: String = "",
    val titleError: String? = null,
    val coinRewardError: String? = null,
)

class ToDoViewModel(
    private val repository: ToDoRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(ToDoUiState())
    val uiState: StateFlow<ToDoUiState> = _uiState.asStateFlow()

    private val undoWindow = UndoWindow()
    private val _messages = Channel<String>(Channel.BUFFERED)
    /** One-off messages (snackbar). */
    val messages: Flow<String> = _messages.receiveAsFlow()

    init {
        viewModelScope.launch {
            repository.getAll().collect { todos -> _uiState.update { it.copy(todos = todos) } }
        }
        viewModelScope.launch {
            undoWindow.ids.collect { ids -> _uiState.update { it.copy(undoableIds = ids) } }
        }
    }

    fun onTitleChange(value: String) = _uiState.update { it.copy(title = value, titleError = null) }

    fun onCoinRewardChange(value: String) =
        _uiState.update { it.copy(coinReward = value, coinRewardError = null) }

    fun resetForm() = _uiState.update {
        it.copy(title = "", coinReward = "", titleError = null, coinRewardError = null)
    }

    /** True if the form was valid and the to-do is being added. */
    fun onSubmit(): Boolean {
        val s = _uiState.value
        val titleError = newTaskNameError(s.title)
        val coinError = toDoCoinRewardError(s.coinReward)
        _uiState.update { it.copy(titleError = titleError, coinRewardError = coinError) }
        if (titleError != null || coinError != null) return false

        resetForm()
        viewModelScope.launch { repository.add(s.title.trim(), toDoCoinRewardOrZero(s.coinReward)) }
        return true
    }

    /** Coins already earned from it are kept. */
    fun remove(todo: ToDo) {
        viewModelScope.launch { repository.delete(todo) }
    }

    fun toggleComplete(todo: ToDo) {
        viewModelScope.launch {
            if (!todo.done) {
                if (repository.complete(todo)) undoWindow.open(todo.id, viewModelScope)
            } else if (todo.id in undoWindow.ids.value) {
                if (repository.uncomplete(todo)) undoWindow.close(todo.id) else _messages.send("Coins already spent")
            }
        }
    }
}
