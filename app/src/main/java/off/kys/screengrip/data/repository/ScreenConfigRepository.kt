package off.kys.screengrip.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import off.kys.screengrip.domain.model.ScreenConfig

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "screen_config")

class ScreenConfigRepository(private val context: Context) {

    private object PreferencesKeys {
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        val BLOCK_TOUCH = booleanPreferencesKey("block_touch")
        val BRIGHTNESS_OVERRIDE_ENABLED = booleanPreferencesKey("brightness_override_enabled")
        val BRIGHTNESS_LEVEL = floatPreferencesKey("brightness_level")
        val ALWAYS_USE_SAVED_CONFIG = booleanPreferencesKey("always_use_saved_config")
        val HAS_SAVED_CONFIG = booleanPreferencesKey("has_saved_config")
    }

    val screenConfigFlow: Flow<ScreenConfig> = context.dataStore.data.map { preferences ->
        ScreenConfig(
            keepScreenOn = preferences[PreferencesKeys.KEEP_SCREEN_ON] ?: false,
            blockTouch = preferences[PreferencesKeys.BLOCK_TOUCH] ?: false,
            brightnessOverrideEnabled = preferences[PreferencesKeys.BRIGHTNESS_OVERRIDE_ENABLED] ?: false,
            brightnessLevel = preferences[PreferencesKeys.BRIGHTNESS_LEVEL] ?: 0.5f,
            alwaysUseSavedConfig = preferences[PreferencesKeys.ALWAYS_USE_SAVED_CONFIG] ?: false,
            hasSavedConfig = preferences[PreferencesKeys.HAS_SAVED_CONFIG] ?: false
        )
    }

    suspend fun saveConfig(config: ScreenConfig) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.KEEP_SCREEN_ON] = config.keepScreenOn
            preferences[PreferencesKeys.BLOCK_TOUCH] = config.blockTouch
            preferences[PreferencesKeys.BRIGHTNESS_OVERRIDE_ENABLED] = config.brightnessOverrideEnabled
            preferences[PreferencesKeys.BRIGHTNESS_LEVEL] = config.brightnessLevel
            preferences[PreferencesKeys.ALWAYS_USE_SAVED_CONFIG] = config.alwaysUseSavedConfig
            preferences[PreferencesKeys.HAS_SAVED_CONFIG] = true
        }
    }
}
