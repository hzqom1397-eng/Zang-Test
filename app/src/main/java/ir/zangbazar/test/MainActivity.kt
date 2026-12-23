package ir.zangbazar.test

import android.app.Activity
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private val channelId = "zang_test_channel"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        createNotificationChannel()

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 50, 32, 32)
        }

        val title = TextView(this).apply {
            text = "آزمایش اعلان زنگ بازار"
            textSize = 23f
            setPadding(0, 0, 0, 35)
        }

        val immediate = Button(this).apply {
            text = "ارسال اعلان فوری"
            setOnClickListener {
                showNotification("این یک اعلان آزمایشی است")
            }
        }

        val scheduled = Button(this).apply {
            text = "اعلان یک دقیقه بعد"
            setOnClickListener {
                scheduleAlarm()
            }
        }

        layout.addView(title)
        layout.addView(immediate)
        layout.addView(scheduled)

        setContentView(layout)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "هشدارهای زنگ بازار",
                NotificationManager.IMPORTANCE_HIGH
            )
            channel.description = "اعلان‌های آزمایشی"
            channel.enableVibration(true)

            val manager = getSystemService(
                Context.NOTIFICATION_SERVICE
            ) as NotificationManager

            manager.createNotificationChannel(channel)
        }
    }

    private fun showNotification(message: String) {
        val builder = if (Build.VERSION.SDK_INT >= 26) {
            android.app.Notification.Builder(this, channelId)
        } else {
            @Suppress("DEPRECATION")
            android.app.Notification.Builder(this)
        }

        val notification = builder
            .setContentTitle("زنگ بازار")
            .setContentText(message)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setAutoCancel(true)
            .build()

        val manager = getSystemService(
            Context.NOTIFICATION_SERVICE
        ) as NotificationManager

        manager.notify(1001, notification)
    }

    private fun scheduleAlarm() {
        val intent = Intent(this, AlarmReceiver::class.java)

        val pendingIntent = PendingIntent.getBroadcast(
            this,
            2001,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                if (Build.VERSION.SDK_INT >= 23)
                    PendingIntent.FLAG_IMMUTABLE
                else 0
        )

        val alarmManager = getSystemService(
            Context.ALARM_SERVICE
        ) as AlarmManager

        val triggerTime = System.currentTimeMillis() + 60_000

        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerTime,
            pendingIntent
        )

        Toast.makeText(
            this,
            "اعلان برای یک دقیقه دیگر تنظیم شد",
            Toast.LENGTH_LONG
        ).show()
    }
}
