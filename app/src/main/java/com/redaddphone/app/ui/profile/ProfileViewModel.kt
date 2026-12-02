package com.redaddphone.app.ui.profile

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.redaddphone.app.RedAddApp
import com.redaddphone.app.data.DailyStats
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn

class ProfileViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as RedAddApp).repository

    /** Up to a year of history, newest first. */
    val history = repo.observeRecent(365)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList<DailyStats>())

    val lifetimeEco = repo.observeLifetimeEco()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)
}
