package com.aiden3630.dduniversecompanion

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import androidx.preference.PreferenceManager

class DndApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        // Получаем доступ к SharedPreferences, где хранятся наши настройки
        val sharedPreferences = PreferenceManager.getDefaultSharedPreferences(this)

        // "Слушаем" изменения в SharedPreferences
        sharedPreferences.registerOnSharedPreferenceChangeListener { prefs, key ->
            // Если изменился ключ, отвечающий за тему...
            if (key == "theme_preference") {
                // ...применяем новую тему
                applyTheme(prefs.getString(key, "SYSTEM"))
            }
        }

        // Также применяем тему один раз при самом первом запуске приложения
        val initialTheme = sharedPreferences.getString("theme_preference", "SYSTEM")
        applyTheme(initialTheme)
    }

    /**
     * Применяет выбранную тему ко всему приложению.
     */
    private fun applyTheme(themeValue: String?) {
        when (themeValue) {
            "LIGHT" -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            "DARK" -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            else -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        }
    }
}