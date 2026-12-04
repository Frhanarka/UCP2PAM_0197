package com.example.ternakku.ui.hewan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.remote.Resource
import com.example.ternakku.data.repository.HewanRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HewanDetailUiState(
    val isLoading: Boolean = true,
    val hewan: Hewan? = null,
    val error: String? = null,
    val isDeleting: Boolean = false,
    val deleted: Boolean = false,
    val sessionExpired: Boolean = false
)

class HewanDetailViewModel(private val repository: HewanRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(HewanDetailUiState())
    val uiState: StateFlow<HewanDetailUiState> = _uiState.asStateFlow()

    private var hewanId: Int? = null

    init {
        // Setelah diedit, data detail dimuat ulang otomatis
        viewModelScope.launch {
            repository.changes.collect {
                val s = _uiState.value
                if (s.isDeleting || s.deleted) return@collect
                hewanId?.let { fetch(it) }
            }
        }
    }

    fun load(id: Int) {
        if (hewanId == id) return
        hewanId = id
        fetch(id)
    }

    fun retry() {
        hewanId?.let { fetch(it) }
    }

    private fun fetch(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val r = repository.getById(id)) {
                is Resource.Success -> _uiState.update {
                    it.copy(isLoading = false, hewan = r.data)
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

    fun delete() {
        val id = hewanId ?: return
        if (_uiState.value.isDeleting) return

        viewModelScope.launch {
            _uiState.update { it.copy(isDeleting = true, error = null) }
            when (val r = repository.delete(id)) {
                // isDeleting sengaja dibiarkan true agar tidak memuat ulang data yang sudah terhapus
                is Resource.Success -> _uiState.update { it.copy(deleted = true) }
                is Resource.Error -> _uiState.update {
                    it.copy(
                        isDeleting = false,
                        error = r.message,
                        sessionExpired = r.code == 401 || r.code == 403
                    )
                }
            }
        }
    }
}