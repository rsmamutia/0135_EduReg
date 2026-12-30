package com.example.edureg.view

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.edureg.modeldata.Pendaftaran
import com.example.edureg.modeldata.StatusPengumumanData
import com.example.edureg.ui.theme.*
import com.example.edureg.viewmodel.PenyediaViewModel
import com.example.edureg.viewmodel.SiswaPortalUiState
import com.example.edureg.viewmodel.SiswaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanSiswa(
    navigateBackToHome: () -> Unit,
    navigateToFormulir: () -> Unit,
    navigateToBerkas: () -> Unit,
    navigateToNotifikasi: () -> Unit,
    navigateToChatbot: () -> Unit,
    onLoggedOut: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SiswaViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val state = viewModel.uiState
    val user by viewModel.currentUser.collectAsState()
    val baseUrl by viewModel.baseUrl.collectAsState()
    val context = LocalContext.current

    // SRS Section 4.1: Bottom navigation bar berisi Beranda, Pendaftaran, Status, Notifikasi, Profil
    var selectedTab by remember { mutableIntStateOf(0) }
    var showProfileDialog by remember { mutableStateOf(false) }
    var showServerDialog by remember { mutableStateOf(false) }
    var showFaqDialog by remember { mutableStateOf(false) }
    var showConfirmDaftarUlang by remember { mutableStateOf(false) }

    val tabTitles = listOf("Beranda", "Pendaftaran", "Status", "Notifikasi", "Profil")

    LaunchedEffect(Unit) {
        viewModel.loadPortalData()
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            EduRegTopAppBar(
                title = tabTitles[selectedTab],
                canNavigateBack = true,
                navigateUp = navigateBackToHome,
                actions = {
                    IconButton(onClick = viewModel::loadPortalData) {
                        Icon(Icons.Default.Refresh, contentDescription = "Muat Ulang")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Home, contentDescription = null) },
                    label = { Text("Beranda") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.EditNote, contentDescription = null) },
                    label = { Text("Daftar") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Verified, contentDescription = null) },
                    label = { Text("Status") }
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (state.unreadNotifCount > 0) {
                                    Badge { Text("${state.unreadNotifCount}") }
                                }
                            }
                        ) {
                            Icon(Icons.Default.Notifications, contentDescription = null)
                        }
                    },
                    label = { Text("Notif") }
                )
                NavigationBarItem(
                    selected = selectedTab == 4,
                    onClick = { selectedTab = 4 },
                    icon = { Icon(Icons.Default.Person, contentDescription = null) },
                    label = { Text("Profil") }
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(onClick = navigateToChatbot) {
                Icon(Icons.Default.SmartToy, contentDescription = "Asisten EduReg")
            }
        }
    ) { innerPadding ->
        if (state.isLoading) {
            LoadingView(Modifier.padding(innerPadding))
        } else {
            Box(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
            ) {
                when (selectedTab) {
                    0 -> TabBerandaSiswa(
                        state = state,
                        userName = user?.nama ?: "Calon Siswa",
                        onOpenFormulir = navigateToFormulir,
                        onOpenBerkas = navigateToBerkas,
                        onOpenStatus = { selectedTab = 2 }
                    )
                    1 -> TabPendaftaranSiswa(
                        pendaftaran = state.pendaftaran,
                        onOpenFormulir = navigateToFormulir,
                        onOpenBerkas = navigateToBerkas
                    )
                    2 -> TabStatusDanBuktiSiswa(
                        state = state,
                        onDownloadPdf = {
                            viewModel.downloadBuktiPdf { openDownloadedFile(context, it) }
                        },
                        onRequestDaftarUlang = { showConfirmDaftarUlang = true }
                    )
                    3 -> TabNotifikasiSiswa(
                        state = state,
                        onFilterChange = viewModel::setOnlyUnreadNotif,
                        onMarkRead = viewModel::markNotifRead,
                        onMarkAllRead = viewModel::markAllNotifRead,
                        onOpenFullNotifikasi = navigateToNotifikasi
                    )
                    4 -> TabProfilSiswa(
                        nama = user?.nama.orEmpty(),
                        email = user?.email.orEmpty(),
                        noHp = user?.noHp.orEmpty(),
                        onEditProfile = { showProfileDialog = true },
                        onOpenFaq = { showFaqDialog = true },
                        onOpenChatbot = navigateToChatbot,
                        onOpenServer = { showServerDialog = true },
                        onLogout = { viewModel.logout(onLoggedOut) }
                    )
                }
            }
        }
    }

    if (showConfirmDaftarUlang) {
        AlertDialog(
            onDismissRequest = { showConfirmDaftarUlang = false },
            title = { Text("Konfirmasi Daftar Ulang?") },
            text = { Text("Anda akan mengonfirmasi daftar ulang sebagai peserta didik diterima. Lanjutkan?") },
            confirmButton = {
                Button(onClick = {
                    showConfirmDaftarUlang = false
                    viewModel.konfirmasiDaftarUlang()
                }) { Text("Ya, Konfirmasi") }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDaftarUlang = false }) { Text("Batal") }
            }
        )
    }

    if (showProfileDialog && user != null) {
        var nama by remember(user) { mutableStateOf(user?.nama.orEmpty()) }
        var noHp by remember(user) { mutableStateOf(user?.noHp.orEmpty()) }
        var profileErr by remember(user) { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { showProfileDialog = false },
            title = { Text("Perbarui Profil Akun") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = nama,
                        onValueChange = { nama = filterName(it); profileErr = null },
                        label = { Text("Nama Lengkap") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = noHp,
                        onValueChange = { noHp = filterDigits(it, 15); profileErr = null },
                        label = { Text("Nomor HP (10–15 digit)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    profileErr?.let { err ->
                        Text(err, color = RedError, style = MaterialTheme.typography.labelMedium)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val cleanNama = nama.trim()
                    val cleanHp = noHp.trim()
                    when {
                        cleanNama.length < 2 -> profileErr = "Nama lengkap minimal 2 karakter."
                        !Regex("^\\d{10,15}$").matches(cleanHp) -> profileErr = "Nomor HP harus 10–15 digit angka."
                        else -> {
                            viewModel.updateProfile(cleanNama, cleanHp)
                            showProfileDialog = false
                        }
                    }
                }) { Text("Simpan") }
            },
            dismissButton = {
                TextButton(onClick = { showProfileDialog = false }) { Text("Batal") }
            }
        )
    }

    if (showFaqDialog) {
        AlertDialog(
            onDismissRequest = { showFaqDialog = false },
            title = { Text("Bantuan & FAQ PPDB") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("1. Bagaimana cara mendaftar?", fontWeight = FontWeight.Bold)
                    Text("Buka tab Daftar -> Formulir Pendaftaran, lengkapi 4 langkah, unggah berkas wajib (maks 2 MB JPG/PNG/PDF), lalu kirim pendaftaran.")
                    Text("2. Kapan hasil seleksi muncul?", fontWeight = FontWeight.Bold)
                    Text("Hasil seleksi dibuka otomatis sesuai jadwal tanggal & jam pengumuman yang ditetapkan sekolah.")
                    Text("3. Bagaimana jika ada kesalahan berkas?", fontWeight = FontWeight.Bold)
                    Text("Jika status Perlu Perbaikan, perbaiki berkas/data lalu kirim ulang.")
                }
            },
            confirmButton = {
                Button(onClick = { showFaqDialog = false }) { Text("Tutup") }
            }
        )
    }

    if (showServerDialog) {
        var urlInput by remember(baseUrl) { mutableStateOf(baseUrl) }
        AlertDialog(
            onDismissRequest = { showServerDialog = false },
            title = { Text("URL Server Backend") },
            text = {
                OutlinedTextField(
                    value = urlInput,
                    onValueChange = { urlInput = it },
                    label = { Text("Base URL API") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.updateServerUrl(urlInput)
                    showServerDialog = false
                }) { Text("Simpan") }
            },
            dismissButton = {
                TextButton(onClick = { showServerDialog = false }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun TabBerandaSiswa(
    state: SiswaPortalUiState,
    userName: String,
    onOpenFormulir: () -> Unit,
    onOpenBerkas: () -> Unit,
    onOpenStatus: () -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        state.errorMessage?.let { item { MessageBanner(it, isError = true) } }
        state.infoMessage?.let { item { MessageBanner(it, isError = false) } }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Halo, $userName", style = MaterialTheme.typography.titleLarge)
                    val pend = state.pendaftaran
                    if (pend != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(pend.noPendaftaran ?: "Draft Formulir", fontWeight = FontWeight.Bold)
                            StatusBadge(state.statusPengumuman?.status ?: pend.status)
                        }
                        TextButton(onClick = onOpenStatus) { Text("Lihat Detail Status & Kartu Bukti") }
                    } else {
                        Text(
                            "Anda belum membuat pendaftaran pada periode aktif.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Button(onClick = onOpenFormulir, modifier = Modifier.heightIn(min = 48.dp)) {
                            Text("Mulai Daftar PPDB")
                        }
                    }
                }
            }
        }

        state.infoPpdb?.periodeAktif?.let { periode ->
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Jadwal Terdekat (${periode.namaPeriode})", style = MaterialTheme.typography.titleMedium)
                        Text("Tutup Pendaftaran: ${formatIsoDateShort(periode.tglTutup)} WIB")
                        Text("Pengumuman Seleksi: ${formatIsoDateShort(periode.tglPengumuman)} WIB")
                        Text("Batas Daftar Ulang: ${formatIsoDateShort(periode.batasDaftarUlang)} WIB")
                    }
                }
            }
        }

        val latestNotif = state.notifikasiList.firstOrNull()
        if (latestNotif != null) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Pengumuman / Notifikasi Terbaru", style = MaterialTheme.typography.titleMedium)
                        Text(latestNotif.judul, fontWeight = FontWeight.SemiBold)
                        Text(latestNotif.isi, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onOpenFormulir, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                    Text("Isi Formulir")
                }
                OutlinedButton(onClick = onOpenBerkas, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                    Text("Unggah Berkas")
                }
            }
        }
    }
}

