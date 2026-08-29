package com.heet.loopalarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import java.time.LocalDateTime
import java.time.ZoneId

object AlarmScheduler {
    private const val ACTION_FIRE = "com.heet.loopalarm.FIRE"
    fun next(alarm: LoopAlarm, now: LocalDateTime = LocalDateTime.now()): Long {
        for (offset in 0..7) { val dateTime = now.plusDays(offset.toLong()); val dayBit = 1 shl (dateTime.dayOfWeek.value - 1)
            if (alarm.daysOfWeekMask and dayBit == 0) continue
            val candidate = dateTime.toLocalDate().atStartOfDay().plusMinutes(alarm.windowStartMinuteOfDay.toLong())
            var slot = candidate
            while (slot.toLocalTime().toSecondOfDay() / 60 <= alarm.windowEndMinuteOfDay) { if (slot.isAfter(now)) return slot.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli(); slot = slot.plusMinutes(alarm.intervalMinutes.toLong()) }
        }; error("No next slot")
    }
    fun schedule(context: Context, alarm: LoopAlarm) {
        val manager = context.getSystemService(AlarmManager::class.java); if (!manager.canScheduleExactAlarms()) return
        val due = next(alarm)
        manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, due, intent(context, alarm.id, due))
    }
    private fun intent(context: Context, id: Long, due: Long) = PendingIntent.getBroadcast(context, requestCode(id, due), Intent(context, AlarmReceiver::class.java).setAction(ACTION_FIRE).putExtra("loop_id", id), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    // Hash loop ID plus its fixed-clock slot index; raw database IDs are never request codes.
    private fun requestCode(id: Long, due: Long): Int { val slot = due / 60_000L; return (id * 1_000_003L xor slot xor (slot ushr 32)).toInt() }
}
