package com.aiden3630.dduniversecompanion.ui.character

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.aiden3630.dduniversecompanion.databinding.FragmentCharacterFeatsBinding

class CharacterFeatsFragment : Fragment() {

    private var _binding: FragmentCharacterFeatsBinding? = null
    private val binding get() = _binding!!

    // Получаем ViewModel от родительского фрагмента
    private val viewModel: CharacterSheetViewModel by lazy {
        ViewModelProvider(requireParentFragment()).get(CharacterSheetViewModel::class.java)
    }

    private lateinit var featAdapter: FeatAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCharacterFeatsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()

        viewModel.feats.observe(viewLifecycleOwner) { feats ->
            // Если черт нет, можно показать сообщение
            binding.emptyView.visibility = if (feats.isNullOrEmpty()) View.VISIBLE else View.GONE
            featAdapter.submitList(feats)
        }
    }

    private fun setupRecyclerView() {
        featAdapter = FeatAdapter()
        binding.featsRecyclerview.apply {
            adapter = featAdapter
            layoutManager = LinearLayoutManager(requireContext())
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}