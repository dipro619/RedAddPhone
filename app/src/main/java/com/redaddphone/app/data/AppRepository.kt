package com.redaddphone.app.data

import android.content.Context
import com.redaddphone.app.util.EcoChallenge
import com.redaddphone.app.util.UsageStatsHelper
import com.redaddphone.app.util.UsageSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.time.LocalDate

/** Single source of truth used by every ViewModel and service. */
class AppRepository(context: Context) {
    private val ctx = context.applicationContext
    val db = AppDatabase.get(ctx)
    val usage = UsageStatsHelper(ctx)
    val prefs = Prefs(ctx)

    private val stats = db.dailyStatsDao()
    private val limits = db.appLimitDao()
    private val eco = db.ecoLogDao()
    private val sessions = db.focusSessionDao()

    fun today(): String = LocalDate.now().toString()

    /** Emits the current date and again whenever midnight passes. */
    private val dateFlow: Flow<String> = flow {
        while (true) { emit(today()); delay(30_000) }
    }.distinctUntilChanged()

    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeToday(): Flow<DailyStats> =
        dateFlow.flatMapLatest { d -> stats.observe(d).map { it ?: DailyStats(d) } }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeEcoToday(): Flow<List<EcoLog>> = dateFlow.flatMapLatest { eco.observeForDate(it) }

    fun observeRecent(n: Int) = stats.observeRecent(n)
    fun observeLimits() = limits.observeAll()
    fun observeLifetimeEco() = eco.observeLifetimePoints()

    suspend fun ensureToday() = stats.ensureRow(DailyStats(today()))

    /** Reads UsageStatsManager, caches the totals in Room and returns the per-app list. */
    suspend fun refreshUsage(): UsageSummary = withContext(Dispatchers.IO) {
        val s = usage.getTodaySummary()
        ensureToday()
        stats.setScreen(today(), s.totalMs, s.unlocks)
        s
    }

    // ---- steps ----
    /** Converts the cumulative sensor value into today's step count (handles midnight + reboot). */
    fun computeSteps(raw: Long): Int {
        val today = today()
        if (prefs.stepDay != today) {
            prefs.stepDay = today
            prefs.stepBaseline = raw
            prefs.stepLastRaw = raw
            prefs.stepDaySteps = 0
            return 0
        }
        if (raw < prefs.stepLastRaw) { // device rebooted, counter restarted from 0
            prefs.stepBaseline = -prefs.stepDaySteps.toLong()
        }
        prefs.stepLastRaw = raw
        val steps = (raw - prefs.stepBaseline).toInt().coerceAtLeast(0)
        prefs.stepDaySteps = steps
        return steps
    }

    suspend fun saveSteps(steps: Int) {
        ensureToday()
        stats.setSteps(today(), steps)
    }

    // ---- eco ----
    suspend fun setChallengeDone(c: EcoChallenge, done: Boolean) {
        val d = today()
        ensureToday()
        if (done) eco.insert(EcoLog(d, c.id, c.points)) else eco.remove(d, c.id)
        stats.setEcoPoints(d, eco.sumForDate(d))
    }

    suspend fun addCycling(km: Float) {
        ensureToday()
        stats.addCyclingKm(today(), km)
    }

    // ---- focus ----
    suspend fun logFocusSession(startedAt: Long, minutes: Int) {
        sessions.insert(FocusSession(startedAt = startedAt, minutes = minutes, completed = true))
        ensureToday()
        stats.addFocusMinutes(today(), minutes)
    }

    // ---- limits ----
    suspend fun saveLimit(limit: AppLimit) = limits.upsert(limit)
    suspend fun deleteLimit(limit: AppLimit) = limits.delete(limit)
}
