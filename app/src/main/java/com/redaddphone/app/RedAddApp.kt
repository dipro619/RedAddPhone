package com.redaddphone.app

import android.app.Application
import com.redaddphone.app.data.AppRepository
import com.redaddphone.app.util.Notifier
import com.redaddphone.app.worker.ReminderScheduler

class RedAddApp : Application() {
    val repository: AppRepository by lazy { AppRepository(this) }

    override fun onCreate() {
        super.onCreate()
        Notifier.createChannels(this)
        ReminderScheduler.sync(this)
    }
}
