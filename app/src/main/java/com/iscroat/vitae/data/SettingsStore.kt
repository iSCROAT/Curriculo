package com.iscroat.vitae.data

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import java.io.File

@Serializable
data class AppSettings(
    val dynamicColor: Boolean = true,
    /** "system" | "light" | "dark" */
    val themeMode: String = "system",
)

class SettingsStore(context: Context) {
    private val file = File(context.filesDir, "settings.json")
    private val mutex = Mutex()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _settings = MutableStateFlow(AppSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    init {
        scope.launch {
            mutex.withLock {
                if (file.exists()) {
                    runCatching {
                        _settings.value = ResumeCodec.json.decodeFromString(AppSettings.serializer(), file.readText())
                    }
                }
            }
        }
    }

    fun update(transform: (AppSettings) -> AppSettings) {
        scope.launch {
            mutex.withLock {
                val next = transform(_settings.value)
                _settings.value = next
                withContext(Dispatchers.IO) {
                    file.writeText(ResumeCodec.json.encodeToString(AppSettings.serializer(), next))
                }
            }
        }
    }
}
