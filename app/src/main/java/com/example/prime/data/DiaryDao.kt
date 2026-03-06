package com.example.prime.data

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface DiaryDao {
    @Query("SELECT * FROM diary_entries WHERE userId = :userId ORDER BY timestamp DESC")
    fun getAllEntries(userId: String): LiveData<List<DiaryEntry>>

    @Query("SELECT * FROM diary_entries WHERE id = :id AND userId = :userId")
    suspend fun getEntryById(id: Int, userId: String): DiaryEntry?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: DiaryEntry)

    @Update
    suspend fun update(entry: DiaryEntry)

    @Delete
    suspend fun delete(entry: DiaryEntry)

    @Query("SELECT * FROM diary_entries WHERE userId = :userId AND timestamp >= :startOfDay AND timestamp < :endOfDay")
    fun getEntriesForDate(userId: String, startOfDay: Long, endOfDay: Long): LiveData<List<DiaryEntry>>
}
