package com.example.yodabia.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.yodabia.domain.model.AppThemeMode
import com.example.yodabia.domain.model.BiologicalSex
import com.example.yodabia.domain.model.UserProfile
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.Period
import javax.inject.Inject
import javax.inject.Singleton

private val Context.userProfileDataStore: DataStore<Preferences> by preferencesDataStore(name = "user_profile")

@Singleton
class UserProfileDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val NAME = stringPreferencesKey("name")
        val SEX = stringPreferencesKey("sex")
        val BIRTH_YEAR = intPreferencesKey("birth_year")
        val BIRTH_MONTH = intPreferencesKey("birth_month")
        val BIRTH_DAY = intPreferencesKey("birth_day")
        val HEIGHT_CM = doublePreferencesKey("height_cm")
        val TARGET_WEIGHT_KG = doublePreferencesKey("target_weight_kg")
        val THEME_MODE = stringPreferencesKey("theme_mode")
    }

    val themeModeFlow: Flow<AppThemeMode> = context.userProfileDataStore.data.map { prefs ->
        val raw = prefs[Keys.THEME_MODE] ?: AppThemeMode.DARK.name
        runCatching { AppThemeMode.valueOf(raw) }.getOrDefault(AppThemeMode.DARK)
    }

    suspend fun updateThemeMode(mode: AppThemeMode) {
        context.userProfileDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
        }
    }

    val profileFlow: Flow<UserProfile> = context.userProfileDataStore.data.map { prefs ->
        val sexName = prefs[Keys.SEX] ?: BiologicalSex.MALE.name
        val sex = runCatching { BiologicalSex.valueOf(sexName) }.getOrDefault(BiologicalSex.MALE)
        val targetWeight = prefs[Keys.TARGET_WEIGHT_KG]
        UserProfile(
            name = prefs[Keys.NAME] ?: "Usuário",
            sex = sex,
            birthYear = prefs[Keys.BIRTH_YEAR] ?: 1983,
            birthMonth = prefs[Keys.BIRTH_MONTH] ?: 1,
            birthDay = prefs[Keys.BIRTH_DAY] ?: 1,
            heightCm = prefs[Keys.HEIGHT_CM] ?: 183.0,
            targetWeightKg = if (targetWeight != null && targetWeight > 0.0) targetWeight else null
        )
    }

    suspend fun updateProfile(profile: UserProfile) {
        context.userProfileDataStore.edit { prefs ->
            prefs[Keys.NAME] = profile.name
            prefs[Keys.SEX] = profile.sex.name
            prefs[Keys.BIRTH_YEAR] = profile.birthYear
            prefs[Keys.BIRTH_MONTH] = profile.birthMonth
            prefs[Keys.BIRTH_DAY] = profile.birthDay
            prefs[Keys.HEIGHT_CM] = profile.heightCm
            if (profile.targetWeightKg != null && profile.targetWeightKg > 0.0) {
                prefs[Keys.TARGET_WEIGHT_KG] = profile.targetWeightKg
            } else {
                prefs.remove(Keys.TARGET_WEIGHT_KG)
            }
        }
    }

    companion object {
        fun calculateAgeYears(profile: UserProfile, today: LocalDate = LocalDate.now()): Int {
            return runCatching {
                val birth = LocalDate.of(
                    profile.birthYear.coerceIn(1900, today.year),
                    profile.birthMonth.coerceIn(1, 12),
                    profile.birthDay.coerceIn(1, 28)
                )
                Period.between(birth, today).years.coerceIn(5, 120)
            }.getOrDefault(43)
        }
    }
}
