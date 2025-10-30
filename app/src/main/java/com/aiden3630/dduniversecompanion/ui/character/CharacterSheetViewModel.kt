package com.aiden3630.dduniversecompanion.ui.character

import android.app.Application
import androidx.lifecycle.*
import com.aiden3630.dduniversecompanion.data.local.AppDatabase
import com.aiden3630.dduniversecompanion.data.model.character.PlayerCharacter
import com.aiden3630.dduniversecompanion.data.repository.CharacterRepository
import com.aiden3630.dduniversecompanion.data.rules.GameRules
import kotlinx.coroutines.launch
import kotlin.random.Random
import com.aiden3630.dduniversecompanion.data.model.feat.FeatEntity
import androidx.lifecycle.map
import com.aiden3630.dduniversecompanion.data.model.character.PlayerCharacterWithFeats

class CharacterSheetViewModel(application: Application, characterId: Long) : AndroidViewModel(application) {

    // Репозиторий для доступа к данным
    private val repository: CharacterRepository
    private val characterWithFeats: LiveData<PlayerCharacterWithFeats?>
    val character: LiveData<PlayerCharacter?>
    val feats: LiveData<List<FeatEntity>>
    val database = AppDatabase.getDatabase(application)

    init {
        val characterDao = AppDatabase.getDatabase(application).characterDao()
        repository = CharacterRepository(database.characterDao(), database.creatureDao(), database.spellDao())

        characterWithFeats = repository.getCharacterWithFeats(characterId).asLiveData()

        // 👇👇👇 ВОТ ИЗМЕНЕННЫЙ КОД 👇👇👇
        // Используем функцию-расширение .map() вместо Transformations.map()
        character = characterWithFeats.map { it?.character }
        feats = characterWithFeats.map { it?.feats ?: emptyList() }
    }

    // ====================================================== //
    //                 👇 НОВАЯ ФУНКЦИЯ ЗДЕСЬ 👇              //
    // ====================================================== //
    /**
     * Обрабатывает изменение текущего здоровья персонажа.
     * @param change Значение, на которое нужно изменить HP (например, -1 для урона, +1 для лечения).
     */
    fun onHpChanged(change: Int) {
        // Запускаем операцию в корутине в viewModelScope, чтобы она выполнялась в фоновом потоке
        // и была автоматически отменена, если ViewModel уничтожится.
        viewModelScope.launch {
            // Безопасно получаем текущий объект персонажа из LiveData.
            // Если он null (еще не загрузился), выходим из функции.
            val currentCharacter = character.value ?: return@launch

            // Вычисляем новое значение HP, используя coerceIn, чтобы оно
            // гарантированно осталось в пределах от 0 до максимального здоровья.
            val newHp = (currentCharacter.currentHp + change).coerceIn(0, currentCharacter.maxHp)

            // Если здоровье не изменилось (например, пытались вылечить при полном HP
            // или нанести урон при 0 HP), то нет смысла обновлять базу данных.
            if (newHp == currentCharacter.currentHp) {
                return@launch
            }

            // Создаем копию объекта персонажа с новым значением currentHp.
            // Использование .copy() — это хороший паттерн для работы с неизменяемыми (immutable) data-классами.
            val updatedCharacter = currentCharacter.copy(currentHp = newHp)

            // Просим репозиторий обновить персонажа в базе данных.
            // Эта операция будет выполнена в фоновом потоке благодаря корутинам.
            repository.update(updatedCharacter)
        }
    }
    fun onShortRest(diceToSpend: Int) {
        viewModelScope.launch {
            val currentCharacter = character.value ?: return@launch

            // Проверки: нельзя потратить 0 или больше костей, чем есть
            if (diceToSpend <= 0 || diceToSpend > currentCharacter.availableHitDice) {
                return@launch // Ничего не делаем
            }

            val hitDieType = GameRules.classHitDice[currentCharacter.className] ?: 6
            val conModifier = (currentCharacter.constitution - 10) / 2
            var totalHealed = 0

            // "Бросаем" кости
            repeat(diceToSpend) {
                val roll = Random.nextInt(1, hitDieType + 1)
                totalHealed += (roll + conModifier).coerceAtLeast(1) // Минимум 1 очко здоровья за кость
            }

            // Вычисляем новые значения
            val newHp = minOf(currentCharacter.maxHp, currentCharacter.currentHp + totalHealed)
            val newAvailableHitDice = currentCharacter.availableHitDice - diceToSpend

            val updatedCharacter = currentCharacter.copy(
                currentHp = newHp,
                availableHitDice = newAvailableHitDice
            )
            repository.update(updatedCharacter)
        }
    }
    fun onLongRest() {
        viewModelScope.launch {
            val currentCharacter = character.value ?: return@launch

            // Расчет восстанавливаемых Костей Здоровья
            val diceToRegain = maxOf(1, currentCharacter.level / 2)
            val newAvailableHitDice = minOf(currentCharacter.level, currentCharacter.availableHitDice + diceToRegain)

            val restedCharacter = currentCharacter.copy(
                currentHp = currentCharacter.maxHp, // Восстанавливаем HP
                availableHitDice = newAvailableHitDice // Восстанавливаем КЗ
            )
            repository.update(restedCharacter)
        }
    }
    fun onDeleteCharacter() {
        viewModelScope.launch {
            character.value?.let {
                repository.delete(it)
            }
        }
    }
    fun onLevelUp() {
        viewModelScope.launch {
            val currentCharacter = character.value ?: return@launch

            // --- 1. Увеличиваем уровень ---
            val newLevel = currentCharacter.level + 1

            // --- 2. Рассчитываем прибавку к HP ---
            val hitDieType = GameRules.classHitDice[currentCharacter.className] ?: 6
            val conModifier = (currentCharacter.constitution - 10) / 2
            // "Бросаем" кость здоровья. Для простоты можно брать среднее значение.
            // Давайте сделаем честный бросок.
            val hpIncrease = Random.nextInt(1, hitDieType + 1) + conModifier
            // Прибавка не может быть меньше 1
            val finalHpIncrease = hpIncrease.coerceAtLeast(1)
            val newMaxHp = currentCharacter.maxHp + finalHpIncrease

            // --- 3. Восстанавливаем все Кости Здоровья до нового максимума ---
            val newAvailableHitDice = newLevel

            // --- Создаем обновленного персонажа ---
            val leveledUpCharacter = currentCharacter.copy(
                level = newLevel,
                maxHp = newMaxHp,
                currentHp = newMaxHp, // При повышении уровня HP обычно восстанавливаются полностью
                availableHitDice = newAvailableHitDice
            )

            // Обновляем в базе
            repository.update(leveledUpCharacter)
        }
    }
}

// Фабрика, которая позволяет нам передать ID персонажа в ViewModel при ее создании
class CharacterSheetViewModelFactory(
    private val application: Application,
    private val characterId: Long
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CharacterSheetViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CharacterSheetViewModel(application, characterId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}