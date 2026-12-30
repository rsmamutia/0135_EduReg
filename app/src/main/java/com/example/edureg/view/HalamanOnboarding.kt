package com.example.edureg.view

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.edureg.ui.theme.BluePrimary
import com.example.edureg.ui.theme.TextSecondary
import com.example.edureg.viewmodel.AuthViewModel
import com.example.edureg.viewmodel.PenyediaViewModel

@Composable
fun HalamanOnboarding(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AuthViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    var step by remember { mutableIntStateOf(0) }

    val steps = listOf(
        Triple(
            Icons.Default.School,
            "Info PPDB Resmi & Transparan",
            "Pantau profil sekolah, jadwal pendaftaran, kuota tiap jalur (Zonasi, Prestasi, Afirmasi, Perpindahan), serta persyaratan berkas langsung dari aplikasi."
        ),
        Triple(
            Icons.AutoMirrored.Filled.Assignment,
            "Formulir Bertahap & Cache Lokal",
            "Isi data calon siswa, asal sekolah, dan orang tua secara bertahap. Draft tersimpan otomatis secara lokal agar aman saat koneksi terputus."
        ),
        Triple(
            Icons.Default.CheckCircle,
            "Notifikasi, Kartu QR & Daftar Ulang",
            "Dapatkan notifikasi perubahan status, unduh kartu bukti pendaftaran PDF ber-QR Code, dan konfirmasi daftar ulang secara online."
        )
    )

    val (icon, title, desc) = steps[step]

    Scaffold(modifier = modifier) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(24.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = {
                    viewModel.setOnboardingDone()
                    onFinished()
                }) {
                    Text("Lewati")
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = BluePrimary,
                    modifier = Modifier.size(96.dp)
                )
                Text(
                    text = "EduReg PPDB Online",
                    style = MaterialTheme.typography.labelMedium,
                    color = BluePrimary
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = desc,
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    color = TextSecondary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    steps.indices.forEach { idx ->
                        Surface(
                            color = if (idx == step) BluePrimary else MaterialTheme.colorScheme.surfaceVariant,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.size(width = if (idx == step) 28.dp else 10.dp, height = 8.dp)
                        ) {}
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (step > 0) {
                    OutlinedButton(
                        onClick = { step-- },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Text("Sebelumnya")
                    }
                }
                Button(
                    onClick = {
                        if (step < steps.lastIndex) {
                            step++
                        } else {
                            viewModel.setOnboardingDone()
                            onFinished()
                        }
                    },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Text(if (step < steps.lastIndex) "Lanjut" else "Mulai Gunakan EduReg")
                }
            }
        }
    }
}
