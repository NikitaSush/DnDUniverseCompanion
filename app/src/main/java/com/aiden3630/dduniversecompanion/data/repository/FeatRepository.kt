package com.aiden3630.dduniversecompanion.data.repository

import android.content.Context
import android.util.Log
import com.aiden3630.dduniversecompanion.R // <-- НОВЫЙ ИМПОРТ ДЛЯ R.raw.feats_ru
import com.aiden3630.dduniversecompanion.data.local.FeatDao
import com.aiden3630.dduniversecompanion.data.model.feat.FeatEntity
import com.aiden3630.dduniversecompanion.data.model.feat.LocalFeat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import java.io.InputStream

class FeatRepository(
    private val featDao: FeatDao,
    private val context: Context // <-- НОВАЯ ЗАВИСИМОСТЬ: нужен Context для доступа к ресурсам
) {

    val allFeats: Flow<List<FeatEntity>> = featDao.getAllFeats()

    suspend fun refreshFeatsIfNeeded() {
        withContext(Dispatchers.IO) {
            if (featDao.getFeatsCount() == 0) {
                Log.d("FeatRepository", "База черт пуста. Загружаю из локального файла feats_ru.json...")
                loadFeatsFromLocalJson()
            }
        }
    }

    private suspend fun loadFeatsFromLocalJson() {
        try {
            // 1. Открываем наш JSON-файл из ресурсов
            val inputStream: InputStream = context.resources.openRawResource(R.raw.feats_ru)
            val jsonString = inputStream.bufferedReader().use { it.readText() }

            // 2. Парсим JSON в список наших локальных моделей
            val localFeats = Json.decodeFromString<List<LocalFeat>>(jsonString)

            // 3. Преобразуем локальные модели в Entity для базы данных
            val featEntities = localFeats.map { localFeat ->
                FeatEntity(
                    index = localFeat.index,
                    name = localFeat.name,
                    description = localFeat.description
                )
            }

            // 4. Сохраняем все в Room
            featDao.insertAll(featEntities)
            Log.d("FeatRepository", "Успешно загружено и сохранено ${featEntities.size} черт из локального файла.")
        } catch (e: Exception) {
            Log.e("FeatRepository", "Ошибка при чтении или парсинге feats_ru.json", e)
        }
    }
}