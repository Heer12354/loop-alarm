package com.heet.loopalarm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pending = goAsync(); val app = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            val id = intent.getLongExtra("loop_id", 0); val alarm = AppDb.get(app).alarms().active().firstOrNull { it.id == id }
            if (alarm != null) {
                show(app, alarm); AlarmScheduler.schedule(app, alarm)
            }; pending.finish()
        }
    }
    private fun show(context: Context, alarm: LoopAlarm) {
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(NotificationChannel("alarms", "Loop alarms", NotificationManager.IMPORTANCE_HIGH))
        manager.notify(alarm.id.toInt(), NotificationCompat.Builder(context, "alarms").setSmallIcon(android.R.drawable.ic_lock_idle_alarm).setContentTitle("Loop reminder").setContentText(alarm.label).setPriority(NotificationCompat.PRIORITY_HIGH).setAutoCancel(true).build())
    }
}
