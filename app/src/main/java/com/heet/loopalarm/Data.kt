package com.heet.loopalarm

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase

@Entity data class LoopAlarm(@PrimaryKey(autoGenerate = true) val id: Long = 0, val label: String, val intervalMinutes: Int, val windowStartMinuteOfDay: Int, val windowEndMinuteOfDay: Int, val daysOfWeekMask: Int, val isActive: Boolean = true, val createdFromRawText: String? = null)
enum class FireStatus { DISMISSED, MISSED, SNOOZED }
@Entity data class LoopFireLog(@PrimaryKey(autoGenerate = true) val id: Long = 0, val loopAlarmId: Long, val scheduledForEpochMillis: Long, val status: FireStatus)

@Dao interface AlarmDao {
    @Query("SELECT * FROM LoopAlarm WHERE isActive = 1") suspend fun active(): List<LoopAlarm>
    @Query("SELECT * FROM LoopAlarm ORDER BY id DESC") suspend fun all(): List<LoopAlarm>
    @Insert suspend fun insert(alarm: LoopAlarm): Long
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun log(log: LoopFireLog)
    @Query("DELETE FROM LoopAlarm WHERE id = :id") suspend fun delete(id: Long)
}
@Database(entities = [LoopAlarm::class, LoopFireLog::class], version = 1) abstract class AppDb : RoomDatabase() { abstract fun alarms(): AlarmDao
    companion object { @Volatile private var instance: AppDb? = null; fun get(context: Context) = instance ?: synchronized(this) { instance ?: Room.databaseBuilder(context.applicationContext, AppDb::class.java, "loop-alarm.db").build().also { instance = it } } }
}
