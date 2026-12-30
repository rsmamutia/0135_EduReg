package com.example.edureg.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.edureg.modeldata.CreateAdminUserRequest
import com.example.edureg.modeldata.CreateJalurRequest
import com.example.edureg.modeldata.CreatePeriodeRequest
import com.example.edureg.modeldata.UpdateProfilSekolahRequest
import com.example.edureg.ui.theme.RedError
import com.example.edureg.ui.theme.TextSecondary
import com.example.edureg.view.route.DestinasiManajemenAdmin
import com.example.edureg.viewmodel.ManajemenAdminViewModel
import com.example.edureg.viewmodel.PenyediaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanManajemenAdmin(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ManajemenAdminViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val state = viewModel.uiState
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Periode", "Jalur", "Sekolah", "Akun Admin")

    Scaffold(
        modifier = modifier,
        topBar = {
            EduRegTopAppBar(
                title = stringResource(DestinasiManajemenAdmin.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack,
                actions = {
                    IconButton(onClick = viewModel::loadAll) {
                        Icon(Icons.Default.Refresh, contentDescription = "Muat Ulang")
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
            PrimaryTabRow(selectedTabIndex = selectedTab) {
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
                when (selectedTab) {
                    0 -> PeriodeSection(viewModel)
                    1 -> JalurSection(viewModel)
                    2 -> SekolahSection(viewModel)
                    3 -> UsersSection(viewModel)
                }
            }
        }
    }
}

@Composable
private fun PeriodeSection(viewModel: ManajemenAdminViewModel) {
    val state = viewModel.uiState
    var showAdd by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Button(onClick = { showAdd = true }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Tambah Periode PPDB")
            }
        }
        items(state.periodeList, key = { it.id }) { p ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(p.namaPeriode, style = MaterialTheme.typography.titleMedium)
                            Text("${p.tahunAjaran} • ${if (p.isActive) "AKTIF" else "NONAKTIF"}", color = TextSecondary)
                        }
                        Row {
                            Switch(checked = p.isActive, onCheckedChange = { viewModel.togglePeriodeActive(p) })
                            IconButton(onClick = { viewModel.deletePeriode(p.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = RedError)
                            }
                        }
                    }
                    Text(
                        "Buka: ${formatIsoDateShort(p.tglBuka)} | Tutup: ${formatIsoDateShort(p.tglTutup)} | Pengumuman: ${formatIsoDateShort(p.tglPengumuman)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                }
            }
        }
    }

    if (showAdd) {
        var tahun by remember { mutableStateOf("2027/2028") }
        var nama by remember { mutableStateOf("PPDB Tahun Ajaran 2027/2028") }
        var tglBuka by remember { mutableStateOf("2027-06-01T00:00:00Z") }
        var tglTutup by remember { mutableStateOf("2027-06-30T23:59:59Z") }
        var tglPengumuman by remember { mutableStateOf("2027-07-05T08:00:00Z") }
        var batasDaftarUlang by remember { mutableStateOf("2027-07-12T23:59:59Z") }

        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Periode PPDB Baru") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = tahun, onValueChange = { tahun = it }, label = { Text("Tahun Ajaran") })
                    OutlinedTextField(value = nama, onValueChange = { nama = it }, label = { Text("Nama Periode") })
                    OutlinedTextField(value = tglBuka, onValueChange = { tglBuka = it }, label = { Text("Tgl Buka (ISO)") })
                    OutlinedTextField(value = tglTutup, onValueChange = { tglTutup = it }, label = { Text("Tgl Tutup (ISO)") })
                    OutlinedTextField(value = tglPengumuman, onValueChange = { tglPengumuman = it }, label = { Text("Pengumuman (ISO)") })
                    OutlinedTextField(value = batasDaftarUlang, onValueChange = { batasDaftarUlang = it }, label = { Text("Daftar Ulang (ISO)") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.createPeriode(
                        CreatePeriodeRequest(
                            tahunAjaran = tahun,
                            namaPeriode = nama,
                            tglBuka = tglBuka,
                            tglTutup = tglTutup,
                            tglPengumuman = tglPengumuman,
                            batasDaftarUlang = batasDaftarUlang
                        )
                    )
                    showAdd = false
                }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Batal") } }
        )
    }
}

@Composable
private fun JalurSection(viewModel: ManajemenAdminViewModel) {
    val state = viewModel.uiState
    var showAdd by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Button(onClick = { showAdd = true }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Tambah Jalur Pendaftaran")
            }
        }
        items(state.jalurList, key = { it.id }) { j ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .padding(14.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(j.namaJalur, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Kode: ${j.kodeJalur} • Kuota: ${j.kuota} • Kriteria: ${j.kriteriaSeleksi}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                    IconButton(onClick = { viewModel.deleteJalur(j.id) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = RedError)
                    }
                }
            }
        }
    }

    if (showAdd) {
        var nama by remember { mutableStateOf("") }
        var kode by remember { mutableStateOf("") }
        var kuota by remember { mutableStateOf("30") }
        var kriteria by remember { mutableStateOf("nilai") }
        val periodeId = state.periodeList.firstOrNull { it.isActive }?.id ?: state.periodeList.firstOrNull()?.id ?: 1

        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Jalur Pendaftaran Baru") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = nama, onValueChange = { nama = it }, label = { Text("Nama Jalur") })
                    OutlinedTextField(value = kode, onValueChange = { kode = filterCode(it) }, label = { Text("Kode Jalur (mis. PRESTASI)") })
                    OutlinedTextField(
                        value = kuota,
                        onValueChange = { kuota = filterDigits(it, 5) },
                        label = { Text("Kuota (hanya angka)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(value = kriteria, onValueChange = { kriteria = it }, label = { Text("Kriteria (jarak/nilai/prestasi/afirmasi/perpindahan)") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.createJalur(
                        CreateJalurRequest(
                            periodeId = periodeId,
                            namaJalur = nama.trim(),
                            kodeJalur = kode.trim().uppercase(),
                            kuota = kuota.toIntOrNull() ?: 30,
                            kriteriaSeleksi = kriteria.trim().lowercase()
                        )
                    )
                    showAdd = false
                }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Batal") } }
        )
    }
}

