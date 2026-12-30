package com.example.edureg.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.edureg.modeldata.ChatMessageItem
import com.example.edureg.repositori.RepositoryInfoPpdb
import kotlinx.coroutines.launch

data class ChatbotUiState(
    val messages: List<ChatMessageItem> = listOf(
        ChatMessageItem(
            text = "Halo! Saya EduReg Assistant. Tanyakan jadwal PPDB, jalur & kuota, syarat berkas, atau status pendaftaran Anda.",
            isUser = false
        )
    ),
    val suggestions: List<String> = emptyList(),
    val inputText: String = "",
    val sessionId: String? = null,
    val isSending: Boolean = false,
    val errorMessage: String? = null
)

class ChatbotViewModel(
    private val repositoryInfoPpdb: RepositoryInfoPpdb
) : ViewModel() {

    var uiState by mutableStateOf(ChatbotUiState())
        private set

    init {
        loadSuggestions()
    }

    fun loadSuggestions() {
        viewModelScope.launch {
            repositoryInfoPpdb.getChatbotSuggestions()
                .onSuccess { data ->
                    uiState = uiState.copy(suggestions = data.suggestions)
                }
        }
    }

    fun updateInput(text: String) {
        uiState = uiState.copy(inputText = text, errorMessage = null)
    }

    fun sendMessage(overrideText: String? = null) {
        val text = (overrideText ?: uiState.inputText).trim()
        if (text.isEmpty() || uiState.isSending) return

        val userMsg = ChatMessageItem(text = text, isUser = true)
        uiState = uiState.copy(
            messages = uiState.messages + userMsg,
            inputText = if (overrideText == null) "" else uiState.inputText,
            isSending = true,
            errorMessage = null
        )

        viewModelScope.launch {
            repositoryInfoPpdb.sendChatbotMessage(text, uiState.sessionId)
                .onSuccess { res ->
                    val botMsg = ChatMessageItem(
                        text = res.reply,
                        isUser = false,
                        quickReplies = res.quickReplies
                    )
                    uiState = uiState.copy(
                        messages = uiState.messages + botMsg,
                        sessionId = res.sessionId ?: uiState.sessionId,
                        isSending = false
                    )
                }
                .onFailure { err ->
                    uiState = uiState.copy(
                        isSending = false,
                        errorMessage = err.message
                    )
                }
        }
    }
}
