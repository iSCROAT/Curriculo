package com.iscroat.vitae.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.iscroat.vitae.AppContainer
import com.iscroat.vitae.data.Education
import com.iscroat.vitae.data.Experience
import com.iscroat.vitae.data.LanguageSkill
import com.iscroat.vitae.data.PersonalInfo
import com.iscroat.vitae.data.Resume
import com.iscroat.vitae.data.TemplateId
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

object Factories {
    fun home(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
        initializer { HomeViewModel(container) }
    }

    fun wizard(container: AppContainer, resumeId: String): ViewModelProvider.Factory = viewModelFactory {
        initializer { WizardViewModel(container, resumeId) }
    }

    fun preview(container: AppContainer, resumeId: String): ViewModelProvider.Factory = viewModelFactory {
        initializer { PreviewViewModel(container, resumeId) }
    }
}

class HomeViewModel(private val container: AppContainer) : ViewModel() {
    val resumes: StateFlow<List<Resume>> = container.resumeStore.resumes
    val settings = container.settingsStore.settings

    fun create(templateId: TemplateId, onCreated: (String) -> Unit) {
        viewModelScope.launch {
            val resume = container.resumeStore.newResume(templateId)
            container.resumeStore.upsert(resume)
            onCreated(resume.id)
        }
    }

    fun delete(id: String) {
        viewModelScope.launch { container.resumeStore.delete(id) }
    }

    fun duplicate(id: String) {
        viewModelScope.launch {
            container.resumeStore.get(id)?.let { container.resumeStore.upsert(container.resumeStore.duplicate(it)) }
        }
    }

    fun setDynamicColor(enabled: Boolean) = container.settingsStore.update { it.copy(dynamicColor = enabled) }
    fun setThemeMode(mode: String) = container.settingsStore.update { it.copy(themeMode = mode) }
}

class WizardViewModel(private val container: AppContainer, val resumeId: String) : ViewModel() {
    private val _resume = MutableStateFlow<Resume?>(null)
    val resume: StateFlow<Resume?> = _resume.asStateFlow()

    private val _step = MutableStateFlow(0)
    val step: StateFlow<Int> = _step.asStateFlow()

    val suggestions get() = container.suggestions

    init {
        viewModelScope.launch { _resume.value = container.resumeStore.get(resumeId) }
    }

    private fun update(transform: (Resume) -> Resume) {
        val current = _resume.value ?: return
        val next = transform(current).copy(updatedAt = System.currentTimeMillis())
        _resume.value = next
        viewModelScope.launch { container.resumeStore.upsert(next) }
    }

    fun setTitle(value: String) = update { it.copy(title = value) }
    fun setTemplate(id: TemplateId) = update { it.copy(templateId = id.name) }
    fun setAccent(hex: String) = update { it.copy(accentHex = hex) }
    fun setFont(font: String) = update { it.copy(font = font) }
    fun setPhoto(path: String) = update { it.copy(photoPath = path) }
    fun setJobDescription(value: String) = update { it.copy(jobDescription = value) }
    fun polishSummary() = update { it.copy(summary = com.iscroat.vitae.domain.TextPolish.polish(it.summary)) }
    fun polishAllBullets() = update {
        it.copy(experiences = it.experiences.map { e -> e.copy(bullets = com.iscroat.vitae.domain.TextPolish.polishBullets(e.bullets)) })
    }
    fun updatePersonal(transform: (PersonalInfo) -> PersonalInfo) = update { it.copy(personal = transform(it.personal)) }
    fun setSummary(value: String) = update { it.copy(summary = value) }

    fun addExperience() = update { it.copy(experiences = it.experiences + Experience(id = UUID.randomUUID().toString())) }
    fun updateExperience(id: String, transform: (Experience) -> Experience) = update {
        it.copy(experiences = it.experiences.map { e -> if (e.id == id) transform(e) else e })
    }
    fun removeExperience(id: String) = update { it.copy(experiences = it.experiences.filterNot { e -> e.id == id }) }
    fun addBullet(experienceId: String, text: String) = updateExperience(experienceId) { it.copy(bullets = it.bullets + text) }

    /** Adiciona uma frase sugerida à última experiência; cria uma se ainda não houver. */
    fun addSuggestedBullet(text: String) {
        if (_resume.value?.experiences.isNullOrEmpty()) addExperience()
        val targetId = _resume.value?.experiences?.lastOrNull()?.id ?: return
        addBullet(targetId, text)
    }
    fun removeBullet(experienceId: String, index: Int) = updateExperience(experienceId) {
        it.copy(bullets = it.bullets.filterIndexed { i, _ -> i != index })
    }

    fun addEducation() = update { it.copy(education = it.education + Education(id = UUID.randomUUID().toString())) }
    fun updateEducation(id: String, transform: (Education) -> Education) = update {
        it.copy(education = it.education.map { e -> if (e.id == id) transform(e) else e })
    }
    fun removeEducation(id: String) = update { it.copy(education = it.education.filterNot { e -> e.id == id }) }

    fun addSkill(text: String) = update {
        val clean = text.trim()
        if (clean.isBlank() || it.skills.any { s -> s.equals(clean, ignoreCase = true) }) it
        else it.copy(skills = it.skills + clean)
    }
    fun removeSkill(text: String) = update { it.copy(skills = it.skills.filterNot { s -> s == text }) }

    fun addLanguage() = update { it.copy(languages = it.languages + LanguageSkill(id = UUID.randomUUID().toString())) }
    fun updateLanguage(id: String, transform: (LanguageSkill) -> LanguageSkill) = update {
        it.copy(languages = it.languages.map { l -> if (l.id == id) transform(l) else l })
    }
    fun removeLanguage(id: String) = update { it.copy(languages = it.languages.filterNot { l -> l.id == id }) }

    fun next() { _step.value = (_step.value + 1).coerceAtMost(LAST_STEP) }
    fun back() { _step.value = (_step.value - 1).coerceAtLeast(0) }

    companion object {
        const val LAST_STEP = 6
    }
}

class PreviewViewModel(private val container: AppContainer, val resumeId: String) : ViewModel() {
    val resume: StateFlow<Resume?> = container.resumeStore.resumes
        .map { list -> list.firstOrNull { it.id == resumeId } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _exporting = MutableStateFlow(false)
    val exporting: StateFlow<Boolean> = _exporting.asStateFlow()

    fun setTemplate(id: TemplateId) {
        viewModelScope.launch {
            container.resumeStore.get(resumeId)?.let {
                container.resumeStore.upsert(it.copy(templateId = id.name, updatedAt = System.currentTimeMillis()))
            }
        }
    }

    fun setAccent(hex: String) {
        viewModelScope.launch {
            container.resumeStore.get(resumeId)?.let {
                container.resumeStore.upsert(it.copy(accentHex = hex, updatedAt = System.currentTimeMillis()))
            }
        }
    }

    fun setFont(font: String) {
        viewModelScope.launch {
            container.resumeStore.get(resumeId)?.let {
                container.resumeStore.upsert(it.copy(font = font, updatedAt = System.currentTimeMillis()))
            }
        }
    }

    fun export(exporter: () -> java.io.File, onResult: (Result<java.io.File>) -> Unit) {
        if (_exporting.value) return
        _exporting.value = true
        viewModelScope.launch {
            val result = runCatching { kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { exporter() } }
            _exporting.value = false
            onResult(result)
        }
    }
}
