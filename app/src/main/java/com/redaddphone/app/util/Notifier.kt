package com.redaddphone.app.util

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.redaddphone.app.MainActivity
import com.redaddphone.app.R

object Notifier {
    const val CH_STEPS = "steps"
    const val CH_FOCUS = "focus"
    const val CH_REMINDERS = "reminders"

    const val ID_STEPS = 1001
    const val ID_FOCUS = 1002
    const val ID_EYE = 2001
    const val ID_WATER = 2002
    const val ID_FOCUS_DONE = 2003

    fun createChannels(ctx: Context) {
        val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannels(
            listOf(
                NotificationChannel(CH_STEPS, "Step tracking", NotificationManager.IMPORTANCE_LOW),
                NotificationChannel(CH_FOCUS, "Focus timer", NotificationManager.IMPORTANCE_LOW),
                NotificationChannel(CH_REMINDERS, "Health reminders", NotificationManager.IMPORTANCE_DEFAULT)
            )
        )
    }

    fun build(ctx: Context, channel: String, title: String, text: String, ongoing: Boolean = false): Notification {
        val open = PendingIntent.getActivity(
            ctx, 0, Intent(ctx, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        return NotificationCompat.Builder(ctx, channel)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(text)
            .setContentIntent(open)
            .setOngoing(ongoing)
            .setOnlyAlertOnce(true)
            .setAutoCancel(!ongoing)
            .build()
    }

    @SuppressLint("MissingPermission")
    fun post(ctx: Context, id: Int, n: Notification) {
        try { NotificationManagerCompat.from(ctx).notify(id, n) } catch (_: SecurityException) { }
    }
}
