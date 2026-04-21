package com.grit.app.data.local.dao

import androidx.room.*
import com.grit.app.data.local.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitGroupDao {
    @Query("SELECT * FROM habit_groups ORDER BY sortOrder ASC")
    fun getAllGroups(): Flow<List<HabitGroupEntity>>

    @Query("SELECT * FROM habit_groups WHERE id = :id")
    suspend fun getGroupById(id: Long): HabitGroupEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroup(group: HabitGroupEntity): Long

    @Update
    suspend fun updateGroup(group: HabitGroupEntity)

    @Delete
    suspend fun deleteGroup(group: HabitGroupEntity)

    @Query("DELETE FROM habit_groups WHERE id = :id")
    suspend fun deleteGroupById(id: Long)
}

@Dao
interface HabitDao {
    @Query("SELECT * FROM habits WHERE isArchived = 0 ORDER BY sortOrder ASC, id ASC")
    fun getAllActiveHabits(): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habits WHERE groupId = :groupId AND isArchived = 0 ORDER BY sortOrder ASC")
    fun getHabitsByGroup(groupId: Long): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habits WHERE id = :id")
    suspend fun getHabitById(id: Long): HabitEntity?

    @Query("SELECT * FROM habits WHERE groupId IS NULL AND isArchived = 0 ORDER BY sortOrder ASC")
    fun getUngroupedHabits(): Flow<List<HabitEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabit(habit: HabitEntity): Long

    @Update
    suspend fun updateHabit(habit: HabitEntity)

    @Delete
    suspend fun deleteHabit(habit: HabitEntity)

    @Query("DELETE FROM habits WHERE id = :id")
    suspend fun deleteHabitById(id: Long)

    @Query("UPDATE habits SET isArchived = 1 WHERE id = :id")
    suspend fun archiveHabit(id: Long)

    @Query("SELECT * FROM habits WHERE isArchived = 1 ORDER BY id DESC")
    fun getArchivedHabits(): Flow<List<HabitEntity>>
}

@Dao
interface HabitEntryDao {
    @Query("SELECT * FROM habit_entries WHERE habitId = :habitId ORDER BY date DESC")
    fun getEntriesForHabit(habitId: Long): Flow<List<HabitEntryEntity>>

    @Query("SELECT * FROM habit_entries WHERE habitId = :habitId AND date = :date LIMIT 1")
    suspend fun getEntryForDate(habitId: Long, date: String): HabitEntryEntity?

    @Query("SELECT * FROM habit_entries WHERE date = :date")
    fun getEntriesForDate(date: String): Flow<List<HabitEntryEntity>>

    @Query("SELECT * FROM habit_entries WHERE habitId = :habitId AND date BETWEEN :startDate AND :endDate ORDER BY date ASC")
    fun getEntriesInRange(habitId: Long, startDate: String, endDate: String): Flow<List<HabitEntryEntity>>

    @Query("SELECT * FROM habit_entries WHERE date BETWEEN :startDate AND :endDate ORDER BY date DESC")
    fun getAllEntriesInRange(startDate: String, endDate: String): Flow<List<HabitEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: HabitEntryEntity): Long

    @Update
    suspend fun updateEntry(entry: HabitEntryEntity)

    @Delete
    suspend fun deleteEntry(entry: HabitEntryEntity)

    @Query("DELETE FROM habit_entries WHERE habitId = :habitId")
    suspend fun deleteAllEntriesForHabit(habitId: Long)

    @Query("SELECT COUNT(*) FROM habit_entries WHERE habitId = :habitId AND isCompleted = 1")
    suspend fun getTotalCompletedCount(habitId: Long): Int

    @Query("""
        SELECT * FROM habit_entries 
        WHERE habitId = :habitId AND isCompleted = 1 
        ORDER BY date DESC
    """)
    suspend fun getCompletedEntries(habitId: Long): List<HabitEntryEntity>
}
