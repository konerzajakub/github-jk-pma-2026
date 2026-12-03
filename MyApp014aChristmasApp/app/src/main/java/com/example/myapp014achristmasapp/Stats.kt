package com.example.myapp014achristmasapp

import android.content.Context
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore

// DataStore pro celou aplikaci, používá ho menu i hra
val Context.dataStore by preferencesDataStore(name = "carp_stats")

// nejlepší čas v milisekundách a počet odšupinatěných kaprů
val BEST_TIME_KEY = longPreferencesKey("BEST_TIME")
val CARP_COUNT_KEY = intPreferencesKey("CARP_COUNT")
