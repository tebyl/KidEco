package com.example.kideco.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.kideco.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "kid_eco_preferences")

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val UserName = stringPreferencesKey("user_name")
        val CurrencyCode = stringPreferencesKey("currency_code")
        val EducationMode = booleanPreferencesKey("education_mode")
        val OnboardingCompleted = booleanPreferencesKey("onboarding_completed")
        val AgeRange = stringPreferencesKey("age_range")
        val Avatar = stringPreferencesKey("avatar")
        val ProfileColor = stringPreferencesKey("profile_color")
        val AllowanceType = stringPreferencesKey("allowance_type")
        val AllowanceFrequency = stringPreferencesKey("allowance_frequency")
        val DarkMode = booleanPreferencesKey("dark_mode")
    }

    val preferences: Flow<UserPreferences> = context.dataStore.data.map { values ->
        UserPreferences(
            userName = values[Keys.UserName].orEmpty(),
            currencyCode = values[Keys.CurrencyCode] ?: "CLP",
            educationMode = values[Keys.EducationMode] ?: true,
            onboardingCompleted = values[Keys.OnboardingCompleted] ?: false,
            ageRange = values[Keys.AgeRange].orEmpty(),
            avatar = values[Keys.Avatar] ?: "🌱",
            profileColor = values[Keys.ProfileColor] ?: "Violet",
            allowanceType = values[Keys.AllowanceType] ?: "Mesada",
            allowanceFrequency = values[Keys.AllowanceFrequency] ?: "Semanal",
            darkMode = values[Keys.DarkMode] ?: false,
        )
    }

    suspend fun setUserName(name: String) {
        context.dataStore.edit { values ->
            values[Keys.UserName] = name.trim()
        }
    }

    suspend fun setCurrencyCode(currencyCode: String) {
        context.dataStore.edit { values ->
            values[Keys.CurrencyCode] = currencyCode
        }
    }

    suspend fun setEducationMode(enabled: Boolean) {
        context.dataStore.edit { values ->
            values[Keys.EducationMode] = enabled
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { values ->
            values[Keys.OnboardingCompleted] = completed
        }
    }

    suspend fun saveProfile(
        name: String,
        ageRange: String,
        avatar: String,
        profileColor: String,
        allowanceType: String,
        allowanceFrequency: String,
    ) {
        context.dataStore.edit { values ->
            values[Keys.UserName] = name.trim().ifBlank { "Explorador" }
            values[Keys.AgeRange] = ageRange
            values[Keys.Avatar] = avatar
            values[Keys.ProfileColor] = profileColor
            values[Keys.AllowanceType] = allowanceType
            values[Keys.AllowanceFrequency] = allowanceFrequency
            values[Keys.OnboardingCompleted] = true
        }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { values -> values[Keys.DarkMode] = enabled }
    }

    suspend fun reset() {
        context.dataStore.edit { values ->
            values.clear()
        }
    }
}
