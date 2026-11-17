package com.itsrobocon.betteryou.feature_setup.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.itsrobocon.betteryou.feature_core.datastore.DataStoreManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SetupScreenViewModel(
    private val dataStoreManager: DataStoreManager
) : ViewModel() {

    private val _username = MutableStateFlow("")
    val username: StateFlow<String> = _username.asStateFlow()

    fun onUsernameChange(username: String) {
        _username.value = username
    }

    fun saveUserName() {
        viewModelScope.launch {
            dataStoreManager.saveUserName(_username.value)
        }
    }
}