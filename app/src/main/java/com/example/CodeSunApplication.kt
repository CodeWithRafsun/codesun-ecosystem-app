package com.example

import android.app.Application
import com.example.core.config.NetworkMonitor
import com.example.core.preferences.UserPreferences
import com.example.data.appwrite.AppwriteManager
import com.example.data.repository.CodeSunRepository

class AppContainer(application: Application) {
    val networkMonitor = NetworkMonitor(application)
    val userPreferences = UserPreferences(application)
    val appwriteManager = AppwriteManager(application)
    val repository = CodeSunRepository(
        context = application,
        appwrite = appwriteManager,
        preferences = userPreferences,
        networkMonitor = networkMonitor,
    )
}

class CodeSunApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
