package com.omerosman.duaa100

import android.app.Application
import com.omerosman.duaa100.data.DuaRepository
import com.omerosman.duaa100.data.Prefs

class DuaApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

class AppContainer(app: Application) {
    val repo = DuaRepository(app)
    val prefs = Prefs(app)
}
