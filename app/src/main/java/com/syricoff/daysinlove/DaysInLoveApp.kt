package com.syricoff.daysinlove

import android.app.Application
import android.app.WallpaperManager
import android.os.Handler
import android.os.Looper
import com.syricoff.daysinlove.data.AppContainer
import com.syricoff.daysinlove.widget.WidgetUpdater
import timber.log.Timber

/**
 * Application class for DaysInLove.
 * Owns the manual dependency container and initializes app-wide logging.
 */
class DaysInLoveApp : Application() {

    lateinit var container: AppContainer
        private set

    private var wallpaperColorsListener: WallpaperManager.OnColorsChangedListener? = null

    override fun onCreate() {
        super.onCreate()

        container = AppContainer(this)

        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }

        registerWallpaperColorsListener()
    }

    /**
     * Material You colors are derived from the wallpaper. The manifest cannot
     * receive `ACTION_WALLPAPER_CHANGED` on modern Android, so listen to the
     * system color changes directly and re-render the widgets as soon as the
     * palette updates while the process is alive. The widget's periodic worker
     * and the refresh on app start cover the cold-start case.
     */
    private fun registerWallpaperColorsListener() {
        val wallpaperManager = getSystemService(WallpaperManager::class.java) ?: return
        val listener = WallpaperManager.OnColorsChangedListener { _, _ ->
            WidgetUpdater.requestUpdate(this)
        }
        wallpaperColorsListener = listener
        wallpaperManager.addOnColorsChangedListener(
            listener,
            Handler(Looper.getMainLooper())
        )
    }
}
