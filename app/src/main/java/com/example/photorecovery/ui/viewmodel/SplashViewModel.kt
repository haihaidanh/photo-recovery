package com.example.photorecovery.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.photorecovery.data.local.datastore.AppPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val appPreferences: AppPreferences
) : ViewModel() {

    private val _startDestination = MutableStateFlow<String?>(null)
    val startDestination: StateFlow<String?> = _startDestination

    fun setFirstLaunchCompleted() {
        viewModelScope.launch {
            appPreferences.setFirstLaunchCompleted()
        }
    }

    init {
        viewModelScope.launch {
            appPreferences.isFirstLaunch.collect { isFirst ->
                _startDestination.value =
                    if (isFirst) "select_language"
                    else "home"
            }
        }
    }
}