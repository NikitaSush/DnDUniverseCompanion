package com.aiden3630.dduniversecompanion.ui.bestiary

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.aiden3630.dduniversecompanion.data.local.AppDatabase
import com.aiden3630.dduniversecompanion.data.model.Creature
import com.aiden3630.dduniversecompanion.data.repository.CharacterRepository
import com.aiden3630.dduniversecompanion.util.DndLocalizer
import kotlinx.coroutines.launch

// ViewModel теперь должна быть AndroidViewModel, чтобы получить доступ к базе
class BestiaryViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: CharacterRepository

    // "Живой" список всех существ прямо из базы данных
    val allCreatures: LiveData<List<Creature>>

    // LiveData для одноразового события навигации
    private val _navigateToDetail = MutableLiveData<Creature?>()
    val navigateToDetail: LiveData<Creature?> = _navigateToDetail

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    init {
        val database = AppDatabase.getDatabase(application)
        // Передаем все три DAO
        repository = CharacterRepository(database.characterDao(), database.creatureDao(), database.spellDao())
        allCreatures = repository.allCachedCreatures.asLiveData()
    }

    /**
     * Запускает поиск существа через репозиторий.
     */
    fun searchCreature(query: String) {
        if (query.isBlank()) return

        viewModelScope.launch {
            _isLoading.value = true
            val creatureIndex = DndLocalizer.translateSearchTerm(query)

            // Просто просим репозиторий найти существо
            val foundCreature = repository.findCreature(creatureIndex)

            if (foundCreature != null) {
                // Если нашли - отправляем сигнал навигации
                _navigateToDetail.value = foundCreature
            } else {
                _error.value = "Существо '${query}' не найдено!"
            }

            _isLoading.value = false
        }
    }

    fun onDetailNavigated() {
        _navigateToDetail.value = null
    }
}