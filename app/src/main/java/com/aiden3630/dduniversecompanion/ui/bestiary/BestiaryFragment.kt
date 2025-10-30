package com.aiden3630.dduniversecompanion.ui.bestiary

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.aiden3630.dduniversecompanion.databinding.FragmentBestiaryBinding

class BestiaryFragment : Fragment() {

    private var _binding: FragmentBestiaryBinding? = null
    private val binding get() = _binding!!
    // ViewModel теперь создается стандартно
    private val viewModel: BestiaryViewModel by viewModels()
    private lateinit var adapter: BestiaryAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentBestiaryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()

        binding.searchButton.setOnClickListener {
            val query = binding.searchEditText.text.toString()
            // Вызываем новую функцию поиска
            viewModel.searchCreature(query)
        }

        setupObservers()
    }

    private fun setupRecyclerView() {
        adapter = BestiaryAdapter { creature ->
            val action = BestiaryFragmentDirections.actionBestiaryFragmentToCreatureDetailFragment(creature)
            findNavController().navigate(action)
        }
        binding.creaturesRecyclerView.layoutManager = LinearLayoutManager(context)
        binding.creaturesRecyclerView.adapter = adapter
    }

    private fun setupObservers() {
        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.isVisible = isLoading
        }

        viewModel.error.observe(viewLifecycleOwner) { errorMessage ->
            Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
        }

        // Наблюдаем за СПИСКОМ существ из базы данных
        viewModel.allCreatures.observe(viewLifecycleOwner) { creatures ->
            // При любом изменении в базе (например, после нового поиска), список обновится
            binding.creaturesRecyclerView.isVisible = creatures.isNotEmpty()
            binding.placeholderTextView.isVisible = creatures.isEmpty()
            adapter.updateList(creatures)
        }

        // Наблюдаем за событием навигации
        viewModel.navigateToDetail.observe(viewLifecycleOwner) { creature ->
            creature?.let {
                val action = BestiaryFragmentDirections.actionBestiaryFragmentToCreatureDetailFragment(it)
                findNavController().navigate(action)
                viewModel.onDetailNavigated()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}