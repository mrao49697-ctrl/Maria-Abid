package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "leads")
data class Lead(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val phoneNumber: String,
    val status: String, // "Called", "No Response", "Training In-Progress", "Closed"
    val notes: String = "",
    val lastUpdated: Long = System.currentTimeMillis()
)

@Entity(tableName = "daily_logs")
data class DailyLog(
    @PrimaryKey val date: String, // "YYYY-MM-DD"
    val timeSpent: Float = 0f, // in hours
    val interviewsCount: Int = 0,
    val trainingsCount: Int = 0,
    val closingsCount: Int = 0,
    val callsCount: Int = 0
)
