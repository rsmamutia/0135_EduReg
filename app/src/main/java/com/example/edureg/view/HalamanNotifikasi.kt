package com.example.edureg.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.edureg.ui.theme.BlueContainer
import com.example.edureg.ui.theme.BluePrimary
import com.example.edureg.ui.theme.TextSecondary
import com.example.edureg.view.route.DestinasiNotifikasi
import com.example.edureg.viewmodel.NotifikasiViewModel
import com.example.edureg.viewmodel.PenyediaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanNotifikasi(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: NotifikasiViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val state = viewModel.uiState

    Scaffold(
        modifier = modifier,
        topBar = {
            EduRegTopAppBar(
                title = stringResource(DestinasiNotifikasi.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack,
                actions = {
                    IconButton(onClick = viewModel::markAllRead) {
                        Icon(Icons.Default.DoneAll, contentDescription = "Tandai Semua Dibaca")
                    }
                    IconButton(onClick = viewModel::loadNotifikasi) {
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
            Row(
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = !state.onlyUnread,
                    onClick = { viewModel.setFilterUnread(false) },
                    label = { Text("Semua") }
                )
                FilterChip(
                    selected = state.onlyUnread,
                    onClick = { viewModel.setFilterUnread(true) },
                    label = { Text("Belum Dibaca") }
                )
            }

            state.errorMessage?.let {
                MessageBanner(it, isError = true, modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
            }
            state.infoMessage?.let {
                MessageBanner(it, isError = false, modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
            }

            if (state.isLoading) {
                LoadingView()
            } else if (state.items.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Tidak ada notifikasi.", color = TextSecondary)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(state.items, key = { it.id }) { notif ->
                        Card(
                            onClick = { if (!notif.dibaca) viewModel.markAsRead(notif.id) },
                            colors = CardDefaults.cardColors(
                                containerColor = if (notif.dibaca) MaterialTheme.colorScheme.surface else BlueContainer
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        notif.judul,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = if (notif.dibaca) FontWeight.Medium else FontWeight.Bold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (!notif.dibaca) {
                                        Text("Baru", color = BluePrimary, style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                                Text(notif.isi, style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    "${notif.tipe} • ${formatIsoDateShort(notif.waktu)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
