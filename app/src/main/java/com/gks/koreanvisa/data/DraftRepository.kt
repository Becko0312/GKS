package com.gks.koreanvisa.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.gks.koreanvisa.core.model.VisaApplication
import com.gks.koreanvisa.core.model.toJson
import com.gks.koreanvisa.core.model.visaFromJson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "visa_draft")

/**
 * Persists a single working draft as JSON in Preferences DataStore. The whole form easily fits in a
 * preferences value, and JSON keeps the stored draft forward-compatible with model changes.
 */
class DraftRepository(private val context: Context) {

    private val draftKey = stringPreferencesKey("draft_json")

    /** Emits the saved draft, or null if none has been saved yet. */
    val draft: Flow<VisaApplication?> = context.dataStore.data.map { prefs ->
        prefs[draftKey]?.let { json ->
            runCatching { visaFromJson(json) }.getOrNull()
        }
    }

    suspend fun save(application: VisaApplication) {
        context.dataStore.edit { prefs ->
            prefs[draftKey] = application.toJson()
        }
    }

    suspend fun clear() {
        context.dataStore.edit { prefs -> prefs.remove(draftKey) }
    }
}
