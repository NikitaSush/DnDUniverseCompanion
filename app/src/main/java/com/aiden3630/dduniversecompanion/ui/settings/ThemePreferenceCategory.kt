package com.aiden3630.dduniversecompanion.ui.settings

import android.content.Context
import android.util.AttributeSet
import android.widget.RadioGroup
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

        // Устанавливаем текущее выбранное значение
        when (sharedPreferences?.getString("theme_preference", "SYSTEM")) {
            "LIGHT" -> radioGroup.check(R.id.radio_light)
            "DARK" -> radioGroup.check(R.id.radio_dark)
            else -> radioGroup.check(R.id.radio_system)
        }

        // Слушаем изменения
        radioGroup.setOnCheckedChangeListener { _, checkedId ->
            val editor = sharedPreferences?.edit()
            when (checkedId) {
                R.id.radio_light -> editor?.putString("theme_preference", "LIGHT")
                R.id.radio_dark -> editor?.putString("theme_preference", "DARK")
                R.id.radio_system -> editor?.putString("theme_preference", "SYSTEM")
            }
            editor?.apply()
        }
    }
}