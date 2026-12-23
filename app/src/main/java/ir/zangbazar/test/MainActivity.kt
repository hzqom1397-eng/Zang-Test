package ir.zangbazar.test

import android.Manifest
import android.app.*
import android.content.*
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.*
import android.graphics.Color

class MainActivity : Activity() {

    private val channelId = "zang_test_channel"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        createChannel()
        requestNotificationPermission()

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 48, 32, 32)
            setBackgroundColor(Color.WHITE)
        }

        val title = TextView(this).apply {
            text = "آزمایش اعلان زنگ بازار"
            textSize = 24f
            setTextColor(Color.BLACK)
            setPadding(0, 0, 0, 40)
        }

        val immediate = Button(this).apply {
            text = "ارسال اعلان فوری"
            setOnClickListener {
                showNotification("این یک اعلان فوری آزمایشی است")
            }
        }

        val delayed = Button(this).apply {
            text = "اعلان یک دقیقه بعد"
            setOnClickListener {
                scheduleAlarm()
            }
        }

        layout.addView(title)
        layout.addView(immediate)
        layout.addView(delayed)

        setContentView(layout)
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "هشدارهای زنگ بازار",
                NotificationManager.IMPORTANCE_HIGH
            )
            channel.enableVibration(true)

            val manager = getSystemService(
                NotificationManager::class.java
            )
            manager.createNotificationChannel(channel)
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(
                arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                100
            )
        }
    }

    private fun showNotification(message: String) {
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            requestNotificationPermission()
            return
        }

        val notification = Notification.Builder(this, channelId)
            .setContentTitle("زنگ بازار")
            .setContentText(message)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setAutoCancel(true)
            .build()

        val manager = getSystemService(
            NotificationManager::class.java
        )
        manager.notify(2001, notification)
    }

    private fun scheduleAlarm() {
        val alarmManager = getSystemService(ALARM_SERVICE) as AlarmManager

        if (Build.VERSION.SDK_INT >= 31 &&
            !alarmManager.canScheduleExactAlarms()
        ) {
            val intent = Intent(
                Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM
            )
            startActivity(intent)
            Toast.makeText(
                this,
                "اجازه زمان‌بندی هشدار را فعال کن و دوباره دکمه را بزن",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        val intent = Intent(this, AlarmReceiver::class.java)

        val pendingIntent = PendingIntent.getBroadcast(
            this,
            2002,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            System.currentTimeMillis() + 60_000,
            pendingIntent
        )

        Toast.makeText(
            this,
            "اعلان برای یک دقیقه دیگر تنظیم شد",
            Toast.LENGTH_LONG
        ).show()
    }
}
