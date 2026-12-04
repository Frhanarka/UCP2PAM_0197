package com.example.ternakku.ui.hewan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.remote.Resource
import com.example.ternakku.data.repository.HewanRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Locale

data class HewanFormUiState(
    val nama: String = "",
    val jenis: String = "",
    val harga: String = "",
    val tanggalLahir: String = "",
    val status: String = "tersedia",
    val namaError: String? = null,
    val jenisError: String? = null,
    val hargaError: String? = null,
    val tanggalError: String? = null,
    val isLoading: Boolean = false,   // memuat data lama (mode edit)
    val isSaving: Boolean = false,
    val error: String? = null,        // error dari server
    val saved: Boolean = false,
    val sessionExpired: Boolean = false
)

class HewanFormViewModel(private val repository: HewanRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(HewanFormUiState())
    val uiState: StateFlow<HewanFormUiState> = _uiState.asStateFlow()

    private var started = false
    private var editId: Int? = null

    // id == null berarti mode tambah, selain itu mode edit
    fun start(id: Int?) {
        if (started) return
        started = true
        editId = id
        if (id == null) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            when (val r = repository.getById(id)) {
                is Resource.Success -> _uiState.update {
                    val h = r.data
                    it.copy(
                        isLoading = false,
                        nama = h.nama,
                        jenis = h.jenis,
                        harga = h.harga.toString(),
                        tanggalLahir = h.tanggalLahir ?: "",
                        status = h.status
                    )
                }
                is Resource.Error -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = r.message,
                        sessionExpired = r.code == 401 || r.code == 403
                    )
                }
            }
        }
    }

    fun onNamaChange(v: String) = _uiState.update { it.copy(nama = v, namaError = null, error = null) }
    fun onJenisChange(v: String) = _uiState.update { it.copy(jenis = v, jenisError = null, error = null) }
    fun onHargaChange(v: String) = _uiState.update {
        // Hanya angka, maksimal 9 digit agar aman untuk tipe Int
        it.copy(harga = v.filter { c -> c.isDigit() }.take(9), hargaError = null, error = null)
    }
    fun onTanggalChange(v: String) = _uiState.update { it.copy(tanggalLahir = v, tanggalError = null, error = null) }
    fun onStatusChange(v: String) = _uiState.update { it.copy(status = v) }

    fun save() {
        val s = _uiState.value
        if (s.isSaving || s.isLoading) return

        val hargaValue = s.harga.toIntOrNull()
        val tanggal = s.tanggalLahir.trim()

        val namaError = if (s.nama.isBlank()) "Nama hewan wajib diisi" else null
        val jenisError = if (s.jenis.isBlank()) "Jenis hewan wajib diisi" else null
        val hargaError = when {
            s.harga.isBlank() -> "Harga wajib diisi"
            hargaValue == null || hargaValue <= 0 -> "Harga harus lebih dari 0"
            else -> null
        }
        val tanggalError =
            if (tanggal.isNotEmpty() && !isValidDate(tanggal))
                "Format harus YYYY-MM-DD, contoh 2024-03-15"
            else null

        if (namaError != null || jenisError != null || hargaError != null || tanggalError != null) {
            _uiState.update {
                it.copy(
                    namaError = namaError,
                    jenisError = jenisError,
                    hargaError = hargaError,
                    tanggalError = tanggalError
                )
            }
            return
        }

        val request = HewanRequest(
            nama = s.nama.trim(),
            jenis = s.jenis.trim(),
            tanggalLahir = tanggal.ifEmpty { null },
            harga = hargaValue!!,
            status = s.status
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, error = null) }
            val id = editId
            val result = if (id == null) repository.create(request) else repository.update(id, request)

            when (result) {
                is Resource.Success -> _uiState.update { it.copy(isSaving = false, saved = true) }
                is Resource.Error -> _uiState.update {
                    it.copy(
                        isSaving = false,
                        error = result.message,
                        sessionExpired = result.code == 401 || result.code == 403
                    )
                }
            }
        }
    }

    private fun isValidDate(value: String): Boolean {
        if (!Regex("""\d{4}-\d{2}-\d{2}""").matches(value)) return false
        return try {
            val format = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
            format.parse(value) != null
        } catch (e: ParseException) {
            false
        }
    }
}