package com.prog7313.digitaldetox.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "detox_sessions")
data class DetoxSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val minutes: Int,
    val category: List<DetoxCategory>,
    val notes: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
