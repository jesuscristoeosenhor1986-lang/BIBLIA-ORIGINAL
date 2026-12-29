package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.DisplayMode
import com.example.data.model.GreekPronunciationStyle
import com.example.data.model.HebrewPronunciationStyle
import com.example.data.model.MasoreticDisplayMode
import com.example.data.model.PronunciationTextMode
import com.example.data.model.PronunciationViewMode
import com.example.data.model.VoiceEngineMode
import com.example.ui.theme.ReaderThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.readerDataStore: DataStore<Preferences> by preferencesDataStore(name = "reader_prefs")

data class ReaderSettings(
    val themeMode: ReaderThemeMode = ReaderThemeMode.LIGHT,
    val displayMode: DisplayMode = DisplayMode.INTERLINEAR,
    val fontScale: Float = 1.0f,
    val showOriginalScript: Boolean = true,
    val showStudyNotes: Boolean = true,
    val lastPassageId: String = "gen_1",
    val hebrewPronunciation: HebrewPronunciationStyle = HebrewPronunciationStyle.SEPHARDIC_MODERN,
    val greekPronunciation: GreekPronunciationStyle = GreekPronunciationStyle.ERASMIAN,
    val pronunciationTextMode: PronunciationTextMode = PronunciationTextMode.BOTH,
    val voiceEngineMode: VoiceEngineMode = VoiceEngineMode.HYBRID,
    val speechRate: Float = 1.0f,
    val masoreticDisplayMode: MasoreticDisplayMode = MasoreticDisplayMode.FULL_CANTILLATION,
    val pronunciationViewMode: PronunciationViewMode = PronunciationViewMode.SEPHARDIC,
    val activeTranslationId: String = "por_blj",
    val comparisonTranslationIds: Set<String> = setOf("por_bsl", "por_onbv", "por_matos", "por_blt", "por_tft")
)

