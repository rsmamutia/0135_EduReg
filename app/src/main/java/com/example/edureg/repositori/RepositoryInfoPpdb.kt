package com.example.edureg.repositori

import com.example.edureg.modeldata.*

interface RepositoryInfoPpdb {
    suspend fun getInfoPpdb(): Result<InfoPpdbData>
    suspend fun getJalurDetail(id: Int): Result<Jalur>
    suspend fun getChatbotSuggestions(): Result<ChatbotSuggestionsData>
    suspend fun sendChatbotMessage(message: String, sessionId: String?): Result<ChatbotReplyData>
}

class NetworkRepositoryInfoPpdb(
    private val apiProvider: () -> EduRegApiService
) : RepositoryInfoPpdb {

    override suspend fun getInfoPpdb(): Result<InfoPpdbData> = runCatching {
        val response = apiProvider().getInfoPpdb()
        response.data ?: InfoPpdbData()
    }.recoverCatching { throw IllegalStateException(parseApiError(it)) }

    override suspend fun getJalurDetail(id: Int): Result<Jalur> = runCatching {
        val response = apiProvider().getJalurDetail(id)
        response.data ?: throw IllegalStateException(response.message)
    }.recoverCatching { throw IllegalStateException(parseApiError(it)) }

    override suspend fun getChatbotSuggestions(): Result<ChatbotSuggestionsData> = runCatching {
        val response = apiProvider().getChatbotSuggestions()
        response.data ?: ChatbotSuggestionsData()
    }.recoverCatching { throw IllegalStateException(parseApiError(it)) }

    override suspend fun sendChatbotMessage(
        message: String,
        sessionId: String?
    ): Result<ChatbotReplyData> = runCatching {
        val response = apiProvider().sendChatbotMessage(ChatbotMessageRequest(message, sessionId))
        response.data ?: throw IllegalStateException(response.message)
    }.recoverCatching { throw IllegalStateException(parseApiError(it)) }
}
