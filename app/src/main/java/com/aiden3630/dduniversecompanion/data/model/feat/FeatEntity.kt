package com.aiden3630.dduniversecompanion.data.model.feat

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "feats")
data class FeatEntity(
    @PrimaryKey
    val index: String,
    val name: String,
    val description: String
)