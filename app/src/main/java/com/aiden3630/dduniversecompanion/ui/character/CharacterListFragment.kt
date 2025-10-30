package com.aiden3630.dduniversecompanion.ui.character

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels // <-- Убедитесь, что импорт правильный
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.aiden3630.dduniversecompanion.data.model.character.PlayerCharacter
import com.aiden3630.dduniversecompanion.databinding.FragmentCharacterListBinding

class CharacterListFragment : Fragment() {
    private var _binding: FragmentCharacterListBinding? = null
    private val binding get() = _binding!!

    // Используем ОБЩУЮ ViewModel
    private val viewModel: CharacterListViewModel by activityViewModels()
    private lateinit var adapter: CharacterListAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCharacterListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupFab()
        setupObservers()
    }

    private fun setupRecyclerView() {
        adapter = CharacterListAdapter { character ->
            val action = CharacterListFragmentDirections.actionCharacterListFragmentToCharacterSheetFragment(character.id)
            findNavController().navigate(action)
        }
        binding.charactersRecyclerView.layoutManager = LinearLayoutManager(context)
        binding.charactersRecyclerView.adapter = adapter
    }

    private fun setupFab() {
        binding.fabAddCharacter.setOnClickListener {
            val action = CharacterListFragmentDirections.actionCharacterListFragmentToCharacterEditFragment()
            findNavController().navigate(action)
        }
    }

    private fun setupObservers() {
        viewModel.allCharacters.observe(viewLifecycleOwner) { characters ->
            // Этот код должен вызываться каждый раз при изменении в базе
            adapter.updateList(characters)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}