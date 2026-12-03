package com.iscroat.vitae

import android.app.Application
import android.content.Context
import com.iscroat.vitae.data.ResumeStore
import com.iscroat.vitae.data.SettingsStore
import com.iscroat.vitae.data.SuggestionCatalog

/** Injeção de dependências manual e enxuta: um container por aplicativo. */
class AppContainer(context: Context) {
    val resumeStore: ResumeStore = ResumeStore(context)
    val settingsStore: SettingsStore = SettingsStore(context)
    val suggestions: SuggestionCatalog by lazy { SuggestionCatalog.load(context) }
}

class VitaeApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
