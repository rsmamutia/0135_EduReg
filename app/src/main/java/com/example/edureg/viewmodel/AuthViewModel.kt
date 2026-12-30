package com.example.edureg.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.edureg.modeldata.RegisterRequest
import com.example.edureg.modeldata.ResetPasswordRequest
import com.example.edureg.modeldata.User
import com.example.edureg.repositori.RepositoryAuth
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

enum class AuthMode {
    LOGIN, REGISTER, VERIFY_OTP, FORGOT_PASSWORD, RESET_PASSWORD
}

data class AuthUiState(
    val mode: AuthMode = AuthMode.LOGIN,
    val nama: String = "",
    val email: String = "",
    val noHp: String = "",
    val password: String = "",
    val konfirmasiPassword: String = "",
    val otpCode: String = "",
    val privacyAccepted: Boolean = true,
    val otpPreview: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null
)

class AuthViewModel(private val repositoryAuth: RepositoryAuth) : ViewModel() {

    var uiState by mutableStateOf(AuthUiState())
        private set

    var resendCooldownSeconds by mutableIntStateOf(0)
        private set

    val currentUser: StateFlow<User?> = repositoryAuth.currentUser

    fun isOnboardingDone(): Boolean = repositoryAuth.isOnboardingDone()

    fun setOnboardingDone() = repositoryAuth.setOnboardingDone()

    private var cooldownJob: Job? = null

    fun setMode(mode: AuthMode) {
        uiState = uiState.copy(mode = mode, errorMessage = null, infoMessage = null)
    }

    fun updateForm(
        nama: String = uiState.nama,
        email: String = uiState.email,
        noHp: String = uiState.noHp,
        password: String = uiState.password,
        konfirmasiPassword: String = uiState.konfirmasiPassword,
        otpCode: String = uiState.otpCode,
        privacyAccepted: Boolean = uiState.privacyAccepted
    ) {
        uiState = uiState.copy(
            nama = nama,
            email = email,
            noHp = noHp,
            password = password,
            konfirmasiPassword = konfirmasiPassword,
            otpCode = otpCode,
            privacyAccepted = privacyAccepted,
            errorMessage = null
        )
    }

    fun clearMessages() {
        uiState = uiState.copy(errorMessage = null, infoMessage = null)
    }

