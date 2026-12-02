package com.redaddphone.app.ui.dashboard

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.redaddphone.app.RedAddApp
import com.redaddphone.app.data.DailyStats
import com.redaddphone.app.util.AppUsage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DashboardViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as RedAddApp).repository

    val stepGoal: Int get() = repo.prefs.stepGoal

    val stats: StateFlow<DailyStats> = repo.observeToday()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DailyStats(repo.today()))

    private val _topApps = MutableStateFlow<List<AppUsage>>(emptyList())
    val topApps: StateFlow<List<AppUsage>> = _topApps.asStateFlow()

    private val _hasUsageAccess = MutableStateFlow(repo.usage.hasPermission())
    val hasUsageAccess: StateFlow<Boolean> = _hasUsageAccess.asStateFlow()

    /** Pulls fresh numbers from UsageStatsManager and stores them in Room. */
    fun refresh() {
        viewModelScope.launch {
            val ok = repo.usage.hasPermission()
            _hasUsageAccess.value = ok
            if (ok) _topApps.value = repo.refreshUsage().apps
        }
    }

    fun usageSettingsIntent() = repo.usage.settingsIntent()
}
