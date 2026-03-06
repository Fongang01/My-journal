package com.example.prime.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.*
import com.example.prime.data.DiaryDatabase
import com.example.prime.data.DiaryEntry
import kotlinx.coroutines.launch

class DiaryViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = DiaryDatabase.getDatabase(application).diaryDao()
    
    // Get current user ID from SharedPreferences
    private val sharedPref = application.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
    private val currentUserId: String
        get() = sharedPref.getString("user_email", "default_user") ?: "default_user"

    val allEntries: LiveData<List<DiaryEntry>> = dao.getAllEntries(currentUserId)

    fun insert(entry: DiaryEntry) = viewModelScope.launch {
        dao.insert(entry.copy(userId = currentUserId))
    }

    fun update(entry: DiaryEntry) = viewModelScope.launch {
        dao.update(entry.copy(userId = currentUserId))
    }

    fun delete(entry: DiaryEntry) = viewModelScope.launch {
        dao.delete(entry)
    }

    suspend fun getEntryById(id: Int): DiaryEntry? {
        return dao.getEntryById(id, currentUserId)
    }

    fun getEntriesForDate(timestamp: Long): LiveData<List<DiaryEntry>> {
        val startOfDay = timestamp - (timestamp % (24 * 60 * 60 * 1000))
        val endOfDay = startOfDay + (24 * 60 * 60 * 1000)
        return dao.getEntriesForDate(currentUserId, startOfDay, endOfDay)
    }
}
