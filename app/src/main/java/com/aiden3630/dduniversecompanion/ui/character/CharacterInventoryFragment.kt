package com.aiden3630.dduniversecompanion.ui.character

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.view.setPadding
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.aiden3630.dduniversecompanion.R
import com.aiden3630.dduniversecompanion.data.model.character.PlayerCharacter
import com.aiden3630.dduniversecompanion.databinding.FragmentCharacterInventoryBinding

class CharacterInventoryFragment : Fragment() {

    private var _binding: FragmentCharacterInventoryBinding? = null
    private val binding get() = _binding!!

    // Получаем ViewModel от родительского фрагмента
    private val viewModel: CharacterSheetViewModel by lazy {
        ViewModelProvider(requireParentFragment())[CharacterSheetViewModel::class.java]
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCharacterInventoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.character.observe(viewLifecycleOwner) { character ->
            character?.let {
                populateInventory(it)
            }
        }
    }

    /**
     * Заполняет контейнер списком предметов из инвентаря персонажа.
     */
    private fun populateInventory(character: PlayerCharacter) {
        val container = binding.inventoryContainer
        // Очищаем контейнер от старых View
        container.removeAllViews()

        val inventory = character.inventory

        if (inventory.isEmpty()) {
            // Если инвентарь пуст, показываем сообщение
            val emptyTextView = TextView(requireContext()).apply {
                text = getString(R.string.empty_inventory)
                setTextAppearance(android.R.style.TextAppearance_Material_Caption)
                setPadding(16)
            }
            container.addView(emptyTextView)
        } else {
            // Создаем и добавляем TextView для каждого предмета
            for (item in inventory) {
                val itemTextView = TextView(requireContext()).apply {
                    // Добавляем маркер списка для красоты
                    text = getString(R.string.inventory_list_item, item)
                    // Устанавливаем стандартный стиль текста
                    setTextAppearance(android.R.style.TextAppearance_Material_Body1)
                    // Устанавливаем отступы, чтобы список не "слипался"
                    setPadding(16, 8, 16, 8)
                }
                container.addView(itemTextView)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
