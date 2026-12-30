package com.example.edureg.view

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.edureg.ui.theme.RedError
import com.example.edureg.ui.theme.TextSecondary
import com.example.edureg.view.route.DestinasiDetailPendaftar
import com.example.edureg.viewmodel.DetailPendaftarViewModel
import com.example.edureg.viewmodel.PenyediaViewModel
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanDetailPendaftar(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailPendaftarViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val state = viewModel.uiState
    val context = LocalContext.current
    val canMutate = viewModel.userRole in listOf("admin", "super_admin")
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var previewImageFile by remember { mutableStateOf<File?>(null) }

    Scaffold(
        modifier = modifier,
        topBar = {
            EduRegTopAppBar(
                title = stringResource(DestinasiDetailPendaftar.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack,
                actions = {
                    if (canMutate) {
                        IconButton(onClick = { showDeleteConfirm = true }) {
                            Icon(Icons.Default.Delete, contentDescription = "Soft Delete", tint = RedError)
                        }
                    }
                    IconButton(onClick = viewModel::loadDetail) {
                        Icon(Icons.Default.Refresh, contentDescription = "Muat Ulang")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (state.isLoading) {
            LoadingView(Modifier.padding(innerPadding))
        } else {
            val p = state.pendaftar
            if (p == null) {
                ErrorView(state.errorMessage ?: "Data pendaftar tidak ditemukan", onRetry = viewModel::loadDetail)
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
                    state.errorMessage?.let { MessageBanner(it, isError = true) }
                    state.infoMessage?.let { MessageBanner(it, isError = false) }

                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(p.noPendaftaran ?: "Draft #${p.id}", style = MaterialTheme.typography.titleLarge)
                                StatusBadge(p.status)
                            }
                            Text("Jalur: ${p.jalur?.namaJalur ?: "-"} • Skor: ${p.skor ?: 0.0}")
                            Text(
                                "Lock Verifikasi: ${if (p.lockedBy != null) "Dikunci Admin #${p.lockedBy}" else "Tidak Dikunci"}",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary
                            )
                            if (canMutate) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(onClick = viewModel::lockPendaftar, enabled = !state.actionLoading) {
                                        Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Kunci")
                                    }
                                    OutlinedButton(onClick = viewModel::unlockPendaftar, enabled = !state.actionLoading) {
                                        Icon(Icons.Default.LockOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Lepas Kunci")
                                    }
                                }
                            }
                        }
                    }

                    p.dataSiswa?.let { s ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text("Data Calon Siswa", style = MaterialTheme.typography.titleMedium)
                                Text("Nama: ${s.nama ?: "-"}")
                                Text("NISN: ${s.nisn ?: "-"} • NIK: ${s.nik ?: "-"}")
                                Text("TTL: ${s.tempatLahir ?: "-"}, ${formatIsoDateShort(s.tanggalLahir)}")
                                Text("JK / Agama: ${s.jenisKelamin ?: "-"} / ${s.agama ?: "-"}")
                                Text("Alamat: ${s.alamat ?: "-"}")
                                Text("Asal Sekolah: ${s.namaAsalSekolah ?: "-"} (NPSN: ${s.npsnAsalSekolah ?: "-"}, Lulus ${s.tahunLulus ?: "-"})")
                            }
                        }
                    }

                    if (p.dataOrangTua.isNotEmpty()) {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text("Data Orang Tua / Wali", style = MaterialTheme.typography.titleMedium)
                                p.dataOrangTua.forEach { ortu ->
                                    Text("${ortu.hubungan.uppercase()}: ${ortu.nama ?: "-"} (NIK: ${ortu.nik ?: "-"})")
                                    Text("Pekerjaan: ${ortu.pekerjaan ?: "-"} • HP: ${ortu.noHp ?: "-"}")
                                }
                            }
                        }
                    }

                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Berkas Persyaratan (${p.berkasList.size})", style = MaterialTheme.typography.titleMedium)
                            if (p.berkasList.isEmpty()) {
                                Text("Belum ada berkas diunggah.", color = TextSecondary)
                            } else {
                                p.berkasList.forEach { b ->
                                    val isImage = b.mimeType.startsWith("image/")
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(b.jenisBerkas, fontWeight = FontWeight.SemiBold)
                                            Text(b.namaFileAsli, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                                        }
                                        OutlinedButton(onClick = {
                                            viewModel.downloadBerkas(b) { file ->
                                                if (isImage) {
                                                    previewImageFile = file
                                                } else {
                                                    openDownloadedFile(context, file)
                                                }
                                            }
                                        }) {
                                            Text(if (isImage) "Perbesar" else "Buka")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (canMutate) {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("Keputusan Verifikasi Berkas", style = MaterialTheme.typography.titleMedium)
                                val options = listOf("terverifikasi", "perlu_perbaikan", "ditolak")
                                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                    options.forEachIndexed { idx, opt ->
                                        SegmentedButton(
                                            selected = state.selectedStatus == opt,
                                            onClick = { viewModel.updateVerifikasiInput(status = opt) },
                                            shape = SegmentedButtonDefaults.itemShape(idx, options.size)
                                        ) {
                                            Text(opt.replace('_', ' '), maxLines = 1)
                                        }
                                    }
                                }
                                OutlinedTextField(
                                    value = state.catatan,
                                    onValueChange = { viewModel.updateVerifikasiInput(catatan = it) },
                                    label = { Text("Catatan Verifikator (wajib jika perbaikan/ditolak)") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Button(
                                    onClick = viewModel::simpanVerifikasi,
                                    enabled = !state.actionLoading,
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                                ) {
                                    Text("Simpan Keputusan Verifikasi")
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(160.dp))
                }
            }
        }
    }

    // REQ-VER-2: Pratinjau berkas gambar yang dapat diperbesar (pinch-to-zoom)
    previewImageFile?.let { imgFile ->
        val bmp = remember(imgFile) { BitmapFactory.decodeFile(imgFile.absolutePath) }
        var scale by remember { mutableFloatStateOf(1f) }
        var offsetX by remember { mutableFloatStateOf(0f) }
        var offsetY by remember { mutableFloatStateOf(0f) }

        AlertDialog(
            onDismissRequest = { previewImageFile = null },
            title = { Text("Pratinjau Berkas (Cubit untuk Zoom)") },
            text = {
                if (bmp != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(340.dp)
                            .pointerInput(Unit) {
                                detectTransformGestures { _, pan, zoom, _ ->
                                    scale = (scale * zoom).coerceIn(1f, 4f)
                                    if (scale > 1f) {
                                        offsetX += pan.x
                                        offsetY += pan.y
                                    } else {
                                        offsetX = 0f
                                        offsetY = 0f
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "Pratinjau Berkas",
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer(
                                    scaleX = scale,
                                    scaleY = scale,
                                    translationX = offsetX,
                                    translationY = offsetY
                                )
                        )
                    }
                } else {
                    Text("Gagal memuat gambar pratinjau.")
                }
            },
            confirmButton = {
                Button(onClick = { previewImageFile = null }) { Text("Tutup") }
            },
            dismissButton = {
                TextButton(onClick = {
                    scale = 1f; offsetX = 0f; offsetY = 0f
                }) { Text("Reset Zoom") }
            }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Hapus Data Pendaftar?") },
            text = { Text("Data pendaftar akan dihapus secara soft delete (dapat dipulihkan oleh sistem basis data).") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        viewModel.softDelete { navigateBack() }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RedError)
                ) { Text("Hapus") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Batal") }
            }
        )
    }
}
