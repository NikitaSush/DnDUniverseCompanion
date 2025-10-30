package com.aiden3630.dduniversecompanion.ui.main

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.aiden3630.dduniversecompanion.databinding.FragmentHomeBinding

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    // Эта строка 'get()' гарантирует, что binding не будет null, когда мы его используем.
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Инициализируем binding для этого фрагмента
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        // Возвращаем корневой элемент нашего макета
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Устанавливаем слушатель клика для кнопки "Бестиарий"
        binding.toBestiaryButton.setOnClickListener {
            // Создаем "действие" (action) для перехода, как оно описано в nav_graph.xml
            val action = HomeFragmentDirections.actionHomeFragmentToBestiaryFragment()
            // Выполняем переход
            findNavController().navigate(action)
        }

        // Устанавливаем слушатель клика для кнопки "Книга заклинаний"
        binding.toSpellbookButton.setOnClickListener {
            val action = HomeFragmentDirections.actionHomeFragmentToSpellsFragment()
            findNavController().navigate(action)
        }

        // Устанавливаем слушатель клика для кнопки "Персонажи"
        binding.toCharactersButton.setOnClickListener {
            val action = HomeFragmentDirections.actionHomeFragmentToCharacterListFragment()
            findNavController().navigate(action)
        }
    }

    // Эта функция вызывается, когда view фрагмента уничтожается.
    // Важно обнулять _binding, чтобы избежать утечек памяти.
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}