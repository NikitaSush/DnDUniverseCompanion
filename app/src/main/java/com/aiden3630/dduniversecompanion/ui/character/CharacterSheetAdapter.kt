package com.aiden3630.dduniversecompanion.ui.character

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter

class CharacterSheetAdapter(fragment: Fragment) : FragmentStateAdapter(fragment) {

    // Полный список наших вкладок
    private val fragments = listOf(
        { CharacterCoreFragment() },      // 0: Характеристики и Спасброски
        { CharacterSkillsFragment() },    // 1: Навыки
        { CharacterFeatsFragment() },       // 2: Черты
        { CharacterInventoryFragment() }  // 3: Инвентарь
    )

    override fun getItemCount(): Int = fragments.size

    override fun createFragment(position: Int): Fragment {
        return fragments[position]()
    }
}