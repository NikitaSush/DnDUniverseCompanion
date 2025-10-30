package com.aiden3630.dduniversecompanion.ui.spells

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
import com.aiden3630.dduniversecompanion.databinding.FragmentSpellsBinding

class SpellsFragment : Fragment() {

    private var _binding: FragmentSpellsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: SpellViewModel by viewModels()
    private lateinit var adapter: SpellsAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSpellsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        binding.searchSpellsButton.setOnClickListener {
            val query = binding.searchSpellsEditText.text.toString()
            viewModel.searchSpell(query)
        }
        setupObservers()
    }

    private fun setupRecyclerView() {
        adapter = SpellsAdapter { spell ->
            val action = SpellsFragmentDirections.actionSpellsFragmentToSpellDetailFragment(spell)
            findNavController().navigate(action)
        }
        binding.spellsRecyclerView.layoutManager = LinearLayoutManager(context)
        binding.spellsRecyclerView.adapter = adapter
    }

    private fun setupObservers() {
        viewModel.isLoading.observe(viewLifecycleOwner) { binding.progressBar.isVisible = it }
        viewModel.error.observe(viewLifecycleOwner) { Toast.makeText(context, it, Toast.LENGTH_LONG).show() }

        viewModel.allSpells.observe(viewLifecycleOwner) { spells ->
            binding.spellsRecyclerView.isVisible = spells.isNotEmpty()
            binding.placeholderTextView.isVisible = spells.isEmpty()
            adapter.updateList(spells)
        }

        viewModel.navigateToDetail.observe(viewLifecycleOwner) { spell ->
            spell?.let {
                val action = SpellsFragmentDirections.actionSpellsFragmentToSpellDetailFragment(it)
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