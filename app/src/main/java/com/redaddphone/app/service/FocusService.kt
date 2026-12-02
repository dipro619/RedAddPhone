package com.redaddphone.app.service

import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.IBinder
import android.os.SystemClock
import androidx.core.content.ContextCompat
import com.redaddphone.app.RedAddApp
import com.redaddphone.app.util.Notifier
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

/** One Pomodoro cycle (focus -> break) running as a foreground service, with optional DND. */
class FocusService : Service() {

    data class FocusState(
        val running: Boolean = false,
        val onBreak: Boolean = false,
        val remainingSec: Int = 0,
        val totalSec: Int = 0
    )

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var job: Job? = null
    private var previousFilter: Int? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(
            Notifier.ID_FOCUS,
            Notifier.build(this, Notifier.CH_FOCUS, "Focus mode", "Starting…", true)
        )
        val work = intent?.getIntExtra(EXTRA_WORK, 25) ?: 25
        val brk = intent?.getIntExtra(EXTRA_BREAK, 5) ?: 5
        val dnd = intent?.getBooleanExtra(EXTRA_DND, false) ?: false
        job?.cancel()
        job = scope.launch { runCycle(work, brk, dnd) }
        return START_NOT_STICKY
    }

    private suspend fun runCycle(workMin: Int, breakMin: Int, dnd: Boolean) {
        val repo = (application as RedAddApp).repository
        val startedAt = System.currentTimeMillis()
        if (dnd) setDnd(true)
        countdown(workMin * 60, onBreak = false)
        repo.logFocusSession(startedAt, workMin)
        setDnd(false)
        Notifier.post(
            this, Notifier.ID_FOCUS_DONE,
            Notifier.build(this, Notifier.CH_REMINDERS, "Focus session complete 🌱", "Great work! Take a $breakMin minute break.")
        )
        countdown(breakMin * 60, onBreak = true)
        Notifier.post(
            this, Notifier.ID_FOCUS_DONE,
            Notifier.build(this, Notifier.CH_REMINDERS, "Break over", "Ready for another focus round?")
        )
        stopSelf()
    }

    private suspend fun countdown(seconds: Int, onBreak: Boolean) {
        val end = SystemClock.elapsedRealtime() + seconds * 1000L
        var lastNotifiedLeft = -1
        while (true) {
            val left = ((end - SystemClock.elapsedRealtime() + 999) / 1000).toInt()
            if (left <= 0) break
            FocusService.state.value = FocusState(true, onBreak, left, seconds)
            if (left % 15 == 0 && left != lastNotifiedLeft) {
                lastNotifiedLeft = left
                Notifier.post(
                    this, Notifier.ID_FOCUS,
                    Notifier.build(
                        this, Notifier.CH_FOCUS,
                        if (onBreak) "Break time" else "Focus mode",
                        "%02d:%02d remaining".format(left / 60, left % 60), true
                    )
                )
            }
            delay(500)
        }
    }

    private fun setDnd(on: Boolean) {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (!nm.isNotificationPolicyAccessGranted) return
        if (on) {
            if (previousFilter == null) previousFilter = nm.currentInterruptionFilter
            nm.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_PRIORITY)
        } else {
            previousFilter?.let {
                nm.setInterruptionFilter(
                    if (it == NotificationManager.INTERRUPTION_FILTER_UNKNOWN) NotificationManager.INTERRUPTION_FILTER_ALL else it
                )
            }
            previousFilter = null
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        setDnd(false)
        scope.cancel()
        state.value = FocusState()
        super.onDestroy()
    }

    companion object {
        val state = MutableStateFlow(FocusState())
        private const val EXTRA_WORK = "work"
        private const val EXTRA_BREAK = "break"
        private const val EXTRA_DND = "dnd"

        fun start(ctx: Context, workMin: Int, breakMin: Int, dnd: Boolean) {
            val i = Intent(ctx, FocusService::class.java)
                .putExtra(EXTRA_WORK, workMin).putExtra(EXTRA_BREAK, breakMin).putExtra(EXTRA_DND, dnd)
            ContextCompat.startForegroundService(ctx, i)
        }

        fun stop(ctx: Context) {
            ctx.stopService(Intent(ctx, FocusService::class.java))
        }
    }
}
