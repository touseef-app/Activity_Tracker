package com.example.activitytracker.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.activitytracker.worker.UsageWorkScheduler

class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED) {
            UsageWorkScheduler.enqueuePeriodic(context)
        }
    }
}
