package com.example.prime.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.*
import com.example.prime.data.DiaryDatabase
import com.example.prime.data.DiaryEntry
import kotlinx.coroutines.launch
import java.util.*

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
        // Use a more robust way to get start and end of day in local timezone
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = timestamp
        
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        
        val startCal = Calendar.getInstance()
        startCal.set(year, month, day, 0, 0, 0)
        startCal.set(Calendar.MILLISECOND, 0)
        val startOfDay = startCal.timeInMillis
        
        val endCal = Calendar.getInstance()
        endCal.set(year, month, day, 23, 59, 59)
        endCal.set(Calendar.MILLISECOND, 999)
        val endOfDate = endCal.timeInMillis
        
        return dao.getEntriesForDate(currentUserId, startOfDay, endOfDate)
    }
}
