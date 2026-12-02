package com.redaddphone.app.worker

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.redaddphone.app.data.Prefs
import com.redaddphone.app.util.Notifier
import java.time.LocalTime
import java.util.concurrent.TimeUnit

class ReminderWorker(ctx: Context, params: WorkerParameters) : Worker(ctx, params) {
    override fun doWork(): Result {
        val hour = LocalTime.now().hour
        if (hour < 8 || hour >= 22) return Result.success() // quiet hours
        when (inputData.getString("type")) {
            ReminderScheduler.EYE -> Notifier.post(
                applicationContext, Notifier.ID_EYE,
                Notifier.build(applicationContext, Notifier.CH_REMINDERS, "20-20-20 eye break 👀",
                    "Look at something 20 feet (6 m) away for 20 seconds.")
            )
            ReminderScheduler.WATER -> Notifier.post(
                applicationContext, Notifier.ID_WATER,
                Notifier.build(applicationContext, Notifier.CH_REMINDERS, "Hydration time 💧",
                    "Put the phone down and drink a glass of water.")
            )
        }
        return Result.success()
    }
}

object ReminderScheduler {
    const val EYE = "eye_reminder"
    const val WATER = "hydration_reminder"

    /** Enqueues or cancels the periodic reminders to match the saved settings. */
    fun sync(ctx: Context) {
        val p = Prefs(ctx)
        val wm = WorkManager.getInstance(ctx)
        schedule(wm, EYE, p.eyeReminder, 20, TimeUnit.MINUTES)
        schedule(wm, WATER, p.hydrationReminder, 2, TimeUnit.HOURS)
    }

    private fun schedule(wm: WorkManager, name: String, on: Boolean, interval: Long, unit: TimeUnit) {
        if (!on) {
            wm.cancelUniqueWork(name)
            return
        }
        val req = PeriodicWorkRequestBuilder<ReminderWorker>(interval, unit)
            .setInputData(workDataOf("type" to name))
            .build()
        wm.enqueueUniquePeriodicWork(name, ExistingPeriodicWorkPolicy.KEEP, req)
    }
}
