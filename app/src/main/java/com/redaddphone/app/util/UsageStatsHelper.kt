package com.redaddphone.app.util

import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Process
import android.provider.Settings
import java.time.LocalDate
import java.time.ZoneId
import java.util.concurrent.ConcurrentHashMap

data class AppUsage(val packageName: String, val label: String, val usageMs: Long)
data class InstalledApp(val packageName: String, val label: String)
data class UsageSummary(val apps: List<AppUsage>, val totalMs: Long, val unlocks: Int)

/**
 * Wraps UsageStatsManager. Foreground time is rebuilt from raw ACTIVITY_RESUMED / ACTIVITY_PAUSED
 * events (more accurate than the bucketed aggregate API), restricted to "today" in local time.
 */
class UsageStatsHelper(context: Context) {
    private val ctx = context.applicationContext
    private val usm = ctx.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
    private val pm: PackageManager = ctx.packageManager
    private val labelCache = ConcurrentHashMap<String, String>()

    private val homePackage: String? by lazy {
        pm.resolveActivity(
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME),
            PackageManager.MATCH_DEFAULT_ONLY
        )?.activityInfo?.packageName
    }

    /** True once the user enabled Settings > Special access > Usage access for this app. */
    fun hasPermission(): Boolean {
        val ops = ctx.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = ops.unsafeCheckOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), ctx.packageName
        )
        return mode == AppOpsManager.MODE_ALLOWED
    }

    fun settingsIntent(): Intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)

    fun startOfToday(): Long =
        LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

    private class Scan(val perPackage: Map<String, Long>, val unlocks: Int)

    private fun scan(start: Long, end: Long): Scan {
        val events = usm.queryEvents(start, end)
        val ev = UsageEvents.Event()
        val open = HashMap<String, Long>()      // "pkg/class" -> resume time
        val totals = HashMap<String, Long>()    // pkg -> foreground ms
        var keyguardHidden = 0
        var screenOn = 0

        fun close(key: String, at: Long) {
            val since = open.remove(key) ?: return
            val pkg = key.substringBefore('/')
            totals[pkg] = (totals[pkg] ?: 0L) + (at - since).coerceAtLeast(0L)
        }

        while (events.hasNextEvent()) {
            events.getNextEvent(ev)
            val pkg = ev.packageName ?: continue
            val key = pkg + "/" + (ev.className ?: "")
            when (ev.eventType) {
                UsageEvents.Event.ACTIVITY_RESUMED -> open[key] = ev.timeStamp
                UsageEvents.Event.ACTIVITY_PAUSED -> {
                    // paused without a resume in range => it was already open at the window start
                    if (!open.containsKey(key)) open[key] = start
                    close(key, ev.timeStamp)
                }
                UsageEvents.Event.SCREEN_NON_INTERACTIVE,
                UsageEvents.Event.DEVICE_SHUTDOWN ->
                    open.keys.toList().forEach { close(it, ev.timeStamp) }
                UsageEvents.Event.KEYGUARD_HIDDEN -> keyguardHidden++
                UsageEvents.Event.SCREEN_INTERACTIVE -> screenOn++
            }
        }
        open.keys.toList().forEach { close(it, end) } // still in the foreground right now
        return Scan(totals, if (keyguardHidden > 0) keyguardHidden else screenOn)
    }

    private fun isTracked(pkg: String) =
        pkg != ctx.packageName && pkg != homePackage && pm.getLaunchIntentForPackage(pkg) != null

    fun getTodaySummary(): UsageSummary {
        val s = scan(startOfToday(), System.currentTimeMillis())
        val apps = s.perPackage
            .filter { it.value >= 1_000L && isTracked(it.key) }
            .map { AppUsage(it.key, labelOf(it.key), it.value) }
            .sortedByDescending { it.usageMs }
        return UsageSummary(apps, apps.sumOf { it.usageMs }, s.unlocks)
    }

    /** Foreground milliseconds today for one package (used by the limit enforcer). */
    fun getUsageMs(pkg: String): Long =
        scan(startOfToday(), System.currentTimeMillis()).perPackage[pkg] ?: 0L

    fun labelOf(pkg: String): String = labelCache.getOrPut(pkg) {
        try {
            pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString()
        } catch (e: Exception) {
            pkg
        }
    }

    fun launchableApps(): List<InstalledApp> {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return pm.queryIntentActivities(intent, 0)
            .map { it.activityInfo.packageName }
            .distinct()
            .filter { it != ctx.packageName }
            .map { InstalledApp(it, labelOf(it)) }
            .sortedBy { it.label.lowercase() }
    }
}
