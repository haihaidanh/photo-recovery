package com.example.photorecovery.data.repository

import kotlinx.coroutines.flow.Flow

interface SettingLanguageRepository {
    suspend fun saveLanguage(lang: String)
    fun getLanguage(): Flow<String>
}