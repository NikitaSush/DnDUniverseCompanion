package com.aiden3630.dduniversecompanion.ui.character

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.aiden3630.dduniversecompanion.R
import com.aiden3630.dduniversecompanion.data.model.character.PlayerCharacter
import com.aiden3630.dduniversecompanion.data.rules.GameRules
import com.aiden3630.dduniversecompanion.databinding.FragmentCharacterSkillsBinding
import com.aiden3630.dduniversecompanion.databinding.SkillItemDisplayBinding

class CharacterSkillsFragment : Fragment() {

    private var _binding: FragmentCharacterSkillsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CharacterSheetViewModel by lazy {
        ViewModelProvider(requireParentFragment())[CharacterSheetViewModel::class.java]
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCharacterSkillsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.character.observe(viewLifecycleOwner) { character ->
            character?.let {
                val proficiencyBonus = GameRules.getProficiencyBonus(it.level)
                populateSkills(it, proficiencyBonus)
            }
        }
    }

    private fun populateSkills(character: PlayerCharacter, profBonus: Int) {
        val container = binding.skillsContainer
        container.removeAllViews()

        val proficientSkills = character.skillProficiencies
        for (skillName in GameRules.skills.keys.sorted()) {
            val skillBinding = SkillItemDisplayBinding.inflate(
                LayoutInflater.from(context),
                container,
                false
            )
            bindSkillView(
                binding = skillBinding,
                skillName = skillName,
                character = character,
                profBonus = profBonus,
                isProficient = skillName in proficientSkills
            )
            container.addView(skillBinding.root)
        }
    }

    private fun bindSkillView(
        binding: SkillItemDisplayBinding,
        skillName: String,
        character: PlayerCharacter,
        profBonus: Int,
        isProficient: Boolean
    ) {
        val associatedStatShort = GameRules.skills[skillName]
        val statValue = when (associatedStatShort) {
            "СИЛ" -> character.strength
            "ЛОВ" -> character.dexterity
            "ИНТ" -> character.intelligence
            "МДР" -> character.wisdom
            "ХАР" -> character.charisma
            else -> 10
        }
        val totalBonus = GameRules.abilityModifier(statValue) + if (isProficient) profBonus else 0

        binding.skillNameTextView.text = getString(
            R.string.skill_and_ability,
            skillName,
            associatedStatShort
        )
        binding.skillBonusTextView.text = GameRules.formatBonus(totalBonus)
        binding.proficiencyIndicator.visibility = if (isProficient) View.VISIBLE else View.INVISIBLE
        binding.root.contentDescription = getString(
            R.string.skill_accessibility,
            skillName,
            associatedStatShort,
            GameRules.formatBonus(totalBonus),
            getString(
                if (isProficient) R.string.proficient else R.string.not_proficient
            )
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
