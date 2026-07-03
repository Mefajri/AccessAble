package com.fajri.accesable.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val category: String, // "Obat", "Aktivitas", "Jadwal"
    val time: String, // e.g., "08:00"
    val isEnabled: Boolean = true,
    val timestamp: Long = System.currentTimeMillis()
)
