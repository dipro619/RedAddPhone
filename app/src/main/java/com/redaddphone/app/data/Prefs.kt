package com.redaddphone.app.data

import android.content.Context
import kotlin.properties.ReadWriteProperty
import kotlin.reflect.KProperty

/** Small SharedPreferences wrapper for settings and the step-counter baseline. */
class Prefs(context: Context) {
    private val sp = context.applicationContext.getSharedPreferences("redaddphone", Context.MODE_PRIVATE)

    private fun int(key: String, def: Int): ReadWriteProperty<Any?, Int> = object : ReadWriteProperty<Any?, Int> {
        override fun getValue(thisRef: Any?, property: KProperty<*>) = sp.getInt(key, def)
        override fun setValue(thisRef: Any?, property: KProperty<*>, value: Int) { sp.edit().putInt(key, value).apply() }
    }
    private fun long(key: String, def: Long): ReadWriteProperty<Any?, Long> = object : ReadWriteProperty<Any?, Long> {
        override fun getValue(thisRef: Any?, property: KProperty<*>) = sp.getLong(key, def)
        override fun setValue(thisRef: Any?, property: KProperty<*>, value: Long) { sp.edit().putLong(key, value).apply() }
    }
    private fun bool(key: String, def: Boolean): ReadWriteProperty<Any?, Boolean> = object : ReadWriteProperty<Any?, Boolean> {
        override fun getValue(thisRef: Any?, property: KProperty<*>) = sp.getBoolean(key, def)
        override fun setValue(thisRef: Any?, property: KProperty<*>, value: Boolean) { sp.edit().putBoolean(key, value).apply() }
    }
    private fun str(key: String, def: String): ReadWriteProperty<Any?, String> = object : ReadWriteProperty<Any?, String> {
        override fun getValue(thisRef: Any?, property: KProperty<*>) = sp.getString(key, def) ?: def
        override fun setValue(thisRef: Any?, property: KProperty<*>, value: String) { sp.edit().putString(key, value).apply() }
    }

    var stepGoal by int("step_goal", 8000)
    var pomodoroWorkMin by int("pomo_work", 25)
    var pomodoroBreakMin by int("pomo_break", 5)
    var focusDnd by bool("focus_dnd", false)
    var eyeReminder by bool("eye_reminder", false)
    var hydrationReminder by bool("hydration_reminder", false)
    var stepTracking by bool("step_tracking", false)

    // Step counter bookkeeping (TYPE_STEP_COUNTER is cumulative since boot)
    var stepDay by str("step_day", "")
    var stepBaseline by long("step_baseline", 0L)
    var stepLastRaw by long("step_last_raw", 0L)
    var stepDaySteps by int("step_day_steps", 0)
}
