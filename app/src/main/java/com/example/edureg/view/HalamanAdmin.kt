package com.example.edureg.view

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.core.content.ContextCompat
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.edureg.modeldata.Pendaftaran
import com.example.edureg.ui.theme.*
import com.example.edureg.view.route.DestinasiAdmin
import com.example.edureg.viewmodel.AdminViewModel
import com.example.edureg.viewmodel.PenyediaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanAdmin(
    navigateBackToHome: () -> Unit,
    navigateToDetailPendaftar: (Int) -> Unit,
    navigateToManajemenAdmin: () -> Unit,
    onLoggedOut: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AdminViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val state = viewModel.uiState
    val currentUser by viewModel.currentUser.collectAsState()
    val context = LocalContext.current
    val role = currentUser?.role ?: "admin"
    val canMutate = role in listOf("admin", "super_admin")

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = buildList {
        add("Ringkasan")
        add("Pendaftar")
        if (canMutate) add("Seleksi & Info")
        add("Log Audit")
    }

    LaunchedEffect(Unit) {
        viewModel.loadAll()
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            EduRegTopAppBar(
                title = stringResource(DestinasiAdmin.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBackToHome,
                actions = {
                    if (role == "super_admin") {
                        IconButton(onClick = navigateToManajemenAdmin) {
                            Icon(Icons.Default.AdminPanelSettings, contentDescription = "Pengaturan Super Admin")
                        }
                    }
                    IconButton(onClick = viewModel::loadAll) {
                        Icon(Icons.Default.Refresh, contentDescription = "Muat Ulang")
                    }
                    IconButton(onClick = { viewModel.logout(onLoggedOut) }) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Keluar", tint = RedError)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            PrimaryScrollableTabRow(selectedTabIndex = selectedTab.coerceAtMost(tabs.lastIndex)) {
                tabs.forEachIndexed { idx, title ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = { Text(title) }
                    )
                }
            }

            state.errorMessage?.let {
                MessageBanner(it, isError = true, modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp))
            }
            state.infoMessage?.let {
                MessageBanner(it, isError = false, modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp))
            }

            if (state.isLoading) {
                LoadingView()
            } else {
                when (tabs[selectedTab.coerceAtMost(tabs.lastIndex)]) {
                    "Ringkasan" -> AdminRingkasanTab(
                        viewModel = viewModel,
                        isSuperAdmin = role == "super_admin",
                        onOpenSuperAdmin = navigateToManajemenAdmin,
                        onExportExcel = { viewModel.exportExcel { openDownloadedFile(context, it) } },
                        onExportPdf = { viewModel.exportPdf { openDownloadedFile(context, it) } }
                    )
                    "Pendaftar" -> AdminPendaftarTab(
                        viewModel = viewModel,
                        canVerifyQr = canMutate,
                        onOpenDetail = navigateToDetailPendaftar
                    )
                    "Seleksi & Info" -> AdminSeleksiTab(viewModel = viewModel)
                    "Log Audit" -> AdminLogsTab(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
private fun AdminRingkasanTab(
    viewModel: AdminViewModel,
    isSuperAdmin: Boolean,
    onOpenSuperAdmin: () -> Unit,
    onExportExcel: () -> Unit,
    onExportPdf: () -> Unit
) {
    val state = viewModel.uiState
    val dash = state.dashboard

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        if (isSuperAdmin) {
            item {
                Button(
                    onClick = onOpenSuperAdmin,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Kelola Periode, Jalur, Profil Sekolah & Akun Admin")
                }
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        dash?.periode?.namaPeriode ?: "Periode PPDB",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        "Total Pendaftar Masuk: ${dash?.totalPendaftar ?: 0}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = BluePrimary
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Text("Rincian Status", style = MaterialTheme.typography.titleMedium)
                    dash?.perStatus?.filterValues { it > 0 }?.forEach { (status, count) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(status.replace('_', ' '), style = MaterialTheme.typography.bodyMedium)
                            Text("$count", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onExportExcel,
                    enabled = !state.actionLoading,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.TableView, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Ekspor Excel")
                }
                OutlinedButton(
                    onClick = onExportPdf,
                    enabled = !state.actionLoading,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Ekspor PDF")
                }
            }
        }

        item {
            Text("Statistik Per Jalur", style = MaterialTheme.typography.titleLarge)
        }

        items(dash?.perJalur ?: emptyList(), key = { it.jalurId }) { item ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(item.namaJalur, style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Pendaftar: ${item.jumlahPendaftar} • Diterima: ${item.jumlahDiterima} • Sisa Kuota: ${item.sisaKuota}/${item.kuota}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminPendaftarTab(
    viewModel: AdminViewModel,
    canVerifyQr: Boolean,
    onOpenDetail: (Int) -> Unit
) {
    val state = viewModel.uiState
    val context = LocalContext.current
    val statuses = listOf("", "menunggu_verifikasi", "terverifikasi", "perlu_perbaikan", "ditolak", "diterima", "cadangan", "daftar_ulang")
    var qrInput by remember { mutableStateOf("") }

    val qrScanLauncher = rememberLauncherForActivityResult(ScanContract()) { result ->
        val contents = result.contents?.trim()
        if (!contents.isNullOrEmpty()) {
            qrInput = contents
            viewModel.verifyQrToken(contents)
        }
    }

    fun startQrScan() {
        val options = ScanOptions()
            .setDesiredBarcodeFormats(ScanOptions.QR_CODE)
            .setPrompt("Arahkan kamera ke QR Code bukti pendaftaran")
            .setBeepEnabled(true)
            .setOrientationLocked(false)
        qrScanLauncher.launch(options)
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startQrScan()
        } else {
            Toast.makeText(context, "Izin kamera diperlukan untuk memindai QR Code.", Toast.LENGTH_SHORT).show()
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        if (canVerifyQr) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Verifikasi QR Code Bukti Pendaftaran", style = MaterialTheme.typography.titleMedium)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = qrInput,
                                onValueChange = { qrInput = it },
                                label = { Text("Token QR / JSON QR") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            FilledTonalIconButton(
                                onClick = {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.CAMERA
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (granted) startQrScan() else cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                },
                                enabled = !state.actionLoading
                            ) {
                                Icon(Icons.Default.QrCodeScanner, contentDescription = "Scan QR Kamera")
                            }
                            Button(
                                onClick = { viewModel.verifyQrToken(qrInput) },
                                enabled = !state.actionLoading
                            ) { Text("Cek") }
                        }
                        state.qrResult?.let { qr ->
                            Surface(color = GreenContainer, shape = MaterialTheme.shapes.small, modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        "VALID: ${qr.noPendaftaran} — ${qr.dataSiswa?.nama ?: "-"}",
                                        color = GreenSuccess,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text("Jalur: ${qr.jalur?.namaJalur ?: "-"} • Status: ${qr.status}")
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = { viewModel.updateFilter(search = it) },
                    label = { Text("Cari nama / NISN / no PPDB") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(onClick = viewModel::searchPendaftar) {
                    Icon(Icons.Default.Search, contentDescription = "Cari")
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(statuses) { s ->
                    FilterChip(
                        selected = state.filterStatus == s,
                        onClick = {
                            viewModel.updateFilter(status = s)
                            viewModel.searchPendaftar()
                        },
                        label = { Text(if (s.isEmpty()) "Semua" else s.replace('_', ' ')) }
                    )
                }
            }
        }

        if (state.pendaftarList.isEmpty()) {
            item {
                Text("Tidak ada data pendaftar sesuai filter.", color = TextSecondary)
            }
        } else {
            items(state.pendaftarList, key = { it.id }) { p ->
                PendaftarAdminCard(p = p, onClick = { onOpenDetail(p.id) })
            }
        }
    }
}

@Composable
private fun PendaftarAdminCard(p: Pendaftaran, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    p.dataSiswa?.nama ?: p.user?.nama ?: "Calon Siswa #${p.id}",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                StatusBadge(p.status)
            }
            Text(
                "No: ${p.noPendaftaran ?: "-"} • NISN: ${p.dataSiswa?.nisn ?: "-"}",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            Text(
                "Jalur: ${p.jalur?.namaJalur ?: "-"} • Skor: ${p.skor ?: 0.0}",
                style = MaterialTheme.typography.labelMedium,
                color = BluePrimary
            )
        }
    }
}

@Composable
private fun AdminSeleksiTab(viewModel: AdminViewModel) {
    val state = viewModel.uiState
    var judulPengumuman by remember { mutableStateOf("") }
    var isiPengumuman by remember { mutableStateOf("") }
    var showConfirmTetapkan by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text("Perangkingan & Seleksi per Jalur", style = MaterialTheme.typography.titleLarge)
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.jalurList, key = { it.id }) { j ->
                    FilterChip(
                        selected = state.selectedRankingJalurId == j.id,
                        onClick = { viewModel.loadRanking(j.id) },
                        label = { Text("${j.namaJalur} (Kuota ${j.kuota})") }
                    )
                }
            }
        }

        val ranking = state.rankingData
        if (ranking != null) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Peserta Terverifikasi: ${ranking.totalPeserta}", style = MaterialTheme.typography.titleMedium)
                    Button(
                        onClick = { showConfirmTetapkan = true },
                        enabled = !state.actionLoading && ranking.daftarPeringkat.isNotEmpty()
                    ) {
                        Text("Tetapkan Sesuai Kuota")
                    }
                }
            }

            items(ranking.daftarPeringkat, key = { it.id }) { item ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .padding(12.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("#${item.peringkat} — ${item.dataSiswa?.nama ?: "-"}", fontWeight = FontWeight.Bold)
                            Text(
                                "${item.noPendaftaran ?: "-"} • Skor: ${item.skor ?: 0.0}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            StatusBadge(item.status)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Rekomendasi: ${item.rekomendasi}",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (item.rekomendasi == "diterima") GreenSuccess else AmberTertiary
                            )
                        }
                    }
                }
            }
        }

        item {
            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Kirim Pengumuman Umum", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = judulPengumuman,
                        onValueChange = { judulPengumuman = it },
                        label = { Text("Judul Pengumuman") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = isiPengumuman,
                        onValueChange = { isiPengumuman = it },
                        label = { Text("Isi Pengumuman") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            viewModel.kirimPengumuman(judulPengumuman, isiPengumuman, null)
                            judulPengumuman = ""
                            isiPengumuman = ""
                        },
                        enabled = !state.actionLoading,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Broadcast Pengumuman ke Semua Siswa")
                    }
                }
            }
        }
    }

    if (showConfirmTetapkan) {
        AlertDialog(
            onDismissRequest = { showConfirmTetapkan = false },
            title = { Text("Tetapkan Hasil Seleksi?") },
            text = { Text("Sistem akan menetapkan pendaftar peringkat teratas sesuai kuota jalur sebagai Diterima dan sisanya Cadangan.") },
            confirmButton = {
                Button(onClick = {
                    showConfirmTetapkan = false
                    viewModel.tetapkanSeleksiOtomatis()
                }) { Text("Ya, Tetapkan") }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmTetapkan = false }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun AdminLogsTab(viewModel: AdminViewModel) {
    val logs = viewModel.uiState.logs
    if (logs.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Belum ada log aktivitas.", color = TextSecondary)
        }
    } else {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(logs, key = { it.id }) { log ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(log.aksi, fontWeight = FontWeight.Bold, color = BluePrimary)
                            Text(formatIsoDateShort(log.waktu), style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                        }
                        Text("Objek: ${log.objek}", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "Oleh: ${log.admin?.nama ?: "-"} (${log.admin?.role ?: "-"})",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }
}
