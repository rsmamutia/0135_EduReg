package com.example.edureg.modeldata

import com.google.gson.annotations.SerializedName

data class ApiResponse<T>(
    val success: Boolean = false,
    val message: String = "",
    val data: T? = null,
    val meta: ApiMeta? = null
)

data class ApiMeta(
    val total: Int = 0,
    val page: Int = 1,
    val limit: Int = 20,
    @SerializedName("total_pages") val totalPages: Int = 1
)

data class User(
    val id: Int = 0,
    val nama: String = "",
    val email: String = "",
    @SerializedName("no_hp") val noHp: String = "",
    val role: String = "calon_siswa",
    @SerializedName("status_aktif") val statusAktif: Boolean = true,
    @SerializedName("email_verified") val emailVerified: Boolean = true,
    @SerializedName("created_at") val createdAt: String? = null
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val nama: String,
    val email: String,
    @SerializedName("no_hp") val noHp: String,
    val password: String,
    @SerializedName("konfirmasi_password") val konfirmasiPassword: String,
    @SerializedName("privacy_accepted") val privacyAccepted: Boolean = true
)

data class VerifyOtpRequest(
    val email: String,
    val code: String
)

data class EmailRequest(
    val email: String
)

data class RefreshRequest(
    @SerializedName("refresh_token") val refreshToken: String
)

data class LogoutRequest(
    @SerializedName("refresh_token") val refreshToken: String? = null
)

data class ResetPasswordRequest(
    val email: String,
    val code: String,
    @SerializedName("password_baru") val passwordBaru: String,
    @SerializedName("konfirmasi_password") val konfirmasiPassword: String
)

data class UpdateProfileRequest(
    val nama: String,
    @SerializedName("no_hp") val noHp: String
)

data class AuthData(
    @SerializedName("access_token") val accessToken: String = "",
    @SerializedName("refresh_token") val refreshToken: String = "",
    @SerializedName("token_type") val tokenType: String = "Bearer",
    val user: User = User()
)

data class RegisterData(
    @SerializedName("user_id") val userId: Int = 0,
    val email: String = "",
    @SerializedName("expires_in_seconds") val expiresInSeconds: Int = 300,
    @SerializedName("otp_preview") val otpPreview: String? = null
)

data class OtpPreviewData(
    val email: String = "",
    @SerializedName("expires_in_seconds") val expiresInSeconds: Int = 300,
    @SerializedName("otp_preview") val otpPreview: String? = null
)

data class RefreshTokenData(
    @SerializedName("access_token") val accessToken: String = "",
    @SerializedName("token_type") val tokenType: String = "Bearer"
)
