package com.englishtrainer.automotive

import android.app.Application
import com.englishtrainer.automotive.content.SeedLoader
import com.englishtrainer.automotive.data.ai.GeminiClient
import com.englishtrainer.automotive.data.db.AppDatabase
import com.englishtrainer.automotive.data.dict.WordDictionary
import com.englishtrainer.automotive.data.repo.ContentRepository
import com.englishtrainer.automotive.data.repo.SettingsRepository
import com.englishtrainer.automotive.data.speech.SpeechListener
import com.englishtrainer.automotive.data.speech.TtsSpeaker

class AppContainer(private val app: Application) {
    private val db = AppDatabase.get(app)

    val settingsRepository = SettingsRepository(app)
    val contentRepository = ContentRepository(
        contentDao = db.contentDao(),
        sessionDao = db.sessionDao(),
        srsDao = db.srsDao()
    )
    val seedLoader = SeedLoader(
        context = app,
        contentDao = db.contentDao(),
        metaDao = db.metaDao(),
        srsDao = db.srsDao()
    )
    val geminiClient = GeminiClient()
    val wordDictionary = WordDictionary(app.filesDir, geminiClient, settingsRepository)
    val ttsSpeaker = TtsSpeaker(app)

    fun createSpeechListener(): SpeechListener = SpeechListener(app)
}

class EnglishTrainerApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
