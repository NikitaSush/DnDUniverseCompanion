package com.aiden3630.dduniversecompanion.ui.bestiary

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.aiden3630.dduniversecompanion.R
import com.aiden3630.dduniversecompanion.data.local.AppDatabase
import com.aiden3630.dduniversecompanion.data.model.Creature
import com.aiden3630.dduniversecompanion.data.repository.CharacterRepository
import com.aiden3630.dduniversecompanion.util.DndLocalizer
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class BestiaryViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: CharacterRepository

    val allCreatures: LiveData<List<Creature>>

    private val _navigateToDetail = MutableLiveData<Creature?>()
    val navigateToDetail: LiveData<Creature?> = _navigateToDetail

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    init {
        val database = AppDatabase.getDatabase(application)
        repository = CharacterRepository(database.characterDao(), database.creatureDao(), database.spellDao())
        allCreatures = repository.allCachedCreatures.asLiveData()
    }

    fun searchCreature(query: String) {
        if (query.isBlank()) return

        viewModelScope.launch {
            _isLoading.value = true
            try {
                val creatureIndex = DndLocalizer.translateSearchTerm(query)
                repository.findCreature(creatureIndex).fold(
                    onSuccess = { _navigateToDetail.value = it },
                    onFailure = { _error.value = errorMessage(it, query, R.string.creature_not_found) }
                )
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun onDetailNavigated() {
        _navigateToDetail.value = null
    }

    private fun errorMessage(error: Throwable, query: String, notFoundMessage: Int): String {
        val context = getApplication<Application>()
        return when {
            error is HttpException && error.code() == 404 -> context.getString(notFoundMessage, query.trim())
            error is IOException -> context.getString(R.string.network_unavailable)
            else -> context.getString(R.string.reference_load_failed)
        }
    }
}
