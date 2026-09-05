package com.aiden3630.dduniversecompanion.ui.bestiary

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.navArgs
import com.aiden3630.dduniversecompanion.R
import com.aiden3630.dduniversecompanion.databinding.FragmentCreatureDetailBinding
import com.aiden3630.dduniversecompanion.util.DndLocalizer

class CreatureDetailFragment : Fragment() {

    private var _binding: FragmentCreatureDetailBinding? = null
    private val binding get() = _binding!!
    private val args: CreatureDetailFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCreatureDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val creature = args.creature
        binding.apply {
            nameTextView.text = creature.name

            // Используем переводчик для размера
            val translatedSize = DndLocalizer.translateSize(creature.size)
            // Затем переводим тип
            val translatedType = DndLocalizer.translateCreatureType(creature.type)
            // И только потом используем обе переменные
            sizeAndTypeTextView.text = getString(
                R.string.creature_size_and_type,
                translatedSize,
                translatedType
            )
            val missingValue = getString(R.string.value_not_set)
            val acValue = creature.armorClass.firstOrNull()?.value?.toString() ?: missingValue
            armorClassTextView.text = getString(R.string.labeled_value, getString(R.string.armor_class), acValue)
            hitPointsTextView.text = getString(
                R.string.labeled_value,
                getString(R.string.hit_points),
                creature.hitPoints.toString()
            )
            speedTextView.text = getString(
                R.string.labeled_value,
                getString(R.string.speed),
                creature.speed.walk ?: missingValue
            )

            strTextView.text = getString(R.string.ability_detail, getString(R.string.str), creature.strength, creature.getStrengthModifier())
            dexTextView.text = getString(R.string.ability_detail, getString(R.string.dex), creature.dexterity, creature.getDexterityModifier())
            conTextView.text = getString(R.string.ability_detail, getString(R.string.con), creature.constitution, creature.getConstitutionModifier())
            intTextView.text = getString(R.string.ability_detail, getString(R.string.intl), creature.intelligence, creature.getIntelligenceModifier())
            wisTextView.text = getString(R.string.ability_detail, getString(R.string.wis), creature.wisdom, creature.getWisdomModifier())
            chaTextView.text = getString(R.string.ability_detail, getString(R.string.cha), creature.charisma, creature.getCharismaModifier())

            // Скрываем поля, которые пока не получаем из API в простом виде
            skillsTextView.visibility = View.GONE
            specialAbilitiesTextView.visibility = View.GONE
            actionsTextView.visibility = View.GONE

            val sensesValue = listOfNotNull(
                creature.senses?.darkvision?.takeIf(String::isNotBlank),
                creature.senses?.passivePerception?.let {
                    getString(R.string.passive_perception_value, it)
                }
            ).joinToString(", ").ifBlank { missingValue }
            sensesTextView.text = getString(R.string.labeled_value, getString(R.string.senses), sensesValue)
            // Используем наш новый умный переводчик для языков
            val translatedLanguages = DndLocalizer.translateLanguages(creature.languages)
            languagesTextView.text = getString(
                R.string.labeled_value,
                getString(R.string.languages),
                translatedLanguages
            )
            challengeTextView.text = getString(
                R.string.labeled_value,
                getString(R.string.challenge),
                creature.challengeRating.toString()
            )
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
