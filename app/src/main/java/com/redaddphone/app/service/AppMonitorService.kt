package com.redaddphone.app.service

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import android.view.inputmethod.InputMethodManager
import com.redaddphone.app.RedAddApp
import com.redaddphone.app.data.AppLimit
import com.redaddphone.app.ui.block.BlockActivity
import com.redaddphone.app.ui.block.MindfulPauseActivity
import com.redaddphone.app.util.UsageStatsHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

/**
 * Detects the foreground app (window-state events only; no screen content is read) and
 *  - shows [MindfulPauseActivity] before apps flagged for a mindful pause
 *  - shows [BlockActivity] once an app's daily limit is used up
 * Activities are started from the background, which Android 10+ allows because the user
 * granted "Display over other apps" (SYSTEM_ALERT_WINDOW).
 */
class AppMonitorService : AccessibilityService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    @Volatile private var limits: Map<String, AppLimit> = emptyMap()
    @Volatile private var currentPkg: String? = null
    private var lastLaunchAt = 0L
    private var ignored: Set<String> = setOf("com.android.systemui")
    private lateinit var usage: UsageStatsHelper

    override fun onServiceConnected() {
        super.onServiceConnected()
        usage = UsageStatsHelper(this)
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        ignored = ignored + imm.enabledInputMethodList.map { it.packageName }

        val repo = (application as RedAddApp).repository
        scope.launch { repo.observeLimits().collect { list -> limits = list.associateBy { it.packageName } } }
        // Catches the moment a limit runs out while the app is already open
        scope.launch {
            while (isActive) {
                delay(10_000)
                currentPkg?.let { evaluate(it, fromTimer = true) }
            }
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val ev = event ?: return
        if (ev.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = ev.packageName?.toString() ?: return
        if (pkg == packageName || pkg in ignored) return
        currentPkg = pkg
        if (limits.containsKey(pkg)) scope.launch { evaluate(pkg, fromTimer = false) }
    }

    private suspend fun evaluate(pkg: String, fromTimer: Boolean) {
        val limit = limits[pkg] ?: return
        if (limit.dailyLimitMin > 0) {
            val used = withContext(Dispatchers.IO) { usage.getUsageMs(pkg) }
            if (used >= limit.dailyLimitMin * 60_000L) {
                show(BlockActivity::class.java, limit)
                return
            }
        }
        if (!fromTimer && limit.mindfulPause && (passUntil[pkg] ?: 0L) < System.currentTimeMillis()) {
            show(MindfulPauseActivity::class.java, limit)
        }
    }

    private suspend fun show(cls: Class<*>, limit: AppLimit) {
        val now = SystemClock.elapsedRealtime()
        if (now - lastLaunchAt < 1_500) return
        lastLaunchAt = now
        withContext(Dispatchers.Main) {
            startActivity(
                Intent(this@AppMonitorService, cls)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    .putExtra(EXTRA_PKG, limit.packageName)
                    .putExtra(EXTRA_LABEL, limit.label)
                    .putExtra(EXTRA_LIMIT_MIN, limit.dailyLimitMin)
            )
        }
    }

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        const val EXTRA_PKG = "pkg"
        const val EXTRA_LABEL = "label"
        const val EXTRA_LIMIT_MIN = "limit_min"
        private val passUntil = ConcurrentHashMap<String, Long>()

        /** Called after the user finishes the breathing exercise: skip the pause for a few minutes. */
        fun allowPause(pkg: String, minutes: Int = 5) {
            passUntil[pkg] = System.currentTimeMillis() + minutes * 60_000L
        }
    }
}
