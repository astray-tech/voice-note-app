package com.anoweb.voice2notes.domain.utils

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map


/**
 * Author: Mahmood Ahmad
 */

val Context.dataStore by preferencesDataStore(name = "settings")


object OnboardingDataStore {
    private val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")

    // Save the status of onboarding completion
    suspend fun saveOnboardingStatus(context: Context, isCompleted: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[ONBOARDING_COMPLETED] = isCompleted
        }
    }

    // Retrieve the onboarding completion status
    fun getOnboardingStatus(context: Context): Flow<Boolean> {
        return context.dataStore.data
            .map { preferences ->
                preferences[ONBOARDING_COMPLETED] ?: false
            }
    }
}