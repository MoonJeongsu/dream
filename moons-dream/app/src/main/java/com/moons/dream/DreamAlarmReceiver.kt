package com.moons.dream

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class DreamAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != AlarmScheduler.ACTION_ALARM) return

        try {
            NotificationHelper.showDreamReminder(context.applicationContext)
        } finally {
            AlarmScheduler.scheduleNext(context.applicationContext)
        }
    }
}
