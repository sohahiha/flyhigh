package com.qingyun.wendao.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.qingyun.wendao.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsStore by preferencesDataStore("settings")

data class Settings(
    val sound: Boolean = true,
    val notifications: Boolean = true,
    val language: String = "zh-TW",
    val theme: ThemeMode = ThemeMode.System,
)

/** DataStore：音效、通知、語言、深淺色。 */
class SettingsRepository(private val context: Context) {
    private object K {
        val sound = booleanPreferencesKey("sound")
        val notifications = booleanPreferencesKey("notifications")
        val language = stringPreferencesKey("language")
        val theme = stringPreferencesKey("theme")
    }

    val settings: Flow<Settings> = context.settingsStore.data.map { p ->
        Settings(
            sound = p[K.sound] ?: true,
            notifications = p[K.notifications] ?: true,
            language = p[K.language] ?: "zh-TW",
            theme = p[K.theme]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: ThemeMode.System,
        )
    }

    suspend fun setSound(v: Boolean) = context.settingsStore.edit { it[K.sound] = v }
    suspend fun setNotifications(v: Boolean) = context.settingsStore.edit { it[K.notifications] = v }
    suspend fun setLanguage(v: String) = context.settingsStore.edit { it[K.language] = v }
    suspend fun setTheme(v: ThemeMode) = context.settingsStore.edit { it[K.theme] = v.name }
}
