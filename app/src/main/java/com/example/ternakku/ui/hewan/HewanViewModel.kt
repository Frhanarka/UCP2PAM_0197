package com.example.ternakku.ui.hewan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.remote.Resource
import com.example.ternakku.data.repository.HewanRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HewanListUiState(
    val isLoading: Boolean = false,
    val items: List<Hewan> = emptyList(),
    val query: String = "",
    val error: String? = null,
    val sessionExpired: Boolean = false
) {
    val visibleItems: List<Hewan>
        get() {
            val q = query.trim()
            if (q.isEmpty()) return items
            return items.filter {
                it.nama.contains(q, ignoreCase = true) ||
                        it.jenis.contains(q, ignoreCase = true)
            }
        }
}

class HewanViewModel(private val repository: HewanRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(HewanListUiState())
    val uiState: StateFlow<HewanListUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        loadHewan()
        // Muat ulang otomatis setiap ada tambah/edit/hapus yang berhasil
        viewModelScope.launch {
            repository.changes.collect { loadHewan() }
        }
    }

    fun loadHewan() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            when (val result = repository.getAll()) {
                is Resource.Success -> _uiState.update {
                    it.copy(isLoading = false, items = result.data)
                }
                is Resource.Error -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = result.message,
                        sessionExpired = result.code == 401 || result.code == 403
                    )
                }
            }
        }
    }

    fun onQueryChange(query: String) {
        _uiState.update { it.copy(query = query) }
    }
}