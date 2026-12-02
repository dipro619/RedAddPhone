package com.redaddphone.app.service

import android.app.Service
import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.IBinder
import android.util.Log
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.redaddphone.app.RedAddApp
import com.redaddphone.app.data.AppRepository
import com.redaddphone.app.data.Prefs
import com.redaddphone.app.util.Notifier
import com.redaddphone.app.util.Permissions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/** Foreground (health) service that keeps a TYPE_STEP_COUNTER listener alive. */
class StepCounterService : Service(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private lateinit var repo: AppRepository
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var lastSaved = -1

    override fun onCreate() {
        super.onCreate()
        repo = (application as RedAddApp).repository
        Notifier.createChannels(this)
        startForeground(
            Notifier.ID_STEPS,
            Notifier.build(this, Notifier.CH_STEPS, "Step tracking active", "Counting your steps…", true)
        )
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val sensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
        if (sensor == null) {
            Toast.makeText(this, "This device has no step counter sensor", Toast.LENGTH_LONG).show()
            stopSelf()
        } else {
            sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_NORMAL)
        }
    }

    override fun onSensorChanged(event: SensorEvent) {
        val steps = repo.computeSteps(event.values[0].toLong())
        if (steps == lastSaved) return
        lastSaved = steps
        scope.launch { repo.saveSteps(steps) }
        if (steps % 25 == 0) {
            Notifier.post(
                this, Notifier.ID_STEPS,
                Notifier.build(this, Notifier.CH_STEPS, "%,d steps today".format(steps), "Keep moving — your tree is growing", true)
            )
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int) = START_STICKY
    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        sensorManager.unregisterListener(this)
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        fun start(ctx: Context) {
            try {
                ContextCompat.startForegroundService(ctx, Intent(ctx, StepCounterService::class.java))
            } catch (e: Exception) {
                Log.w("StepCounterService", "Could not start: ${e.message}")
            }
        }

        fun stop(ctx: Context) {
            ctx.stopService(Intent(ctx, StepCounterService::class.java))
        }

        fun startIfEnabled(ctx: Context) {
            if (Prefs(ctx).stepTracking && Permissions.activityRecognition(ctx)) start(ctx)
        }
    }
}
