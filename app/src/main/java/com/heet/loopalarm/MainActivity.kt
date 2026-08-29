package com.heet.loopalarm

import android.Manifest
import android.app.AlarmManager
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {
    private var draft: LoopParser.Draft? = null; private val io = CoroutineScope(Dispatchers.IO)
    private lateinit var status: TextView; private lateinit var preview: TextView; private lateinit var confirm: Button; private lateinit var list: TextView
    private val notifications = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }
    override fun onCreate(state: Bundle?) { super.onCreate(state); setContentView(R.layout.activity_main)
        status = findViewById(R.id.permissionStatus); preview = findViewById(R.id.preview); confirm = findViewById(R.id.confirm); list = findViewById(R.id.list)
        findViewById<Button>(R.id.permissionButton).setOnClickListener { startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:$packageName"))) }
        findViewById<Button>(R.id.create).setOnClickListener { preview((findViewById<EditText>(R.id.input)).text.toString()) }
        confirm.setOnClickListener { draft?.let { save(it, (findViewById<EditText>(R.id.input)).text.toString()) } }
        if (Build.VERSION.SDK_INT >= 33) notifications.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
    override fun onResume() { super.onResume(); status.text = if (getSystemService(AlarmManager::class.java).canScheduleExactAlarms()) "Exact alarms: allowed" else "Exact alarms: permission required"; refresh() }
    private fun preview(text: String) { draft = LoopParser.parse(text); if (draft == null) { preview.text = "Could not parse this. Use: label every N hours from 10am to 9pm weekdays"; confirm.visibility = View.GONE } else { val d = draft!!; preview.text = "Confirm: ${d.label}, every ${d.interval} min, ${clock(d.start)}–${clock(d.end)}"; confirm.visibility = View.VISIBLE } }
    private fun save(d: LoopParser.Draft, raw: String) { io.launch { val id = AppDb.get(this@MainActivity).alarms().insert(LoopAlarm(label=d.label, intervalMinutes=d.interval, windowStartMinuteOfDay=d.start, windowEndMinuteOfDay=d.end, daysOfWeekMask=d.days, createdFromRawText=raw)); val saved = LoopAlarm(id, d.label, d.interval, d.start, d.end, d.days, createdFromRawText=raw); AlarmScheduler.schedule(this@MainActivity, saved); withContext(Dispatchers.Main) { preview.text = "Reminder created."; confirm.visibility = View.GONE; refresh() } } }
    private fun refresh() { io.launch { val items = AppDb.get(this@MainActivity).alarms().all(); withContext(Dispatchers.Main) { list.text = if (items.isEmpty()) "No reminders yet" else items.joinToString("\n") { "• ${it.label}: every ${it.intervalMinutes} min, ${clock(it.windowStartMinuteOfDay)}–${clock(it.windowEndMinuteOfDay)}" } } } }
    private fun clock(m: Int) = "%02d:%02d".format(m / 60, m % 60)
}
