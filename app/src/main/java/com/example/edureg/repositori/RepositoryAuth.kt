package com.example.edureg.repositori

import com.example.edureg.modeldata.*
import kotlinx.coroutines.flow.StateFlow

interface RepositoryAuth {
    val currentUser: StateFlow<User?>
    val baseUrl: StateFlow<String>
    fun setBaseUrl(url: String)
    suspend fun login(email: String, password: String): Result<AuthData>
    suspend fun register(request: RegisterRequest): Result<RegisterData>
    suspend fun verifyOtp(email: String, code: String): Result<String>
    suspend fun resendOtp(email: String): Result<OtpPreviewData>
    suspend fun forgotPassword(email: String): Result<OtpPreviewData>
    suspend fun resetPassword(request: ResetPasswordRequest): Result<String>
    suspend fun getProfile(): Result<User>
    suspend fun updateProfile(nama: String, noHp: String): Result<User>
    suspend fun registerFcmToken(token: String): Result<Unit>
    suspend fun logout(): Result<Unit>
    fun isOnboardingDone(): Boolean
    fun setOnboardingDone()
}

class NetworkRepositoryAuth(
    private val apiProvider: () -> EduRegApiService,
    private val sessionManager: SessionManager
) : RepositoryAuth {

    override val currentUser: StateFlow<User?> = sessionManager.currentUser
    override val baseUrl: StateFlow<String> = sessionManager.baseUrl

    override fun setBaseUrl(url: String) {
        sessionManager.setBaseUrl(url)
    }

    override suspend fun login(email: String, password: String): Result<AuthData> = runCatching {
        val response = apiProvider().login(LoginRequest(email.trim(), password))
        val data = response.data ?: throw IllegalStateException(response.message)
        sessionManager.saveAuth(data.accessToken, data.refreshToken, data.user)
        data
    }.recoverCatching { throw IllegalStateException(parseApiError(it)) }

    override suspend fun register(request: RegisterRequest): Result<RegisterData> = runCatching {
        val response = apiProvider().register(request)
        response.data ?: throw IllegalStateException(response.message)
    }.recoverCatching { throw IllegalStateException(parseApiError(it)) }

    override suspend fun verifyOtp(email: String, code: String): Result<String> = runCatching {
        val response = apiProvider().verifyOtp(VerifyOtpRequest(email.trim(), code.trim()))
        response.message
    }.recoverCatching { throw IllegalStateException(parseApiError(it)) }

    override suspend fun resendOtp(email: String): Result<OtpPreviewData> = runCatching {
        val response = apiProvider().resendOtp(EmailRequest(email.trim()))
        response.data ?: OtpPreviewData(email = email.trim())
    }.recoverCatching { throw IllegalStateException(parseApiError(it)) }

    override suspend fun forgotPassword(email: String): Result<OtpPreviewData> = runCatching {
        val response = apiProvider().forgotPassword(EmailRequest(email.trim()))
        response.data ?: OtpPreviewData(email = email.trim())
    }.recoverCatching { throw IllegalStateException(parseApiError(it)) }

    override suspend fun resetPassword(request: ResetPasswordRequest): Result<String> = runCatching {
        val response = apiProvider().resetPassword(request)
        response.message
    }.recoverCatching { throw IllegalStateException(parseApiError(it)) }

    override suspend fun getProfile(): Result<User> = runCatching {
        val response = apiProvider().getProfile()
        val user = response.data ?: throw IllegalStateException(response.message)
        sessionManager.updateUser(user)
        user
    }.recoverCatching { throw IllegalStateException(parseApiError(it)) }

    override suspend fun updateProfile(nama: String, noHp: String): Result<User> = runCatching {
        val response = apiProvider().updateProfile(UpdateProfileRequest(nama.trim(), noHp.trim()))
        val user = response.data ?: throw IllegalStateException(response.message)
        sessionManager.updateUser(user)
        user
    }.recoverCatching { throw IllegalStateException(parseApiError(it)) }

    override suspend fun registerFcmToken(token: String): Result<Unit> = runCatching {
        apiProvider().updateFcmToken(mapOf("fcm_token" to token))
        Unit
    }

    override fun isOnboardingDone(): Boolean = sessionManager.isOnboardingDone()

    override fun setOnboardingDone() = sessionManager.setOnboardingDone()

    override suspend fun logout(): Result<Unit> = runCatching {
        val refresh = sessionManager.getRefreshToken()
        runCatching { apiProvider().logout(LogoutRequest(refresh)) }
        sessionManager.clearSession()
    }
}
