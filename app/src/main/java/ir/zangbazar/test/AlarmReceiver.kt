package ir.zangbazar.test

import android.Manifest
import android.app.BroadcastReceiver
import android.app.Notification
import android.app.NotificationManager
import android.content.BroadcastReceiver.PendingResult
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build

class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {

        if (Build.VERSION.SDK_INT >= 33 &&
            context.checkSelfPermission(
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val channelId = "zang_test_channel"

        val notification = Notification.Builder(
            context,
            channelId
        )
            .setContentTitle("زنگ بازار")
            .setContentText("یک دقیقه گذشت؛ اعلان آزمایشی شما رسید!")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setAutoCancel(true)
            .build()

        val manager = context.getSystemService(
            Context.NOTIFICATION_SERVICE
        ) as NotificationManager

        manager.notify(2002, notification)
    }
}
