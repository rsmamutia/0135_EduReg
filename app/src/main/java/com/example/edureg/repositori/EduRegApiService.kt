package com.example.edureg.repositori

import com.example.edureg.modeldata.*
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.HttpException
import retrofit2.Response
import retrofit2.http.*
import java.io.IOException

interface EduRegApiService {

    // --- AUTH (REQ-REG) ---
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): ApiResponse<RegisterData>

    @POST("auth/verify-otp")
    suspend fun verifyOtp(@Body request: VerifyOtpRequest): ApiResponse<Any?>

    @POST("auth/resend-otp")
    suspend fun resendOtp(@Body request: EmailRequest): ApiResponse<OtpPreviewData>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): ApiResponse<AuthData>

    @POST("auth/refresh")
    fun refreshTokenSync(@Body request: RefreshRequest): retrofit2.Call<ApiResponse<RefreshTokenData>>

    @POST("auth/logout")
    suspend fun logout(@Body request: LogoutRequest): ApiResponse<Any?>

    @POST("auth/forgot-password")
    suspend fun forgotPassword(@Body request: EmailRequest): ApiResponse<OtpPreviewData>

    @POST("auth/reset-password")
    suspend fun resetPassword(@Body request: ResetPasswordRequest): ApiResponse<Any?>

    @GET("auth/profile")
    suspend fun getProfile(): ApiResponse<User>

    @PUT("auth/profile")
    suspend fun updateProfile(@Body request: UpdateProfileRequest): ApiResponse<User>

    @POST("auth/fcm-token")
    suspend fun updateFcmToken(@Body body: Map<String, String>): ApiResponse<Any?>

    // --- INFO PPDB PUBLIK (REQ-INF) ---
    @GET("info-ppdb")
    suspend fun getInfoPpdb(): ApiResponse<InfoPpdbData>

    @GET("info-ppdb/jalur/{id}")
    suspend fun getJalurDetail(@Path("id") id: Int): ApiResponse<Jalur>

    // --- PENDAFTARAN CALON SISWA (REQ-FRM, REQ-STS, REQ-PRT) ---
    @GET("pendaftaran/me")
    suspend fun getMyPendaftaran(): ApiResponse<Pendaftaran?>

    @POST("pendaftaran/draft")
    suspend fun saveDraft(@Body request: DraftPendaftaranRequest): ApiResponse<Pendaftaran>

    @POST("pendaftaran/submit")
    suspend fun submitPendaftaran(): ApiResponse<SubmitPendaftaranResult>

    @GET("pendaftaran/status")
    suspend fun getStatusDanPengumuman(): ApiResponse<StatusPengumumanData>

    @POST("pendaftaran/daftar-ulang")
    suspend fun konfirmasiDaftarUlang(): ApiResponse<DaftarUlangResult>

    @Streaming
    @GET("pendaftaran/bukti-pdf")
    suspend fun downloadBuktiPdf(): Response<ResponseBody>

    // --- BERKAS (REQ-UPL) ---
    @GET("berkas")
    suspend fun listMyBerkas(): ApiResponse<List<Berkas>>

    @Multipart
    @POST("berkas")
    suspend fun uploadBerkas(
        @Part file: MultipartBody.Part,
        @Part("jenis_berkas") jenisBerkas: RequestBody,
        @Part("persyaratan_id") persyaratanId: RequestBody? = null
    ): ApiResponse<Berkas>

    @Streaming
    @GET("berkas/{id}/download")
    suspend fun downloadBerkas(@Path("id") id: Int): Response<ResponseBody>

    @DELETE("berkas/{id}")
    suspend fun deleteBerkas(@Path("id") id: Int): ApiResponse<Any?>

    // --- NOTIFIKASI (REQ-NTF) ---
    @GET("notifikasi")
    suspend fun getMyNotifikasi(
        @Query("dibaca") dibaca: Boolean? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 30
    ): ApiResponse<List<Notifikasi>>

    @PATCH("notifikasi/{id}/read")
    suspend fun markNotifikasiRead(@Path("id") id: String): ApiResponse<Any?>

    @POST("notifikasi/pengumuman")
    suspend fun createPengumuman(@Body request: CreatePengumumanRequest): ApiResponse<PengumumanResult>

    // --- VERIFIKASI ADMIN (REQ-VER) ---
    @GET("verifikasi/pendaftar")
    suspend fun listPendaftar(
        @Query("status") status: String? = null,
        @Query("jalur_id") jalurId: Int? = null,
        @Query("search") search: String? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 50
    ): ApiResponse<List<Pendaftaran>>

    @GET("verifikasi/pendaftar/{id}")
    suspend fun detailPendaftar(@Path("id") id: Int): ApiResponse<Pendaftaran>

    @DELETE("verifikasi/pendaftar/{id}")
    suspend fun softDeletePendaftar(@Path("id") id: Int): ApiResponse<Any?>

    @POST("verifikasi/pendaftar/{id}/lock")
    suspend fun lockPendaftar(@Path("id") id: Int): ApiResponse<Any?>

    @POST("verifikasi/pendaftar/{id}/unlock")
    suspend fun unlockPendaftar(@Path("id") id: Int): ApiResponse<Any?>

    @PATCH("verifikasi/pendaftar/{id}/status")
    suspend fun verifikasiPendaftar(
        @Path("id") id: Int,
        @Body request: VerifikasiStatusRequest
    ): ApiResponse<Any?>

    @GET("verifikasi/qr/{token}")
    suspend fun verifyQrCode(@Path("token") token: String): ApiResponse<Pendaftaran>

    // --- ADMIN & SUPER ADMIN (REQ-ADM) ---
    @GET("admin/dashboard")
    suspend fun getDashboardStats(): ApiResponse<DashboardStats>

    @Streaming
    @GET("admin/laporan/excel")
    suspend fun exportExcel(): Response<ResponseBody>

    @Streaming
    @GET("admin/laporan/pdf")
    suspend fun exportPdf(): Response<ResponseBody>

    @GET("admin/logs")
    suspend fun getLogAktivitas(@Query("limit") limit: Int = 50): ApiResponse<List<LogAktivitas>>

    @GET("admin/seleksi/ranking/{jalurId}")
    suspend fun getRankingJalur(@Path("jalurId") jalurId: Int): ApiResponse<RankingJalurData>

    @POST("admin/seleksi/tetapkan")
    suspend fun tetapkanHasilSeleksi(@Body request: TetapkanSeleksiRequest): ApiResponse<List<Any>>

    @GET("admin/periode")
    suspend fun listPeriode(): ApiResponse<List<PeriodePpdb>>

    @POST("admin/periode")
    suspend fun createPeriode(@Body request: CreatePeriodeRequest): ApiResponse<PeriodePpdb>

    @PUT("admin/periode/{id}")
    suspend fun updatePeriode(@Path("id") id: Int, @Body request: CreatePeriodeRequest): ApiResponse<PeriodePpdb>

    @DELETE("admin/periode/{id}")
    suspend fun deletePeriode(@Path("id") id: Int): ApiResponse<Any?>

    @GET("admin/jalur")
    suspend fun listJalur(@Query("search") search: String? = null): ApiResponse<List<Jalur>>

    @POST("admin/jalur")
    suspend fun createJalur(@Body request: CreateJalurRequest): ApiResponse<Jalur>

    @PUT("admin/jalur/{id}")
    suspend fun updateJalur(@Path("id") id: Int, @Body request: CreateJalurRequest): ApiResponse<Jalur>

    @DELETE("admin/jalur/{id}")
    suspend fun deleteJalur(@Path("id") id: Int): ApiResponse<Any?>

    @PUT("admin/profil-sekolah")
    suspend fun updateProfilSekolah(@Body request: UpdateProfilSekolahRequest): ApiResponse<ProfilSekolah>

    @GET("admin/users")
    suspend fun listUsers(
        @Query("role") role: String? = null,
        @Query("search") search: String? = null
    ): ApiResponse<List<User>>

    @POST("admin/users")
    suspend fun createAdminUser(@Body request: CreateAdminUserRequest): ApiResponse<User>

    @PATCH("admin/users/{id}")
    suspend fun updateUserRoleStatus(
        @Path("id") id: Int,
        @Body request: UpdateUserRequest
    ): ApiResponse<User>

    // --- CHATBOT ---
    @GET("chatbot/suggestions")
    suspend fun getChatbotSuggestions(): ApiResponse<ChatbotSuggestionsData>

    @POST("chatbot/message")
    suspend fun sendChatbotMessage(@Body request: ChatbotMessageRequest): ApiResponse<ChatbotReplyData>
}

private data class ApiErrorPayload(
    val message: String? = null,
    val errors: List<ApiFieldError>? = null
)

private data class ApiFieldError(
    val field: String? = null,
    @SerializedName("message") val message: String? = null
)

fun parseApiError(throwable: Throwable): String {
    return when (throwable) {
        is HttpException -> {
            val raw = throwable.response()?.errorBody()?.string()
            if (!raw.isNullOrBlank()) {
                val parsed = runCatching { Gson().fromJson(raw, ApiErrorPayload::class.java) }.getOrNull()
                if (parsed != null) {
                    val details = parsed.errors?.mapNotNull { it.message }?.takeIf { it.isNotEmpty() }
                    if (details != null) {
                        return "${parsed.message ?: "Validasi gagal"}:\n${details.joinToString("\n") { "• $it" }}"
                    }
                    if (!parsed.message.isNullOrBlank()) return parsed.message
                }
            }
            "Terjadi kesalahan server (${throwable.code()})"
        }
        is IOException -> "Gagal terhubung ke server EduReg. Pastikan backend aktif dan URL server benar."
        else -> throwable.message ?: "Terjadi kesalahan tidak terduga"
    }
}
