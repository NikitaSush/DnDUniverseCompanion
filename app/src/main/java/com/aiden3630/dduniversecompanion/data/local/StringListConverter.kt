package com.aiden3630.dduniversecompanion.data.local

import androidx.room.TypeConverter

class StringListConverter {

    /**
     * Конвертирует строку из базы данных в список строк.
     * Например, строка "Атлетика,Скрытность" превратится в List("Атлетика", "Скрытность").
     */
    @TypeConverter
    fun fromString(value: String): List<String> {
        // Если строка из базы данных пустая, возвращаем пустой список,
        // чтобы избежать списка с одной пустой строкой [""]
        if (value.isEmpty()) {
            return emptyList()
        }
        return value.split(",")
    }

    /**
     * Конвертирует список строк в единую строку для хранения в базе.
     * Например, List("Атлетика", "Скрытность") превратится в строку "Атлетика,Скрытность".
     */
    @TypeConverter
    fun fromList(list: List<String>): String {
        return list.joinToString(",")
    }
}