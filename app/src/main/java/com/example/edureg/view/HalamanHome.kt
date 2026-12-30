package com.example.edureg.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.edureg.R
import com.example.edureg.modeldata.InfoPpdbData
import com.example.edureg.modeldata.Jalur
import com.example.edureg.modeldata.PeriodePpdb
import com.example.edureg.modeldata.ProfilSekolah
import com.example.edureg.modeldata.User
import com.example.edureg.ui.theme.*
import com.example.edureg.view.route.DestinasiHome
import com.example.edureg.viewmodel.HomeViewModel
import com.example.edureg.viewmodel.PenyediaViewModel
import com.example.edureg.viewmodel.StatusUiHome

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanHome(
    navigateToAuth: () -> Unit,
    navigateToSiswa: () -> Unit,
    navigateToAdmin: () -> Unit,
    navigateToChatbot: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val baseUrl by viewModel.baseUrl.collectAsState()
    var showServerDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = {
            EduRegTopAppBar(
                title = stringResource(DestinasiHome.titleRes),
                canNavigateBack = false,
                actions = {
                    IconButton(onClick = { showServerDialog = true }) {
                        Icon(Icons.Default.Settings, contentDescription = "Pengaturan Server")
                    }
                    IconButton(onClick = viewModel::loadInfoPpdb) {
                        Icon(Icons.Default.Refresh, contentDescription = "Muat Ulang")
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = navigateToChatbot,
                icon = { Icon(Icons.Default.SmartToy, contentDescription = null) },
                text = { Text("Tanya EduReg") }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            UserBannerBar(
                user = currentUser,
                onLoginClick = navigateToAuth,
                onOpenPortalClick = {
                    if (currentUser?.role == "calon_siswa") navigateToSiswa() else navigateToAdmin()
                },
                onLogoutClick = viewModel::logout
            )

            when (val state = viewModel.statusUiHome) {
                is StatusUiHome.Loading -> LoadingView()
                is StatusUiHome.Error -> ErrorView(
                    message = state.message,
                    onRetry = viewModel::loadInfoPpdb
                )
                is StatusUiHome.Success -> HomeInfoContent(
                    info = state.info,
                    currentUser = currentUser,
                    onLoginClick = navigateToAuth,
                    onOpenPortal = {
                        if (currentUser?.role == "calon_siswa") navigateToSiswa() else navigateToAdmin()
                    }
                )
            }
        }
    }

    if (showServerDialog) {
        var urlInput by remember(baseUrl) { mutableStateOf(baseUrl) }
        AlertDialog(
            onDismissRequest = { showServerDialog = false },
            title = { Text("URL Server Backend") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Emulator Android memakai http://10.0.2.2:3000/api/v1/. Untuk HP fisik, masukkan IP LAN PC Anda.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    OutlinedTextField(
                        value = urlInput,
                        onValueChange = { urlInput = it },
                        label = { Text("Base URL API") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.updateServerUrl(urlInput)
                    showServerDialog = false
                }) {
                    Text("Simpan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showServerDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun UserBannerBar(
    user: User?,
    onLoginClick: () -> Unit,
    onOpenPortalClick: () -> Unit,
    onLogoutClick: () -> Unit
) {
    Surface(
        color = BlueContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (user == null) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "PPDB Online Resmi",
                        style = MaterialTheme.typography.titleMedium,
                        color = BluePrimaryDark
                    )
                    Text(
                        "Masuk atau daftar akun calon siswa",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                }
                Button(onClick = onLoginClick) {
                    Icon(Icons.AutoMirrored.Filled.Login, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Masuk / Daftar")
                }
            } else {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Halo, ${user.nama}",
                        style = MaterialTheme.typography.titleMedium,
                        color = BluePrimaryDark
                    )
                    Text(
                        "Role: ${user.role.replace('_', ' ')}",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(onClick = onOpenPortalClick) {
                        Text(if (user.role == "calon_siswa") "Portal" else "Dashboard")
                    }
                    IconButton(onClick = onLogoutClick) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Keluar", tint = RedError)
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeInfoContent(
    info: InfoPpdbData,
    currentUser: User?,
    onLoginClick: () -> Unit,
    onOpenPortal: () -> Unit
) {
    val paddingMedium = dimensionResource(id = R.dimen.padding_medium)
    val jalurList = info.periodeAktif?.jalurList ?: emptyList()

    LazyColumn(
        contentPadding = PaddingValues(start = paddingMedium, end = paddingMedium, top = paddingMedium, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        info.profilSekolah?.let { profil ->
            item { ProfilSekolahCard(profil) }
        }

        info.periodeAktif?.let { periode ->
            item { JadwalPeriodeCard(periode) }
        } ?: item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Text(
                    "Belum ada periode PPDB aktif saat ini.",
                    modifier = Modifier.padding(16.dp),
                    color = TextSecondary
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Jalur Pendaftaran & Kuota",
                    style = MaterialTheme.typography.titleLarge
                )
                if (currentUser == null) {
                    TextButton(onClick = onLoginClick) { Text("Daftar Sekarang") }
                } else {
                    TextButton(onClick = onOpenPortal) { Text("Buka Portal") }
                }
            }
        }

        items(jalurList, key = { it.id }) { jalur ->
            JalurCard(jalur)
        }
    }
}

@Composable
private fun ProfilSekolahCard(profil: ProfilSekolah) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.School, contentDescription = null, tint = BluePrimary)
                Spacer(Modifier.width(8.dp))
                Text(profil.namaSekolah, style = MaterialTheme.typography.titleLarge)
            }
            if (!profil.npsn.isNullOrBlank()) {
                Text("NPSN: ${profil.npsn}", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            }
            Text(profil.alamat, style = MaterialTheme.typography.bodyMedium)
            if (!profil.telepon.isNullOrBlank() || !profil.email.isNullOrBlank()) {
                Text(
                    "Kontak: ${profil.telepon ?: "-"} • ${profil.email ?: "-"}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
            if (!profil.visi.isNullOrBlank()) {
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                Text("Visi", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelMedium)
                Text(profil.visi, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun JadwalPeriodeCard(periode: PeriodePpdb) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = TealSecondary)
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(periode.namaPeriode, style = MaterialTheme.typography.titleMedium)
                    Text("Tahun Ajaran ${periode.tahunAjaran}", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                }
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
            JadwalRow("Pendaftaran Buka", formatIsoDateShort(periode.tglBuka))
            JadwalRow("Pendaftaran Tutup", formatIsoDateShort(periode.tglTutup))
            JadwalRow("Selesai Verifikasi", formatIsoDateShort(periode.tglVerifikasiSelesai))
            JadwalRow("Pengumuman Seleksi", formatIsoDateShort(periode.tglPengumuman))
            JadwalRow("Batas Daftar Ulang", formatIsoDateShort(periode.batasDaftarUlang))
            JadwalRow("Batas Usia", "${periode.batasUsiaMin ?: 11} – ${periode.batasUsiaMax ?: 21} tahun")
        }
    }
}

@Composable
private fun JadwalRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun JalurCard(jalur: Jalur) {
    var expanded by remember { mutableStateOf(false) }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        onClick = { expanded = !expanded }
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(jalur.namaJalur, style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Kode: ${jalur.kodeJalur} • Kriteria: ${jalur.kriteriaSeleksi.uppercase()}",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                }
                Surface(color = TealContainer, shape = MaterialTheme.shapes.small) {
                    Text(
                        "Sisa ${jalur.sisaKuota}/${jalur.kuota}",
                        color = TealSecondary,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            if (!jalur.deskripsi.isNullOrBlank()) {
                Text(jalur.deskripsi, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
            Text(
                "Pendaftar masuk: ${jalur.totalPendaftar} • Ketuk untuk lihat ${jalur.persyaratanBerkas.size} syarat berkas",
                style = MaterialTheme.typography.labelMedium,
                color = BluePrimary
            )
            if (expanded && jalur.persyaratanBerkas.isNotEmpty()) {
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                jalur.persyaratanBerkas.forEach { pb ->
                    Text(
                        "• ${pb.namaBerkas} (${pb.kodeBerkas}) ${if (pb.wajib) "[Wajib]" else "[Opsional]"}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}
