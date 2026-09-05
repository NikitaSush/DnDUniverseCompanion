package com.aiden3630.dduniversecompanion.ui.character

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import com.aiden3630.dduniversecompanion.R
import com.aiden3630.dduniversecompanion.data.local.AppDatabase
import com.aiden3630.dduniversecompanion.data.model.character.PlayerCharacter
import com.aiden3630.dduniversecompanion.data.model.feat.FeatEntity
import com.aiden3630.dduniversecompanion.data.repository.CharacterRepository
import com.aiden3630.dduniversecompanion.data.repository.FeatRepository
import com.aiden3630.dduniversecompanion.data.rules.GameRules
import com.aiden3630.dduniversecompanion.databinding.FragmentCharacterEditBinding
import com.google.android.material.chip.Chip
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText

class CharacterEditFragment : Fragment() {

    private var _binding: FragmentCharacterEditBinding? = null
    private val binding get() = _binding!!

    private val args: CharacterEditFragmentArgs by navArgs()

    private lateinit var editViewModel: CharacterEditViewModel

    private val selectedSkills = mutableSetOf<String>()
    private var selectedRace: String = ""
    private var selectedClass: String = ""
    private var selectedSubclass: String = ""
    private val inventoryItems = mutableListOf<String>()
    private lateinit var inventoryAdapter: InventoryAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCharacterEditBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val characterId = args.characterToEdit?.id ?: 0L
        val database = AppDatabase.getDatabase(requireContext())
        val characterRepository = CharacterRepository(database.characterDao(), database.creatureDao(), database.spellDao())
        val featRepository = FeatRepository(database.featDao(), requireContext())
        val factory = CharacterEditViewModelFactory(characterRepository, featRepository, characterId)
        editViewModel = ViewModelProvider(this, factory)[CharacterEditViewModel::class.java]

        setupUI()

