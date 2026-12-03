package com.iscroat.vitae.data

import android.content.Context
import kotlinx.coroutines.CoroutineDispatcher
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
import java.io.File
import java.util.UUID

/**
 * Persistência offline-first: um arquivo JSON por currículo em filesDir/resumes.
 * Escrita atômica (tmp + rename) para nunca corromper o documento do usuário.
 */
class ResumeStore(
    context: Context,
    private val io: CoroutineDispatcher = Dispatchers.IO,
) {
    private val dir = File(context.filesDir, "resumes").apply { mkdirs() }
    private val mutex = Mutex()
    private val scope = CoroutineScope(SupervisorJob() + io)

    private val _resumes = MutableStateFlow<List<Resume>>(emptyList())
    val resumes: StateFlow<List<Resume>> = _resumes.asStateFlow()

    init {
        scope.launch { reload() }
    }

    private suspend fun reload() = mutex.withLock {
        val loaded = dir.listFiles { f -> f.extension == "json" }
            ?.mapNotNull { f -> runCatching { ResumeCodec.decode(f.readText()) }.getOrNull() }
            ?.sortedByDescending { it.updatedAt }
            ?: emptyList()
        _resumes.value = loaded
    }

    suspend fun get(id: String): Resume? = mutex.withLock {
        _resumes.value.firstOrNull { it.id == id } ?: readFromDisk(id)
    }

    private fun readFromDisk(id: String): Resume? {
        val file = File(dir, "$id.json")
        return if (file.exists()) runCatching { ResumeCodec.decode(file.readText()) }.getOrNull() else null
    }

    suspend fun upsert(resume: Resume) = mutex.withLock {
        withContext(io) {
            val file = File(dir, "${resume.id}.json")
            val tmp = File(dir, "${resume.id}.json.tmp")
            tmp.writeText(ResumeCodec.encode(resume))
            if (!tmp.renameTo(file)) {
                tmp.copyTo(file, overwrite = true)
                tmp.delete()
            }
        }
        val next = _resumes.value.toMutableList()
        val idx = next.indexOfFirst { it.id == resume.id }
        if (idx >= 0) next[idx] = resume else next.add(resume)
        _resumes.value = next.sortedByDescending { it.updatedAt }
    }

    suspend fun delete(id: String) = mutex.withLock {
        withContext(io) { File(dir, "$id.json").delete() }
        _resumes.value = _resumes.value.filterNot { it.id == id }
    }

    fun newResume(templateId: TemplateId, now: Long = System.currentTimeMillis()): Resume = Resume(
        id = UUID.randomUUID().toString(),
        templateId = templateId.name,
        createdAt = now,
        updatedAt = now,
    )

    fun duplicate(source: Resume, now: Long = System.currentTimeMillis()): Resume = source.copy(
        id = UUID.randomUUID().toString(),
        title = source.title + " (cópia)",
        createdAt = now,
        updatedAt = now,
    )
}
