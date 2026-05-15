package com.example.kreedaprerana.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kreedaprerana.utils.GeminiHelper
import com.google.ai.client.generativeai.Chat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val text: String,
    val isFromUser: Boolean
)

class ChatViewModel : ViewModel() {
    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private var chatSession: Chat? = null

    // Replace with secure key loading in production
    private val apiKey = "AIzaSyDCyy9DYtf6pA_MLx6Vo72RyFGxZ3Z2l4o"
    private val geminiHelper = GeminiHelper(apiKey)

    init {
        chatSession = geminiHelper.startChatSession()
        _messages.value = listOf(
            ChatMessage(text = "Hello Coach! I'm your AI Sports Assistant. Ask me about training techniques, athlete motivation, or sports analytics.", isFromUser = false)
        )
    }

    fun sendMessage(userText: String) {
        if (userText.isBlank()) return

        val userMessage = ChatMessage(text = userText, isFromUser = true)
        _messages.value = _messages.value + userMessage
        _isLoading.value = true

        viewModelScope.launch {
            try {
                // If it's the very first user message, prepend persona instruction
                val prompt = if (_messages.value.size == 2) {
                    "Act as an expert sports coach. Keep answers under 3 sentences. $userText"
                } else {
                    userText
                }

                val response = chatSession?.sendMessage(prompt)
                val aiText = response?.text ?: "I couldn't process that request."
                
                _messages.value = _messages.value + ChatMessage(text = aiText, isFromUser = false)
            } catch (e: Exception) {
                // Fallback to mock response
                val mockResponse = "Great question! To improve your sprint starts, focus on driving your knees forward aggressively and keeping your chest low for the first 10 meters. Let's practice block starts tomorrow!"
                _messages.value = _messages.value + ChatMessage(text = mockResponse, isFromUser = false)
            } finally {
                _isLoading.value = false
            }
        }
    }
}
