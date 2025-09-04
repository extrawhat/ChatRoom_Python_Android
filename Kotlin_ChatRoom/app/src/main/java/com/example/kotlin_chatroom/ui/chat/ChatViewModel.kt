package com.example.kotlin_chatroom.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kotlin_chatroom.data.model.ApiResult
import com.example.kotlin_chatroom.data.model.ChatMessage
import com.example.kotlin_chatroom.data.repository.ChatRepository
import com.example.kotlin_chatroom.data.store.AppPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val repository: ChatRepository,
    private val preferences: AppPreferences
) : ViewModel() {

    private val _messagesState = MutableStateFlow<ApiResult<List<ChatMessage>>?>(null)
    val messagesState: StateFlow<ApiResult<List<ChatMessage>>?> = _messagesState.asStateFlow()

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _connectionState = MutableStateFlow(false)
    val connectionState: StateFlow<Boolean> = _connectionState.asStateFlow()

    init {
        loadMessages()
    }

    fun loadMessages() {
        viewModelScope.launch {
            repository.getMessages().collect { result ->
                _messagesState.value = result
                if (result is ApiResult.Success) {
                    _messages.value = result.data
                }
            }
        }
    }

    fun addMessage(message: ChatMessage) {
        _messages.value = _messages.value + message
    }

    fun setConnectionState(connected: Boolean) {
        _connectionState.value = connected
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
        }
    }
}