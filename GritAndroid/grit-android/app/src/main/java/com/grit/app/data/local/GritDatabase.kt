package com.grit.app.data.local

import android.content.Context
import androidx.room.*
import com.grit.app.data.local.dao.*
import com.grit.app.data.local.entity.*

@Database(
    entities = [HabitGroupEntity::class, HabitEntity::class, HabitEntryEntity::class],
    version = 1,
    exportSchema = false
)
abstract class GritDatabase : RoomDatabase() {
    abstract fun habitGroupDao(): HabitGroupDao
    abstract fun habitDao(): HabitDao
    abstract fun habitEntryDao(): HabitEntryDao

    companion object {
        @Volatile private var INSTANCE: GritDatabase? = null

        fun getInstance(context: Context): GritDatabase =
            INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(context, GritDatabase::class.java, "grit.db")
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
