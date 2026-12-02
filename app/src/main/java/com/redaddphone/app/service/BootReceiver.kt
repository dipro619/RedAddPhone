package com.redaddphone.app.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.redaddphone.app.worker.ReminderScheduler

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            ReminderScheduler.sync(context)
            StepCounterService.startIfEnabled(context)
        }
    }
}
