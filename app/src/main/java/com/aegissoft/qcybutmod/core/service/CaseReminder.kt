package com.aegissoft.qcybutmod.core.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.aegissoft.qcybutmod.R
import com.aegissoft.qcybutmod.core.utils.AegisLogger
import com.aegissoft.qcybutmod.ui.MainActivity

/** "Charge your case" notification and its on/off setting. */
class CaseReminder(private val context: Context) {

    private val prefs = context.getSharedPreferences("qcy_case_battery", Context.MODE_PRIVATE)
    private val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    var isEnabled: Boolean
        get() = prefs.getBoolean(KEY_ENABLED, true)
        set(value) {
            prefs.edit().putBoolean(KEY_ENABLED, value).apply()
            if (!value) cancel()
        }

    /** Returns false when Android is blocking the app's notifications, so the caller can retry later. */
    fun show(level: Int): Boolean {
        if (!manager.areNotificationsEnabled()) return false
        return try {
            createChannel()
            manager.notify(NOTIFICATION_ID, build(level))
            true
        } catch (e: Exception) {
            AegisLogger.w(TAG, "Case reminder failed: ${e.message}")
            false
        }
    }

    fun cancel() = manager.cancel(NOTIFICATION_ID)

    private fun build(level: Int) = NotificationCompat.Builder(context, CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_anc_tile)
        .setContentTitle("Charge your earbuds case")
        .setContentText("About $level% left (estimate). Plug it in soon.")
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setAutoCancel(true)
        .setContentIntent(
            PendingIntent.getActivity(
                context,
                NOTIFICATION_ID,
                Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        )
        .build()

    private fun createChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, "Case battery reminder", NotificationManager.IMPORTANCE_HIGH)
        )
    }

    private companion object {
        const val TAG = "CaseReminder"
        const val CHANNEL_ID = "case_battery_reminder"
        const val NOTIFICATION_ID = 1002
        const val KEY_ENABLED = "reminder_enabled"
    }
}
