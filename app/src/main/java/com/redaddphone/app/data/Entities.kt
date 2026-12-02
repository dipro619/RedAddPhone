package com.redaddphone.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/** One row per calendar day (date = ISO yyyy-MM-dd). */
@Entity(tableName = "daily_stats")
data class DailyStats(
    @PrimaryKey val date: String,
    val steps: Int = 0,
    val screenTimeMs: Long = 0L,
    val unlockCount: Int = 0,
    val ecoPoints: Int = 0,
    val focusMinutes: Int = 0,
    val cyclingKm: Float = 0f
)

/** Per-app rule. dailyLimitMin == 0 means "no limit" (mindful pause only). */
@Entity(tableName = "app_limits")
data class AppLimit(
    @PrimaryKey val packageName: String,
    val label: String,
    val dailyLimitMin: Int = 0,
    val mindfulPause: Boolean = false
)

/** A completed green challenge on a given day. */
@Entity(tableName = "eco_log", primaryKeys = ["date", "challengeId"])
data class EcoLog(
    val date: String,
    val challengeId: String,
    val points: Int
)

@Entity(tableName = "focus_sessions")
data class FocusSession(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val startedAt: Long,
    val minutes: Int,
    val completed: Boolean
)
