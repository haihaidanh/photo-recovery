package com.example.photorecovery.ui.viewmodel

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.photorecovery.data.repository.SettingLanguageRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.lang.annotation.Native
import javax.inject.Inject


@HiltViewModel
class LanguageViewModel @Inject constructor(
    private val repository: SettingLanguageRepository
) : ViewModel(){

    init {
        viewModelScope.launch {
            repository.getLanguage().collect { language ->
                setAppLanguage(language)
            }
        }

    }

    private fun setAppLanguage(language: String) {
        val localeList = LocaleListCompat.forLanguageTags(language)
        AppCompatDelegate.setApplicationLocales(localeList)
    }

    fun changeLanguage(lang: String) {
        viewModelScope.launch {
            repository.saveLanguage(lang)
            setAppLanguage(lang)
        }
    }

    val language: StateFlow<String> = repository
        .getLanguage()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = "en"
        )
}