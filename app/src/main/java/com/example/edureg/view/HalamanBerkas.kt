package com.example.edureg.view

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.edureg.ui.theme.*
import com.example.edureg.view.route.DestinasiBerkas
import com.example.edureg.viewmodel.BerkasViewModel
import com.example.edureg.viewmodel.PenyediaViewModel
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanBerkas(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BerkasViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val state = viewModel.uiState
    val context = LocalContext.current
    val editable = state.statusPendaftaran in listOf("draft", "perlu_perbaikan")

    var pendingKode by remember { mutableStateOf("KK") }
    var pendingPersyaratanId by remember { mutableStateOf<Int?>(null) }
    var customJenis by remember { mutableStateOf("") }
    var cameraUri by remember { mutableStateOf<Uri?>(null) }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.uploadBerkas(uri, pendingKode, pendingPersyaratanId)
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success: Boolean ->
        val captured = cameraUri
        if (success && captured != null) {
            viewModel.uploadBerkas(captured, pendingKode, pendingPersyaratanId)
        }
    }

    fun openCameraIntent(kode: String, reqId: Int?) {
        pendingKode = kode
        pendingPersyaratanId = reqId
        val photoFile = File(context.cacheDir, "cam_${kode}_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", photoFile)
        cameraUri = uri
        cameraLauncher.launch(uri)
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted: Boolean ->
        if (granted) {
            openCameraIntent(pendingKode, pendingPersyaratanId)
        } else {
            Toast.makeText(context, "Izin kamera diperlukan untuk memotret berkas.", Toast.LENGTH_SHORT).show()
        }
    }

    fun launchCamera(kode: String, reqId: Int?) {
        pendingKode = kode
        pendingPersyaratanId = reqId
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            openCameraIntent(kode, reqId)
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            EduRegTopAppBar(
                title = stringResource(DestinasiBerkas.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack,
                actions = {
                    IconButton(onClick = viewModel::loadBerkas) {
                        Icon(Icons.Default.Refresh, contentDescription = "Muat Ulang")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (state.isLoading) {
            LoadingView(Modifier.padding(innerPadding))
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
            ) {
                state.errorMessage?.let { item { MessageBanner(it, isError = true) } }
                state.infoMessage?.let { item { MessageBanner(it, isError = false) } }

                if (state.isActionLoading) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                            Text("Mengunggah & memproses berkas...", style = MaterialTheme.typography.labelMedium, color = BluePrimary)
                        }
                    }
                }

                if (!state.hasPendaftaran) {
                    item {
                        MessageBanner(
                            "Simpan draft formulir pendaftaran terlebih dahulu sebelum mengunggah berkas.",
                            isError = true
                        )
                    }
                }

                item {
                    Text(
                        "Pilih dokumen dari Galeri/File atau potret langsung dari Kamera (JPG/PNG/PDF, foto dikompresi otomatis maks 2 MB).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }

                if (state.persyaratanList.isNotEmpty()) {
                    item {
                        Text("Persyaratan Berkas Jalur", style = MaterialTheme.typography.titleLarge)
                    }
                    items(state.persyaratanList, key = { it.id }) { syarat ->
                        val uploaded = state.uploadedList.find { it.jenisBerkas == syarat.kodeBerkas }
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
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(syarat.namaBerkas, style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            "Kode: ${syarat.kodeBerkas} • ${if (syarat.wajib) "Wajib" else "Opsional"}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (syarat.wajib) BluePrimary else TextSecondary
                                        )
                                    }
                                    Surface(
                                        color = if (uploaded != null) GreenContainer else AmberContainer,
                                        shape = MaterialTheme.shapes.small
                                    ) {
                                        Text(
                                            if (uploaded != null) "Terunggah" else "Belum Ada",
                                            color = if (uploaded != null) GreenSuccess else AmberTertiary,
                                            style = MaterialTheme.typography.labelMedium,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                if (uploaded != null) {
                                    Text(
                                        "File: ${uploaded.namaFileAsli} (${uploaded.ukuran / 1024} KB)",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (editable && state.hasPendaftaran) {
                                        Button(
                                            onClick = {
                                                pendingKode = syarat.kodeBerkas
                                                pendingPersyaratanId = syarat.id
                                                filePickerLauncher.launch(arrayOf("image/jpeg", "image/png", "application/pdf"))
                                            },
                                            enabled = !state.isActionLoading
                                        ) {
                                            Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Galeri/File")
                                        }
                                        OutlinedButton(
                                            onClick = { launchCamera(syarat.kodeBerkas, syarat.id) },
                                            enabled = !state.isActionLoading
                                        ) {
                                            Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Kamera")
                                        }
                                    }
                                }
                                if (uploaded != null) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        TextButton(
                                            onClick = {
                                                viewModel.downloadBerkas(uploaded) { openDownloadedFile(context, it) }
                                            },
                                            enabled = !state.isActionLoading
                                        ) { Text("Pratinjau / Unduh") }
                                        if (editable) {
                                            TextButton(
                                                onClick = { viewModel.deleteBerkas(uploaded.id) },
                                                colors = ButtonDefaults.textButtonColors(contentColor = RedError)
                                            ) { Text("Hapus") }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (editable && state.hasPendaftaran) {
                    item {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("Unggah Berkas Tambahan", style = MaterialTheme.typography.titleMedium)
                                OutlinedTextField(
                                    value = customJenis,
                                    onValueChange = { customJenis = filterCode(it) },
                                    label = { Text("Kode Berkas (mis. SERTIFIKAT)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = {
                                            pendingKode = customJenis.trim().ifBlank { "LAINNYA" }
                                            pendingPersyaratanId = null
                                            filePickerLauncher.launch(arrayOf("image/jpeg", "image/png", "application/pdf"))
                                        },
                                        enabled = !state.isActionLoading
                                    ) { Text("Pilih File") }
                                    OutlinedButton(
                                        onClick = {
                                            launchCamera(customJenis.trim().ifBlank { "LAINNYA" }, null)
                                        },
                                        enabled = !state.isActionLoading
                                    ) { Text("Ambil Foto") }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
