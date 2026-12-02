package com.redaddphone.app.ui.focus

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.redaddphone.app.RedAddApp
import com.redaddphone.app.data.AppLimit
import com.redaddphone.app.service.FocusService
import com.redaddphone.app.util.InstalledApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class FocusViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as RedAddApp).repository
    private val prefs = repo.prefs

    val limits = repo.observeLimits()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _usage = MutableStateFlow<Map<String, Long>>(emptyMap())
    val usage = _usage.asStateFlow()

    var workMin by mutableIntStateOf(prefs.pomodoroWorkMin)
        private set
    var breakMin by mutableIntStateOf(prefs.pomodoroBreakMin)
        private set
    var dnd by mutableStateOf(prefs.focusDnd)
        private set

    fun changeWork(delta: Int) { workMin = (workMin + delta).coerceIn(5, 90); prefs.pomodoroWorkMin = workMin }
    fun changeBreak(delta: Int) { breakMin = (breakMin + delta).coerceIn(1, 30); prefs.pomodoroBreakMin = breakMin }
    fun updateDnd(on: Boolean) { dnd = on; prefs.focusDnd = on }

    fun start() = FocusService.start(getApplication<Application>(), workMin, breakMin, dnd)
    fun stop() = FocusService.stop(getApplication<Application>())

    fun refreshUsage() {
        viewModelScope.launch {
            if (repo.usage.hasPermission()) {
                _usage.value = repo.refreshUsage().apps.associate { it.packageName to it.usageMs }
            }
        }
    }

    suspend fun installedApps(): List<InstalledApp> = withContext(Dispatchers.IO) {
        val have = limits.value.map { it.packageName }.toSet()
        repo.usage.launchableApps().filter { it.packageName !in have }
    }

    fun addApp(a: InstalledApp) {
        viewModelScope.launch { repo.saveLimit(AppLimit(a.packageName, a.label, dailyLimitMin = 30)) }
    }

    fun update(l: AppLimit) { viewModelScope.launch { repo.saveLimit(l) } }
    fun remove(l: AppLimit) { viewModelScope.launch { repo.deleteLimit(l) } }
}
