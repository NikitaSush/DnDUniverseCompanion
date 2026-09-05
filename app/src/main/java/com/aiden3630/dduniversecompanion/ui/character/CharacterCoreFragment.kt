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
import com.aiden3630.dduniversecompanion.databinding.FragmentCharacterCoreBinding
import com.aiden3630.dduniversecompanion.databinding.SkillItemDisplayBinding

class CharacterCoreFragment : Fragment() {

    private var _binding: FragmentCharacterCoreBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CharacterSheetViewModel by lazy {
        ViewModelProvider(requireParentFragment())[CharacterSheetViewModel::class.java]
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCharacterCoreBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.character.observe(viewLifecycleOwner) { character ->
            character?.let {
                bindStats(it)
                bindSavingThrows(it)
            }
        }
    }

    private fun bindStats(character: PlayerCharacter) {
        binding.strStatBlock.statModifierTextView.text = formatModifier(character.strength)
        binding.strStatBlock.statScoreTextView.text = character.strength.toString()
        binding.strStatBlock.statLabelTextView.text = getString(R.string.str_full)

        binding.dexStatBlock.statModifierTextView.text = formatModifier(character.dexterity)
        binding.dexStatBlock.statScoreTextView.text = character.dexterity.toString()
        binding.dexStatBlock.statLabelTextView.text = getString(R.string.dex_full)

        binding.conStatBlock.statModifierTextView.text = formatModifier(character.constitution)
        binding.conStatBlock.statScoreTextView.text = character.constitution.toString()
        binding.conStatBlock.statLabelTextView.text = getString(R.string.con_full)

        binding.intStatBlock.statModifierTextView.text = formatModifier(character.intelligence)
        binding.intStatBlock.statScoreTextView.text = character.intelligence.toString()
        binding.intStatBlock.statLabelTextView.text = getString(R.string.int_full)

        binding.wisStatBlock.statModifierTextView.text = formatModifier(character.wisdom)
        binding.wisStatBlock.statScoreTextView.text = character.wisdom.toString()
        binding.wisStatBlock.statLabelTextView.text = getString(R.string.wis_full)

        binding.chaStatBlock.statModifierTextView.text = formatModifier(character.charisma)
        binding.chaStatBlock.statScoreTextView.text = character.charisma.toString()
        binding.chaStatBlock.statLabelTextView.text = getString(R.string.cha_full)
    }

    private fun bindSavingThrows(character: PlayerCharacter) {
        val proficiencyBonus = GameRules.getProficiencyBonus(character.level)
        val savingThrowProficiencies = GameRules.classSavingThrows[character.className] ?: emptyList()

        bindSavingThrowView(binding.savingThrowStr, getString(R.string.str_full), character.strength, proficiencyBonus, savingThrowProficiencies.contains("СИЛ"))
        bindSavingThrowView(binding.savingThrowDex, getString(R.string.dex_full), character.dexterity, proficiencyBonus, savingThrowProficiencies.contains("ЛОВ"))
        bindSavingThrowView(binding.savingThrowCon, getString(R.string.con_full), character.constitution, proficiencyBonus, savingThrowProficiencies.contains("ТЕЛ"))
        bindSavingThrowView(binding.savingThrowInt, getString(R.string.int_full), character.intelligence, proficiencyBonus, savingThrowProficiencies.contains("ИНТ"))
        bindSavingThrowView(binding.savingThrowWis, getString(R.string.wis_full), character.wisdom, proficiencyBonus, savingThrowProficiencies.contains("МДР"))
        bindSavingThrowView(binding.savingThrowCha, getString(R.string.cha_full), character.charisma, proficiencyBonus, savingThrowProficiencies.contains("ХАР"))
    }

    private fun bindSavingThrowView(binding: SkillItemDisplayBinding, name: String, statValue: Int, profBonus: Int, isProficient: Boolean) {
        val modifier = GameRules.abilityModifier(statValue)
        val totalBonus = modifier + if (isProficient) profBonus else 0
        binding.skillNameTextView.text = name
        binding.skillBonusTextView.text = GameRules.formatBonus(totalBonus)
        binding.proficiencyIndicator.visibility = if (isProficient) View.VISIBLE else View.INVISIBLE
        binding.root.contentDescription = getString(
            R.string.saving_throw_accessibility,
            name,
            GameRules.formatBonus(totalBonus),
            getString(if (isProficient) R.string.proficient else R.string.not_proficient)
        )
    }

    private fun formatModifier(statValue: Int) =
        GameRules.formatBonus(GameRules.abilityModifier(statValue))

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
