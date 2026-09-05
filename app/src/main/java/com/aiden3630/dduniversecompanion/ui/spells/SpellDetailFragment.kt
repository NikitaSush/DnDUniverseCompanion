package com.aiden3630.dduniversecompanion.ui.spells

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.navArgs
import com.aiden3630.dduniversecompanion.R
import com.aiden3630.dduniversecompanion.databinding.FragmentSpellDetailBinding
import com.aiden3630.dduniversecompanion.util.DndLocalizer

class SpellDetailFragment : Fragment() {

    // ... (код выше остается без изменений) ...
    private var _binding: FragmentSpellDetailBinding? = null
    private val binding get() = _binding!!
    private val args: SpellDetailFragmentArgs by navArgs()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSpellDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val spell = args.spell
        binding.apply {
            spellNameTextView.text = spell.name

            val translatedSchool = DndLocalizer.translateSchool(spell.school.name)
            spellLevelAndSchoolTextView.text = getString(
                R.string.spell_level_and_school,
                spell.level,
                translatedSchool
            )

            // ИСПОЛЬЗУЕМ СТРОКИ ИЗ РЕСУРСОВ
            castingTimeTextView.text = getString(
                R.string.labeled_value,
                getString(R.string.casting_time),
                spell.castingTime
            )
            rangeTextView.text = getString(R.string.labeled_value, getString(R.string.range), spell.range)
            durationTextView.text = getString(
                R.string.labeled_value,
                getString(R.string.duration),
                spell.duration
            )

            // ПЕРЕВОДИМ КАЖДЫЙ КОМПОНЕНТ И ОБЪЕДИНЯЕМ
            val translatedComponents = spell.components
                .map { DndLocalizer.translateComponent(it) }
                .joinToString(", ")
            componentsTextView.text = getString(
                R.string.labeled_value,
                getString(R.string.components),
                translatedComponents
            )

            descriptionTextView.text = spell.description.joinToString("\n\n")

            if (spell.atHigherLevels.isNullOrEmpty()) {
                atHigherLevelsTextView.visibility = View.GONE
            } else {
                atHigherLevelsTextView.visibility = View.VISIBLE
                val higherLevelsText = spell.atHigherLevels.joinToString("\n\n")
                atHigherLevelsTextView.text = getString(
                    R.string.labeled_value,
                    getString(R.string.at_higher_levels),
                    higherLevelsText
                )
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
