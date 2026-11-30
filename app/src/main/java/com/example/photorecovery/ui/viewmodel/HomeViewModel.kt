package com.example.photorecovery.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.photorecovery.data.model.StorageInfo
import com.example.photorecovery.data.repository.StorageRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val storageRepository: StorageRepository
) : ViewModel() {

    private val _storageInfo = MutableStateFlow<StorageInfo?>(null)
    val storageInfo: StateFlow<StorageInfo?> = _storageInfo

    init {
        loadStorage()
    }

    fun loadStorage() {
        viewModelScope.launch {
            _storageInfo.value = try {
                storageRepository.getInternalStorageInfo()
            } catch (e: Exception) {
                null
            }
        }
    }
}