class ReaderPreferences(private val context: Context) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DISPLAY_MODE = stringPreferencesKey("display_mode")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val SHOW_ORIGINAL = booleanPreferencesKey("show_original_script")
        val SHOW_NOTES = booleanPreferencesKey("show_study_notes")
        val LAST_PASSAGE_ID = stringPreferencesKey("last_passage_id")
        val HEBREW_PRONUNCIATION = stringPreferencesKey("hebrew_pronunciation")
        val GREEK_PRONUNCIATION = stringPreferencesKey("greek_pronunciation")
        val PRONUNCIATION_TEXT_MODE = stringPreferencesKey("pronunciation_text_mode")
        val VOICE_ENGINE_MODE = stringPreferencesKey("voice_engine_mode")
        val SPEECH_RATE = floatPreferencesKey("speech_rate")
        val MASORETIC_DISPLAY_MODE = stringPreferencesKey("masoretic_display_mode")
        val PRONUNCIATION_VIEW_MODE = stringPreferencesKey("pronunciation_view_mode")
        val ACTIVE_TRANSLATION_ID = stringPreferencesKey("active_translation_id")
        val COMPARISON_TRANSLATION_IDS = stringSetPreferencesKey("comparison_translation_ids")
    }

    val settings: Flow<ReaderSettings> = context.readerDataStore.data.map { prefs ->
        ReaderSettings(
            themeMode = prefs[Keys.THEME_MODE]
                ?.let { name -> ReaderThemeMode.entries.firstOrNull { it.name == name } }
                ?: ReaderThemeMode.LIGHT,
            displayMode = prefs[Keys.DISPLAY_MODE]
                ?.let { name -> DisplayMode.entries.firstOrNull { it.name == name } }
                ?: DisplayMode.INTERLINEAR,
            fontScale = (prefs[Keys.FONT_SCALE] ?: 1.0f).coerceIn(0.85f, 1.35f),
            showOriginalScript = prefs[Keys.SHOW_ORIGINAL] ?: true,
            showStudyNotes = prefs[Keys.SHOW_NOTES] ?: true,
            lastPassageId = prefs[Keys.LAST_PASSAGE_ID] ?: "gen_1",
            hebrewPronunciation = prefs[Keys.HEBREW_PRONUNCIATION]
                ?.let { name -> HebrewPronunciationStyle.entries.firstOrNull { it.name == name } }
                ?: HebrewPronunciationStyle.SEPHARDIC_MODERN,
            greekPronunciation = prefs[Keys.GREEK_PRONUNCIATION]
                ?.let { name -> GreekPronunciationStyle.entries.firstOrNull { it.name == name } }
                ?: GreekPronunciationStyle.ERASMIAN,
            pronunciationTextMode = prefs[Keys.PRONUNCIATION_TEXT_MODE]
                ?.let { name -> PronunciationTextMode.entries.firstOrNull { it.name == name } }
                ?: PronunciationTextMode.BOTH,
            voiceEngineMode = prefs[Keys.VOICE_ENGINE_MODE]
                ?.let { name -> VoiceEngineMode.entries.firstOrNull { it.name == name } }
                ?: VoiceEngineMode.HYBRID,
            speechRate = (prefs[Keys.SPEECH_RATE] ?: 1.0f).coerceIn(0.6f, 1.5f),
            masoreticDisplayMode = prefs[Keys.MASORETIC_DISPLAY_MODE]
                ?.let { name -> MasoreticDisplayMode.entries.firstOrNull { it.name == name } }
                ?: MasoreticDisplayMode.FULL_CANTILLATION,
            pronunciationViewMode = prefs[Keys.PRONUNCIATION_VIEW_MODE]
                ?.let { name -> PronunciationViewMode.entries.firstOrNull { it.name == name } }
                ?: PronunciationViewMode.SEPHARDIC,
            activeTranslationId = prefs[Keys.ACTIVE_TRANSLATION_ID] ?: "por_blj",
            comparisonTranslationIds = prefs[Keys.COMPARISON_TRANSLATION_IDS]
                ?: setOf("por_bsl", "por_onbv", "por_matos", "por_blt", "por_tft")
        )
    }

    suspend fun setThemeMode(mode: ReaderThemeMode) {
        context.readerDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setDisplayMode(mode: DisplayMode) {
        context.readerDataStore.edit { it[Keys.DISPLAY_MODE] = mode.name }
    }

    suspend fun setFontScale(scale: Float) {
        context.readerDataStore.edit { it[Keys.FONT_SCALE] = scale.coerceIn(0.85f, 1.35f) }
    }

    suspend fun setShowOriginalScript(show: Boolean) {
        context.readerDataStore.edit { it[Keys.SHOW_ORIGINAL] = show }
    }

    suspend fun setShowStudyNotes(show: Boolean) {
        context.readerDataStore.edit { it[Keys.SHOW_NOTES] = show }
    }

    suspend fun setLastPassageId(passageId: String) {
        context.readerDataStore.edit { it[Keys.LAST_PASSAGE_ID] = passageId }
    }

    suspend fun setHebrewPronunciation(style: HebrewPronunciationStyle) {
        context.readerDataStore.edit { it[Keys.HEBREW_PRONUNCIATION] = style.name }
    }

    suspend fun setGreekPronunciation(style: GreekPronunciationStyle) {
        context.readerDataStore.edit { it[Keys.GREEK_PRONUNCIATION] = style.name }
    }

    suspend fun setPronunciationTextMode(mode: PronunciationTextMode) {
        context.readerDataStore.edit { it[Keys.PRONUNCIATION_TEXT_MODE] = mode.name }
    }

    suspend fun setVoiceEngineMode(mode: VoiceEngineMode) {
        context.readerDataStore.edit { it[Keys.VOICE_ENGINE_MODE] = mode.name }
    }

    suspend fun setSpeechRate(rate: Float) {
        context.readerDataStore.edit { it[Keys.SPEECH_RATE] = rate.coerceIn(0.6f, 1.5f) }
    }

    suspend fun setMasoreticDisplayMode(mode: MasoreticDisplayMode) {
        context.readerDataStore.edit { it[Keys.MASORETIC_DISPLAY_MODE] = mode.name }
    }

    suspend fun setPronunciationViewMode(mode: PronunciationViewMode) {
        context.readerDataStore.edit { it[Keys.PRONUNCIATION_VIEW_MODE] = mode.name }
    }

    suspend fun setActiveTranslationId(translationId: String) {
        context.readerDataStore.edit { it[Keys.ACTIVE_TRANSLATION_ID] = translationId }
    }

    suspend fun setComparisonTranslationIds(ids: Set<String>) {
        context.readerDataStore.edit { it[Keys.COMPARISON_TRANSLATION_IDS] = ids }
    }
}