        if (characterId > 0L) {
            (activity as? AppCompatActivity)?.supportActionBar?.setTitle(R.string.edit_character)
            editViewModel.characterData.observe(viewLifecycleOwner) { character ->
                character?.let { populateFields(it) }
            }
        } else {
            (activity as? AppCompatActivity)?.supportActionBar?.setTitle(R.string.create_character)
            updateAllModifiers()
            updateSkillsTextView()
            updateSubclassVisibility(false)
        }
    }

    private fun setupUI() {
        setupInventory()
        setupChoiceDialogs()
        setupStatWatchers()
        setupSkillSelection()
        setupFeatSection()
        binding.saveButton.setOnClickListener { saveCharacter() }
        editViewModel.saveState.observe(viewLifecycleOwner) { state ->
            binding.saveButton.isEnabled = state != SaveState.Saving
            when (state) {
                is SaveState.Success -> {
                    Toast.makeText(
                        requireContext(),
                        getString(R.string.character_saved, state.characterName),
                        Toast.LENGTH_SHORT
                    ).show()
                    editViewModel.onSaveResultHandled()
                    findNavController().popBackStack()
                }
                SaveState.Error -> {
                    Toast.makeText(requireContext(), R.string.character_save_failed, Toast.LENGTH_LONG).show()
                    editViewModel.onSaveResultHandled()
                }
                SaveState.Idle, SaveState.Saving -> Unit
            }
        }
    }

    private fun saveCharacter() {
        val name = binding.nameEditText.text.toString().trim()
        if (name.isBlank()) {
            binding.nameEditText.error = getString(R.string.character_name_required)
            binding.nameEditText.requestFocus()
            return
        }
        if (selectedRace.isBlank() || selectedClass.isBlank()) {
            Toast.makeText(context, R.string.race_and_class_required, Toast.LENGTH_SHORT).show()
            return
        }

        val strength = readNumber(binding.strengthEditText, GameRules.ABILITY_SCORE_RANGE) ?: return
        val dexterity = readNumber(binding.dexterityEditText, GameRules.ABILITY_SCORE_RANGE) ?: return
        val constitution = readNumber(binding.constitutionEditText, GameRules.ABILITY_SCORE_RANGE) ?: return
        val intelligence = readNumber(binding.intelligenceEditText, GameRules.ABILITY_SCORE_RANGE) ?: return
        val wisdom = readNumber(binding.wisdomEditText, GameRules.ABILITY_SCORE_RANGE) ?: return
        val charisma = readNumber(binding.charismaEditText, GameRules.ABILITY_SCORE_RANGE) ?: return
        val maxHp = readNumber(binding.maxHpEditText, 1..9999) ?: return
        val armorClass = readNumber(binding.armorClassEditText, 0..99) ?: return
        val speed = readNumber(binding.speedEditText, 0..999) ?: return

        val characterId = args.characterToEdit?.id ?: 0L
        val level = (args.characterToEdit?.level ?: GameRules.MIN_LEVEL)
            .coerceIn(GameRules.MIN_LEVEL, GameRules.MAX_LEVEL)
        val currentHpForSave = args.characterToEdit?.currentHp?.coerceIn(0, maxHp) ?: maxHp

        val characterToSave = PlayerCharacter(
            id = characterId,
            name = name,
            level = level,
            raceName = selectedRace,
            className = selectedClass,
            subclassName = selectedSubclass,
            strength = strength,
            dexterity = dexterity,
            constitution = constitution,
            intelligence = intelligence,
            wisdom = wisdom,
            charisma = charisma,
            maxHp = maxHp,
            currentHp = currentHpForSave,
            armorClass = armorClass,
            speed = speed,
            inventory = inventoryItems.toList(),
            availableHitDice = (args.characterToEdit?.availableHitDice ?: 1).coerceIn(0, level),
            skillProficiencies = selectedSkills.sorted()
        )

        editViewModel.saveCharacter(characterToSave)
    }

    private fun readNumber(field: TextInputEditText, range: IntRange): Int? {
        val value = field.text?.toString()?.toIntOrNull()
        if (value == null || value !in range) {
            field.error = getString(R.string.number_range_error, range.first, range.last)
            field.requestFocus()
            return null
        }
        field.error = null
        return value
    }

    private fun populateFields(character: PlayerCharacter) {
        binding.nameEditText.setText(character.name)
        selectedRace = character.raceName
        selectedClass = character.className
        selectedSubclass = character.subclassName
        binding.raceTextView.text = selectedRace
        binding.classTextView.text = selectedClass
        binding.subclassTextView.text = if (selectedSubclass.isNotBlank()) {
            selectedSubclass
        } else {
            getString(R.string.choose_specialization)
        }
        updateSubclassVisibility(character.className.isNotBlank())
        binding.strengthEditText.setText(character.strength.toString())
        binding.dexterityEditText.setText(character.dexterity.toString())
        binding.constitutionEditText.setText(character.constitution.toString())
        binding.intelligenceEditText.setText(character.intelligence.toString())
        binding.wisdomEditText.setText(character.wisdom.toString())
        binding.charismaEditText.setText(character.charisma.toString())
        binding.maxHpEditText.setText(character.maxHp.toString())
        binding.armorClassEditText.setText(character.armorClass.toString())
        binding.speedEditText.setText(character.speed.toString())
        selectedSkills.clear()
        selectedSkills.addAll(character.skillProficiencies)
        updateSkillsTextView()
        inventoryItems.clear()
        inventoryItems.addAll(character.inventory)
        inventoryAdapter.submitList(ArrayList(inventoryItems))
        updateAllModifiers()
    }

    private fun setupFeatSection() {
        binding.buttonAddFeat.setOnClickListener { showFeatSelectionDialog() }
        editViewModel.selectedFeats.observe(viewLifecycleOwner) { feats -> updateFeatsChipGroup(feats) }
        editViewModel.allFeats.observe(viewLifecycleOwner) { allFeats ->
            val isLoading = allFeats.isNullOrEmpty()
            binding.buttonAddFeat.isEnabled = !isLoading
            binding.featsProgressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }
    }

    private fun setupInventory() {
        inventoryAdapter = InventoryAdapter { itemToDelete ->
            inventoryItems.remove(itemToDelete)
            inventoryAdapter.submitList(ArrayList(inventoryItems))
        }
        binding.inventoryRecyclerView.adapter = inventoryAdapter
        binding.inventoryRecyclerView.layoutManager = LinearLayoutManager(context)
        binding.addItemButton.setOnClickListener {
            val newItem = binding.newItemEditText.text.toString().trim()
            if (newItem.isNotBlank()) {
                inventoryItems.add(newItem)
                inventoryAdapter.submitList(ArrayList(inventoryItems))
                binding.newItemEditText.text?.clear()
            }
        }
    }

    private fun setupStatWatchers() {
        addWatcher(binding.strengthEditText, binding.strengthModifierTextView)
        addWatcher(binding.dexterityEditText, binding.dexterityModifierTextView)
        addWatcher(binding.constitutionEditText, binding.constitutionModifierTextView)
        addWatcher(binding.intelligenceEditText, binding.intelligenceModifierTextView)
        addWatcher(binding.wisdomEditText, binding.wisdomModifierTextView)
        addWatcher(binding.charismaEditText, binding.charismaModifierTextView)
    }

    private fun addWatcher(editText: TextInputEditText, modifierTextView: TextView) {
        editText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                updateModifier(s, modifierTextView)
            }
        })
    }

    private fun updateModifier(s: Editable?, modifierTextView: TextView) {
        val statValue = s.toString().toIntOrNull()
        modifierTextView.text = statValue?.let {
            GameRules.formatBonus(GameRules.abilityModifier(it))
        } ?: getString(R.string.value_not_set)
    }

    private fun updateAllModifiers() {
        updateModifier(binding.strengthEditText.text, binding.strengthModifierTextView)
        updateModifier(binding.dexterityEditText.text, binding.dexterityModifierTextView)
        updateModifier(binding.constitutionEditText.text, binding.constitutionModifierTextView)
        updateModifier(binding.intelligenceEditText.text, binding.intelligenceModifierTextView)
        updateModifier(binding.wisdomEditText.text, binding.wisdomModifierTextView)
        updateModifier(binding.charismaEditText.text, binding.charismaModifierTextView)
    }

    private fun setupSkillSelection() {
        binding.skillsTextView.setOnClickListener { showSkillsDialog() }
    }

    private fun updateSkillsTextView() {
        val count = selectedSkills.size
        binding.skillsTextView.text = if (count > 0) {
            resources.getQuantityString(R.plurals.selected_skills_count, count, count)
        } else {
            getString(R.string.choose_skills)
        }
    }

    private fun showSkillsDialog() {
        val allSkills = GameRules.skills.keys.toTypedArray()
        val checkedItems = allSkills.map { selectedSkills.contains(it) }.toBooleanArray()
        val pendingSelection = selectedSkills.toMutableSet()
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.choose_skills)
            .setMultiChoiceItems(allSkills, checkedItems) { _, which, isChecked ->
                val skill = allSkills[which]
                if (isChecked) pendingSelection.add(skill) else pendingSelection.remove(skill)
            }
            .setPositiveButton(R.string.done) { dialog, _ ->
                selectedSkills.clear()
                selectedSkills.addAll(pendingSelection)
                updateSkillsTextView()
                dialog.dismiss()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun setupChoiceDialogs() {
        binding.raceTextView.setOnClickListener {
            showChoiceDialog(getString(R.string.choose_race), GameRules.races.toTypedArray()) { selected ->
                selectedRace = selected
                binding.raceTextView.text = selected
            }
        }
        binding.classTextView.setOnClickListener {
            showChoiceDialog(getString(R.string.choose_class), GameRules.classes.toTypedArray()) { selected ->
                if (selectedClass != selected) {
                    selectedSubclass = ""
                    binding.subclassTextView.setText(R.string.choose_specialization)
                }
                selectedClass = selected
                binding.classTextView.text = selected
                updateSubclassVisibility(true)
            }
        }
        binding.subclassTextView.setOnClickListener {
            if (selectedClass.isBlank()) {
                Toast.makeText(context, R.string.choose_class_first, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val subclasses = GameRules.classSubclasses[selectedClass]?.toTypedArray()
            if (subclasses.isNullOrEmpty()) {
                Toast.makeText(context, R.string.no_specializations, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            showChoiceDialog(getString(R.string.choose_specialization), subclasses) { selected ->
                selectedSubclass = selected
                binding.subclassTextView.text = selected
            }
        }
    }

    private fun showChoiceDialog(title: String, options: Array<String>, onSelected: (String) -> Unit) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(title)
            .setItems(options) { dialog, which ->
                onSelected(options[which])
                dialog.dismiss()
            }
            .show()
    }

    private fun updateSubclassVisibility(show: Boolean) {
        binding.subclassHeaderTextView.isVisible = show
        binding.subclassTextView.isVisible = show
    }

    private fun showFeatSelectionDialog() {
        val allFeats = editViewModel.allFeats.value ?: return
        val selectedFeatsBeforeDialog = editViewModel.selectedFeats.value ?: emptyList()
        val featNames = allFeats.map { it.name }.toTypedArray()
        val checkedItems = allFeats.map { it in selectedFeatsBeforeDialog }.toBooleanArray()
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.choose_feats)
            .setMultiChoiceItems(featNames, checkedItems) { _, which, isChecked ->
                val feat = allFeats[which]
                if (isChecked) editViewModel.addFeat(feat) else editViewModel.removeFeat(feat)
            }
            .setPositiveButton(R.string.done, null)
            .setNegativeButton(R.string.cancel) { _, _ ->
                (editViewModel.selectedFeats.value ?: emptyList()).forEach { feat ->
                    if (feat !in selectedFeatsBeforeDialog) editViewModel.removeFeat(feat)
                }
                selectedFeatsBeforeDialog.forEach { feat ->
                    if (feat !in (editViewModel.selectedFeats.value ?: emptyList())) editViewModel.addFeat(feat)
                }
            }
            .show()
    }

    private fun updateFeatsChipGroup(feats: List<FeatEntity>) {
        binding.chipgroupFeats.removeAllViews()
        feats.forEach { feat ->
            val chip = Chip(requireContext())
            chip.text = feat.name
            chip.isCloseIconVisible = true
            chip.setOnCloseIconClickListener { editViewModel.removeFeat(feat) }
            binding.chipgroupFeats.addView(chip)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
