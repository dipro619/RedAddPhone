package com.redaddphone.app.ui.fitness

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.redaddphone.app.RedAddApp
import com.redaddphone.app.data.DailyStats
import com.redaddphone.app.service.StepCounterService
import com.redaddphone.app.util.EcoChallenge
import com.redaddphone.app.worker.ReminderScheduler
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FitnessViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as RedAddApp).repository
    private val prefs = repo.prefs

    val stats = repo.observeToday()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DailyStats(repo.today()))

    val doneToday = repo.observeEcoToday().map { logs -> logs.map { it.challengeId }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    val lifetimeEco = repo.observeLifetimeEco()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    var stepGoal by mutableIntStateOf(prefs.stepGoal)
        private set
    var stepTracking by mutableStateOf(prefs.stepTracking)
        private set
    var eyeReminder by mutableStateOf(prefs.eyeReminder)
        private set
    var hydration by mutableStateOf(prefs.hydrationReminder)
        private set

    fun changeGoal(delta: Int) { stepGoal = (stepGoal + delta).coerceIn(2_000, 30_000); prefs.stepGoal = stepGoal }

    fun updateStepTracking(on: Boolean) {
        stepTracking = on
        prefs.stepTracking = on
        if (on) StepCounterService.start(getApplication<Application>()) else StepCounterService.stop(getApplication<Application>())
    }

    fun setEye(on: Boolean) { eyeReminder = on; prefs.eyeReminder = on; ReminderScheduler.sync(getApplication<Application>()) }
    fun updateHydration(on: Boolean) { hydration = on; prefs.hydrationReminder = on; ReminderScheduler.sync(getApplication<Application>()) }

    fun toggleChallenge(c: EcoChallenge, done: Boolean) { viewModelScope.launch { repo.setChallengeDone(c, done) } }
    fun addCycling(km: Float) { viewModelScope.launch { repo.addCycling(km) } }
}
