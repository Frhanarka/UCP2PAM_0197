package com.example.ternakku.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.ternakku.data.AppContainer
import com.example.ternakku.ui.auth.AuthViewModel
import com.example.ternakku.ui.hewan.HewanDetailViewModel
import com.example.ternakku.ui.hewan.HewanFormViewModel
import com.example.ternakku.ui.hewan.HewanViewModel
import kotlin.jvm.java

class ViewModelFactory(private val container: AppContainer) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(AuthViewModel::class.java) ->
                AuthViewModel(container.authRepository) as T
            modelClass.isAssignableFrom(HewanViewModel::class.java) ->
                HewanViewModel(container.hewanRepository) as T
            modelClass.isAssignableFrom(HewanFormViewModel::class.java) ->
                HewanFormViewModel(container.hewanRepository) as T
            modelClass.isAssignableFrom(HewanDetailViewModel::class.java) ->
                HewanDetailViewModel(container.hewanRepository) as T
            else -> throw IllegalArgumentException("ViewModel tidak dikenal: ${modelClass.name}")
        }
    }
}