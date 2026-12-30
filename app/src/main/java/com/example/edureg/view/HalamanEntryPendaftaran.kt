package com.example.edureg.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Event
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.edureg.R
import com.example.edureg.modeldata.DetailFormulirSiswa
import com.example.edureg.modeldata.Jalur
import com.example.edureg.ui.theme.BlueContainer
import com.example.edureg.ui.theme.BluePrimary
import com.example.edureg.ui.theme.BluePrimaryDark
import com.example.edureg.ui.theme.TextSecondary
import com.example.edureg.view.route.DestinasiEntryPendaftaran
import com.example.edureg.viewmodel.EntryPendaftaranViewModel
import com.example.edureg.viewmodel.PenyediaViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanEntryPendaftaran(
    navigateBack: () -> Unit,
    navigateToBerkas: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EntryPendaftaranViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val state = viewModel.uiState
    var showConfirmSubmit by remember { mutableStateOf(false) }
    val stepTitles = listOf("1. Jalur", "2. Siswa", "3. Sekolah", "4. Ortu")

    Scaffold(
        modifier = modifier,
        topBar = {
            EduRegTopAppBar(
                title = stringResource(DestinasiEntryPendaftaran.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        }
    ) { innerPadding ->
        if (state.isLoading) {
            LoadingView(Modifier.padding(innerPadding))
        } else {
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Status Formulir:", style = MaterialTheme.typography.titleMedium)
                    StatusBadge(state.statusPendaftaran)
                }

                if (state.restoredFromLocal || state.savedLocally) {
                    Surface(color = BlueContainer, shape = MaterialTheme.shapes.small, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            if (state.restoredFromLocal) "Draft dipulihkan otomatis dari penyimpanan lokal (Room)." else "Perubahan tersimpan otomatis secara lokal (Room).",
                            color = BluePrimaryDark,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                // Stepper indicator sesuai SRS Section 4.1
                LinearProgressIndicator(
                    progress = { (state.currentStep + 1) / 4f },
                    modifier = Modifier.fillMaxWidth()
                )
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    stepTitles.forEachIndexed { idx, label ->
                        SegmentedButton(
                            selected = state.currentStep == idx,
                            onClick = { viewModel.setStep(idx) },
                            shape = SegmentedButtonDefaults.itemShape(idx, stepTitles.size)
                        ) {
                            Text(label, maxLines = 1)
                        }
                    }
                }

                if (!state.isEditable) {
                    MessageBanner(
                        "Formulir sudah dikirim dan tidak dapat diubah kecuali berstatus Perlu Perbaikan.",
                        isError = false
                    )
                }

                state.errorMessage?.let { MessageBanner(it, isError = true) }
                state.successMessage?.let { MessageBanner(it, isError = false) }

                when (state.currentStep) {
                    0 -> FormJalurSection(
                        jalurList = state.jalurList,
                        detail = state.detail,
                        errors = state.fieldErrors,
                        enabled = state.isEditable,
                        onRetryLoad = viewModel::loadInitialData,
                        onValueChange = viewModel::updateDetail
                    )
                    1 -> FormSiswaDataDiriSection(
                        detail = state.detail,
                        errors = state.fieldErrors,
                        enabled = state.isEditable,
                        onValueChange = viewModel::updateDetail
                    )
                    2 -> FormSekolahAsalSection(
                        detail = state.detail,
                        errors = state.fieldErrors,
                        enabled = state.isEditable,
                        onValueChange = viewModel::updateDetail
                    )
                    3 -> FormOrtuSection(
                        detail = state.detail,
                        errors = state.fieldErrors,
                        enabled = state.isEditable,
                        onValueChange = viewModel::updateDetail
                    )
                }

                Text(
                    stringResource(R.string.required_field),
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (state.currentStep > 0) {
                        OutlinedButton(
                            onClick = { viewModel.setStep(state.currentStep - 1) },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) { Text("Sebelumnya") }
                    }
                    if (state.currentStep < 3) {
                        Button(
                            onClick = { viewModel.setStep(state.currentStep + 1) },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) { Text("Langkah Berikutnya") }
                    }
                }

                if (state.isEditable) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { viewModel.saveDraft() },
                            enabled = !state.isSubmitting,
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) { Text("Simpan Draft") }
                        OutlinedButton(
                            onClick = { viewModel.saveDraft(onSaved = navigateToBerkas) },
                            enabled = !state.isSubmitting,
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) { Text("Unggah Berkas") }
                    }

                    Button(
                        onClick = { showConfirmSubmit = true },
                        enabled = state.isEntryValid && !state.isSubmitting,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Text(if (state.isSubmitting) "Mengirim..." else "Kirim Pendaftaran Final")
                    }
                }
                Spacer(Modifier.height(160.dp))
            }
        }
    }

    if (showConfirmSubmit) {
        AlertDialog(
            onDismissRequest = { showConfirmSubmit = false },
            title = { Text("Kirim Pendaftaran?") },
            text = {
                Text("Pastikan data siswa, data orang tua, dan seluruh berkas wajib sudah diunggah. Setelah dikirim, formulir akan dikunci untuk verifikasi panitia.")
            },
            confirmButton = {
                Button(onClick = {
                    showConfirmSubmit = false
                    viewModel.submitPendaftaran { navigateBack() }
                }) { Text("Ya, Kirim") }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmSubmit = false }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun InlineFieldError(error: String?) {
    if (!error.isNullOrBlank()) {
        Text(
            text = error,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun FormJalurSection(
    jalurList: List<Jalur>,
    detail: DetailFormulirSiswa,
    errors: Map<String, String>,
    enabled: Boolean,
    onRetryLoad: () -> Unit,
    onValueChange: (DetailFormulirSiswa) -> Unit
) {
    var showJalurMenu by remember { mutableStateOf(false) }
    val selectedJalur = jalurList.find { it.id == detail.jalurId }

    Text("Langkah 1: Pilihan Jalur & Skor", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = selectedJalur?.let { "${it.namaJalur} (Sisa: ${it.sisaKuota}/${it.kuota})" }
                ?: if (jalurList.isEmpty()) "Jalur gagal dimuat — ketuk Muat Ulang" else "Pilih Jalur Pendaftaran",
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            label = { Text("Jalur Pendaftaran*") },
            supportingText = {
                Text(
                    if (jalurList.isNotEmpty()) {
                        "Tersedia ${jalurList.size} jalur: ${jalurList.joinToString(", ") { it.kodeJalur }}"
                    } else {
                        "Daftar jalur kosong. Pastikan backend aktif lalu muat ulang."
                    }
                )
            },
            trailingIcon = {
                Icon(Icons.Default.ArrowDropDown, contentDescription = "Pilih Jalur")
            },
            modifier = Modifier.fillMaxWidth()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable(enabled = enabled) { showJalurMenu = true }
        )

        DropdownMenu(
            expanded = showJalurMenu,
            onDismissRequest = { showJalurMenu = false },
            modifier = Modifier.fillMaxWidth(0.9f)
        ) {
            if (jalurList.isEmpty()) {
                DropdownMenuItem(
                    text = { Text("Muat ulang daftar jalur") },
                    onClick = {
                        showJalurMenu = false
                        onRetryLoad()
                    }
                )
            } else {
                jalurList.forEach { jalur ->
                    val isSelected = jalur.id == detail.jalurId
                    DropdownMenuItem(
                        text = {
                            Column {
                                Text(
                                    jalur.namaJalur,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                                Text(
                                    "Kriteria: ${jalur.kriteriaSeleksi.uppercase()} • Sisa Kuota: ${jalur.sisaKuota}/${jalur.kuota}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                            }
                        },
                        trailingIcon = {
                            if (isSelected) Icon(Icons.Default.Check, contentDescription = null, tint = BluePrimary)
                        },
                        onClick = {
                            onValueChange(detail.copy(jalurId = jalur.id))
                            showJalurMenu = false
                        }
                    )
                }
            }
        }
    }

    if (jalurList.isEmpty()) {
        OutlinedButton(onClick = onRetryLoad, modifier = Modifier.fillMaxWidth()) {
            Text("Muat Ulang Jalur dari Server")
        }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = detail.jarakKm,
            onValueChange = { onValueChange(detail.copy(jarakKm = filterDecimal(it, 6))) },
            label = { Text("Jarak Rumah (km)") },
            placeholder = { Text("mis. 1.5") },
            isError = errors.containsKey("jarakKm"),
            supportingText = { InlineFieldError(errors["jarakKm"]) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            enabled = enabled,
            singleLine = true,
            modifier = Modifier.weight(1f)
        )
        OutlinedTextField(
            value = detail.nilaiRapor,
            onValueChange = { onValueChange(detail.copy(nilaiRapor = filterDecimal(it, 6))) },
            label = { Text("Rata-rata Rapor (0–100)") },
            placeholder = { Text("mis. 88.5") },
            isError = errors.containsKey("nilaiRapor"),
            supportingText = { InlineFieldError(errors["nilaiRapor"]) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            enabled = enabled,
            singleLine = true,
            modifier = Modifier.weight(1f)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FormSiswaDataDiriSection(
    detail: DetailFormulirSiswa,
    errors: Map<String, String>,
    enabled: Boolean,
    onValueChange: (DetailFormulirSiswa) -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }
    val todayWib = remember { LocalDate.now(ZoneId.of("Asia/Jakarta")) }
    val todayEndUtcMillis = remember(todayWib) {
        todayWib.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli() - 1L
    }

    Text("Langkah 2: Data Diri Calon Siswa", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    OutlinedTextField(
        value = detail.nama,
        onValueChange = { onValueChange(detail.copy(nama = filterName(it))) },
        label = { Text("Nama Lengkap Siswa*") },
        isError = errors.containsKey("nama"),
        supportingText = { InlineFieldError(errors["nama"]) },
        enabled = enabled,
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
    OutlinedTextField(
        value = detail.nisn,
        onValueChange = { onValueChange(detail.copy(nisn = filterDigits(it, 10))) },
        label = { Text("NISN (10 digit angka)*") },
        isError = errors.containsKey("nisn"),
        supportingText = { InlineFieldError(errors["nisn"]) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        enabled = enabled,
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
    OutlinedTextField(
        value = detail.nik,
        onValueChange = { onValueChange(detail.copy(nik = filterDigits(it, 16))) },
        label = { Text("NIK Siswa (16 digit angka)*") },
        isError = errors.containsKey("nik"),
        supportingText = { InlineFieldError(errors["nik"]) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        enabled = enabled,
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
    OutlinedTextField(
        value = detail.tempatLahir,
        onValueChange = { onValueChange(detail.copy(tempatLahir = filterName(it))) },
        label = { Text("Tempat Lahir*") },
        isError = errors.containsKey("tempatLahir"),
        supportingText = { InlineFieldError(errors["tempatLahir"]) },
        enabled = enabled,
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )

    // Tanggal Lahir memakai DatePickerDialog (tidak boleh melebihi tanggal hari ini)
    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = if (detail.tanggalLahir.isBlank()) "" else formatIsoDateShort(detail.tanggalLahir),
            onValueChange = {},
            readOnly = true,
            label = { Text("Tanggal Lahir (DD-MM-YYYY)*") },
            placeholder = { Text("Ketuk untuk memilih tanggal lahir") },
            trailingIcon = {
                Icon(Icons.Default.CalendarMonth, contentDescription = "Pilih Tanggal Lahir")
            },
            isError = errors.containsKey("tanggalLahir"),
            supportingText = { InlineFieldError(errors["tanggalLahir"]) },
            enabled = enabled,
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable(enabled = enabled) { showDatePicker = true }
        )
    }

    if (showDatePicker) {
        val initialMillis = remember(detail.tanggalLahir) {
            runCatching {
                LocalDate.parse(detail.tanggalLahir).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
            }.getOrElse {
                todayWib.minusYears(15).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
            }
        }
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialMillis.coerceAtMost(todayEndUtcMillis),
            yearRange = 1995..todayWib.year,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    return utcTimeMillis <= todayEndUtcMillis
                }

                override fun isSelectableYear(year: Int): Boolean {
                    return year <= todayWib.year
                }
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                Button(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val picked = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                            if (!picked.isAfter(todayWib)) {
                                onValueChange(detail.copy(tanggalLahir = picked.toString()))
                            }
                        }
                        showDatePicker = false
                    }
                ) { Text("Pilih") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Batal") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        SegmentedButton(
            selected = detail.jenisKelamin == "L",
            onClick = { if (enabled) onValueChange(detail.copy(jenisKelamin = "L")) },
            shape = SegmentedButtonDefaults.itemShape(0, 2)
        ) { Text("Laki-laki") }
        SegmentedButton(
            selected = detail.jenisKelamin == "P",
            onClick = { if (enabled) onValueChange(detail.copy(jenisKelamin = "P")) },
            shape = SegmentedButtonDefaults.itemShape(1, 2)
        ) { Text("Perempuan") }
    }

    OutlinedTextField(
        value = detail.agama,
        onValueChange = { onValueChange(detail.copy(agama = filterLettersSpace(it))) },
        label = { Text("Agama*") },
        enabled = enabled,
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
    OutlinedTextField(
        value = detail.alamat,
        onValueChange = { onValueChange(detail.copy(alamat = it)) },
        label = { Text("Alamat Lengkap*") },
        isError = errors.containsKey("alamat"),
        supportingText = { InlineFieldError(errors["alamat"]) },
        enabled = enabled,
        modifier = Modifier.fillMaxWidth()
    )
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = detail.noHp,
            onValueChange = { onValueChange(detail.copy(noHp = filterDigits(it, 15))) },
            label = { Text("No HP Siswa*") },
            isError = errors.containsKey("noHp"),
            supportingText = { InlineFieldError(errors["noHp"]) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            enabled = enabled,
            singleLine = true,
            modifier = Modifier.weight(1f)
        )
        OutlinedTextField(
            value = detail.koordinat,
            onValueChange = { onValueChange(detail.copy(koordinat = filterCoordinates(it))) },
            label = { Text("Koordinat Rumah") },
            placeholder = { Text("-7.795,110.369") },
            enabled = enabled,
            singleLine = true,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun FormSekolahAsalSection(
    detail: DetailFormulirSiswa,
    errors: Map<String, String>,
    enabled: Boolean,
    onValueChange: (DetailFormulirSiswa) -> Unit
) {
    var showYearPicker by remember { mutableStateOf(false) }
    val currentYear = remember { LocalDate.now(ZoneId.of("Asia/Jakarta")).year }
    val selectableYears = remember(currentYear) { (currentYear downTo (currentYear - 25)).toList() }

    Text("Langkah 3: Data Asal Sekolah", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    OutlinedTextField(
        value = detail.namaAsalSekolah,
        onValueChange = { onValueChange(detail.copy(namaAsalSekolah = it)) },
        label = { Text("Nama Sekolah Asal*") },
        isError = errors.containsKey("namaAsalSekolah"),
        supportingText = { InlineFieldError(errors["namaAsalSekolah"]) },
        enabled = enabled,
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
    OutlinedTextField(
        value = detail.npsnAsalSekolah,
        onValueChange = { onValueChange(detail.copy(npsnAsalSekolah = filterDigits(it, 8))) },
        label = { Text("NPSN Sekolah Asal (8 digit angka)*") },
        isError = errors.containsKey("npsnAsalSekolah"),
        supportingText = { InlineFieldError(errors["npsnAsalSekolah"]) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        enabled = enabled,
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )

    // Tahun Lulus memakai Year Picker Dialog khusus tahun (maks tahun sekarang)
    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = detail.tahunLulus,
            onValueChange = {},
            readOnly = true,
            label = { Text("Tahun Lulus*") },
            placeholder = { Text("Ketuk untuk memilih tahun lulus") },
            trailingIcon = {
                Icon(Icons.Default.Event, contentDescription = "Pilih Tahun Lulus")
            },
            isError = errors.containsKey("tahunLulus"),
            supportingText = {
                errors["tahunLulus"]?.let { InlineFieldError(it) }
                    ?: Text("Maksimal tahun $currentYear")
            },
            enabled = enabled,
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable(enabled = enabled) { showYearPicker = true }
        )
    }

    if (showYearPicker) {
        val selectedYearInt = detail.tahunLulus.toIntOrNull()
        AlertDialog(
            onDismissRequest = { showYearPicker = false },
            title = { Text("Pilih Tahun Lulus (Maks $currentYear)") },
            text = {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.heightIn(max = 320.dp)
                ) {
                    items(selectableYears) { year ->
                        val isSelected = year == selectedYearInt
                        FilledTonalButton(
                            onClick = {
                                onValueChange(detail.copy(tahunLulus = year.toString()))
                                showYearPicker = false
                            },
                            colors = if (isSelected) {
                                ButtonDefaults.filledTonalButtonColors(
                                    containerColor = BluePrimary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                )
                            } else {
                                ButtonDefaults.filledTonalButtonColors()
                            },
                            contentPadding = PaddingValues(vertical = 10.dp)
                        ) {
                            Text(year.toString(), fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showYearPicker = false }) { Text("Tutup") }
            }
        )
    }
}

@Composable
private fun FormOrtuSection(
    detail: DetailFormulirSiswa,
    errors: Map<String, String>,
    enabled: Boolean,
    onValueChange: (DetailFormulirSiswa) -> Unit
) {
    Text("Langkah 4: Data Orang Tua / Wali", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    val relations = listOf("ayah", "ibu", "wali")
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        relations.forEachIndexed { idx, rel ->
            SegmentedButton(
                selected = detail.ortuHubungan == rel,
                onClick = { if (enabled) onValueChange(detail.copy(ortuHubungan = rel)) },
                shape = SegmentedButtonDefaults.itemShape(idx, relations.size)
            ) { Text(rel.replaceFirstChar { it.uppercase() }) }
        }
    }
    OutlinedTextField(
        value = detail.ortuNama,
        onValueChange = { onValueChange(detail.copy(ortuNama = filterName(it))) },
        label = { Text("Nama Orang Tua / Wali*") },
        isError = errors.containsKey("ortuNama"),
        supportingText = { InlineFieldError(errors["ortuNama"]) },
        enabled = enabled,
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
    OutlinedTextField(
        value = detail.ortuNik,
        onValueChange = { onValueChange(detail.copy(ortuNik = filterDigits(it, 16))) },
        label = { Text("NIK Orang Tua / Wali (16 digit angka)*") },
        isError = errors.containsKey("ortuNik"),
        supportingText = { InlineFieldError(errors["ortuNik"]) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        enabled = enabled,
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = detail.ortuPekerjaan,
            onValueChange = { onValueChange(detail.copy(ortuPekerjaan = filterLettersSpace(it))) },
            label = { Text("Pekerjaan*") },
            isError = errors.containsKey("ortuPekerjaan"),
            supportingText = { InlineFieldError(errors["ortuPekerjaan"]) },
            enabled = enabled,
            singleLine = true,
            modifier = Modifier.weight(1f)
        )
        OutlinedTextField(
            value = detail.ortuPenghasilan,
            onValueChange = { onValueChange(detail.copy(ortuPenghasilan = filterDigits(it, 12))) },
            label = { Text("Penghasilan / bln (Rp)") },
            isError = errors.containsKey("ortuPenghasilan"),
            supportingText = { InlineFieldError(errors["ortuPenghasilan"]) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            enabled = enabled,
            singleLine = true,
            modifier = Modifier.weight(1f)
        )
    }
    OutlinedTextField(
        value = detail.ortuNoHp,
        onValueChange = { onValueChange(detail.copy(ortuNoHp = filterDigits(it, 15))) },
        label = { Text("No HP Orang Tua / Wali*") },
        isError = errors.containsKey("ortuNoHp"),
        supportingText = { InlineFieldError(errors["ortuNoHp"]) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        enabled = enabled,
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
}
