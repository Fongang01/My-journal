package com.example.prime.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "diary_entries")
data class DiaryEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: String = "", // Added default value to fix compilation errors
    val title: String,
    val content: String,
    val timestamp: Long,
    val mood: String? = null
)
