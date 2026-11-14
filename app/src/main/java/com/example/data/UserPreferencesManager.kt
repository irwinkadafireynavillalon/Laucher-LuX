package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "kdf_user_preferences")

class UserPreferencesManager(private val context: Context) {

  companion object {
    val TARGET_LANGUAGE_KEY = stringPreferencesKey("target_language")
    val AI_PERSONA_KEY = stringPreferencesKey("ai_persona")
    val TEACHING_STYLE_KEY = stringPreferencesKey("teaching_style")
  }

  val targetLanguageFlow: Flow<String> = context.dataStore.data
    .map { preferences -> preferences[TARGET_LANGUAGE_KEY] ?: "Español" }

  val aiPersonaFlow: Flow<String> = context.dataStore.data
    .map { preferences -> preferences[AI_PERSONA_KEY] ?: "Tutor Políglota de Élite" }

  val teachingStyleFlow: Flow<String> = context.dataStore.data
    .map { preferences -> preferences[TEACHING_STYLE_KEY] ?: "Inmersión Total & Corrección Activa" }

  suspend fun saveTargetLanguage(language: String) {
    context.dataStore.edit { preferences ->
      preferences[TARGET_LANGUAGE_KEY] = language
    }
  }

  suspend fun saveAiPersona(persona: String) {
    context.dataStore.edit { preferences ->
      preferences[AI_PERSONA_KEY] = persona
    }
  }

  suspend fun saveTeachingStyle(style: String) {
    context.dataStore.edit { preferences ->
      preferences[TEACHING_STYLE_KEY] = style
    }
  }
}
