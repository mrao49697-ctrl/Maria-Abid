package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.CRMRepository
import com.example.data.DailyLog
import com.example.data.Lead
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class CRMViewModel(private val repository: CRMRepository) : ViewModel() {

    private val _currentLanguage = MutableStateFlow(Language.ENGLISH)
    val currentLanguage: StateFlow<Language> = _currentLanguage.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedDate = MutableStateFlow(getTodayDateString())
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    private val _currentDateLog = MutableStateFlow<DailyLog?>(null)
    val currentDateLog: StateFlow<DailyLog?> = _currentDateLog.asStateFlow()

    // Observe all leads
    val leads: StateFlow<List<Lead>> = repository.allLeads
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered leads based on search query
    val filteredLeads: StateFlow<List<Lead>> = combine(leads, searchQuery) { list, query ->
        if (query.isEmpty()) {
            list
        } else {
            list.filter {
                it.name.contains(query, ignoreCase = true) ||
                        it.phoneNumber.contains(query)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Observe all logs
    val logs: StateFlow<List<DailyLog>> = repository.allLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // All-time totals for the dashboard
    val totalTimeSpent: StateFlow<Float> = repository.totalTimeSpent
        .map { it ?: 0f }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0f)

    val totalInterviews: StateFlow<Int> = repository.totalInterviews
        .map { it ?: 0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val totalTrainings: StateFlow<Int> = repository.totalTrainings
        .map { it ?: 0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val totalClosings: StateFlow<Int> = repository.totalClosings
        .map { it ?: 0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val totalCalls: StateFlow<Int> = repository.totalCalls
        .map { it ?: 0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    init {
        // Load log for today by default
        loadLogForDate(getTodayDateString())
    }

    fun toggleLanguage() {
        _currentLanguage.value = if (_currentLanguage.value == Language.ENGLISH) {
            Language.URDU
        } else {
            Language.ENGLISH
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedDate(date: String) {
        _selectedDate.value = date
        loadLogForDate(date)
    }

    fun loadLogForDate(date: String) {
        viewModelScope.launch {
            val log = repository.getLogByDate(date)
            _currentDateLog.value = log ?: DailyLog(date = date)
        }
    }

    fun saveLead(id: Int = 0, name: String, phoneNumber: String, status: String, notes: String) {
        viewModelScope.launch {
            val lead = Lead(
                id = id,
                name = name,
                phoneNumber = phoneNumber,
                status = status,
                notes = notes,
                lastUpdated = System.currentTimeMillis()
            )
            if (id == 0) {
                repository.insertLead(lead)
            } else {
                repository.updateLead(lead)
            }
        }
    }

    fun deleteLead(lead: Lead) {
        viewModelScope.launch {
            repository.deleteLead(lead)
        }
    }

    fun saveDailyLog(timeSpent: Float, interviews: Int, trainings: Int, closings: Int, calls: Int) {
        viewModelScope.launch {
            val date = _selectedDate.value
            val log = DailyLog(
                date = date,
                timeSpent = timeSpent,
                interviewsCount = interviews,
                trainingsCount = trainings,
                closingsCount = closings,
                callsCount = calls
            )
            repository.insertLog(log)
            _currentDateLog.value = log
        }
    }

    fun getTodayDateString(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date())
    }
}

class CRMViewModelFactory(private val repository: CRMRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CRMViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CRMViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
