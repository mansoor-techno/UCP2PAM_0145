package com.example.ternakku.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.model.StatusHewan
import com.example.ternakku.ui.components.ErrorBox
import com.example.ternakku.ui.components.LoadingBox
import com.example.ternakku.ui.components.StatusChip
import com.example.ternakku.ui.viewmodel.AppViewModelProvider
import com.example.ternakku.ui.viewmodel.HewanListViewModel
import com.example.ternakku.util.formatRupiah

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanListScreen(
    onAddClick: () -> Unit,
    onItemClick: (Int) -> Unit,
    onLoggedOut: () -> Unit,
    viewModel: HewanListViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showLogout by remember { mutableStateOf(false) }

    // Sinkronisasi data setiap kali layar tampil kembali (setelah tambah/ubah/hapus).
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.refresh() }

    if (showLogout) {
        AlertDialog(
            onDismissRequest = { showLogout = false },
            title = { Text("Logout") },
            text = { Text("Yakin ingin keluar dari akun?") },
            confirmButton = {
                TextButton(onClick = { showLogout = false; viewModel.logout(onLoggedOut) }) { Text("Logout") }
            },
            dismissButton = { TextButton(onClick = { showLogout = false }) { Text("Batal") } },
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Katalog Ternak", fontWeight = FontWeight.Bold)
                        if (state.username.isNotEmpty()) {
                            Text("Halo, ${state.username}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { showLogout = true }) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, "Logout")
                    }
                },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddClick,
                icon = { Icon(Icons.Default.Add, null) },
                text = { Text("Tambah") },
            )
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            SearchSection(
                query = state.query,
                onQueryChange = viewModel::onQueryChange,
                status = state.statusFilter,
                onStatusChange = viewModel::onStatusFilterChange,
            )

            PullToRefreshBox(
                isRefreshing = state.isLoading && state.totalCount > 0,
                onRefresh = viewModel::refresh,
                modifier = Modifier.fillMaxSize(),
            ) {
                when {
                    state.isLoading && state.totalCount == 0 -> LoadingBox()
                    state.errorMessage != null && state.totalCount == 0 ->
                        ErrorBox(state.errorMessage!!, viewModel::refresh)
                    state.items.isEmpty() -> EmptyState(isSearching = state.totalCount > 0)
                    else -> LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        item {
                            Text(
                                "Menampilkan ${state.items.size} dari ${state.totalCount} hewan",
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                        items(state.items, key = { it.id }) { hewan ->
                            HewanCard(hewan) { onItemClick(hewan.id) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchSection(
    query: String,
    onQueryChange: (String) -> Unit,
    status: String?,
    onStatusChange: (String?) -> Unit,
) {
    Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = { Text("Cari nama atau jenis hewan…") },
            leadingIcon = { Icon(Icons.Default.Search, null) },
            trailingIcon = {
                if (query.isNotEmpty()) IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Default.Clear, "Hapus pencarian")
                }
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = status == null, onClick = { onStatusChange(null) }, label = { Text("Semua") })
            FilterChip(
                selected = status == StatusHewan.TERSEDIA,
                onClick = { onStatusChange(StatusHewan.TERSEDIA) },
                label = { Text("Tersedia") },
            )
            FilterChip(
                selected = status == StatusHewan.TERJUAL,
                onClick = { onStatusChange(StatusHewan.TERJUAL) },
                label = { Text("Terjual") },
            )
        }
    }
}

@Composable
private fun HewanCard(hewan: Hewan, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(hewan.nama, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(hewan.jenis, style = MaterialTheme.typography.bodyMedium)
                Text(
                    formatRupiah(hewan.harga),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Spacer(Modifier.width(8.dp))
            StatusChip(hewan.status)
        }
    }
}

@Composable
private fun EmptyState(isSearching: Boolean) {
    Column(
        Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("🐑", style = MaterialTheme.typography.displaySmall)
        Text(
            if (isSearching) "Tidak ada hewan yang cocok dengan pencarian."
            else "Belum ada data hewan.\nTekan tombol Tambah untuk menambah.",
            textAlign = TextAlign.Center,
        )
    }
}
