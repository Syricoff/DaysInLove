package com.syricoff.daysinlove

import android.app.Application
import timber.log.Timber

/**
 * Application class for DaysInLove
 * Initializes app-wide dependencies and logging
 */
class DaysInLoveApp : Application() {
    
    override fun onCreate() {
        super.onCreate()
        
        // Initialize Timber for debug builds only
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
    }
}