@Composable
private fun TabPendaftaranSiswa(
    pendaftaran: Pendaftaran?,
    onOpenFormulir: () -> Unit,
    onOpenBerkas: () -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("1. Formulir Pendaftaran Bertahap", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Lengkapi data jalur, data calon siswa (NISN, NIK, TTL), sekolah asal, dan orang tua/wali. Draft tersimpan otomatis di database lokal Room.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    if (pendaftaran != null) {
                        Text("Jalur dipilih: ${pendaftaran.jalur?.namaJalur ?: "-"}")
                        Text("Nama siswa: ${pendaftaran.dataSiswa?.nama ?: "-"}")
                    }
                    Button(onClick = onOpenFormulir, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                        Text("Buka Formulir Stepper")
                    }
                }
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("2. Unggah Berkas Persyaratan", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Unggah dokumen wajib (KK, Akta, Rapor, Pas Foto, atau Sertifikat) dari Kamera atau Galeri/File (JPG, PNG, PDF maks 2 MB).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    Text("Jumlah berkas terunggah: ${pendaftaran?.berkasList?.size ?: 0}")
                    OutlinedButton(onClick = onOpenBerkas, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                        Text("Kelola & Unggah Berkas")
                    }
                }
            }
        }
    }
}

@Composable
private fun TabStatusDanBuktiSiswa(
    state: SiswaPortalUiState,
    onDownloadPdf: () -> Unit,
    onRequestDaftarUlang: () -> Unit
) {
    val pendaftaran = state.pendaftaran
    val statusData = state.statusPengumuman

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        if (pendaftaran == null) {
            item {
                MessageBanner("Belum ada pendaftaran aktif. Silakan isi formulir terlebih dahulu.", isError = false)
            }
        } else {
            val statusTampil = statusData?.status ?: pendaftaran.status
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(pendaftaran.noPendaftaran ?: "Draft", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                Text("Jalur: ${statusData?.jalur ?: pendaftaran.jalur?.namaJalur ?: "-"}")
                            }
                            StatusBadge(statusTampil)
                        }
                        if (statusData?.skor != null || statusData?.peringkat != null) {
                            HorizontalDivider()
                            Text("Skor: ${statusData.skor ?: "-"} • Peringkat: #${statusData.peringkat ?: "-"}")
                        }
                        val catatan = statusData?.catatanAdmin ?: pendaftaran.catatanAdmin
                        if (!catatan.isNullOrBlank()) {
                            Surface(color = AmberContainer, shape = MaterialTheme.shapes.small, modifier = Modifier.fillMaxWidth()) {
                                Text("Catatan Panitia: $catatan", color = AmberTertiary, modifier = Modifier.padding(10.dp))
                            }
                        }
                        if (statusTampil == "diterima") {
                            Button(
                                onClick = onRequestDaftarUlang,
                                enabled = !state.actionLoading,
                                colors = ButtonDefaults.buttonColors(containerColor = GreenSuccess),
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            ) {
                                Text("Konfirmasi Daftar Ulang")
                            }
                        }
                    }
                }
            }

            if (pendaftaran.status != "draft" && !pendaftaran.qrToken.isNullOrBlank()) {
                item {
                    val qrJson = "{\"no_pendaftaran\":\"${pendaftaran.noPendaftaran}\",\"qr_token\":\"${pendaftaran.qrToken}\"}"
                    val cardContext = LocalContext.current
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp).fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Pratinjau Kartu Bukti & QR Code", style = MaterialTheme.typography.titleMedium)
                            QrCodeImage(content = qrJson, size = 150.dp)
                            Text("No: ${pendaftaran.noPendaftaran}", fontWeight = FontWeight.Bold)
                            Text("Nama: ${pendaftaran.dataSiswa?.nama ?: "-"}")
                            OutlinedButton(
                                onClick = {
                                    val clipboard = cardContext.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    clipboard.setPrimaryClip(ClipData.newPlainText("EduReg QR Token", pendaftaran.qrToken))
                                    Toast.makeText(cardContext, "Token QR disalin ke clipboard", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Salin Token QR")
                            }
                            Button(
                                onClick = onDownloadPdf,
                                enabled = !state.actionLoading,
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Unduh Kartu Bukti PDF")
                            }
                        }
                    }
                }
            }

            val riwayat = statusData?.riwayatStatus ?: pendaftaran.riwayatStatus
            if (riwayat.isNotEmpty()) {
                item { Text("Timeline Riwayat Status", style = MaterialTheme.typography.titleMedium) }
                items(riwayat) { item ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(12.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                StatusBadge(item.status)
                                Spacer(Modifier.height(4.dp))
                                Text(item.catatan ?: "-")
                            }
                            Text(formatIsoDateShort(item.waktu), style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TabNotifikasiSiswa(
    state: SiswaPortalUiState,
    onFilterChange: (Boolean) -> Unit,
    onMarkRead: (Int) -> Unit,
    onMarkAllRead: () -> Unit,
    onOpenFullNotifikasi: () -> Unit
) {
    val items = if (state.onlyUnreadNotif) state.notifikasiList.filter { !it.dibaca } else state.notifikasiList
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = !state.onlyUnreadNotif, onClick = { onFilterChange(false) }, label = { Text("Semua") })
                    FilterChip(selected = state.onlyUnreadNotif, onClick = { onFilterChange(true) }, label = { Text("Belum Dibaca") })
                }
                TextButton(onClick = onMarkAllRead) { Text("Baca Semua") }
            }
        }
        if (items.isEmpty()) {
            item { Text("Tidak ada notifikasi.", color = TextSecondary) }
        } else {
            items(items, key = { it.id }) { notif ->
                Card(
                    onClick = { if (!notif.dibaca) onMarkRead(notif.id) },
                    colors = CardDefaults.cardColors(
                        containerColor = if (notif.dibaca) MaterialTheme.colorScheme.surface else BlueContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(notif.judul, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Text(formatIsoDateShort(notif.waktu), style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                        }
                        Text(notif.isi)
                    }
                }
            }
        }
        item {
            TextButton(onClick = onOpenFullNotifikasi) { Text("Buka Layar Notifikasi Penuh") }
        }
    }
}

