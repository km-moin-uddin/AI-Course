package com.aipath.app

import android.app.Application
import com.aipath.app.data.reminders.ReminderScheduler
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class AiPathApp : Application() {

    @Inject lateinit var reminders: ReminderScheduler

    override fun onCreate() {
        super.onCreate()
        reminders.start()
    }
}
