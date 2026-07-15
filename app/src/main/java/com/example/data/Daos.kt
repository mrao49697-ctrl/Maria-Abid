package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface LeadDao {
    @Query("SELECT * FROM leads ORDER BY lastUpdated DESC")
    fun getAllLeads(): Flow<List<Lead>>

    @Query("SELECT * FROM leads WHERE id = :id")
    suspend fun getLeadById(id: Int): Lead?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLead(lead: Lead)

    @Update
    suspend fun updateLead(lead: Lead)

    @Delete
    suspend fun deleteLead(lead: Lead)

    @Query("SELECT COUNT(*) FROM leads WHERE status = :status")
    fun getLeadCountByStatus(status: String): Flow<Int>
}

@Dao
interface DailyLogDao {
    @Query("SELECT * FROM daily_logs ORDER BY date DESC")
    fun getAllLogs(): Flow<List<DailyLog>>

    @Query("SELECT * FROM daily_logs WHERE date = :date")
    suspend fun getLogByDate(date: String): DailyLog?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: DailyLog)

    @Query("SELECT SUM(timeSpent) FROM daily_logs")
    fun getTotalTimeSpent(): Flow<Float?>

    @Query("SELECT SUM(interviewsCount) FROM daily_logs")
    fun getTotalInterviews(): Flow<Int?>

    @Query("SELECT SUM(trainingsCount) FROM daily_logs")
    fun getTotalTrainings(): Flow<Int?>

    @Query("SELECT SUM(closingsCount) FROM daily_logs")
    fun getTotalClosings(): Flow<Int?>

    @Query("SELECT SUM(callsCount) FROM daily_logs")
    fun getTotalCalls(): Flow<Int?>
}
