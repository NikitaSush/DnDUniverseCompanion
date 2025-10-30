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
            sizeAndTypeTextView.text = "$translatedSize $translatedType"
            val acValue = creature.armorClass.firstOrNull()?.value?.toString() ?: "N/A"
            armorClassTextView.text = getString(R.string.armor_class) + ": " + acValue
            hitPointsTextView.text = getString(R.string.hit_points) + ": " + creature.hitPoints.toString()
            speedTextView.text = getString(R.string.speed) + ": " + (creature.speed.walk ?: "N/A")

            strTextView.text = "${getString(R.string.str)}\n${creature.strength} (${creature.getStrengthModifier()})"
            dexTextView.text = "${getString(R.string.dex)}\n${creature.dexterity} (${creature.getDexterityModifier()})"
            conTextView.text = "${getString(R.string.con)}\n${creature.constitution} (${creature.getConstitutionModifier()})"
            intTextView.text = "${getString(R.string.intl)}\n${creature.intelligence} (${creature.getIntelligenceModifier()})"
            wisTextView.text = "${getString(R.string.wis)}\n${creature.wisdom} (${creature.getWisdomModifier()})"
            chaTextView.text = "${getString(R.string.cha)}\n${creature.charisma} (${creature.getCharismaModifier()})"

            // Скрываем поля, которые пока не получаем из API в простом виде
            skillsTextView.visibility = View.GONE
            specialAbilitiesTextView.visibility = View.GONE
            actionsTextView.visibility = View.GONE

            sensesTextView.text = "${getString(R.string.senses)}: " + (creature.senses?.darkvision ?: "") + " пасс. Восприятие " + (creature.senses?.passivePerception ?: "")
            // Используем наш новый умный переводчик для языков
            val translatedLanguages = DndLocalizer.translateLanguages(creature.languages)
            languagesTextView.text = "${getString(R.string.languages)}: $translatedLanguages"
            challengeTextView.text = "${getString(R.string.challenge)}: " + creature.challengeRating.toString()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}