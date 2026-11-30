package com.example.photorecovery.data.local.datastore

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore


val Context.dataStore by preferencesDataStore(name = "settings")

val LANGUAGE_KEY = stringPreferencesKey("language")

val IS_FIRST_TIME_KEY = booleanPreferencesKey("is_first_time")