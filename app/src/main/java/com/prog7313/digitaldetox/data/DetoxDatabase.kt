package com.prog7313.digitaldetox.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [DetoxSessionEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class DetoxDb : RoomDatabase() {
    abstract fun detoxSessionDao(): DetoxSessionDao

    companion object {
        @Volatile private var INSTANCE: DetoxDb? = null

        fun get(context: Context): DetoxDb {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    DetoxDb::class.java,
                    "detox.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
