package com.example.ternakku.ui.hewan

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanFormScreen(
    viewModel: HewanFormViewModel,
    hewanId: Int?,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    onLogout: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(hewanId) { viewModel.start(hewanId) }
    LaunchedEffect(state.saved) { if (state.saved) onSaved() }
    LaunchedEffect(state.sessionExpired) { if (state.sessionExpired) onLogout() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (hewanId == null) "Tambah Hewan" else "Edit Hewan") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Kembali") } }
            )
        }
    ) { padding ->
        if (state.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = state.nama,
                    onValueChange = viewModel::onNamaChange,
                    label = { Text("Nama hewan") },
                    singleLine = true,
                    isError = state.namaError != null,
                    supportingText = { state.namaError?.let { Text(it) } },
                    enabled = !state.isSaving,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = state.jenis,
                    onValueChange = viewModel::onJenisChange,
                    label = { Text("Jenis (contoh: Sapi, Kambing)") },
                    singleLine = true,
                    isError = state.jenisError != null,
                    supportingText = { state.jenisError?.let { Text(it) } },
                    enabled = !state.isSaving,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = state.harga,
                    onValueChange = viewModel::onHargaChange,
                    label = { Text("Harga (Rp)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = state.hargaError != null,
                    supportingText = { state.hargaError?.let { Text(it) } },
                    enabled = !state.isSaving,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = state.tanggalLahir,
                    onValueChange = viewModel::onTanggalChange,
                    label = { Text("Tanggal lahir (opsional)") },
                    placeholder = { Text("YYYY-MM-DD") },
                    singleLine = true,
                    isError = state.tanggalError != null,
                    supportingText = { state.tanggalError?.let { Text(it) } },
                    enabled = !state.isSaving,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Status", style = MaterialTheme.typography.titleSmall)
                listOf("tersedia", "terjual").forEach { option ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = state.status == option,
                                enabled = !state.isSaving,
                                onClick = { viewModel.onStatusChange(option) }
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = state.status == option,
                            onClick = null,
                            enabled = !state.isSaving
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(option.replaceFirstChar { it.uppercase() })
                    }
                }

                state.error?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Button(
                    onClick = viewModel::save,
                    enabled = !state.isSaving,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (state.isSaving) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        Text(if (hewanId == null) "Simpan" else "Simpan perubahan")
                    }
                }
            }
        }
    }
}