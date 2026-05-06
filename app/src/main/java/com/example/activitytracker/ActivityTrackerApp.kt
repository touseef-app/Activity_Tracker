package com.example.activitytracker

import android.app.Application
import com.example.activitytracker.core.di.AppContainer

class ActivityTrackerApp : Application() {
    val appContainer: AppContainer by lazy { AppContainer(this) }
}
