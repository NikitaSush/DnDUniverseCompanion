package com.aiden3630.dduniversecompanion.ui.settings

import android.content.Context
import android.util.AttributeSet
import android.widget.RadioGroup
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.edit
import androidx.preference.PreferenceCategory
import androidx.preference.PreferenceViewHolder
import com.aiden3630.dduniversecompanion.R

class ThemePreferenceCategory(context: Context, attrs: AttributeSet) : PreferenceCategory(context, attrs) {

    init {
        // Указываем, какой макет использовать для этой категории
        layoutResource = R.layout.preference_category_theme
    }

    override fun onBindViewHolder(holder: PreferenceViewHolder) {
        super.onBindViewHolder(holder)

        val radioGroup = holder.findViewById(R.id.theme_radio_group) as RadioGroup
        val sharedPreferences = preferenceManager.sharedPreferences

        when (sharedPreferences?.getString(KEY_THEME, THEME_SYSTEM)) {
            THEME_LIGHT -> radioGroup.check(R.id.radio_light)
            THEME_DARK -> radioGroup.check(R.id.radio_dark)
            else -> radioGroup.check(R.id.radio_system)
        }

        radioGroup.setOnCheckedChangeListener { _, checkedId ->
            val (theme, nightMode) = when (checkedId) {
                R.id.radio_light -> THEME_LIGHT to AppCompatDelegate.MODE_NIGHT_NO
                R.id.radio_dark -> THEME_DARK to AppCompatDelegate.MODE_NIGHT_YES
                else -> THEME_SYSTEM to AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            }
            sharedPreferences?.edit { putString(KEY_THEME, theme) }
            AppCompatDelegate.setDefaultNightMode(nightMode)
        }
    }

    private companion object {
        const val KEY_THEME = "theme_preference"
        const val THEME_SYSTEM = "SYSTEM"
        const val THEME_LIGHT = "LIGHT"
        const val THEME_DARK = "DARK"
    }
}
