package com.streamhub.app

import android.app.Application
import com.streamhub.app.data.AppState

class StreamHubApp : Application() {
    lateinit var state: AppState
    override fun onCreate() {
        super.onCreate()
        state = AppState(this)
    }
}
