package com.ibrahim.focus

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** يستقبل التنبيهات المجدولة (باقي 5 دقائق / انتهى الوقت). */
class NotifReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, i: Intent) {
        val t = i.getStringExtra("t") ?: i.getStringExtra("title") ?: "Focus"
        val b = i.getStringExtra("b") ?: i.getStringExtra("body") ?: ""
        Ntf.show(c, i.getIntExtra("id", (System.currentTimeMillis() % 100000).toInt() + 10), t, b)
    }
}

/** إيقاف الوقت المشترى من إشعار/عنصر خارج التطبيق؛ يقرؤه التطبيق عبر AndroidLock.stopped(). */
class StopReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Lk.p(context).edit().putBoolean("stopped", true).apply()
    }
}
