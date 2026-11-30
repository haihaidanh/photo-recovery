package com.example.photorecovery.data.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import com.example.photorecovery.data.local.datastore.LANGUAGE_KEY
import com.example.photorecovery.data.local.datastore.dataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class SettingLanguageRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : SettingLanguageRepository{

    override suspend fun saveLanguage(lang: String) {
        context.dataStore.edit {
            it[LANGUAGE_KEY] = lang
        }
    }

    override fun getLanguage(): Flow<String> {
        return context.dataStore.data.map {
            it[LANGUAGE_KEY] ?: "en"
        }
    }
}