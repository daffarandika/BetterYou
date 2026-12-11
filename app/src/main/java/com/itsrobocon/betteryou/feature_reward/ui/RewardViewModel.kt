package com.itsrobocon.betteryou.feature_reward.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.itsrobocon.betteryou.feature_core.db.entity.Reward
import com.itsrobocon.betteryou.feature_core.repository.RewardRepository
import com.itsrobocon.betteryou.feature_home.ui.newTaskCoinRewardError
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RewardUiState(
    val rewards: List<Reward> = emptyList(),
    val name: String = "",
    val description: String = "",
    val price: String = "",
    val nameError: String? = null,
    val priceError: String? = null,
)

internal data class RewardFormErrors(val name: String?, val price: String?) {
    val isValid get() = name == null && price == null
}

internal fun validateRewardForm(name: String, price: String) = RewardFormErrors(
    name = if (name.isBlank()) "Name cannot be empty" else null,
    price = newTaskCoinRewardError(price),
)

class RewardViewModel(
    private val rewardRepository: RewardRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(RewardUiState())
    val uiState: StateFlow<RewardUiState> = _uiState.asStateFlow()

    private val _messages = Channel<String>(Channel.BUFFERED)
    /** One-off messages (snackbar). */
    val messages: Flow<String> = _messages.receiveAsFlow()

    init {
        viewModelScope.launch {
            rewardRepository.getAllRewards().collect { rewards ->
                _uiState.update { it.copy(rewards = rewards) }
            }
        }
    }

    fun onNameChange(value: String) = _uiState.update { it.copy(name = value, nameError = null) }
    fun onDescriptionChange(value: String) = _uiState.update { it.copy(description = value) }
    fun onPriceChange(value: String) = _uiState.update { it.copy(price = value, priceError = null) }

    /** Drops the draft and its errors (sheet closed). */
    fun resetForm() = _uiState.update {
        it.copy(
            name = "", description = "", price = "",
            nameError = null, priceError = null,
        )
    }

    /** Returns true when the form was valid and the insert was started; the sheet may close. */
    fun addReward(): Boolean {
        val s = _uiState.value
        val errors = validateRewardForm(s.name, s.price)
        if (!errors.isValid) {
            _uiState.update { it.copy(nameError = errors.name, priceError = errors.price) }
            return false
        }
        val reward = Reward(
            name = s.name.trim(),
            description = s.description.trim(),
            coinPrice = s.price.toInt(),
        )
        resetForm()
        viewModelScope.launch { rewardRepository.insertReward(reward) }
        return true
    }

    fun remove(reward: Reward) {
        viewModelScope.launch { rewardRepository.deleteReward(reward) }
    }

    fun redeem(reward: Reward) {
        viewModelScope.launch {
            val text = if (rewardRepository.redeemReward(reward).isSuccess) {
                "Redeemed: ${reward.name}"
            } else {
                "Not enough coins"
            }
            _messages.send(text)
        }
    }
}
