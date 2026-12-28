package com.dynamicdevapps.muteunknown

import android.app.Application
import com.google.android.material.color.DynamicColors

class MuteUnknownApp : Application() {
    override fun onCreate() {
        super.onCreate()
        DynamicColors.applyToActivitiesIfAvailable(this)
    }
}
