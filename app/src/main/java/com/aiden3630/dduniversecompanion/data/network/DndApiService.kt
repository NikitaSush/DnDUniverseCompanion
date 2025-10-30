package com.aiden3630.dduniversecompanion.data.network

import com.aiden3630.dduniversecompanion.data.model.Creature
import com.aiden3630.dduniversecompanion.data.model.Spell
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Url

interface DndApiService {

    /**
     * Запрашивает данные о конкретном монстре по его "индексу" (названию в нижнем регистре).
     * Например, "goblin" или "owlbear".
     *
     * @param creatureIndex Индекс существа, которое нужно найти.
     * @return Объект Creature с данными из API.
     */
    @GET("monsters/{index}")
    suspend fun getCreature(@Path("index") creatureIndex: String): Creature
    @GET("spells/{index}")
    suspend fun getSpell(@Path("index") spellIndex: String): Spell
}