    fun login(onSuccess: (User) -> Unit) {
        if (uiState.email.isBlank() || uiState.password.isBlank()) {
            uiState = uiState.copy(errorMessage = "Email dan password wajib diisi")
            return
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(uiState.email.trim()).matches()) {
            uiState = uiState.copy(errorMessage = "Format email tidak valid")
            return
        }
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null, infoMessage = null)
            repositoryAuth.login(uiState.email, uiState.password)
                .onSuccess { authData ->
                    uiState = uiState.copy(isLoading = false)
                    onSuccess(authData.user)
                }
                .onFailure { err ->
                    uiState = uiState.copy(isLoading = false, errorMessage = err.message)
                }
        }
    }

    fun register() {
        val nama = uiState.nama.trim()
        val email = uiState.email.trim()
        val noHp = uiState.noHp.trim()
        val pass = uiState.password

        if (nama.isBlank() || email.isBlank() || noHp.isBlank() || pass.isBlank()) {
            uiState = uiState.copy(errorMessage = "Semua kolom wajib diisi")
            return
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            uiState = uiState.copy(errorMessage = "Format email tidak valid")
            return
        }
        if (!noHp.matches(Regex("^\\d{10,15}$"))) {
            uiState = uiState.copy(errorMessage = "Nomor HP harus berisi 10–15 digit angka")
            return
        }
        if (pass.length < 8 || !pass.any { it.isLetter() } || !pass.any { it.isDigit() }) {
            uiState = uiState.copy(errorMessage = "Password minimal 8 karakter dan wajib mengandung huruf serta angka")
            return
        }
        if (pass != uiState.konfirmasiPassword) {
            uiState = uiState.copy(errorMessage = "Konfirmasi password tidak cocok")
            return
        }
        if (!uiState.privacyAccepted) {
            uiState = uiState.copy(errorMessage = "Setujui kebijakan privasi UU PDP terlebih dahulu")
            return
        }
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null, infoMessage = null)
            repositoryAuth.register(
                RegisterRequest(
                    nama = uiState.nama.trim(),
                    email = uiState.email.trim(),
                    noHp = uiState.noHp.trim(),
                    password = uiState.password,
                    konfirmasiPassword = uiState.konfirmasiPassword,
                    privacyAccepted = uiState.privacyAccepted
                )
            ).onSuccess { data ->
                startCooldown()
                uiState = uiState.copy(
                    isLoading = false,
                    mode = AuthMode.VERIFY_OTP,
                    otpPreview = data.otpPreview,
                    infoMessage = "Registrasi berhasil! Masukkan 6 digit kode OTP dari email."
                )
            }.onFailure { err ->
                uiState = uiState.copy(isLoading = false, errorMessage = err.message)
            }
        }
    }

    fun verifyOtp() {
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(uiState.email.trim()).matches()) {
            uiState = uiState.copy(errorMessage = "Format email tidak valid")
            return
        }
        if (!uiState.otpCode.matches(Regex("^\\d{6}$"))) {
            uiState = uiState.copy(errorMessage = "Kode OTP harus 6 digit angka")
            return
        }
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null, infoMessage = null)
            repositoryAuth.verifyOtp(uiState.email, uiState.otpCode)
                .onSuccess { msg ->
                    uiState = uiState.copy(
                        isLoading = false,
                        mode = AuthMode.LOGIN,
                        otpCode = "",
                        otpPreview = null,
                        infoMessage = msg
                    )
                }
                .onFailure { err ->
                    uiState = uiState.copy(isLoading = false, errorMessage = err.message)
                }
        }
    }

    fun resendOtp() {
        if (resendCooldownSeconds > 0 || uiState.email.isBlank()) return
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null, infoMessage = null)
            repositoryAuth.resendOtp(uiState.email)
                .onSuccess { data ->
                    startCooldown()
                    uiState = uiState.copy(
                        isLoading = false,
                        otpPreview = data.otpPreview,
                        infoMessage = "Kode OTP baru telah dikirim ke ${data.email}"
                    )
                }
                .onFailure { err ->
                    uiState = uiState.copy(isLoading = false, errorMessage = err.message)
                }
        }
    }

    fun forgotPassword() {
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(uiState.email.trim()).matches()) {
            uiState = uiState.copy(errorMessage = "Masukkan alamat email yang valid")
            return
        }
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null, infoMessage = null)
            repositoryAuth.forgotPassword(uiState.email)
                .onSuccess { data ->
                    uiState = uiState.copy(
                        isLoading = false,
                        mode = AuthMode.RESET_PASSWORD,
                        otpPreview = data.otpPreview,
                        password = "",
                        konfirmasiPassword = "",
                        otpCode = "",
                        infoMessage = "Kode reset password dikirim ke email Anda."
                    )
                }
                .onFailure { err ->
                    uiState = uiState.copy(isLoading = false, errorMessage = err.message)
                }
        }
    }

    fun resetPassword() {
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(uiState.email.trim()).matches()) {
            uiState = uiState.copy(errorMessage = "Format email tidak valid")
            return
        }
        if (!uiState.otpCode.matches(Regex("^\\d{6}$"))) {
            uiState = uiState.copy(errorMessage = "Kode OTP reset harus 6 digit angka")
            return
        }
        val pass = uiState.password
        if (pass.length < 8 || !pass.any { it.isLetter() } || !pass.any { it.isDigit() }) {
            uiState = uiState.copy(errorMessage = "Password baru minimal 8 karakter dengan huruf dan angka")
            return
        }
        if (pass != uiState.konfirmasiPassword) {
            uiState = uiState.copy(errorMessage = "Konfirmasi password baru tidak cocok")
            return
        }
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null, infoMessage = null)
            repositoryAuth.resetPassword(
                ResetPasswordRequest(
                    email = uiState.email.trim(),
                    code = uiState.otpCode.trim(),
                    passwordBaru = uiState.password,
                    konfirmasiPassword = uiState.konfirmasiPassword
                )
            ).onSuccess { msg ->
                uiState = uiState.copy(
                    isLoading = false,
                    mode = AuthMode.LOGIN,
                    otpCode = "",
                    otpPreview = null,
                    password = "",
                    konfirmasiPassword = "",
                    infoMessage = msg
                )
            }.onFailure { err ->
                uiState = uiState.copy(isLoading = false, errorMessage = err.message)
            }
        }
    }

    private fun startCooldown() {
        cooldownJob?.cancel()
        cooldownJob = viewModelScope.launch {
            resendCooldownSeconds = 60
            while (resendCooldownSeconds > 0) {
                delay(1000)
                resendCooldownSeconds--
            }
        }
    }
}
