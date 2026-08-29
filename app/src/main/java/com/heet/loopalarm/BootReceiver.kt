package com.heet.loopalarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() { override fun onReceive(context: Context, intent: Intent) { val pending = goAsync(); CoroutineScope(Dispatchers.IO).launch { AppDb.get(context).alarms().active().forEach { AlarmScheduler.schedule(context, it) }; pending.finish() } }
