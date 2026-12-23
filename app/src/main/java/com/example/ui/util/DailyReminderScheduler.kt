package com.example.ui.util

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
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
import java.util.Calendar
import java.util.Locale

class DailyReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val phase = intent.getStringExtra(EXTRA_PHASE) ?: "PICK"
        val timeLabel = intent.getStringExtra(EXTRA_TIME_LABEL) ?: ""
        val isUrdu = intent.getBooleanExtra(EXTRA_IS_URDU, false)
        DailyReminderScheduler.showReminderNotification(context, phase, timeLabel, isUrdu)
    }

    companion object {
        const val EXTRA_PHASE = "extra_phase"
        const val EXTRA_TIME_LABEL = "extra_time_label"
        const val EXTRA_IS_URDU = "extra_is_urdu"
    }
}

object DailyReminderScheduler {
    private const val CHANNEL_ID = "saferide_daily_reminders"
    private const val PICK_REQUEST_CODE = 4101
    private const val DROP_REQUEST_CODE = 4102
    private const val PICK_NOTIF_ID = 5101
    private const val DROP_NOTIF_ID = 5102

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                CHANNEL_ID,
                "School Pick & Drop Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Daily reminders for drivers to wait at pick/drop times, count children, and send safety photos."
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun formatTime(hour24: Int, minute: Int): String {
        val amPm = if (hour24 >= 12) "PM" else "AM"
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        return String.format(Locale.US, "%d:%02d %s", hour12, minute, amPm)
    }

    fun scheduleDailyReminders(
        context: Context,
        enabled: Boolean,
        pickHour: Int,
        pickMinute: Int,
        dropHour: Int,
        dropMinute: Int,
        isUrdu: Boolean
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        cancelPending(context, alarmManager, PICK_REQUEST_CODE, "PICK")
        cancelPending(context, alarmManager, DROP_REQUEST_CODE, "DROP")

        if (!enabled) return

        ensureChannel(context)
        scheduleSingle(
            context = context,
            alarmManager = alarmManager,
            requestCode = PICK_REQUEST_CODE,
            phase = "PICK",
            hour = pickHour,
            minute = pickMinute,
            isUrdu = isUrdu
        )
        scheduleSingle(
            context = context,
            alarmManager = alarmManager,
            requestCode = DROP_REQUEST_CODE,
            phase = "DROP",
            hour = dropHour,
            minute = dropMinute,
            isUrdu = isUrdu
        )
    }

    private fun scheduleSingle(
        context: Context,
        alarmManager: AlarmManager,
        requestCode: Int,
        phase: String,
        hour: Int,
        minute: Int,
        isUrdu: Boolean
    ) {
        val timeLabel = formatTime(hour, minute)
        val intent = Intent(context, DailyReminderReceiver::class.java).apply {
            action = "com.example.ACTION_DAILY_REMINDER_$phase"
            putExtra(DailyReminderReceiver.EXTRA_PHASE, phase)
            putExtra(DailyReminderReceiver.EXTRA_TIME_LABEL, timeLabel)
            putExtra(DailyReminderReceiver.EXTRA_IS_URDU, isUrdu)
        }
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        val pendingIntent = PendingIntent.getBroadcast(context, requestCode, intent, flags)

        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            cal.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pendingIntent
        )
    }

    private fun cancelPending(
        context: Context,
        alarmManager: AlarmManager,
        requestCode: Int,
        phase: String
    ) {
        val intent = Intent(context, DailyReminderReceiver::class.java).apply {
            action = "com.example.ACTION_DAILY_REMINDER_$phase"
        }
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        val pendingIntent = PendingIntent.getBroadcast(context, requestCode, intent, flags)
        alarmManager.cancel(pendingIntent)
    }

    fun showReminderNotification(
        context: Context,
        phase: String,
        timeLabel: String,
        isUrdu: Boolean
    ) {
        ensureChannel(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPending = PendingIntent.getActivity(
            context,
            if (phase == "DROP") DROP_NOTIF_ID else PICK_NOTIF_ID,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = when {
            isUrdu && phase == "DROP" -> "ڈراپ ٹائم یاد دہانی ($timeLabel)"
            isUrdu -> "پک ٹائم یاد دہانی ($timeLabel)"
            phase == "DROP" -> "School Drop Time Reminder ($timeLabel)"
            else -> "School Pick Time Reminder ($timeLabel)"
        }
        val body = when {
            isUrdu -> "مقررہ وقت پر انتظار کریں، تمام بچوں کی گنتی کریں اور والدین کو سیفٹی تصویر بھیجیں۔"
            else -> "Wait at your selected stop, count every child carefully, and send a safety photo to parents in chat."
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentPending)
            .build()

        NotificationManagerCompat.from(context).notify(
            if (phase == "DROP") DROP_NOTIF_ID else PICK_NOTIF_ID,
            notification
        )
    }
}
