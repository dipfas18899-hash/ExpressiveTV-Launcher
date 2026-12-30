package com.expressivetv.launcher

import android.app.Application
import com.expressivetv.launcher.data.AppRepository
import com.expressivetv.launcher.data.PreferencesRepository

class ExpressiveLauncherApp : Application() {
    val preferencesRepository: PreferencesRepository by lazy {
        PreferencesRepository(this)
    }
    val appRepository: AppRepository by lazy {
        AppRepository(this)
    }
}
