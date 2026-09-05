package com.aiden3630.dduniversecompanion.ui.character

import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.core.view.MenuHost
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.aiden3630.dduniversecompanion.R
import com.aiden3630.dduniversecompanion.data.rules.GameRules
import com.aiden3630.dduniversecompanion.databinding.FragmentCharacterSheetBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.tabs.TabLayoutMediator

class CharacterSheetFragment : Fragment() {

    private var _binding: FragmentCharacterSheetBinding? = null
    private val binding get() = _binding!!

    private val args: CharacterSheetFragmentArgs by navArgs()
    private val viewModel: CharacterSheetViewModel by viewModels {
        CharacterSheetViewModelFactory(requireActivity().application, args.characterId)
    }
    private var tabMediator: TabLayoutMediator? = null
    private var hasLoadedCharacter = false

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCharacterSheetBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = CharacterSheetAdapter(this)
        binding.viewPager.adapter = adapter

        val tabTitles = resources.getStringArray(R.array.character_sheet_tabs)
        tabMediator = TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            tab.text = tabTitles.getOrNull(position).orEmpty()
        }.also { it.attach() }

        setupHeaderButtonListeners()
        setupMenu()
        setHeaderActionsEnabled(false)
        binding.fabEditCharacter.setOnClickListener {
            viewModel.character.value?.let { character ->
                val action = CharacterSheetFragmentDirections
                    .actionCharacterSheetFragmentToCharacterEditFragment(character)
                findNavController().navigate(action)
            }
        }

        viewModel.character.observe(viewLifecycleOwner) { character ->
            if (character != null) {
                hasLoadedCharacter = true
                setHeaderActionsEnabled(true)
                binding.characterNameTextView.text = character.name
                binding.characterLevelTextView.text = getString(R.string.character_level, character.level)
                binding.characterRaceTextView.text = character.raceName
                binding.characterClassTextView.text = character.className
                binding.characterSubclassTextView.text = if (character.subclassName.isNotBlank()) {
                    getString(R.string.character_subclass, character.subclassName)
                } else {
                    ""
                }

                binding.armorClassTextView.text = character.armorClass.toString()
                binding.hpTextView.text = getString(R.string.hp_value, character.currentHp, character.maxHp)
                binding.speedTextView.text = getString(R.string.speed_feet, character.speed)
                binding.levelUpButton.isEnabled = character.level < GameRules.MAX_LEVEL
            } else if (hasLoadedCharacter) {
                findNavController().popBackStack()
            }
        }
    }

    private fun setHeaderActionsEnabled(enabled: Boolean) {
        binding.hpMinusButton.isEnabled = enabled
        binding.hpPlusButton.isEnabled = enabled
        binding.shortRestButton.isEnabled = enabled
        binding.longRestButton.isEnabled = enabled
        binding.levelUpButton.isEnabled = enabled
        binding.fabEditCharacter.isEnabled = enabled
    }

    private fun setupHeaderButtonListeners() {
        binding.hpMinusButton.setOnClickListener { viewModel.onHpChanged(-1) }
        binding.hpPlusButton.setOnClickListener { viewModel.onHpChanged(1) }
        binding.longRestButton.setOnClickListener {
            viewModel.onLongRest()
            Toast.makeText(context, R.string.long_rest_complete, Toast.LENGTH_SHORT).show()
        }
        binding.levelUpButton.setOnClickListener { showLevelUpConfirmationDialog() }
        binding.shortRestButton.setOnClickListener { showShortRestDialog() }
    }

    private fun showShortRestDialog() {
        val currentCharacter = viewModel.character.value
        if (currentCharacter == null || currentCharacter.availableHitDice <= 0) {
            Toast.makeText(context, R.string.no_hit_dice, Toast.LENGTH_SHORT).show()
            return
        }
        if (currentCharacter.currentHp >= currentCharacter.maxHp) {
            Toast.makeText(context, R.string.hp_already_full, Toast.LENGTH_SHORT).show()
            return
        }
        val input = EditText(context).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            hint = getString(R.string.hit_dice_count_hint)
        }
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.short_rest)
            .setMessage(getString(R.string.short_rest_question, currentCharacter.availableHitDice))
            .setView(input)
            .setPositiveButton(R.string.rest_action) { _, _ ->
                val diceToSpend = input.text.toString().toIntOrNull() ?: 0
                if (diceToSpend > 0 && diceToSpend <= currentCharacter.availableHitDice) {
                    viewModel.onShortRest(diceToSpend)
                    Toast.makeText(context, R.string.short_rest_started, Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, R.string.invalid_hit_dice_count, Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun showLevelUpConfirmationDialog() {
        val currentCharacter = viewModel.character.value ?: return
        if (currentCharacter.level >= GameRules.MAX_LEVEL) {
            Toast.makeText(context, R.string.max_level_reached, Toast.LENGTH_SHORT).show()
            return
        }
        val newLevel = currentCharacter.level + 1
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.level_up)
            .setMessage(getString(R.string.level_up_question, newLevel))
            .setPositiveButton(R.string.level_up_action) { _, _ ->
                viewModel.onLevelUp()
                Toast.makeText(context, R.string.level_up_complete, Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun setupMenu() {
        (requireActivity() as MenuHost).addMenuProvider(
            object : MenuProvider {
                override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                    menuInflater.inflate(R.menu.character_sheet_menu, menu)
                }

                override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                    if (menuItem.itemId != R.id.action_delete) return false
                    showDeleteConfirmationDialog()
                    return true
                }
            }
            , viewLifecycleOwner
        )
    }

    private fun showDeleteConfirmationDialog() {
        val characterName = viewModel.character.value?.name ?: getString(R.string.this_character)
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.delete_character)
            .setMessage(getString(R.string.delete_character_question, characterName))
            .setPositiveButton(R.string.delete) { _, _ ->
                viewModel.onDeleteCharacter()
                Toast.makeText(context, getString(R.string.character_deleted, characterName), Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    override fun onDestroyView() {
        tabMediator?.detach()
        tabMediator = null
        binding.viewPager.adapter = null
        super.onDestroyView()
        _binding = null
    }
}
