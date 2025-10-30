package com.aiden3630.dduniversecompanion.ui.character

import android.app.AlertDialog
import android.util.Log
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
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.aiden3630.dduniversecompanion.data.model.character.PlayerCharacter
import com.aiden3630.dduniversecompanion.data.rules.GameRules
import com.aiden3630.dduniversecompanion.databinding.FragmentCharacterEditBinding
import com.google.android.material.textfield.TextInputEditText
import kotlin.math.min
import androidx.recyclerview.widget.LinearLayoutManager
import com.aiden3630.dduniversecompanion.data.local.AppDatabase
import com.aiden3630.dduniversecompanion.data.model.feat.FeatEntity
import com.aiden3630.dduniversecompanion.data.network.RetrofitInstance
import com.aiden3630.dduniversecompanion.data.repository.CharacterRepository
import com.aiden3630.dduniversecompanion.data.repository.FeatRepository
import com.google.android.material.chip.Chip
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class CharacterEditFragment : Fragment() {
    private var _binding: FragmentCharacterEditBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CharacterListViewModel by activityViewModels()
    private val args: CharacterEditFragmentArgs by navArgs()
    private var characterToEdit: PlayerCharacter? = null

    private lateinit var editViewModel: CharacterEditViewModel

    // Временное хранилище для выбранных навыков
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

        // Получаем ID персонажа из аргументов (если он есть)
        val characterId = arguments?.getLong("characterId", 0L) ?: 0L

        // Создаем репозитории
        val database = AppDatabase.getDatabase(requireContext())
        val characterRepository = CharacterRepository(database.characterDao(), database.creatureDao(), database.spellDao())
        val featRepository = FeatRepository(database.featDao(), requireContext())

        // Создаем фабрику и саму ViewModel
        val factory = CharacterEditViewModelFactory(characterRepository, featRepository, characterId)
        editViewModel = ViewModelProvider(this, factory)[CharacterEditViewModel::class.java]

        // --- ИЗМЕНЕНИЕ: Используем editViewModel ---
        binding.buttonAddFeat.setOnClickListener {
            // --- ДИАГНОСТИКА: Логируем нажатие кнопки ---
            Log.d("FEAT_DEBUG", "Кнопка 'Добавить черту' нажата.")
            showFeatSelectionDialog()
        }

        // --- ИЗМЕНЕНИЕ: Используем editViewModel ---
        editViewModel.selectedFeats.observe(viewLifecycleOwner) { feats ->
            updateFeatsChipGroup(feats)
        }
        editViewModel.allFeats.observe(viewLifecycleOwner) { allFeats ->
            if (allFeats.isNullOrEmpty()) {
                // Данные еще не загружены
                binding.buttonAddFeat.isEnabled = false
                binding.featsProgressBar.visibility = View.VISIBLE
                Log.d("FEAT_DEBUG", "Список всех черт пуст, показываем загрузку.")
            } else {
                // Данные загружены
                binding.buttonAddFeat.isEnabled = true
                binding.featsProgressBar.visibility = View.GONE
                Log.d("FEAT_DEBUG", "Список всех черт загружен (${allFeats.size} шт.), скрываем загрузку.")
            }
        }

        characterToEdit = args.characterToEdit
        setupInventory()

        if (characterToEdit != null) {
            populateFields(characterToEdit!!)
            (activity as? AppCompatActivity)?.supportActionBar?.title = "Редактировать персонажа"
        } else {
            (activity as? AppCompatActivity)?.supportActionBar?.title = "Создать персонажа"
            updateAllModifiers()
            updateSkillsTextView()
            updateSubclassVisibility(false) // Прячем подкласс для нового персонажа
        }

        setupChoiceDialogs()
        setupStatWatchers()
        setupSkillSelection()

        binding.saveButton.setOnClickListener {
            saveCharacter()
        }
    }

    private fun populateFields(character: PlayerCharacter) {
        binding.nameEditText.setText(character.name)

        selectedRace = character.raceName
        selectedClass = character.className
        binding.raceTextView.text = selectedRace
        binding.classTextView.text = selectedClass
        selectedSubclass = character.subclassName
        binding.subclassTextView.text = if (selectedSubclass.isNotBlank()) selectedSubclass else "Выберите специализацию"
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

        // --- НОВЫЙ КОД ---
        // Инициализируем набор навыков из данных персонажа
        selectedSkills.clear()
        selectedSkills.addAll(character.skillProficiencies)
        updateSkillsTextView() // Обновляем UI для навыков
        // --- КОНЕЦ НОВОГО КОДА ---

        updateAllModifiers()
        inventoryItems.clear()
        inventoryItems.addAll(character.inventory)
        inventoryAdapter.submitList(inventoryItems)
    }
    private fun setupInventory() {
        inventoryAdapter = InventoryAdapter { itemToDelete ->
            inventoryItems.remove(itemToDelete)
            inventoryAdapter.submitList(ArrayList(inventoryItems)) // Передаем копию списка
        }

        binding.inventoryRecyclerView.adapter = inventoryAdapter
        binding.inventoryRecyclerView.layoutManager = LinearLayoutManager(context)

        binding.addItemButton.setOnClickListener {
            val newItem = binding.newItemEditText.text.toString()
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

    /**
     * Вспомогательная функция для добавления TextWatcher к паре EditText и TextView.
     * Она позволяет не дублировать один и тот же код 6 раз.
     */
    private fun addWatcher(editText: TextInputEditText, modifierTextView: TextView) {
        editText.addTextChangedListener(object : TextWatcher {
            // Эти два метода нам не нужны, но их необходимо реализовать
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            // Этот метод вызывается ПОСЛЕ того, как текст в EditText изменился
            override fun afterTextChanged(s: Editable?) {
                // Вызываем нашу функцию для расчета и обновления модификатора
                updateModifier(s, modifierTextView)
            }
        })
    }

    /**
     * Вычисляет и отображает модификатор для заданного значения.
     * Это "мозг" всей операции.
     */
    private fun updateModifier(s: Editable?, modifierTextView: TextView) {
        // 1. Безопасно получаем число из поля ввода. Если поле пустое, считаем, что там 0.
        val statValue = s.toString().toIntOrNull() ?: 0

        // 2. Вычисляем модификатор по официальной формуле D&D 5e.
        val modifier = (statValue - 10) / 2

        // 3. Форматируем строку: добавляем "+" для положительных чисел и нуля.
        val modifierString = if (modifier >= 0) "+$modifier" else modifier.toString()

        // 4. Устанавливаем итоговый текст в соответствующий TextView.
        modifierTextView.text = modifierString
    }

    /**
     * Обновляет все модификаторы на экране.
     * Эта функция нужна, чтобы при открытии экрана (с уже существующими или дефолтными данными)
     * модификаторы сразу отображались правильно, а не ждали первого ввода.
     */
    private fun updateAllModifiers() {
        updateModifier(binding.strengthEditText.text, binding.strengthModifierTextView)
        updateModifier(binding.dexterityEditText.text, binding.dexterityModifierTextView)
        updateModifier(binding.constitutionEditText.text, binding.constitutionModifierTextView)
        updateModifier(binding.intelligenceEditText.text, binding.intelligenceModifierTextView)
        updateModifier(binding.wisdomEditText.text, binding.wisdomModifierTextView)
        updateModifier(binding.charismaEditText.text, binding.charismaModifierTextView)
    }
    private fun setupSkillSelection() {
        binding.skillsTextView.setOnClickListener {
            showSkillsDialog()
        }
    }

    /**
     * Обновляет текст в TextView, показывая количество выбранных навыков.
     */
    private fun updateSkillsTextView() {
        val count = selectedSkills.size
        binding.skillsTextView.text = if (count > 0) "Выбрано навыков: $count" else "Выберите навыки"
    }

    /**
     * Показывает диалоговое окно с множественным выбором для навыков.
     */
    private fun showSkillsDialog() {
        // Получаем список всех навыков из GameRules
        val allSkills = GameRules.skills.keys.toTypedArray()
        // Создаем boolean-массив, чтобы отметить, какие навыки уже выбраны
        val checkedItems = allSkills.map { selectedSkills.contains(it) }.toBooleanArray()

        AlertDialog.Builder(requireContext())
            .setTitle("Выберите навыки")
            .setMultiChoiceItems(allSkills, checkedItems) { _, which, isChecked ->
                // Обновляем наш временный набор при каждом клике на чекбокс
                val skill = allSkills[which]
                if (isChecked) {
                    selectedSkills.add(skill)
                } else {
                    selectedSkills.remove(skill)
                }
            }
            .setPositiveButton("Готово") { dialog, _ ->
                updateSkillsTextView() // Обновляем UI после закрытия диалога
                dialog.dismiss()
            }
            .setNegativeButton("Отмена", null)
            .create()
            .show()
    }



    private fun showChoiceDialog(title: String, options: Array<String>, onSelected: (String) -> Unit) {
        AlertDialog.Builder(requireContext())
            .setTitle(title)
            .setItems(options) { dialog, which ->
                onSelected(options[which])
                dialog.dismiss()
            }
            .create()
            .show()
    }
    private fun updateSubclassVisibility(show: Boolean) {
        binding.subclassHeaderTextView.isVisible = show
        binding.subclassTextView.isVisible = show
    }


    private fun setupChoiceDialogs() {
        // Выбор расы (без изменений)
        binding.raceTextView.setOnClickListener {
            showChoiceDialog("Выберите расу", GameRules.races.toTypedArray()) { selected ->
                selectedRace = selected
                binding.raceTextView.text = selected
            }
        }

        // Выбор класса (логика расширена)
        binding.classTextView.setOnClickListener {
            showChoiceDialog("Выберите класс", GameRules.classes.toTypedArray()) { selected ->
                // Если выбран новый класс, сбрасываем старый подкласс
                if (selectedClass != selected) {
                    selectedSubclass = ""
                    binding.subclassTextView.text = "Выберите специализацию"
                }
                selectedClass = selected
                binding.classTextView.text = selected
                // Показываем поле для выбора подкласса
                updateSubclassVisibility(true)
            }
        }

        // --- НОВЫЙ ОБРАБОТЧИК ---
        // Выбор подкласса
        binding.subclassTextView.setOnClickListener {
            if (selectedClass.isBlank()) {
                Toast.makeText(context, "Сначала выберите класс", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Получаем список подклассов для ВЫБРАННОГО класса
            val subclasses = GameRules.classSubclasses[selectedClass]?.toTypedArray()

            if (subclasses.isNullOrEmpty()) {
                Toast.makeText(context, "Для этого класса нет специализаций", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            showChoiceDialog("Выберите специализацию", subclasses) { selected ->
                selectedSubclass = selected
                binding.subclassTextView.text = selected
            }
        }
    }
    private fun saveCharacter() {
        val name = binding.nameEditText.text.toString()
        if (name.isBlank() || selectedRace.isBlank() || selectedClass.isBlank()) {
            Toast.makeText(context, "Заполните имя, расу и класс", Toast.LENGTH_SHORT).show()
            return
        }

        val strength = binding.strengthEditText.text.toString().toIntOrNull() ?: 10
        val dexterity = binding.dexterityEditText.text.toString().toIntOrNull() ?: 10
        val constitution = binding.constitutionEditText.text.toString().toIntOrNull() ?: 10
        val intelligence = binding.intelligenceEditText.text.toString().toIntOrNull() ?: 10
        val wisdom = binding.wisdomEditText.text.toString().toIntOrNull() ?: 10
        val charisma = binding.charismaEditText.text.toString().toIntOrNull() ?: 10

        val maxHp = binding.maxHpEditText.text.toString().toIntOrNull() ?: 10
        val armorClass = binding.armorClassEditText.text.toString().toIntOrNull() ?: 10
        val speed = binding.speedEditText.text.toString().toIntOrNull() ?: 30

        if (characterToEdit != null) {
            val updatedCharacter = characterToEdit!!.copy(
                name = name,
                raceName = selectedRace,
                className = selectedClass,
                strength = strength,
                dexterity = dexterity,
                constitution = constitution,
                intelligence = intelligence,
                wisdom = wisdom,
                charisma = charisma,
                maxHp = maxHp,
                currentHp = min(characterToEdit!!.currentHp, maxHp),
                armorClass = armorClass,
                speed = speed,
                subclassName = selectedSubclass,
                inventory = inventoryItems,
                skillProficiencies = selectedSkills.toList()  )
            viewModel.update(updatedCharacter)
        } else {
            val newCharacter = PlayerCharacter(
                name = name,
                level = 1,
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
                currentHp = maxHp,
                armorClass = armorClass,
                speed = speed,
                inventory = inventoryItems,
                availableHitDice = 1,
                skillProficiencies = selectedSkills.toList()
                
            )
            viewModel.insert(newCharacter)
        }

        findNavController().popBackStack()
    }
    private fun showFeatSelectionDialog() {
        // --- ДИАГНОСТИКА: Логируем вызов функции ---
        Log.d("FEAT_DEBUG", "Вызвана функция showFeatSelectionDialog.")

        val allFeats = editViewModel.allFeats.value ?: return

        // --- ДИАГНОСТИКА: Проверяем, что у нас в allFeats ---
        if (allFeats.isNullOrEmpty()) {
            Log.e("FEAT_DEBUG", "Список ВСЕХ черт пуст или null! Диалог не будет показан.")
            Toast.makeText(requireContext(), "Список черт еще загружается...", Toast.LENGTH_SHORT).show()
            return
        }

        Log.d("FEAT_DEBUG", "Загружено ${allFeats.size} черт. Показываем диалог.")

        val selectedFeatsBeforeDialog = editViewModel.selectedFeats.value ?: emptyList()
        val featNames = allFeats.map { it.name }.toTypedArray()
        val checkedItems = allFeats.map { it in selectedFeatsBeforeDialog }.toBooleanArray()

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Выберите черты")
            .setMultiChoiceItems(featNames, checkedItems) { _, which, isChecked ->
                val feat = allFeats[which]
                if (isChecked) {
                    editViewModel.addFeat(feat)
                } else {
                    editViewModel.removeFeat(feat)
                }
            }
            .setPositiveButton("Готово", null)
            .setNegativeButton("Отмена") { dialog, _ ->
                // Возвращаем состояние черт к тому, что было до открытия диалога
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
            chip.setOnCloseIconClickListener {
                editViewModel.removeFeat(feat)
            }
            binding.chipgroupFeats.addView(chip)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}