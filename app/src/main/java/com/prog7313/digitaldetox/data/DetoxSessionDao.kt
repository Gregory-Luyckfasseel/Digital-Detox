package com.prog7313.digitaldetox.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface DetoxSessionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: DetoxSessionEntity)

    @Update
    suspend fun update(session: DetoxSessionEntity)

    @Delete
    suspend fun delete(session: DetoxSessionEntity)

    @Query("SELECT * FROM detox_sessions ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<DetoxSessionEntity>>

    @Query("SELECT COALESCE(SUM(minutes), 0) FROM detox_sessions")
    fun observeTotalMinutes(): Flow<Int>

    @Query("SELECT COALESCE(SUM(minutes), 0) FROM detox_sessions WHERE createdAt >= :startTime")
    fun observeMinutesSince(startTime: Long): Flow<Int>

    @Query("SELECT DISTINCT(createdAt / 86400000) FROM detox_sessions ORDER BY createdAt DESC")
    fun observeActiveDays(): Flow<List<Long>>
}
