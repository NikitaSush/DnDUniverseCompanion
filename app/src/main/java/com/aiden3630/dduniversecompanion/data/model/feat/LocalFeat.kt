package com.aiden3630.dduniversecompanion.data.model.feat

import kotlinx.serialization.Serializable

@Serializable
data class LocalFeat(
    val index: String,
    val name: String,
    val description: String
)