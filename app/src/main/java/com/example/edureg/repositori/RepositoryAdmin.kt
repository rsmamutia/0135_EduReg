package com.example.edureg.repositori

import android.content.Context
import com.example.edureg.modeldata.*
import java.io.File

interface RepositoryAdmin {
    suspend fun getDashboardStats(): Result<DashboardStats>
    suspend fun listPendaftar(status: String? = null, jalurId: Int? = null, search: String? = null): Result<List<Pendaftaran>>
    suspend fun detailPendaftar(id: Int): Result<Pendaftaran>
    suspend fun lockPendaftar(id: Int): Result<String>
    suspend fun unlockPendaftar(id: Int): Result<String>
    suspend fun verifikasiPendaftar(id: Int, status: String, catatan: String?): Result<String>
    suspend fun softDeletePendaftar(id: Int): Result<String>
    suspend fun verifyQrCode(token: String): Result<Pendaftaran>
    suspend fun getRankingJalur(jalurId: Int): Result<RankingJalurData>
    suspend fun tetapkanHasilSeleksi(items: List<SeleksiItemRequest>): Result<String>
    suspend fun createPengumuman(judul: String, isi: String, jalurId: Int? = null): Result<String>
    suspend fun exportExcel(): Result<File>
    suspend fun exportPdf(): Result<File>
    suspend fun getLogAktivitas(): Result<List<LogAktivitas>>
    suspend fun listPeriode(): Result<List<PeriodePpdb>>
    suspend fun createPeriode(request: CreatePeriodeRequest): Result<PeriodePpdb>
    suspend fun updatePeriode(id: Int, request: CreatePeriodeRequest): Result<PeriodePpdb>
    suspend fun deletePeriode(id: Int): Result<String>
    suspend fun listJalur(search: String? = null): Result<List<Jalur>>
    suspend fun createJalur(request: CreateJalurRequest): Result<Jalur>
    suspend fun updateJalur(id: Int, request: CreateJalurRequest): Result<Jalur>
    suspend fun deleteJalur(id: Int): Result<String>
    suspend fun updateProfilSekolah(request: UpdateProfilSekolahRequest): Result<ProfilSekolah>
    suspend fun listUsers(role: String? = null, search: String? = null): Result<List<User>>
    suspend fun createAdminUser(request: CreateAdminUserRequest): Result<User>
    suspend fun updateUserRoleStatus(id: Int, request: UpdateUserRequest): Result<User>
}

