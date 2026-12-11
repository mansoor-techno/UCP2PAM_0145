package com.example.ternakku.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.ui.components.ErrorBox
import com.example.ternakku.ui.components.ErrorDialog
import com.example.ternakku.ui.components.LoadingBox
import com.example.ternakku.ui.components.StatusChip
import com.example.ternakku.ui.viewmodel.AppViewModelProvider
import com.example.ternakku.ui.viewmodel.HewanDetailViewModel
import com.example.ternakku.util.formatRupiah

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanDetailScreen(
    onBack: () -> Unit,
    onEdit: (Int) -> Unit,
    viewModel: HewanDetailViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state = viewModel.uiState
    var confirmDelete by remember { mutableStateOf(false) }
    var firstResume by remember { mutableStateOf(true) }

    // Muat ulang setelah kembali dari halaman edit.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        if (firstResume) firstResume = false else viewModel.load()
    }
    LaunchedEffect(state.deleted) { if (state.deleted) onBack() }

    if (state.errorMessage != null && state.hewan != null) {
        ErrorDialog(state.errorMessage, viewModel::dismissError)
    }
    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            icon = { Icon(Icons.Default.Delete, null) },
            title = { Text("Hapus Data") },
            text = { Text("Hapus \"${state.hewan?.nama}\" dari katalog? Tindakan ini tidak dapat dibatalkan.") },
            confirmButton = {
                TextButton(onClick = { confirmDelete = false; viewModel.delete() }) { Text("Hapus") }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Batal") } },
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Hewan") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Kembali") }
                },
            )
        }
    ) { padding ->
        val modifier = Modifier.fillMaxSize().padding(padding)
        when {
            state.isLoading -> LoadingBox(modifier)
            state.hewan == null -> ErrorBox(state.errorMessage ?: "Data tidak ditemukan", viewModel::load, modifier)
            else -> DetailContent(
                hewan = state.hewan,
                isDeleting = state.isDeleting,
                onEdit = { onEdit(state.hewan.id) },
                onDelete = { confirmDelete = true },
                modifier = modifier,
            )
        }
    }
}

@Composable
private fun DetailContent(
    hewan: Hewan,
    isDeleting: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier,
) {
    Column(
        modifier.verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(hewan.nama, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    StatusChip(hewan.status)
                }
                HorizontalDivider()
                InfoRow("ID", "#${hewan.id}")
                InfoRow("Jenis", hewan.jenis)
                InfoRow("Tanggal Lahir", hewan.tanggalLahir ?: "-")
                InfoRow("Harga", formatRupiah(hewan.harga))
            }
        }
        Button(onClick = onEdit, modifier = Modifier.fillMaxWidth(), enabled = !isDeleting) {
            Icon(Icons.Default.Edit, null)
            Text("  Ubah Data")
        }
        OutlinedButton(
            onClick = onDelete,
            modifier = Modifier.fillMaxWidth(),
            enabled = !isDeleting,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
        ) {
            Icon(Icons.Default.Delete, null)
            Text(if (isDeleting) "  Menghapus…" else "  Hapus Data")
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
    }
}
