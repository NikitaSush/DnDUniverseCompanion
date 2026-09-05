package com.aiden3630.dduniversecompanion.ui.settings

import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.util.AttributeSet
import android.view.View
import android.widget.ImageView
import androidx.core.content.ContextCompat
import androidx.preference.Preference
import androidx.preference.PreferenceViewHolder
import com.aiden3630.dduniversecompanion.R
import android.app.Activity
import android.content.ContextWrapper

class AccentColorPreference(context: Context, attrs: AttributeSet) : Preference(context, attrs) {

    private val colorViews = mutableMapOf<String, Pair<View, ImageView>>()
    private val colorMap = mapOf(
        "BASE" to R.color.accent_base,
        "FOREST" to R.color.accent_forest,
        "OCEAN" to R.color.accent_ocean,
        "SUNSET" to R.color.accent_sunset,
        "ROSE" to R.color.accent_rose
    )
    private val colorLabels = mapOf(
        "BASE" to R.string.accent_base_name,
        "FOREST" to R.string.accent_forest_name,
        "OCEAN" to R.string.accent_ocean_name,
        "SUNSET" to R.string.accent_sunset_name,
        "ROSE" to R.string.accent_rose_name
    )

    init {
        layoutResource = R.layout.preference_accent_color
    }

    override fun onBindViewHolder(holder: PreferenceViewHolder) {
        super.onBindViewHolder(holder)

        colorViews["BASE"] = Pair(holder.findViewById(R.id.color_base), holder.findViewById(R.id.check_base) as ImageView)
        colorViews["FOREST"] = Pair(holder.findViewById(R.id.color_forest), holder.findViewById(R.id.check_forest) as ImageView)
        colorViews["OCEAN"] = Pair(holder.findViewById(R.id.color_ocean), holder.findViewById(R.id.check_ocean) as ImageView)
        colorViews["SUNSET"] = Pair(holder.findViewById(R.id.color_sunset), holder.findViewById(R.id.check_sunset) as ImageView)
        colorViews["ROSE"] = Pair(holder.findViewById(R.id.color_rose), holder.findViewById(R.id.check_rose) as ImageView)

        for ((key, colorRes) in colorMap) {
            val (view, _) = colorViews[key] ?: continue
            (view.background.mutate() as? GradientDrawable)
                ?.setColor(ContextCompat.getColor(context, colorRes))

            view.setOnClickListener {
                persistString(key)
                updateSelection()
                context.findActivity()?.recreate()
            }
        }

        updateSelection()
    }

    private fun updateSelection() {
        val selectedKey = getPersistedString("BASE")
        colorViews.forEach { (key, pair) ->
            val (view, check) = pair
            val isSelected = key == selectedKey
            check.visibility = if (isSelected) View.VISIBLE else View.GONE
            view.isSelected = isSelected
            val colorName = context.getString(colorLabels.getValue(key))
            view.contentDescription = context.getString(
                if (isSelected) R.string.accent_selected else R.string.accent_not_selected,
                colorName
            )
        }
    }

    private tailrec fun Context.findActivity(): Activity? = when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }
}
