package com.dicelock.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.dicelock.domain.model.UserSettings
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "dicelock_settings")

@Singleton
class SettingsDataStore @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private object Keys {
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val MATERIAL_YOU = booleanPreferencesKey("material_you")
        val ANIMATION_SPEED = floatPreferencesKey("animation_speed")
        val DICE_THEME = stringPreferencesKey("dice_theme")
        val SOUND = booleanPreferencesKey("sound_enabled")
        val VIBRATION = booleanPreferencesKey("vibration_enabled")
        val DAILY_REMINDER = booleanPreferencesKey("daily_reminder")
        val SMART_MODE = booleanPreferencesKey("smart_mode")
        val ONBOARDING = booleanPreferencesKey("onboarding_completed")
        val SETUP = booleanPreferencesKey("setup_completed")
        val PREMIUM = booleanPreferencesKey("premium_enabled")
        val ROLL_AGAIN_USED = booleanPreferencesKey("roll_again_used_today")
        val CHALLENGE_MODE = booleanPreferencesKey("challenge_mode")
    }

    val settings: Flow<UserSettings> = context.settingsDataStore.data.map { prefs ->
        UserSettings(
            darkMode = prefs[Keys.DARK_MODE] ?: true,
            useMaterialYou = prefs[Keys.MATERIAL_YOU] ?: true,
            animationSpeed = prefs[Keys.ANIMATION_SPEED] ?: 1f,
            diceTheme = prefs[Keys.DICE_THEME] ?: "classic",
            soundEnabled = prefs[Keys.SOUND] ?: true,
            vibrationEnabled = prefs[Keys.VIBRATION] ?: true,
            dailyReminderEnabled = prefs[Keys.DAILY_REMINDER] ?: true,
            smartModeEnabled = prefs[Keys.SMART_MODE] ?: false,
            onboardingCompleted = prefs[Keys.ONBOARDING] ?: false,
            setupCompleted = prefs[Keys.SETUP] ?: false,
            premiumEnabled = prefs[Keys.PREMIUM] ?: false,
            rollAgainUsedToday = prefs[Keys.ROLL_AGAIN_USED] ?: false,
            challengeModeEnabled = prefs[Keys.CHALLENGE_MODE] ?: false,
        )
    }

    suspend fun update(transform: (UserSettings) -> UserSettings) {
        context.settingsDataStore.edit { prefs ->
            val current = UserSettings(
                darkMode = prefs[Keys.DARK_MODE] ?: true,
                useMaterialYou = prefs[Keys.MATERIAL_YOU] ?: true,
                animationSpeed = prefs[Keys.ANIMATION_SPEED] ?: 1f,
                diceTheme = prefs[Keys.DICE_THEME] ?: "classic",
                soundEnabled = prefs[Keys.SOUND] ?: true,
                vibrationEnabled = prefs[Keys.VIBRATION] ?: true,
                dailyReminderEnabled = prefs[Keys.DAILY_REMINDER] ?: true,
                smartModeEnabled = prefs[Keys.SMART_MODE] ?: false,
                onboardingCompleted = prefs[Keys.ONBOARDING] ?: false,
                setupCompleted = prefs[Keys.SETUP] ?: false,
                premiumEnabled = prefs[Keys.PREMIUM] ?: false,
                rollAgainUsedToday = prefs[Keys.ROLL_AGAIN_USED] ?: false,
                challengeModeEnabled = prefs[Keys.CHALLENGE_MODE] ?: false,
            )
            val updated = transform(current)
            prefs[Keys.DARK_MODE] = updated.darkMode
            prefs[Keys.MATERIAL_YOU] = updated.useMaterialYou
            prefs[Keys.ANIMATION_SPEED] = updated.animationSpeed
            prefs[Keys.DICE_THEME] = updated.diceTheme
            prefs[Keys.SOUND] = updated.soundEnabled
            prefs[Keys.VIBRATION] = updated.vibrationEnabled
            prefs[Keys.DAILY_REMINDER] = updated.dailyReminderEnabled
            prefs[Keys.SMART_MODE] = updated.smartModeEnabled
            prefs[Keys.ONBOARDING] = updated.onboardingCompleted
            prefs[Keys.SETUP] = updated.setupCompleted
            prefs[Keys.PREMIUM] = updated.premiumEnabled
            prefs[Keys.ROLL_AGAIN_USED] = updated.rollAgainUsedToday
            prefs[Keys.CHALLENGE_MODE] = updated.challengeModeEnabled
        }
    }

    suspend fun setOnboardingCompleted() {
        update { it.copy(onboardingCompleted = true) }
    }

    suspend fun setSetupCompleted() {
        update { it.copy(setupCompleted = true) }
    }

    suspend fun resetRollAgainDaily() {
        update { it.copy(rollAgainUsedToday = false) }
    }
}
