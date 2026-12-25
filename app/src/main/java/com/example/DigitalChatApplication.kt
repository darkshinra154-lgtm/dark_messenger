package com.example

import android.app.Application
import com.example.data.ChatRepository
import com.example.data.ExtendedRepository
import com.example.data.local.AppDatabase
import com.example.data.prefs.ExtendedPreferences
import com.example.data.prefs.PreferencesManager
import com.example.data.remote.AiApiClient
import com.example.data.remote.DigitalChatApi
import com.example.data.sync.SyncManager

class AppContainer(application: Application) {
    val database: AppDatabase = AppDatabase.getInstance(application)
    val preferences: PreferencesManager = PreferencesManager(application)
    val extendedPreferences: ExtendedPreferences = ExtendedPreferences(application)
    val api: DigitalChatApi = DigitalChatApi()
    val aiApiClient: AiApiClient = AiApiClient(api.client)
    val syncManager: SyncManager = SyncManager(database, preferences, api)
    val repository: ChatRepository = ChatRepository(database, preferences, api, syncManager)
    val extendedRepository: ExtendedRepository = ExtendedRepository(
        db = database,
        extPrefs = extendedPreferences,
        prefs = preferences,
        aiClient = aiApiClient
    )
}

class DigitalChatApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
