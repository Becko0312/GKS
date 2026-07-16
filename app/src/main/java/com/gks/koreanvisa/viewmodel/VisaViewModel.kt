package com.gks.koreanvisa.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.gks.koreanvisa.core.model.FormSection
import com.gks.koreanvisa.core.model.VisaApplication
import com.gks.koreanvisa.core.sample.SAMPLE_APPLICATION
import com.gks.koreanvisa.core.validation.ValidationError
import com.gks.koreanvisa.core.validation.validate
import com.gks.koreanvisa.data.DraftRepository
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Single source of truth for the in-progress application. Holds the whole [VisaApplication] as
 * immutable state, exposes derived validation, and auto-saves edits to [DraftRepository].
 */
@OptIn(FlowPreview::class)
class VisaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = DraftRepository(application)

    private val _application = MutableStateFlow(VisaApplication())
    val application: StateFlow<VisaApplication> = _application.asStateFlow()

    /** True once a saved draft exists (enables "Continue draft" on the home screen). */
    val hasSavedDraft: StateFlow<Boolean> =
        repository.draft.map { it != null }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = false,
        )

    /** Live list of validation problems for the current application. */
    val errors: StateFlow<List<ValidationError>> =
        _application.map { validate(it) }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    init {
        // Auto-save: persist the draft shortly after edits settle, skipping the initial empty state.
        viewModelScope.launch {
            _application.drop(1).debounce(400).collect { repository.save(it) }
        }
    }

    /** Immutable update of any part of the form, e.g. `update { it.copy(personal = ...) }`. */
    fun update(transform: (VisaApplication) -> VisaApplication) {
        _application.value = transform(_application.value)
    }

    /** Load the previously saved draft into the editor, if any. */
    fun loadDraft() {
        viewModelScope.launch {
            repository.draft.first()?.let { _application.value = it }
        }
    }

    fun loadSample() {
        _application.value = SAMPLE_APPLICATION
    }

    fun startNew() {
        _application.value = VisaApplication()
    }

    fun errorsFor(section: FormSection): List<ValidationError> =
        errors.value.filter { it.section == section }
}