@Composable
private fun TabProfilSiswa(
    nama: String,
    email: String,
    noHp: String,
    onEditProfile: () -> Unit,
    onOpenFaq: () -> Unit,
    onOpenChatbot: () -> Unit,
    onOpenServer: () -> Unit,
    onLogout: () -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(nama, style = MaterialTheme.typography.titleLarge)
                    Text(email, color = TextSecondary)
                    Text("No HP: $noHp", color = TextSecondary)
                    Spacer(Modifier.height(6.dp))
                    Button(onClick = onEditProfile, modifier = Modifier.heightIn(min = 48.dp)) {
                        Text("Edit Profil")
                    }
                }
            }
        }
        item {
            Card(onClick = onOpenFaq, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = null, tint = BluePrimary)
                    Spacer(Modifier.width(12.dp))
                    Text("Bantuan & FAQ PPDB", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
        item {
            Card(onClick = onOpenChatbot, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.SmartToy, contentDescription = null, tint = TealSecondary)
                    Spacer(Modifier.width(12.dp))
                    Text("Tanya Asisten EduReg", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
        item {
            Card(onClick = onOpenServer, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Settings, contentDescription = null, tint = TextSecondary)
                    Spacer(Modifier.width(12.dp))
                    Text("Pengaturan URL Server", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
        item {
            OutlinedButton(
                onClick = onLogout,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = RedError),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Keluar dari Akun")
            }
        }
    }
}
