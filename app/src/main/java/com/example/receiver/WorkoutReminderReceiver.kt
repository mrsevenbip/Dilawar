package com.example.receiver

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch

class WorkoutReminderReceiver : BroadcastReceiver() {

    @OptIn(DelicateCoroutinesApi::class)
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        Log.d("WorkoutReminderReceiver", "onReceive triggered with action: $action")

        if (action == Intent.ACTION_BOOT_COMPLETED) {
            val pendingResult = goAsync()
            GlobalScope.launch(Dispatchers.IO) {
                try {
                    val db = com.example.data.AppDatabase.getDatabase(context)
                    val profile = db.progressDao().getProfileSync()
                    if (profile != null && profile.reminderEnabled) {
                        ReminderManager.setDailyAlarm(context, profile.reminderHour, profile.reminderMinute)
                        Log.d("WorkoutReminderReceiver", "Rescheduled alarm from post-boot state.")
                    }
                } catch (e: Exception) {
                    Log.e("WorkoutReminderReceiver", "Error restoring alarm on boot", e)
                } finally {
                    pendingResult.finish()
                }
            }
        } else {
            // Standard scheduled alarm fired -> Show user notification
            showReminderNotification(context)
        }
    }

    private fun showReminderNotification(context: Context) {
        val channelId = "fithome_daily_reminder_channel"
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Daily Workout Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifies you when it is time for your home workout"
                enableLights(true)
                lightColor = android.graphics.Color.BLUE
                enableVibration(true)
            }
            notificationManager.createNotificationChannel(channel)
        }

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            202,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("Workout Time, Dilawar! 💪")
            .setContentText("Complete your daily workout plan to hit your core fitness objective today!")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(777, notification)
        Log.d("WorkoutReminderReceiver", "Notification posted successfully.")
    }
}