class NetworkRepositoryAdmin(
    private val context: Context,
    private val apiProvider: () -> EduRegApiService
) : RepositoryAdmin {

    override suspend fun getDashboardStats(): Result<DashboardStats> = runCatching {
        apiProvider().getDashboardStats().data ?: DashboardStats()
    }.recoverCatching { throw IllegalStateException(parseApiError(it)) }

    override suspend fun listPendaftar(
        status: String?,
        jalurId: Int?,
        search: String?
    ): Result<List<Pendaftaran>> = runCatching {
        apiProvider().listPendaftar(
            status = status?.takeIf { it.isNotBlank() },
            jalurId = jalurId,
            search = search?.takeIf { it.isNotBlank() }
        ).data ?: emptyList()
    }.recoverCatching { throw IllegalStateException(parseApiError(it)) }

    override suspend fun detailPendaftar(id: Int): Result<Pendaftaran> = runCatching {
        apiProvider().detailPendaftar(id).data
            ?: throw IllegalStateException("Detail pendaftar tidak ditemukan")
    }.recoverCatching { throw IllegalStateException(parseApiError(it)) }

    override suspend fun lockPendaftar(id: Int): Result<String> = runCatching {
        apiProvider().lockPendaftar(id).message
    }.recoverCatching { throw IllegalStateException(parseApiError(it)) }

    override suspend fun unlockPendaftar(id: Int): Result<String> = runCatching {
        apiProvider().unlockPendaftar(id).message
    }.recoverCatching { throw IllegalStateException(parseApiError(it)) }

    override suspend fun verifikasiPendaftar(
        id: Int,
        status: String,
        catatan: String?
    ): Result<String> = runCatching {
        apiProvider().verifikasiPendaftar(id, VerifikasiStatusRequest(status, catatan)).message
    }.recoverCatching { throw IllegalStateException(parseApiError(it)) }

    override suspend fun softDeletePendaftar(id: Int): Result<String> = runCatching {
        apiProvider().softDeletePendaftar(id).message
    }.recoverCatching { throw IllegalStateException(parseApiError(it)) }

    override suspend fun verifyQrCode(token: String): Result<Pendaftaran> = runCatching {
        apiProvider().verifyQrCode(token.trim()).data
            ?: throw IllegalStateException("QR Code tidak valid")
    }.recoverCatching { throw IllegalStateException(parseApiError(it)) }

    override suspend fun getRankingJalur(jalurId: Int): Result<RankingJalurData> = runCatching {
        apiProvider().getRankingJalur(jalurId).data ?: RankingJalurData()
    }.recoverCatching { throw IllegalStateException(parseApiError(it)) }

    override suspend fun tetapkanHasilSeleksi(items: List<SeleksiItemRequest>): Result<String> = runCatching {
        apiProvider().tetapkanHasilSeleksi(TetapkanSeleksiRequest(items)).message
    }.recoverCatching { throw IllegalStateException(parseApiError(it)) }

    override suspend fun createPengumuman(judul: String, isi: String, jalurId: Int?): Result<String> = runCatching {
        apiProvider().createPengumuman(CreatePengumumanRequest(judul.trim(), isi.trim(), jalurId)).message
    }.recoverCatching { throw IllegalStateException(parseApiError(it)) }

    override suspend fun exportExcel(): Result<File> = runCatching {
        val res = apiProvider().exportExcel()
        if (!res.isSuccessful) throw IllegalStateException("Gagal ekspor Excel (${res.code()})")
        val body = res.body() ?: throw IllegalStateException("File Excel kosong")
        val file = File(context.cacheDir, "Laporan_PPDB_EduReg.xlsx")
        body.byteStream().use { input -> file.outputStream().use { output -> input.copyTo(output) } }
        file
    }.recoverCatching { throw IllegalStateException(parseApiError(it)) }

    override suspend fun exportPdf(): Result<File> = runCatching {
        val res = apiProvider().exportPdf()
        if (!res.isSuccessful) throw IllegalStateException("Gagal ekspor PDF (${res.code()})")
        val body = res.body() ?: throw IllegalStateException("File PDF kosong")
        val file = File(context.cacheDir, "Laporan_PPDB_EduReg.pdf")
        body.byteStream().use { input -> file.outputStream().use { output -> input.copyTo(output) } }
        file
    }.recoverCatching { throw IllegalStateException(parseApiError(it)) }

    override suspend fun getLogAktivitas(): Result<List<LogAktivitas>> = runCatching {
        apiProvider().getLogAktivitas().data ?: emptyList()
    }.recoverCatching { throw IllegalStateException(parseApiError(it)) }

    override suspend fun listPeriode(): Result<List<PeriodePpdb>> = runCatching {
        apiProvider().listPeriode().data ?: emptyList()
    }.recoverCatching { throw IllegalStateException(parseApiError(it)) }

    override suspend fun createPeriode(request: CreatePeriodeRequest): Result<PeriodePpdb> = runCatching {
        apiProvider().createPeriode(request).data ?: throw IllegalStateException("Gagal membuat periode")
    }.recoverCatching { throw IllegalStateException(parseApiError(it)) }

    override suspend fun updatePeriode(id: Int, request: CreatePeriodeRequest): Result<PeriodePpdb> = runCatching {
        apiProvider().updatePeriode(id, request).data ?: throw IllegalStateException("Gagal memperbarui periode")
    }.recoverCatching { throw IllegalStateException(parseApiError(it)) }

    override suspend fun deletePeriode(id: Int): Result<String> = runCatching {
        apiProvider().deletePeriode(id).message
    }.recoverCatching { throw IllegalStateException(parseApiError(it)) }

    override suspend fun listJalur(search: String?): Result<List<Jalur>> = runCatching {
        apiProvider().listJalur(search?.takeIf { it.isNotBlank() }).data ?: emptyList()
    }.recoverCatching { throw IllegalStateException(parseApiError(it)) }

    override suspend fun createJalur(request: CreateJalurRequest): Result<Jalur> = runCatching {
        apiProvider().createJalur(request).data ?: throw IllegalStateException("Gagal membuat jalur")
    }.recoverCatching { throw IllegalStateException(parseApiError(it)) }

    override suspend fun updateJalur(id: Int, request: CreateJalurRequest): Result<Jalur> = runCatching {
        apiProvider().updateJalur(id, request).data ?: throw IllegalStateException("Gagal memperbarui jalur")
    }.recoverCatching { throw IllegalStateException(parseApiError(it)) }

    override suspend fun deleteJalur(id: Int): Result<String> = runCatching {
        apiProvider().deleteJalur(id).message
    }.recoverCatching { throw IllegalStateException(parseApiError(it)) }

    override suspend fun updateProfilSekolah(request: UpdateProfilSekolahRequest): Result<ProfilSekolah> = runCatching {
        apiProvider().updateProfilSekolah(request).data ?: throw IllegalStateException("Gagal memperbarui profil sekolah")
    }.recoverCatching { throw IllegalStateException(parseApiError(it)) }

    override suspend fun listUsers(role: String?, search: String?): Result<List<User>> = runCatching {
        apiProvider().listUsers(role?.takeIf { it.isNotBlank() }, search?.takeIf { it.isNotBlank() }).data
            ?: emptyList()
    }.recoverCatching { throw IllegalStateException(parseApiError(it)) }

    override suspend fun createAdminUser(request: CreateAdminUserRequest): Result<User> = runCatching {
        apiProvider().createAdminUser(request).data ?: throw IllegalStateException("Gagal membuat akun admin")
    }.recoverCatching { throw IllegalStateException(parseApiError(it)) }

    override suspend fun updateUserRoleStatus(id: Int, request: UpdateUserRequest): Result<User> = runCatching {
        apiProvider().updateUserRoleStatus(id, request).data ?: throw IllegalStateException("Gagal memperbarui akun")
    }.recoverCatching { throw IllegalStateException(parseApiError(it)) }
}
