package com.example.edureg.repositori

import android.content.Context
import android.content.SharedPreferences
import com.example.edureg.modeldata.User
import com.google.gson.Gson
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SessionManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()

    private val _currentUser = MutableStateFlow(loadSavedUser())
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _baseUrl = MutableStateFlow(loadBaseUrl())
    val baseUrl: StateFlow<String> = _baseUrl.asStateFlow()

    private fun loadSavedUser(): User? {
        val raw = prefs.getString(KEY_USER, null) ?: return null
        return runCatching { gson.fromJson(raw, User::class.java) }.getOrNull()
    }

    private fun loadBaseUrl(): String {
        val saved = prefs.getString(KEY_BASE_URL, null)?.trim().orEmpty()
        return normalizeBaseUrl(saved.ifBlank { DEFAULT_BASE_URL })
    }

    fun getAccessToken(): String? = prefs.getString(KEY_ACCESS_TOKEN, null)

    fun getRefreshToken(): String? = prefs.getString(KEY_REFRESH_TOKEN, null)

    fun getBaseUrl(): String = _baseUrl.value

    fun isOnboardingDone(): Boolean = prefs.getBoolean(KEY_ONBOARDING_DONE, false)

    fun setOnboardingDone() {
        prefs.edit().putBoolean(KEY_ONBOARDING_DONE, true).apply()
    }

    fun getCurrentUserId(): Int = _currentUser.value?.id ?: 0

    fun setBaseUrl(url: String) {
        val normalized = normalizeBaseUrl(url)
        prefs.edit().putString(KEY_BASE_URL, normalized).apply()
        _baseUrl.value = normalized
    }

    fun saveAuth(accessToken: String, refreshToken: String, user: User) {
        prefs.edit()
            .putString(KEY_ACCESS_TOKEN, accessToken)
            .putString(KEY_REFRESH_TOKEN, refreshToken)
            .putString(KEY_USER, gson.toJson(user))
            .apply()
        _currentUser.value = user
    }

    fun updateAccessToken(accessToken: String) {
        prefs.edit().putString(KEY_ACCESS_TOKEN, accessToken).apply()
    }

    fun updateUser(user: User) {
        prefs.edit().putString(KEY_USER, gson.toJson(user)).apply()
        _currentUser.value = user
    }

    fun clearSession() {
        prefs.edit()
            .remove(KEY_ACCESS_TOKEN)
            .remove(KEY_REFRESH_TOKEN)
            .remove(KEY_USER)
            .apply()
        _currentUser.value = null
    }

    companion object {
        private const val PREF_NAME = "edureg_session_prefs"
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_REFRESH_TOKEN = "refresh_token"
        private const val KEY_USER = "user_json"
        private const val KEY_BASE_URL = "base_url"
        private const val KEY_ONBOARDING_DONE = "onboarding_done"
        const val DEFAULT_BASE_URL = "http://10.0.2.2:3000/api/v1/"

        fun normalizeBaseUrl(raw: String): String {
            var cleaned = raw.trim()
            if (cleaned.isEmpty()) return DEFAULT_BASE_URL
            if (!cleaned.startsWith("http://") && !cleaned.startsWith("https://")) {
                cleaned = "http://$cleaned"
            }
            if (!cleaned.endsWith("/")) {
                cleaned += "/"
            }
            if (!cleaned.endsWith("api/v1/")) {
                cleaned = cleaned.removeSuffix("/") + "/api/v1/"
            }
            return cleaned
        }
    }
}
