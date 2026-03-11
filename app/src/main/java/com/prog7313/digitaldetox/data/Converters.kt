package com.prog7313.digitaldetox.data

import androidx.room.TypeConverter

class Converters {
    @TypeConverter
    fun fromCategoryList(value: List<DetoxCategory>): String {
        return value.joinToString(",") { it.name }
    }

    @TypeConverter
    fun toCategoryList(value: String): List<DetoxCategory> {
        if (value.isEmpty()) return emptyList()
        return value.split(",").map { DetoxCategory.valueOf(it) }
    }
}
