package com.example.edureg.repositori

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import com.example.edureg.modeldata.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.ByteArrayOutputStream
import java.io.File

interface RepositoryPendaftaran {
    suspend fun getMyPendaftaran(): Result<Pendaftaran?>
    suspend fun saveDraft(request: DraftPendaftaranRequest): Result<Pendaftaran>
    suspend fun saveDraftLokal(detail: DetailFormulirSiswa)
    suspend fun getDraftLokal(): DetailFormulirSiswa?
    suspend fun clearDraftLokal()
    suspend fun submitPendaftaran(): Result<SubmitPendaftaranResult>
    suspend fun getStatusDanPengumuman(): Result<StatusPengumumanData>
    suspend fun konfirmasiDaftarUlang(): Result<DaftarUlangResult>
    suspend fun downloadBuktiPdf(noPendaftaran: String?): Result<File>
    suspend fun listMyBerkas(): Result<List<Berkas>>
    suspend fun uploadBerkas(
        uri: Uri,
        jenisBerkas: String,
        persyaratanId: Int?
    ): Result<Berkas>
    suspend fun downloadBerkas(berkas: Berkas): Result<File>
    suspend fun deleteBerkas(id: Int): Result<String>
    suspend fun getMyNotifikasi(dibaca: Boolean? = null): Result<List<Notifikasi>>
    suspend fun markNotifikasiRead(id: String): Result<String>
}

