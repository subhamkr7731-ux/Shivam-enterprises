package com.example.reminder

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

class ReminderBroadcastReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val reminderId = intent.getIntExtra(ReminderScheduler.EXTRA_REMINDER_ID, 1)
        val title = intent.getStringExtra(ReminderScheduler.EXTRA_TITLE)
            ?: "Solar Panel Safai Reminder"
        val message = intent.getStringExtra(ReminderScheduler.EXTRA_MESSAGE)
            ?: "Time to clean your solar panels! Book with Shivam Enterprises (8092060777)."
        val intervalDays = intent.getIntExtra(ReminderScheduler.EXTRA_INTERVAL_DAYS, 0)

        ReminderScheduler.ensureChannel(context)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            reminderId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, ReminderScheduler.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .build()

        val canNotify = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }

        if (canNotify) {
            runCatching {
                NotificationManagerCompat.from(context).notify(reminderId, notification)
            }
        }

        if (intervalDays > 0) {
            val nextTrigger = System.currentTimeMillis() + intervalDays * 24L * 60L * 60L * 1000L
            ReminderScheduler.scheduleInternal(
                context = context,
                reminderId = reminderId,
                title = title,
                message = message,
                intervalDays = intervalDays,
                triggerAtMillis = nextTrigger
            )
        }
    }
}
