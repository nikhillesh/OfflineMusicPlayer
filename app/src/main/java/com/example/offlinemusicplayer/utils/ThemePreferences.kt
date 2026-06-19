package com.example.offlinemusicplayer.utils

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class AppThemeType(val displayName: String) {
    SYSTEM("Sync with System"),
    LIGHT("Light Mode"),
    DARK("Dark Mode"),
    COOL("Cool Theme"),
    OCEAN("Ocean Night Theme"),
    WARM("Warm Theme"),
    NEON("Neon Theme")
}

class ThemePreferences(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("settings_prefs", Context.MODE_PRIVATE)
    
    private val _themeFlow = MutableStateFlow(getSavedTheme())
    val themeFlow: StateFlow<AppThemeType> = _themeFlow.asStateFlow()

    private fun getSavedTheme(): AppThemeType {
        val themeName = prefs.getString("app_theme", AppThemeType.SYSTEM.name) ?: AppThemeType.SYSTEM.name
        return try {
            AppThemeType.valueOf(themeName)
        } catch (e: Exception) {
            AppThemeType.SYSTEM
        }
    }

    fun setTheme(theme: AppThemeType) {
        prefs.edit().putString("app_theme", theme.name).apply()
        _themeFlow.value = theme
    }
    
    companion object {
        @Volatile
        private var instance: ThemePreferences? = null

        fun getInstance(context: Context): ThemePreferences {
            return instance ?: synchronized(this) {
                instance ?: ThemePreferences(context.applicationContext).also { instance = it }
            }
        }
    }
}
