package com.finly.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore

// Public extension property for DataStore to be accessible from Receivers
val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")