class NetworkRepositoryPendaftaran(
    private val context: Context,
    private val apiProvider: () -> EduRegApiService,
    private val draftDao: DraftDao,
    private val sessionManager: SessionManager
) : RepositoryPendaftaran {

    override suspend fun getMyPendaftaran(): Result<Pendaftaran?> = runCatching {
        apiProvider().getMyPendaftaran().data
    }.recoverCatching { throw IllegalStateException(parseApiError(it)) }

    override suspend fun saveDraft(request: DraftPendaftaranRequest): Result<Pendaftaran> = runCatching {
        val response = apiProvider().saveDraft(request)
        response.data ?: throw IllegalStateException(response.message)
    }.recoverCatching { throw IllegalStateException(parseApiError(it)) }

    override suspend fun saveDraftLokal(detail: DetailFormulirSiswa) {
        val userId = sessionManager.getCurrentUserId()
        if (userId > 0) {
            draftDao.upsertDraft(detail.toDraftLokalEntity(userId))
        }
    }

    override suspend fun getDraftLokal(): DetailFormulirSiswa? {
        val userId = sessionManager.getCurrentUserId()
        if (userId <= 0) return null
        return draftDao.getDraftByUser(userId)?.toDetailFormulirSiswa()
    }

    override suspend fun clearDraftLokal() {
        val userId = sessionManager.getCurrentUserId()
        if (userId > 0) {
            draftDao.deleteDraft(userId)
        }
    }

    override suspend fun submitPendaftaran(): Result<SubmitPendaftaranResult> = runCatching {
        val response = apiProvider().submitPendaftaran()
        val data = response.data ?: throw IllegalStateException(response.message)
        clearDraftLokal()
        data
    }.recoverCatching { throw IllegalStateException(parseApiError(it)) }

    override suspend fun getStatusDanPengumuman(): Result<StatusPengumumanData> = runCatching {
        val response = apiProvider().getStatusDanPengumuman()
        response.data ?: throw IllegalStateException(response.message)
    }.recoverCatching { throw IllegalStateException(parseApiError(it)) }

    override suspend fun konfirmasiDaftarUlang(): Result<DaftarUlangResult> = runCatching {
        val response = apiProvider().konfirmasiDaftarUlang()
        response.data ?: throw IllegalStateException(response.message)
    }.recoverCatching { throw IllegalStateException(parseApiError(it)) }

    override suspend fun downloadBuktiPdf(noPendaftaran: String?): Result<File> = runCatching {
        val res = apiProvider().downloadBuktiPdf()
        if (!res.isSuccessful) {
            throw IllegalStateException("Gagal mengunduh PDF bukti pendaftaran (${res.code()})")
        }
        val body = res.body() ?: throw IllegalStateException("File PDF kosong")
        val filename = "Bukti_Pendaftaran_${noPendaftaran ?: "EduReg"}.pdf"
        val outFile = File(context.cacheDir, filename)
        body.byteStream().use { input ->
            outFile.outputStream().use { output -> input.copyTo(output) }
        }
        outFile
    }.recoverCatching { throw IllegalStateException(parseApiError(it)) }

    override suspend fun listMyBerkas(): Result<List<Berkas>> = runCatching {
        apiProvider().listMyBerkas().data ?: emptyList()
    }.recoverCatching { throw IllegalStateException(parseApiError(it)) }

    override suspend fun uploadBerkas(
        uri: Uri,
        jenisBerkas: String,
        persyaratanId: Int?
    ): Result<Berkas> = runCatching {
        val resolver = context.contentResolver
        var mimeType = resolver.getType(uri) ?: "application/octet-stream"
        var fileName = resolveFileName(uri) ?: "berkas_${System.currentTimeMillis()}.jpg"
        var bytes = resolver.openInputStream(uri)?.use { it.readBytes() }
            ?: throw IllegalStateException("Tidak dapat membaca file yang dipilih")

        // REQ-UPL-4: Kompresi otomatis gambar (kamera/galeri) agar tidak melebihi batas 2 MB
        if (mimeType.startsWith("image/") && bytes.size > 1_500_000) {
            val compressed = compressImageBytes(bytes)
            if (compressed != null) {
                bytes = compressed
                mimeType = "image/jpeg"
                if (!fileName.endsWith(".jpg", ignoreCase = true) && !fileName.endsWith(".jpeg", ignoreCase = true)) {
                    fileName = fileName.substringBeforeLast('.') + ".jpg"
                }
            }
        }

        if (bytes.size > 2 * 1024 * 1024) {
            throw IllegalStateException("Ukuran file melebihi batas maksimal 2 MB")
        }

        val filePart = MultipartBody.Part.createFormData(
            "file",
            fileName,
            bytes.toRequestBody(mimeType.toMediaTypeOrNull())
        )
        val jenisBody = jenisBerkas.toRequestBody("text/plain".toMediaTypeOrNull())
        val reqIdBody = persyaratanId?.toString()?.toRequestBody("text/plain".toMediaTypeOrNull())

        val response = apiProvider().uploadBerkas(filePart, jenisBody, reqIdBody)
        response.data ?: throw IllegalStateException(response.message)
    }.recoverCatching { throw IllegalStateException(parseApiError(it)) }

    private fun compressImageBytes(raw: ByteArray): ByteArray? {
        val original = BitmapFactory.decodeByteArray(raw, 0, raw.size) ?: return null
        val maxDim = 1600
        val ratio = minOf(maxDim.toFloat() / original.width, maxDim.toFloat() / original.height, 1f)
        val scaled = if (ratio < 1f) {
            Bitmap.createScaledBitmap(
                original,
                (original.width * ratio).toInt().coerceAtLeast(1),
                (original.height * ratio).toInt().coerceAtLeast(1),
                true
            )
        } else original

        var quality = 85
        var outBytes: ByteArray
        do {
            val baos = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, quality, baos)
            outBytes = baos.toByteArray()
            quality -= 10
        } while (outBytes.size > 1_800_000 && quality >= 35)

        if (scaled !== original) scaled.recycle()
        original.recycle()
        return outBytes
    }

    override suspend fun downloadBerkas(berkas: Berkas): Result<File> = runCatching {
        val res = apiProvider().downloadBerkas(berkas.id)
        if (!res.isSuccessful) {
            throw IllegalStateException("Gagal mengunduh berkas (${res.code()})")
        }
        val body = res.body() ?: throw IllegalStateException("File berkas kosong")
        val safeName = berkas.namaFileAsli.replace(Regex("[^a-zA-Z0-9._-]"), "_")
        val outFile = File(context.cacheDir, "berkas_${berkas.id}_$safeName")
        body.byteStream().use { input ->
            outFile.outputStream().use { output -> input.copyTo(output) }
        }
        outFile
    }.recoverCatching { throw IllegalStateException(parseApiError(it)) }

    override suspend fun deleteBerkas(id: Int): Result<String> = runCatching {
        apiProvider().deleteBerkas(id).message
    }.recoverCatching { throw IllegalStateException(parseApiError(it)) }

    override suspend fun getMyNotifikasi(dibaca: Boolean?): Result<List<Notifikasi>> = runCatching {
        apiProvider().getMyNotifikasi(dibaca).data ?: emptyList()
    }.recoverCatching { throw IllegalStateException(parseApiError(it)) }

    override suspend fun markNotifikasiRead(id: String): Result<String> = runCatching {
        apiProvider().markNotifikasiRead(id).message
    }.recoverCatching { throw IllegalStateException(parseApiError(it)) }

    private fun resolveFileName(uri: Uri): String? {
        return context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (cursor.moveToFirst() && index >= 0) cursor.getString(index) else null
        }
    }
}
