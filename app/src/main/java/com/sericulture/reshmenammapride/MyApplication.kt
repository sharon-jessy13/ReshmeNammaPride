package com.sericulture.reshmenammapride

import android.app.Application
import com.google.firebase.FirebaseApp
import com.sericulture.reshmenammapride.notification.NotificationHelper

class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
        // Create notification channel on app start
        NotificationHelper.createChannel(this)
    }
}