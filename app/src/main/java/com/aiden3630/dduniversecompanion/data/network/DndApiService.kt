package com.aiden3630.dduniversecompanion.data.network

import com.aiden3630.dduniversecompanion.data.model.Creature
import com.aiden3630.dduniversecompanion.data.model.Spell

import retrofit2.http.GET
import retrofit2.http.Path

interface DndApiService {

    @GET("api/2014/monsters/{index}")
    suspend fun getCreature(@Path("index") creatureIndex: String): Creature

    @GET("api/2014/spells/{index}")
    suspend fun getSpell(@Path("index") spellIndex: String): Spell
}
