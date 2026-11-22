package com.example.healthtrack.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "exercises")
data class Exercise(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val exerciseType: String,
    val durationMinutes: Int,
    val caloriesBurned: Int? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val notes: String? = null
)
