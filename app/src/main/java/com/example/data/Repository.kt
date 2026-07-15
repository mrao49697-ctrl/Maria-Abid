package com.example.data

import kotlinx.coroutines.flow.Flow

class CRMRepository(private val leadDao: LeadDao, private val dailyLogDao: DailyLogDao) {
    val allLeads: Flow<List<Lead>> = leadDao.getAllLeads()
    val allLogs: Flow<List<DailyLog>> = dailyLogDao.getAllLogs()

    suspend fun getLeadById(id: Int): Lead? = leadDao.getLeadById(id)

    suspend fun insertLead(lead: Lead) {
        leadDao.insertLead(lead)
    }

    suspend fun updateLead(lead: Lead) {
        leadDao.updateLead(lead)
    }

    suspend fun deleteLead(lead: Lead) {
        leadDao.deleteLead(lead)
    }

    fun getLeadCountByStatus(status: String): Flow<Int> = leadDao.getLeadCountByStatus(status)

    suspend fun getLogByDate(date: String): DailyLog? = dailyLogDao.getLogByDate(date)

    suspend fun insertLog(log: DailyLog) {
        dailyLogDao.insertLog(log)
    }

    val totalTimeSpent: Flow<Float?> = dailyLogDao.getTotalTimeSpent()
    val totalInterviews: Flow<Int?> = dailyLogDao.getTotalInterviews()
    val totalTrainings: Flow<Int?> = dailyLogDao.getTotalTrainings()
    val totalClosings: Flow<Int?> = dailyLogDao.getTotalClosings()
    val totalCalls: Flow<Int?> = dailyLogDao.getTotalCalls()
}
