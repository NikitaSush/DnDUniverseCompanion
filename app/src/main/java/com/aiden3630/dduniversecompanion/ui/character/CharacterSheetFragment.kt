package com.aiden3630.dduniversecompanion.ui.character

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.core.view.setPadding
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.aiden3630.dduniversecompanion.R
import com.aiden3630.dduniversecompanion.data.model.character.PlayerCharacter
import com.aiden3630.dduniversecompanion.data.rules.GameRules
import com.aiden3630.dduniversecompanion.databinding.FragmentCharacterSheetBinding
import com.aiden3630.dduniversecompanion.databinding.SkillItemDisplayBinding
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import android.widget.Toast
import android.widget.EditText
import android.text.InputType
import android.app.AlertDialog
import androidx.recyclerview.widget.LinearLayoutManager
import android.view.*
import com.aiden3630.dduniversecompanion.ui.character.FeatAdapter
class CharacterSheetFragment : Fragment() {
    private var _binding: FragmentCharacterSheetBinding? = null
    private val binding get() = _binding!!

    private val args: CharacterSheetFragmentArgs by navArgs()

    private val viewModel: CharacterSheetViewModel by viewModels {
        CharacterSheetViewModelFactory(requireActivity().application, args.characterId)
    }
    private lateinit var featAdapter: FeatAdapter


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCharacterSheetBinding.inflate(inflater, container, false)
        setHasOptionsMenu(true) // Сообщаем фрагменту, что у него будет меню
        return binding.root
    }
    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        inflater.inflate(R.menu.character_sheet_menu, menu)
        super.onCreateOptionsMenu(menu, inflater)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_delete -> {
                showDeleteConfirmationDialog()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    /**
     * Показывает диалог подтверждения удаления.
     */
    private fun showDeleteConfirmationDialog() {
        val characterName = viewModel.character.value?.name ?: "этого персонажа"

        AlertDialog.Builder(requireContext())
            .setTitle("Удаление персонажа")
            .setMessage("Вы уверены, что хотите удалить персонажа \"$characterName\"?\n\nЭто действие необратимо.")
            .setPositiveButton("Удалить") { _, _ ->
                viewModel.onDeleteCharacter()
                // Возвращаемся на предыдущий экран после удаления
                findNavController().popBackStack()
                Toast.makeText(context, "\"$characterName\" был удален", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupFeatsRecyclerView()

        // Наблюдаем за данными. LiveData сама обновит UI, когда мы изменим HP
        viewModel.character.observe(viewLifecycleOwner) { character ->
            if (character != null) {
                bindCharacterData(character)

                binding.fabEditCharacter.setOnClickListener {
                    val action = CharacterSheetFragmentDirections.actionCharacterSheetFragmentToCharacterEditFragment(character)
                    findNavController().navigate(action)
                }
            }
        }
        viewModel.feats.observe(viewLifecycleOwner) { feats ->
            // Когда список черт обновляется, мы решаем, показывать ли карточку
            // и передаем данные в адаптер
            if (feats.isNullOrEmpty()) {
                binding.featsCard.visibility = View.GONE
            } else {
                binding.featsCard.visibility = View.VISIBLE
                featAdapter.submitList(feats)
            }
        }

        binding.hpMinusButton.setOnClickListener {
            viewModel.onHpChanged(-1) // Уменьшаем HP на 1
        }

        binding.hpPlusButton.setOnClickListener {
            viewModel.onHpChanged(1) // Увеличиваем HP на 1
        }
        binding.longRestButton.setOnClickListener {
            viewModel.onLongRest()
            // Показываем пользователю обратную связь
            Toast.makeText(context, "Здоровье полностью восстановлено!", Toast.LENGTH_SHORT).show()
        }

        binding.shortRestButton.setOnClickListener {
            val currentCharacter = viewModel.character.value
            if (currentCharacter == null || currentCharacter.availableHitDice <= 0) {
                Toast.makeText(context, "Нет доступных Костей Здоровья", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Создаем EditText для ввода
            val input = EditText(context).apply {
                inputType = InputType.TYPE_CLASS_NUMBER
                hint = "0"
            }

            // Создаем и показываем диалог
            AlertDialog.Builder(requireContext())
                .setTitle("Короткий отдых")
                .setMessage("Сколько Костей Здоровья потратить?\n(Доступно: ${currentCharacter.availableHitDice})")
                .setView(input)
                .setPositiveButton("Отдохнуть") { dialog, _ -> // <-- ЯВНОЕ УКАЗАНИЕ ТИПОВ НЕ НУЖНО, ЕСЛИ ИМПОРТ ВЕРНЫЙ
                    val diceToSpend = input.text.toString().toIntOrNull() ?: 0
                    if (diceToSpend > 0 && diceToSpend <= currentCharacter.availableHitDice) {
                        viewModel.onShortRest(diceToSpend)
                        Toast.makeText(context, "Вы восстанавливаете здоровье...", Toast.LENGTH_SHORT).show()
                    } else if (diceToSpend > currentCharacter.availableHitDice) {
                        Toast.makeText(context, "Недостаточно Костей Здоровья!", Toast.LENGTH_SHORT).show()
                    }
                    // dialog.dismiss() // Этот вызов не нужен, диалог закроется сам
                }
                .setNegativeButton("Отмена", null)
                .show()
        }
        binding.levelUpButton.setOnClickListener {
            showLevelUpConfirmationDialog()
        }


    }
    private fun setupFeatsRecyclerView() {
        featAdapter = FeatAdapter()
        binding.featsRecyclerview.apply {
            adapter = featAdapter
            layoutManager = LinearLayoutManager(requireContext())
        }
    }
    private fun showLevelUpConfirmationDialog() {
        val currentCharacter = viewModel.character.value ?: return

        val newLevel = currentCharacter.level + 1

        AlertDialog.Builder(requireContext())
            .setTitle("Повышение уровня")
            .setMessage("Вы уверены, что хотите повысить уровень до $newLevel?\n\nВаше максимальное здоровье увеличится, а все ресурсы будут восстановлены.")
            .setPositiveButton("Повысить") { _, _ ->
                viewModel.onLevelUp()
                Toast.makeText(context, "Поздравляем с новым уровнем!", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun bindCharacterData(character: PlayerCharacter) {
        binding.apply {
            characterNameTextView.text = character.name
            characterLevelTextView.text = "Уровень ${character.level}"
            characterRaceTextView.text = character.raceName
            characterClassTextView.text = character.className

            if (character.subclassName.isNotBlank()) {
                characterSubclassTextView.isVisible = true
                characterSubclassTextView.text = "(${character.subclassName})"
            } else {
                characterSubclassTextView.isVisible = false
            }

            armorClassTextView.text = character.armorClass.toString()
            hpTextView.text = "${character.currentHp} / ${character.maxHp}"
            speedTextView.text = "${character.speed} ft."

            strStatBlock.statModifierTextView.text = getModifierString(character.strength)
            strStatBlock.statScoreTextView.text = character.strength.toString()
            strStatBlock.statLabelTextView.text = getString(R.string.str_full)

            dexStatBlock.statModifierTextView.text = getModifierString(character.dexterity)
            dexStatBlock.statScoreTextView.text = character.dexterity.toString()
            dexStatBlock.statLabelTextView.text = getString(R.string.dex_full)

            conStatBlock.statModifierTextView.text = getModifierString(character.constitution)
            conStatBlock.statScoreTextView.text = character.constitution.toString()
            conStatBlock.statLabelTextView.text = getString(R.string.con_full)

            intStatBlock.statModifierTextView.text = getModifierString(character.intelligence)
            intStatBlock.statScoreTextView.text = character.intelligence.toString()
            intStatBlock.statLabelTextView.text = getString(R.string.int_full)

            wisStatBlock.statModifierTextView.text = getModifierString(character.wisdom)
            wisStatBlock.statScoreTextView.text = character.wisdom.toString()
            wisStatBlock.statLabelTextView.text = getString(R.string.wis_full)

            chaStatBlock.statModifierTextView.text = getModifierString(character.charisma)
            chaStatBlock.statScoreTextView.text = character.charisma.toString()
            chaStatBlock.statLabelTextView.text = getString(R.string.cha_full)
        }

        // --- Блок 3: Спасброски и Навыки ---
        val proficiencyBonus = (character.level - 1) / 4 + 2
        val savingThrowProficiencies = GameRules.classSavingThrows[character.className] ?: emptyList()

        // Заполняем Спасброски (без изменений)
        bindSavingThrow(binding.savingThrowStr, getString(R.string.str_full), character.strength, proficiencyBonus, savingThrowProficiencies.contains("СИЛ"))
        bindSavingThrow(binding.savingThrowDex, getString(R.string.dex_full), character.dexterity, proficiencyBonus, savingThrowProficiencies.contains("ЛОВ"))
        bindSavingThrow(binding.savingThrowCon, getString(R.string.con_full), character.constitution, proficiencyBonus, savingThrowProficiencies.contains("ТЕЛ"))
        bindSavingThrow(binding.savingThrowInt, getString(R.string.int_full), character.intelligence, proficiencyBonus, savingThrowProficiencies.contains("ИНТ"))
        bindSavingThrow(binding.savingThrowWis, getString(R.string.wis_full), character.wisdom, proficiencyBonus, savingThrowProficiencies.contains("МДР"))
        bindSavingThrow(binding.savingThrowCha, getString(R.string.cha_full), character.charisma, proficiencyBonus, savingThrowProficiencies.contains("ХАР"))

        // --- ИЗМЕНЕНИЕ: Статический блок заменен на один вызов динамической функции ---
        populateProficientSkills(character, proficiencyBonus)
        populateInventory(character)
    }
    private fun populateProficientSkills(character: PlayerCharacter, profBonus: Int) {
        val container = binding.skillsContainer
        // Очищаем контейнер от старых View, пропуская заголовок (элемент с индексом 0)
        if (container.childCount > 1) {
            container.removeViews(1, container.childCount - 1)
        }

        val proficientSkills = character.skillProficiencies

        if (proficientSkills.isEmpty()) {
            // Если нет навыков, показываем информационное сообщение
            val noSkillsTextView = TextView(context).apply {
                text = "Нет выбранных навыков"
                // Используем стандартный стиль для подписей
                setTextAppearance(android.R.style.TextAppearance_Material_Caption)
                setPadding(16) // Устанавливаем отступ
            }
            container.addView(noSkillsTextView)
        } else {
            // Сортируем навыки по алфавиту для консистентного отображения
            val sortedSkills = proficientSkills.sorted()

            // Проходимся по списку изученных навыков
            for (skillName in sortedSkills) {
                // "Надуваем" (создаем) новый экземпляр нашего макета skill_item_display.xml
                val skillBinding = SkillItemDisplayBinding.inflate(LayoutInflater.from(context), container, false)
                // Заполняем его данными с помощью нашей вспомогательной функции
                bindSkill(skillBinding, skillName, character, profBonus)
                // Добавляем готовый View в наш LinearLayout-контейнер
                container.addView(skillBinding.root)
            }
        }
    }

    /**
     * Вычисляет и привязывает данные для одного спасброска. (Без изменений)
     */
    private fun bindSavingThrow(binding: SkillItemDisplayBinding, name: String, statValue: Int, profBonus: Int, isProficient: Boolean) {
        val modifier = (statValue - 10) / 2
        val totalBonus = modifier + if (isProficient) profBonus else 0

        binding.skillNameTextView.text = name
        binding.skillBonusTextView.text = getBonusString(totalBonus)
        binding.proficiencyIndicator.visibility = if (isProficient) View.VISIBLE else View.INVISIBLE
    }

    /**
     * Вычисляет и привязывает данные для одного навыка. (Логика упрощена)
     */
    private fun bindSkill(binding: SkillItemDisplayBinding, skillName: String, character: PlayerCharacter, profBonus: Int) {
        val associatedStatShort = GameRules.skills[skillName]
        val statValue = when (associatedStatShort) {
            "СИЛ" -> character.strength
            "ЛОВ" -> character.dexterity
            "ИНТ" -> character.intelligence
            "МДР" -> character.wisdom
            "ХАР" -> character.charisma
            else -> 10
        }
        val modifier = (statValue - 10) / 2
        // Мы вызываем эту функцию только для навыков, которыми владеем, поэтому isProficient всегда true
        val totalBonus = modifier + profBonus

        binding.skillNameTextView.text = "$skillName ($associatedStatShort)"
        binding.skillBonusTextView.text = getBonusString(totalBonus)
        // Индикатор владения всегда видим
        binding.proficiencyIndicator.visibility = View.VISIBLE
    }
    private fun populateInventory(character: PlayerCharacter) {
        val container = binding.inventoryContainer
        // Очищаем контейнер от старых предметов, пропуская заголовок (элемент с индексом 0)
        if (container.childCount > 1) {
            container.removeViews(1, container.childCount - 1)
        }

        val inventory = character.inventory

        if (inventory.isEmpty()) {
            // Если инвентарь пуст, показываем сообщение
            val emptyTextView = TextView(context).apply {
                text = "• Пусто"
                setTextAppearance(android.R.style.TextAppearance_Material_Caption)
                setPadding(16)
            }
            container.addView(emptyTextView)
        } else {
            // Создаем и добавляем TextView для каждого предмета
            for (item in inventory) {
                val itemTextView = TextView(context).apply {
                    text = "• $item" // Добавляем маркер списка для красоты
                    setTextAppearance(android.R.style.TextAppearance_Material_Body1)
                    setPadding(16, 8, 16, 8)
                }
                container.addView(itemTextView)
            }
        }
    }

    private fun getBonusString(bonus: Int): String {
        return if (bonus >= 0) "+$bonus" else bonus.toString()
    }

    private fun getModifierString(statValue: Int): String {
        val modifier = (statValue - 10) / 2
        return if (modifier >= 0) "+$modifier" else modifier.toString()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}