@Composable
private fun SekolahSection(viewModel: ManajemenAdminViewModel) {
    val p = viewModel.uiState.profilSekolah
    var nama by remember(p) { mutableStateOf(p?.namaSekolah.orEmpty()) }
    var npsn by remember(p) { mutableStateOf(p?.npsn.orEmpty()) }
    var alamat by remember(p) { mutableStateOf(p?.alamat.orEmpty()) }
    var telepon by remember(p) { mutableStateOf(p?.telepon.orEmpty()) }
    var email by remember(p) { mutableStateOf(p?.email.orEmpty()) }
    var visi by remember(p) { mutableStateOf(p?.visi.orEmpty()) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item { OutlinedTextField(value = nama, onValueChange = { nama = it }, label = { Text("Nama Sekolah") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(value = npsn, onValueChange = { npsn = filterDigits(it, 8) }, label = { Text("NPSN (8 digit angka)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(value = alamat, onValueChange = { alamat = it }, label = { Text("Alamat") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(value = telepon, onValueChange = { telepon = filterPhoneDisplay(it) }, label = { Text("Telepon") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(value = email, onValueChange = { email = filterNoSpaces(it) }, label = { Text("Email") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(value = visi, onValueChange = { visi = it }, label = { Text("Visi") }, modifier = Modifier.fillMaxWidth()) }
        item {
            Button(
                onClick = {
                    viewModel.updateProfilSekolah(
                        UpdateProfilSekolahRequest(
                            namaSekolah = nama,
                            npsn = npsn.ifBlank { null },
                            alamat = alamat,
                            telepon = telepon.ifBlank { null },
                            email = email.ifBlank { null },
                            visi = visi.ifBlank { null }
                        )
                    )
                },
                enabled = !viewModel.uiState.actionLoading,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Simpan Profil Sekolah")
            }
        }
    }
}

@Composable
private fun UsersSection(viewModel: ManajemenAdminViewModel) {
    val state = viewModel.uiState
    var showAdd by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Button(onClick = { showAdd = true }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Tambah Akun Admin / Kepsek")
            }
        }
        items(state.userList, key = { it.id }) { u ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .padding(14.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(u.nama, fontWeight = FontWeight.Bold)
                        Text("${u.email} • ${u.role}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                    Switch(checked = u.statusAktif, onCheckedChange = { viewModel.toggleUserStatus(u) })
                }
            }
        }
    }

    if (showAdd) {
        var nama by remember { mutableStateOf("") }
        var email by remember { mutableStateOf("") }
        var noHp by remember { mutableStateOf("") }
        var password by remember { mutableStateOf("") }
        var role by remember { mutableStateOf("admin") }

        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Akun Admin Baru") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = nama, onValueChange = { nama = filterName(it) }, label = { Text("Nama") })
                    OutlinedTextField(value = email, onValueChange = { email = filterNoSpaces(it) }, label = { Text("Email") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email))
                    OutlinedTextField(value = noHp, onValueChange = { noHp = filterDigits(it, 15) }, label = { Text("No HP (10–15 digit angka)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password (min 8)") })
                    OutlinedTextField(value = role, onValueChange = { role = it }, label = { Text("Role (admin/kepala_sekolah/super_admin)") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.createAdminUser(
                        CreateAdminUserRequest(
                            nama = nama.trim(),
                            email = email.trim(),
                            noHp = noHp.trim(),
                            password = password,
                            role = role.trim()
                        )
                    )
                    showAdd = false
                }) { Text("Buat Akun") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Batal") } }
        )
    }
}
