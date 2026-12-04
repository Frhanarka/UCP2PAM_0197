package com.example.ternakku.ui.hewan

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ternakku.data.model.Hewan
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanListScreen(
    viewModel: HewanViewModel,
    onAddClick: () -> Unit,
    onItemClick: (Int) -> Unit,
    onLogout: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    // Token kedaluwarsa: keluar otomatis, NavGraph yang memindahkan ke layar login
    LaunchedEffect(state.sessionExpired) {
        if (state.sessionExpired) onLogout()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Katalog Ternak") },
                actions = {
                    TextButton(
                        onClick = viewModel::loadHewan,
                        enabled = !state.isLoading
                    ) { Text("Muat ulang") }
                    TextButton(onClick = onLogout) { Text("Keluar") }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = onAddClick) { Text("+ Tambah") }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            OutlinedTextField(
                value = state.query,
                onValueChange = viewModel::onQueryChange,
                label = { Text("Cari nama atau jenis hewan") },
                singleLine = true,
                trailingIcon = {
                    if (state.query.isNotEmpty()) {
                        TextButton(onClick = { viewModel.onQueryChange("") }) { Text("Hapus") }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            // Gagal memuat ulang saat data lama masih ada: tampilkan sebagai banner
            if (state.error != null && state.items.isNotEmpty()) {
                Text(
                    text = state.error!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }

            when {
                state.isLoading && state.items.isEmpty() ->
                    CenterBox { CircularProgressIndicator() }

                state.error != null && state.items.isEmpty() ->
                    CenterBox {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = state.error!!,
                                color = MaterialTheme.colorScheme.error,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(12.dp))
                            Button(onClick = viewModel::loadHewan) { Text("Coba lagi") }
                        }
                    }

                state.items.isEmpty() ->
                    CenterBox {
                        Text(
                            "Belum ada data hewan.\nTekan \"+ Tambah\" untuk menambah.",
                            textAlign = TextAlign.Center
                        )
                    }

                state.visibleItems.isEmpty() ->
                    CenterBox {
                        Text(
                            "Tidak ada hasil untuk \"${state.query.trim()}\"",
                            textAlign = TextAlign.Center
                        )
                    }

                else -> LazyColumn(
                    // Padding bawah agar item terakhir tidak tertutup tombol "+ Tambah"
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.visibleItems, key = { it.id }) { hewan ->
                        HewanCard(hewan = hewan, onClick = { onItemClick(hewan.id) })
                    }
                }
            }
        }
    }
}

@Composable
private fun CenterBox(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) { content() }
}

@Composable
private fun HewanCard(hewan: Hewan, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = hewan.nama,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                StatusBadge(hewan.status)
            }

            Spacer(Modifier.height(4.dp))
            Text(hewan.jenis, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = "Lahir: ${hewan.tanggalLahir ?: "-"}",
                style = MaterialTheme.typography.bodySmall
            )

            Spacer(Modifier.height(8.dp))
            Text(
                text = formatRupiah(hewan.harga),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
internal fun StatusBadge(status: String) {
    val tersedia = status.equals("tersedia", ignoreCase = true)
    Surface(
        shape = RoundedCornerShape(50),
        color = if (tersedia) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.errorContainer
    ) {
        Text(
            text = status.replaceFirstChar { it.uppercase() },
            style = MaterialTheme.typography.labelMedium,
            color = if (tersedia) MaterialTheme.colorScheme.onPrimaryContainer
            else MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

internal fun formatRupiah(value: Int): String {
    val formatter = NumberFormat.getInstance(Locale.forLanguageTag("id-ID"))
    return "Rp ${formatter.format(value)}"
}