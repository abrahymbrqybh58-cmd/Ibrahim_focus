package com.ibrahim.focus

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build

object Ntf {
    fun show(c: Context, id: Int, title: String, body: String) {
        val nm = c.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= 26)
            nm.createNotificationChannel(NotificationChannel("ibf", "Ibrahim Focus", NotificationManager.IMPORTANCE_HIGH))
        val pi = PendingIntent.getActivity(c, 0, Intent(c, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val b = if (Build.VERSION.SDK_INT >= 26) Notification.Builder(c, "ibf") else Notification.Builder(c)
        b.setSmallIcon(c.applicationInfo.icon).setContentTitle(title).setContentText(body)
            .setStyle(Notification.BigTextStyle().bigText(body)).setContentIntent(pi).setAutoCancel(true)
        nm.notify(id, b.build())
    }

    private fun pend(c: Context, id: Int, t: String, b: String) = PendingIntent.getBroadcast(
        c, id, Intent(c, NotifReceiver::class.java).putExtra("t", t).putExtra("b", b).putExtra("id", id),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
    )

    fun schedule(c: Context, id: Int, at: Long, t: String, b: String) {
        val am = c.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        if (at > System.currentTimeMillis()) am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pend(c, id, t, b))
        else am.cancel(pend(c, id, t, b))
    }

    fun cancel(c: Context, id: Int) {
        (c.getSystemService(Context.ALARM_SERVICE) as AlarmManager).cancel(pend(c, id, "", ""))
    }
}
