package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.BibliaDatabase
import com.example.data.local.FullBibleStore
import com.example.data.local.MasoreticProcessor
import com.example.data.local.ParallelReference
import com.example.data.local.ParentheticalNote
import com.example.data.local.PhoneticPronunciationEngine
import com.example.data.local.PtBrChapterCache
import com.example.data.local.ReaderPreferences
import com.example.data.local.ReaderSettings
import com.example.data.local.VerseMarkerEntity
import com.example.data.model.AlphabetEntry
import com.example.data.model.BibleBook
import com.example.data.model.BibleCatalog
import com.example.data.model.DisplayMode
import com.example.data.model.GreekPronunciationStyle
import com.example.data.model.HebrewPronunciationStyle
import com.example.data.model.HighlightColor
import com.example.data.model.InterlinearWord
import com.example.data.model.KetivQereVerseRef
import com.example.data.model.MasoreticBookSummary
import com.example.data.model.MasoreticDisplayMode
import com.example.data.model.MasoreticVerseData
import com.example.data.model.Passage
import com.example.data.model.PronunciationTextMode
import com.example.data.model.PronunciationViewMode
import com.example.data.model.SearchHit
import com.example.data.model.SearchLanguageScope
import com.example.data.corpus.TranslationCatalog
import com.example.data.model.ComparedVerseEntry
import com.example.data.model.RemoteTranslationSummary
import com.example.data.model.Testament
import com.example.data.model.Verse
import com.example.data.model.VoiceEngineMode
import com.example.data.model.WordCountSummary
import com.example.data.model.WordMatchMode
import com.example.data.remote.AiChatTurn
import com.example.data.remote.AudioPlaybackState
import com.example.data.remote.AudioStatus
import com.example.data.remote.BibleAudioPlayer
import com.example.data.model.EbdExegeticalLesson
import com.example.data.remote.BibleTranslationsService
import com.example.data.remote.EbdSourceUpdater
import com.example.data.remote.GeminiStudyService
import com.example.data.remote.LexiconEntryPtBr
import com.example.data.remote.SchoolsAnalysisLens
import com.example.data.remote.SchoolsExegesis
import com.example.data.remote.SpeechLanguage
import com.example.data.remote.SpeechRequest
import com.example.data.remote.StructuredExegesis
import com.example.data.remote.VerseAnalysisFocus
import com.example.data.repository.ScriptureRepository
import com.example.ui.screens.EbdLessonFullTextState
import com.example.ui.screens.EbdLoadedVerse
import com.example.ui.screens.EbdSourceUiState
import com.example.ui.theme.ReaderThemeMode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.ConcurrentHashMap

private const val AI_TAG = "BibliaAiViewModel"

data class BookmarkedEntry(
    val passage: Passage,
    val verse: Verse,
    val marker: VerseMarkerEntity
)

sealed interface VerseAnalysisUiState {
    data object Idle : VerseAnalysisUiState
    data object Loading : VerseAnalysisUiState
    data class Streaming(val text: String) : VerseAnalysisUiState
    data class Success(val text: String) : VerseAnalysisUiState
    data class StructuredExegesisSuccess(val exegesis: StructuredExegesis) : VerseAnalysisUiState
    data class StructuredSchoolsSuccess(val exegesis: SchoolsExegesis) : VerseAnalysisUiState
    data class Error(val message: String) : VerseAnalysisUiState
}

data class AiChatMessage(
    val id: Long,
    val isUser: Boolean,
    val text: String,
    val isStreaming: Boolean = false
)

data class AiChatUiState(
    val messages: List<AiChatMessage> = emptyList(),
    val isLoading: Boolean = false,
    val isStreaming: Boolean = false,
    val errorMessage: String? = null,
    val lastFailedPrompt: String? = null
)

sealed interface ChapterTranslationState {
    data object Idle : ChapterTranslationState
    data class Translating(val done: Int, val total: Int) : ChapterTranslationState
    data class Ready(val fromCache: Boolean, val showingOriginal: Boolean) : ChapterTranslationState
    data class Error(val message: String) : ChapterTranslationState
}

sealed interface RemoteCatalogUiState {
    data object Idle : RemoteCatalogUiState
    data object Loading : RemoteCatalogUiState
    data class Success(val translations: List<RemoteTranslationSummary>) : RemoteCatalogUiState
    data class Error(val message: String) : RemoteCatalogUiState
}

class BibliaViewModel(application: Application) : AndroidViewModel(application) {
    private val database = BibliaDatabase.getInstance(application)
    private val preferences = ReaderPreferences(application)
    private val fullBibleStore = FullBibleStore(application)
    private val translationsService = BibleTranslationsService(application)
    private val ptBrChapterCache = PtBrChapterCache(application)
    private val geminiStudyService = GeminiStudyService()
    private val audioPlayer = BibleAudioPlayer(application)
    val repository = ScriptureRepository(
        database.verseMarkerDao(),
        preferences,
        fullBibleStore,
        translationsService
    )

    val audioState: StateFlow<AudioPlaybackState> = audioPlayer.state

    val allBooks: List<BibleBook> = BibleCatalog.books
    val allPassages: List<Passage> = repository.allPassages
    val curatedChaptersByBook: Map<Int, Set<Int>> = repository.curatedChaptersByBook
    val hebrewAlphabet: List<AlphabetEntry> = repository.hebrewAlphabet
    val greekAlphabet: List<AlphabetEntry> = repository.greekAlphabet
    val featuredVerse: Pair<Passage, Verse> = repository.getFeaturedVerse()

    val settings: StateFlow<ReaderSettings> = repository.settings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ReaderSettings()
    )

    val markersByVerseId: StateFlow<Map<String, VerseMarkerEntity>> = repository.markersByVerseId.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyMap()
    )

    private val _totalVersesCount = MutableStateFlow(31279)
    val totalVersesCount: StateFlow<Int> = _totalVersesCount.asStateFlow()

    private val _selectedLibraryFilter = MutableStateFlow<Testament?>(null)
    val selectedLibraryFilter: StateFlow<Testament?> = _selectedLibraryFilter.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<SearchHit>>(emptyList())
    val searchResults: StateFlow<List<SearchHit>> = _searchResults.asStateFlow()

    private val _searchTotalMatches = MutableStateFlow(0)
    val searchTotalMatches: StateFlow<Int> = _searchTotalMatches.asStateFlow()

    private val _wordMatchMode = MutableStateFlow(WordMatchMode.EXACT_WORD)
    val wordMatchMode: StateFlow<WordMatchMode> = _wordMatchMode.asStateFlow()

    private val _searchTestamentFilter = MutableStateFlow<Testament?>(null)
    val searchTestamentFilter: StateFlow<Testament?> = _searchTestamentFilter.asStateFlow()

    private val _searchBookFilter = MutableStateFlow<Int?>(null)
    val searchBookFilter: StateFlow<Int?> = _searchBookFilter.asStateFlow()

    private val _searchLanguageScope = MutableStateFlow(SearchLanguageScope.AUTO)
    val searchLanguageScope: StateFlow<SearchLanguageScope> = _searchLanguageScope.asStateFlow()

    private val _wordCountSummary = MutableStateFlow<WordCountSummary?>(null)
    val wordCountSummary: StateFlow<WordCountSummary?> = _wordCountSummary.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    private val _bookmarksFilter = MutableStateFlow<Testament?>(null)
    val bookmarksFilter: StateFlow<Testament?> = _bookmarksFilter.asStateFlow()

    private val _bookmarkedEntries = MutableStateFlow<List<BookmarkedEntry>>(emptyList())
    val bookmarkedEntries: StateFlow<List<BookmarkedEntry>> = _bookmarkedEntries.asStateFlow()

    private val _verseAnalysisState = MutableStateFlow<VerseAnalysisUiState>(VerseAnalysisUiState.Idle)
    val verseAnalysisState: StateFlow<VerseAnalysisUiState> = _verseAnalysisState.asStateFlow()

    private val _verseAnalysisFocus = MutableStateFlow(VerseAnalysisFocus.BY_WORD_CLASS)
    val verseAnalysisFocus: StateFlow<VerseAnalysisFocus> = _verseAnalysisFocus.asStateFlow()

    private val _schoolsAnalysisLens = MutableStateFlow(SchoolsAnalysisLens.ALL)
    val schoolsAnalysisLens: StateFlow<SchoolsAnalysisLens> = _schoolsAnalysisLens.asStateFlow()

    private val _chapterCulturalState = MutableStateFlow<VerseAnalysisUiState>(VerseAnalysisUiState.Idle)
    val chapterCulturalState: StateFlow<VerseAnalysisUiState> = _chapterCulturalState.asStateFlow()

    private val _aiChatState = MutableStateFlow(AiChatUiState())
    val aiChatState: StateFlow<AiChatUiState> = _aiChatState.asStateFlow()

    private val _chapterTranslations = MutableStateFlow<Map<String, Map<Int, String>>>(emptyMap())
    val chapterTranslations: StateFlow<Map<String, Map<Int, String>>> = _chapterTranslations.asStateFlow()

    private val _chapterTranslationState = MutableStateFlow<ChapterTranslationState>(ChapterTranslationState.Idle)
    val chapterTranslationState: StateFlow<ChapterTranslationState> = _chapterTranslationState.asStateFlow()

    private val _showOriginalSourceForChapter = MutableStateFlow<Set<String>>(emptySet())
    val showOriginalSourceForChapter: StateFlow<Set<String>> = _showOriginalSourceForChapter.asStateFlow()

    private val _masoreticChapterData = MutableStateFlow<Map<Int, MasoreticVerseData>>(emptyMap())
    val masoreticChapterData: StateFlow<Map<Int, MasoreticVerseData>> = _masoreticChapterData.asStateFlow()

    private val _masoreticBookSummaries = MutableStateFlow<List<MasoreticBookSummary>>(emptyList())
    val masoreticBookSummaries: StateFlow<List<MasoreticBookSummary>> = _masoreticBookSummaries.asStateFlow()

    private val _ketivQereVerses = MutableStateFlow<List<KetivQereVerseRef>>(emptyList())
    val ketivQereVerses: StateFlow<List<KetivQereVerseRef>> = _ketivQereVerses.asStateFlow()

    private val _masoreticHubSelectedBook = MutableStateFlow<Int?>(null)
    val masoreticHubSelectedBook: StateFlow<Int?> = _masoreticHubSelectedBook.asStateFlow()

    private val _masoreticHubLoading = MutableStateFlow(false)
    val masoreticHubLoading: StateFlow<Boolean> = _masoreticHubLoading.asStateFlow()

    private val _masoreticPreviewVerse = MutableStateFlow<MasoreticVerseData?>(null)
    val masoreticPreviewVerse: StateFlow<MasoreticVerseData?> = _masoreticPreviewVerse.asStateFlow()

    val oldTestamentCount: Int = BibleCatalog.otBooksCount
    val newTestamentCount: Int = BibleCatalog.ntBooksCount
    val apocryphaCount: Int = BibleCatalog.apocryphaBooksCount
    val otChaptersCount: Int = BibleCatalog.otChaptersCount
    val ntChaptersCount: Int = BibleCatalog.ntChaptersCount
    val apocryphaChaptersCount: Int = BibleCatalog.apocryphaChaptersCount
    val totalChaptersCount: Int = BibleCatalog.TOTAL_CHAPTERS

    private var searchJob: Job? = null
    private var verseAnalysisJob: Job? = null
    private var chapterCulturalJob: Job? = null
    private var aiChatJob: Job? = null
    private var audioJob: Job? = null
    private var translationJob: Job? = null
    private var activeTranslationPassageId: String? = null
    private var nextMessageId = 1L
    private val lexiconPtCache = ConcurrentHashMap<String, LexiconEntryPtBr>()
    private val chapterCulturalCache = ConcurrentHashMap<String, String>()
    private val exegesisByClassCache = ConcurrentHashMap<String, StructuredExegesis>()
    private val schoolsExegesisCache = ConcurrentHashMap<String, SchoolsExegesis>()

    init {
        viewModelScope.launch {
            _totalVersesCount.value = repository.warmupFullBible()
        }
        viewModelScope.launch {
            combine(markersByVerseId, _bookmarksFilter) { markers, filter ->
                markers.values.sortedByDescending { it.updatedAt } to filter
            }.collect { (sortedMarkers, filter) ->
                val resolved = sortedMarkers.mapNotNull { marker ->
                    val pair = repository.resolveVerseWithPassage(marker.verseId) ?: return@mapNotNull null
                    if (filter != null && pair.first.testament != filter) return@mapNotNull null
                    BookmarkedEntry(pair.first, pair.second, marker)
                }
                _bookmarkedEntries.value = resolved
            }
        }
    }

    fun setLibraryFilter(testament: Testament?) {
        _selectedLibraryFilter.value = testament
    }

    fun setBookmarksFilter(testament: Testament?) {
        _bookmarksFilter.value = testament
    }

    fun updateSearchQuery(query: String) {
        val changed = query != _searchQuery.value
        _searchQuery.value = query
        if (changed && _searchBookFilter.value != null) {
            _searchBookFilter.value = null
        }
        executeSearch(
            query = query,
            matchMode = _wordMatchMode.value,
            testamentFilter = _searchTestamentFilter.value,
            bookFilter = _searchBookFilter.value,
            languageScope = _searchLanguageScope.value,
            immediate = false
        )
    }

    fun setWordMatchMode(mode: WordMatchMode) {
        if (_wordMatchMode.value == mode) return
        _wordMatchMode.value = mode
        executeSearch(
            query = _searchQuery.value,
            matchMode = mode,
            testamentFilter = _searchTestamentFilter.value,
            bookFilter = _searchBookFilter.value,
            languageScope = _searchLanguageScope.value,
            immediate = true
        )
    }

    fun setSearchLanguageScope(scope: SearchLanguageScope) {
        val currentScope = _searchLanguageScope.value
        val nextScope = if (
            (scope == SearchLanguageScope.GREEK_NT && currentScope == SearchLanguageScope.GREEK_NT) ||
            (scope == SearchLanguageScope.HEBREW_OT && currentScope == SearchLanguageScope.HEBREW_OT)
        ) {
            SearchLanguageScope.AUTO
        } else {
            scope
        }
        _searchLanguageScope.value = nextScope
        val nextTestament = when {
            nextScope == SearchLanguageScope.GREEK_NT -> Testament.NEW
            nextScope == SearchLanguageScope.HEBREW_OT -> Testament.OLD
            currentScope == SearchLanguageScope.GREEK_NT && _searchTestamentFilter.value == Testament.NEW -> null
            currentScope == SearchLanguageScope.HEBREW_OT && _searchTestamentFilter.value == Testament.OLD -> null
            else -> _searchTestamentFilter.value
        }
        _searchTestamentFilter.value = nextTestament
        val currentBook = _searchBookFilter.value?.let { BibleCatalog.getBook(it) }
        val nextBookFilter = when {
            nextScope == SearchLanguageScope.GREEK_NT && currentBook?.testament == Testament.OLD -> null
            nextScope == SearchLanguageScope.HEBREW_OT && currentBook?.testament == Testament.NEW -> null
            else -> _searchBookFilter.value
        }
        _searchBookFilter.value = nextBookFilter
        executeSearch(
            query = _searchQuery.value,
            matchMode = _wordMatchMode.value,
            testamentFilter = nextTestament,
            bookFilter = nextBookFilter,
            languageScope = nextScope,
            immediate = true
        )
    }

    fun setSearchTestamentFilter(testament: Testament?) {
        _searchTestamentFilter.value = testament
        if (testament == Testament.OLD && _searchLanguageScope.value == SearchLanguageScope.GREEK_NT) {
            _searchLanguageScope.value = SearchLanguageScope.AUTO
        } else if (testament == Testament.NEW && _searchLanguageScope.value == SearchLanguageScope.HEBREW_OT) {
            _searchLanguageScope.value = SearchLanguageScope.AUTO
        }
        val currentBook = _searchBookFilter.value?.let { BibleCatalog.getBook(it) }
        val nextBookFilter = if (testament != null && currentBook != null && currentBook.testament != testament) {
            null
        } else {
            _searchBookFilter.value
        }
        _searchBookFilter.value = nextBookFilter
        executeSearch(
            query = _searchQuery.value,
            matchMode = _wordMatchMode.value,
            testamentFilter = testament,
            bookFilter = nextBookFilter,
            languageScope = _searchLanguageScope.value,
            immediate = true
        )
    }

    fun setSearchBookFilter(bookOrder: Int?) {
        val next = if (bookOrder != null && _searchBookFilter.value == bookOrder) null else bookOrder
        _searchBookFilter.value = next
        executeSearch(
            query = _searchQuery.value,
            matchMode = _wordMatchMode.value,
            testamentFilter = _searchTestamentFilter.value,
            bookFilter = next,
            languageScope = _searchLanguageScope.value,
            immediate = true
        )
    }

    fun searchWordOccurrences(term: String) {
        val cleaned = term.trim()
        _searchQuery.value = cleaned
        _searchLanguageScope.value = SearchLanguageScope.AUTO
        _searchTestamentFilter.value = null
        _searchBookFilter.value = null
        executeSearch(
            query = cleaned,
            matchMode = _wordMatchMode.value,
            testamentFilter = null,
            bookFilter = null,
            languageScope = SearchLanguageScope.AUTO,
            immediate = true
        )
    }

    private fun executeSearch(
        query: String,
        matchMode: WordMatchMode,
        testamentFilter: Testament?,
        bookFilter: Int?,
        languageScope: SearchLanguageScope,
        immediate: Boolean
    ) {
        searchJob?.cancel()
        val trimmed = query.trim()
        if (trimmed.length < 2) {
            _searchResults.value = emptyList()
            _searchTotalMatches.value = 0
            _wordCountSummary.value = null
            _isSearching.value = false
            return
        }
        searchJob = viewModelScope.launch {
            _isSearching.value = true
            if (!immediate) {
                delay(220)
            }
            val result = repository.searchFullBible(
                query = trimmed,
                matchMode = matchMode,
                testamentFilter = testamentFilter,
                bookOrderFilter = bookFilter,
                languageScope = languageScope
            )
            val summary = result.summary
            val validBookFilter = if (bookFilter != null && summary != null && summary.bookCounts.none { it.bookOrder == bookFilter }) {
                null
            } else {
                bookFilter
            }
            if (validBookFilter != bookFilter) {
                _searchBookFilter.value = null
                val refreshed = repository.searchFullBible(
                    query = trimmed,
                    matchMode = matchMode,
                    testamentFilter = testamentFilter,
                    bookOrderFilter = null,
                    languageScope = languageScope
                )
                _searchResults.value = refreshed.hits
                _searchTotalMatches.value = refreshed.totalMatches
                _wordCountSummary.value = refreshed.summary
            } else {
                _searchResults.value = result.hits
                _searchTotalMatches.value = result.totalMatches
                _wordCountSummary.value = summary
            }
            _isSearching.value = false
        }
    }

    fun analyzeVerse(
        passage: Passage,
        verse: Verse,
        focus: VerseAnalysisFocus = _verseAnalysisFocus.value,
        schoolsLens: SchoolsAnalysisLens = _schoolsAnalysisLens.value
    ) {
        verseAnalysisJob?.cancel()
        _verseAnalysisFocus.value = focus
        if (focus == VerseAnalysisFocus.THEOLOGICAL_SCHOOLS) {
            _schoolsAnalysisLens.value = schoolsLens
        }
        val schoolsCacheKey = "${verse.id}:${schoolsLens.name}"

        if (focus == VerseAnalysisFocus.BY_WORD_CLASS) {
            exegesisByClassCache[verse.id]?.let { cached ->
                _verseAnalysisState.value = VerseAnalysisUiState.StructuredExegesisSuccess(cached)
                return
            }
        } else if (focus == VerseAnalysisFocus.THEOLOGICAL_SCHOOLS) {
            schoolsExegesisCache[schoolsCacheKey]?.let { cached ->
                _verseAnalysisState.value = VerseAnalysisUiState.StructuredSchoolsSuccess(cached)
                return
            }
        }

        _verseAnalysisState.value = VerseAnalysisUiState.Loading

        verseAnalysisJob = viewModelScope.launch {
            try {
                when (focus) {
                    VerseAnalysisFocus.BY_WORD_CLASS -> {
                        val structured = geminiStudyService.analyzeExegesisByWordClass(
                            passage = passage,
                            verse = verse
                        )
                        exegesisByClassCache[verse.id] = structured
                        _verseAnalysisState.value = VerseAnalysisUiState.StructuredExegesisSuccess(structured)
                    }
                    VerseAnalysisFocus.THEOLOGICAL_SCHOOLS -> {
                        val schools = geminiStudyService.analyzeExegesisBySchools(
                            passage = passage,
                            verse = verse,
                            lens = schoolsLens
                        )
                        schoolsExegesisCache[schoolsCacheKey] = schools
                        _verseAnalysisState.value = VerseAnalysisUiState.StructuredSchoolsSuccess(schools)
                    }
                    else -> {
                        val fullText = geminiStudyService.analyzeVerseStream(
                            passage = passage,
                            verse = verse,
                            focus = focus,
                            onResetToLoading = {
                                _verseAnalysisState.value = VerseAnalysisUiState.Loading
                            },
                            onAccumulatedText = { accumulated ->
                                _verseAnalysisState.value = VerseAnalysisUiState.Streaming(accumulated)
                            }
                        )
                        if (fullText.isNotBlank()) {
                            _verseAnalysisState.value = VerseAnalysisUiState.Success(fullText)
                        } else {
                            _verseAnalysisState.value = VerseAnalysisUiState.Error(
                                "O modelo retornou uma resposta vazia. Tente novamente."
                            )
                        }
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(AI_TAG, "Verse analysis timed out after fallback attempt", e)
                _verseAnalysisState.value = VerseAnalysisUiState.Error(
                    "A análise excedeu o tempo limite. Verifique sua conexão e tente novamente."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(AI_TAG, "Verse analysis failed", e)
                _verseAnalysisState.value = VerseAnalysisUiState.Error(
                    e.localizedMessage ?: "Não foi possível concluir a análise com IA."
                )
            }
        }
    }

    fun clearVerseAnalysis() {
        verseAnalysisJob?.cancel()
        _verseAnalysisState.value = VerseAnalysisUiState.Idle
    }

    fun analyzeChapterCulturalContext(passage: Passage, forceRefresh: Boolean = false) {
        chapterCulturalJob?.cancel()
        if (!forceRefresh) {
            chapterCulturalCache[passage.id]?.let { cached ->
                _chapterCulturalState.value = VerseAnalysisUiState.Success(cached)
                return
            }
        }
        _chapterCulturalState.value = VerseAnalysisUiState.Loading
        chapterCulturalJob = viewModelScope.launch {
            try {
                val fullText = geminiStudyService.analyzeChapterCulturalContextStream(
                    passage = passage,
                    onResetToLoading = {
                        _chapterCulturalState.value = VerseAnalysisUiState.Loading
                    },
                    onAccumulatedText = { accumulated ->
                        _chapterCulturalState.value = VerseAnalysisUiState.Streaming(accumulated)
                    }
                )
                if (fullText.isNotBlank()) {
                    chapterCulturalCache[passage.id] = fullText
                    _chapterCulturalState.value = VerseAnalysisUiState.Success(fullText)
                } else {
                    _chapterCulturalState.value = VerseAnalysisUiState.Error(
                        "O modelo retornou uma resposta vazia. Tente novamente."
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(AI_TAG, "Chapter cultural context timed out", e)
                _chapterCulturalState.value = VerseAnalysisUiState.Error(
                    "A análise cultural excedeu o tempo limite. Tente novamente."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(AI_TAG, "Chapter cultural context failed", e)
                _chapterCulturalState.value = VerseAnalysisUiState.Error(
                    e.localizedMessage ?: "Não foi possível carregar o contexto cultural deste capítulo."
                )
            }
        }
    }

    fun clearChapterCulturalContext() {
        chapterCulturalJob?.cancel()
        _chapterCulturalState.value = VerseAnalysisUiState.Idle
    }

    fun sendAiChatMessage(rawPrompt: String) {
        val prompt = rawPrompt.trim()
        if (prompt.isEmpty() || _aiChatState.value.isLoading || _aiChatState.value.isStreaming) {
            return
        }

        val completedHistory = _aiChatState.value.messages
            .filter { !it.isStreaming && it.text.isNotBlank() }
            .map { msg ->
                AiChatTurn(
                    role = if (msg.isUser) "user" else "model",
                    text = msg.text
                )
            }

        val userMsg = AiChatMessage(
            id = nextMessageId++,
            isUser = true,
            text = prompt
        )
        val assistantMsgId = nextMessageId++

        _aiChatState.update { state ->
            state.copy(
                messages = state.messages + userMsg,
                isLoading = true,
                isStreaming = false,
                errorMessage = null,
                lastFailedPrompt = null
            )
        }

        aiChatJob?.cancel()
        aiChatJob = viewModelScope.launch {
            try {
                val replyText = geminiStudyService.sendChatTurnStream(
                    history = completedHistory,
                    userMessage = prompt,
                    onResetToLoading = {
                        _aiChatState.update { state ->
                            state.copy(
                                messages = state.messages.filterNot { it.id == assistantMsgId },
                                isLoading = true,
                                isStreaming = false
                            )
                        }
                    },
                    onAccumulatedText = { accumulated ->
                        _aiChatState.update { state ->
                            val hasAssistant = state.messages.any { it.id == assistantMsgId }
                            val updatedMessages = if (hasAssistant) {
                                state.messages.map { msg ->
                                    if (msg.id == assistantMsgId) {
                                        msg.copy(text = accumulated, isStreaming = true)
                                    } else {
                                        msg
                                    }
                                }
                            } else {
                                state.messages + AiChatMessage(
                                    id = assistantMsgId,
                                    isUser = false,
                                    text = accumulated,
                                    isStreaming = true
                                )
                            }
                            state.copy(
                                messages = updatedMessages,
                                isLoading = false,
                                isStreaming = true
                            )
                        }
                    }
                )

                if (replyText.isNotBlank()) {
                    _aiChatState.update { state ->
                        val hasAssistant = state.messages.any { it.id == assistantMsgId }
                        val finalized = if (hasAssistant) {
                            state.messages.map { msg ->
                                if (msg.id == assistantMsgId) {
                                    msg.copy(text = replyText, isStreaming = false)
                                } else {
                                    msg
                                }
                            }
                        } else {
                            state.messages + AiChatMessage(
                                id = assistantMsgId,
                                isUser = false,
                                text = replyText,
                                isStreaming = false
                            )
                        }
                        state.copy(
                            messages = finalized,
                            isLoading = false,
                            isStreaming = false,
                            errorMessage = null,
                            lastFailedPrompt = null
                        )
                    }
                } else {
                    _aiChatState.update { state ->
                        state.copy(
                            messages = state.messages.filterNot { it.id == assistantMsgId },
                            isLoading = false,
                            isStreaming = false,
                            errorMessage = "O modelo retornou uma resposta vazia. Tente novamente.",
                            lastFailedPrompt = prompt
                        )
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(AI_TAG, "AI chat timed out after fallback attempt", e)
                _aiChatState.update { state ->
                    state.copy(
                        messages = state.messages.filterNot { it.id == assistantMsgId },
                        isLoading = false,
                        isStreaming = false,
                        errorMessage = "A resposta excedeu o tempo limite. Tente novamente.",
                        lastFailedPrompt = prompt
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(AI_TAG, "AI chat generation failed", e)
                _aiChatState.update { state ->
                    state.copy(
                        messages = state.messages.filterNot { it.id == assistantMsgId },
                        isLoading = false,
                        isStreaming = false,
                        errorMessage = e.localizedMessage ?: "Falha ao consultar o Gemini.",
                        lastFailedPrompt = prompt
                    )
                }
            }
        }
    }

    fun retryLastAiChatMessage() {
        val failedPrompt = _aiChatState.value.lastFailedPrompt ?: return
        // Remove the trailing duplicate user message before retrying
        _aiChatState.update { state ->
            val trimmedMessages = if (state.messages.lastOrNull()?.let { it.isUser && it.text == failedPrompt } == true) {
                state.messages.dropLast(1)
            } else {
                state.messages
            }
            state.copy(
                messages = trimmedMessages,
                errorMessage = null,
                lastFailedPrompt = null
            )
        }
        sendAiChatMessage(failedPrompt)
    }

    fun clearAiChat() {
        aiChatJob?.cancel()
        _aiChatState.value = AiChatUiState()
    }

    fun markPassageOpened(passageId: String) {
        viewModelScope.launch {
            repository.setLastPassageId(passageId)
        }
    }

    fun getPassage(passageId: String): Passage? = repository.getPassage(passageId)

    suspend fun loadFullChapter(passageId: String): Passage? = repository.loadFullChapter(passageId)

    private val verseNumbersCache = mutableMapOf<Pair<Int, Int>, List<Int>>()

    suspend fun getVerseNumbers(bookOrder: Int, chapter: Int): List<Int> {
        val key = bookOrder to chapter
        verseNumbersCache[key]?.let { if (it.isNotEmpty()) return it }
        val loaded = repository.getVerseNumbers(bookOrder, chapter)
        if (loaded.isNotEmpty()) {
            verseNumbersCache[key] = loaded
        }
        return loaded
    }

    suspend fun fetchLexiconEntryPtBr(
        word: InterlinearWord,
        testament: Testament
    ): Result<LexiconEntryPtBr> {
        val cacheKey = "${word.strongCode.trim().uppercase()}:${word.original.trim()}"
        lexiconPtCache[cacheKey]?.let { return Result.success(it) }

        return try {
            val rawRef = if (Regex("^[HG]\\d{1,4}$").matches(word.strongCode.trim().uppercase())) {
                withTimeoutOrNull(4_000L) {
                    repository.fetchStrongDefinition(word.strongCode)
                }
            } else {
                null
            }
            val entry = geminiStudyService.lookupLexiconPtBr(
                word = word,
                testament = testament,
                rawReferenceEn = rawRef
            )
            lexiconPtCache[cacheKey] = entry
            Result.success(entry)
        } catch (e: TimeoutCancellationException) {
            Log.e(AI_TAG, "Lexicon PT-BR lookup timed out for ${word.strongCode}", e)
            Result.failure(
                IllegalStateException("A consulta lexical excedeu o tempo limite. Tente novamente.")
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(AI_TAG, "Lexicon PT-BR lookup failed for ${word.strongCode}", e)
            Result.failure(
                IllegalStateException(
                    e.localizedMessage ?: "Não foi possível consultar o léxico em Português (BR)."
                )
            )
        }
    }

    fun getAdjacentPassageIds(passageId: String): Pair<String?, String?> =
        repository.getAdjacentPassageIds(passageId)

    fun toggleBookmark(verseId: String) {
        viewModelScope.launch {
            repository.toggleBookmark(verseId)
        }
    }

    fun setHighlight(verseId: String, color: HighlightColor) {
        viewModelScope.launch {
            repository.setHighlight(verseId, color)
        }
    }

    fun removeMarker(verseId: String) {
        viewModelScope.launch {
            repository.removeMarker(verseId)
        }
    }

    fun setThemeMode(mode: ReaderThemeMode) {
        viewModelScope.launch { repository.setThemeMode(mode) }
    }

    fun setDisplayMode(mode: DisplayMode) {
        viewModelScope.launch { repository.setDisplayMode(mode) }
    }

    fun setFontScale(scale: Float) {
        viewModelScope.launch { repository.setFontScale(scale) }
    }

    fun setShowOriginalScript(show: Boolean) {
        viewModelScope.launch { repository.setShowOriginalScript(show) }
    }

    fun setShowStudyNotes(show: Boolean) {
        viewModelScope.launch { repository.setShowStudyNotes(show) }
    }

    fun setHebrewPronunciation(style: HebrewPronunciationStyle) {
        viewModelScope.launch { repository.setHebrewPronunciation(style) }
    }

    fun setGreekPronunciation(style: GreekPronunciationStyle) {
        viewModelScope.launch { repository.setGreekPronunciation(style) }
    }

    fun setPronunciationTextMode(mode: PronunciationTextMode) {
        viewModelScope.launch { repository.setPronunciationTextMode(mode) }
    }

    fun setVoiceEngineMode(mode: VoiceEngineMode) {
        viewModelScope.launch { repository.setVoiceEngineMode(mode) }
    }

    fun setSpeechRate(rate: Float) {
        viewModelScope.launch { repository.setSpeechRate(rate) }
    }

    fun setMasoreticDisplayMode(mode: MasoreticDisplayMode) {
        viewModelScope.launch { repository.setMasoreticDisplayMode(mode) }
    }

    fun setPronunciationViewMode(mode: PronunciationViewMode) {
        viewModelScope.launch {
            repository.setPronunciationViewMode(mode)
            when (mode) {
                PronunciationViewMode.SEPHARDIC -> repository.setHebrewPronunciation(HebrewPronunciationStyle.SEPHARDIC_MODERN)
                PronunciationViewMode.TIBERIAN -> repository.setHebrewPronunciation(HebrewPronunciationStyle.TIBERIAN_CLASSICAL)
                PronunciationViewMode.BOTH -> Unit
            }
        }
    }

    private var masoreticChapterJob: Job? = null

    fun loadMasoreticChapter(passage: Passage) {
        masoreticChapterJob?.cancel()
        if (passage.testament != Testament.OLD || passage.bookOrder !in 1..39) {
            _masoreticChapterData.value = emptyMap()
            return
        }
        _masoreticChapterData.value = emptyMap()
        masoreticChapterJob = viewModelScope.launch {
            _masoreticChapterData.value = repository.loadMasoreticChapter(passage.bookOrder, passage.chapter)
        }
    }

    fun loadMasoreticHub(bookOrder: Int? = _masoreticHubSelectedBook.value) {
        _masoreticHubSelectedBook.value = bookOrder
        viewModelScope.launch {
            _masoreticHubLoading.value = true
            if (_masoreticBookSummaries.value.isEmpty()) {
                _masoreticBookSummaries.value = repository.loadMasoreticBookSummaries()
            }
            if (_masoreticPreviewVerse.value == null) {
                _masoreticPreviewVerse.value = repository.loadMasoreticPreview(1, 1, 1)
            }
            _ketivQereVerses.value = repository.loadKetivQereVerses(bookOrder = bookOrder, limit = 120)
            _masoreticHubLoading.value = false
        }
    }

    fun speakHebrewTradition(
        targetId: String,
        title: String,
        hebrewText: String,
        style: HebrewPronunciationStyle,
        usePauses: Boolean = true,
        slowMode: Boolean = false
    ) {
        val s = settings.value
        val phonetic = if (usePauses && MasoreticProcessor.hasTeamim(hebrewText)) {
            MasoreticProcessor.pronounceWithPauses(hebrewText, style)
        } else {
            PhoneticPronunciationEngine.pronounceHebrew(hebrewText, style)
        }
        playSpeechRequest(
            SpeechRequest(
                targetId = targetId,
                title = title,
                language = SpeechLanguage.ORIGINAL_HEBREW,
                originalText = hebrewText,
                phoneticPtText = phonetic,
                hebrewStyle = style,
                greekStyle = s.greekPronunciation,
                speechRate = if (slowMode) 0.72f else s.speechRate,
                voiceEngineMode = s.voiceEngineMode
            )
        )
    }

    fun cycleSpeechRate() {
        val current = settings.value.speechRate
        val next = when {
            current < 0.9f -> 1.0f
            current < 1.15f -> 1.25f
            else -> 0.75f
        }
        setSpeechRate(next)
        val active = audioState.value
        if ((active.status == AudioStatus.PLAYING || active.status == AudioStatus.LOADING) && active.lastRequest != null) {
            playSpeechRequest(active.lastRequest.copy(speechRate = next), allowToggleOff = false)
        }
    }

    fun speakVerseOriginal(passage: Passage, verse: Verse) {
        val s = settings.value
        val targetId = "verse:${verse.id}:orig"
        val phonetic = PhoneticPronunciationEngine.pronounce(
            originalText = verse.originalText,
            testament = passage.testament,
            hebrewStyle = s.hebrewPronunciation,
            greekStyle = s.greekPronunciation
        )
        val langLabel = if (passage.testament == Testament.OLD) "Hebraico" else "Grego"
        playSpeechRequest(
            SpeechRequest(
                targetId = targetId,
                title = "${passage.bookNamePt} ${passage.chapter}:${verse.number} · $langLabel",
                language = if (passage.testament == Testament.OLD) {
                    SpeechLanguage.ORIGINAL_HEBREW
                } else {
                    SpeechLanguage.ORIGINAL_GREEK
                },
                originalText = verse.originalText,
                phoneticPtText = phonetic,
                portugueseText = verse.ptBrText,
                hebrewStyle = s.hebrewPronunciation,
                greekStyle = s.greekPronunciation,
                speechRate = s.speechRate,
                voiceEngineMode = s.voiceEngineMode
            )
        )
    }

    fun speakVersePortuguese(passage: Passage, verse: Verse) {
        val s = settings.value
        val targetId = "verse:${verse.id}:pt"
        playSpeechRequest(
            SpeechRequest(
                targetId = targetId,
                title = "${passage.bookNamePt} ${passage.chapter}:${verse.number} · PT-BR",
                language = SpeechLanguage.PORTUGUESE_BR,
                originalText = verse.originalText,
                phoneticPtText = "",
                portugueseText = verse.ptBrText,
                hebrewStyle = s.hebrewPronunciation,
                greekStyle = s.greekPronunciation,
                speechRate = s.speechRate,
                voiceEngineMode = s.voiceEngineMode
            )
        )
    }

    fun speakWord(word: InterlinearWord, testament: Testament, slowMode: Boolean = false) {
        val s = settings.value
        val suffix = if (slowMode) "slow" else "norm"
        val targetId = "word:${word.strongCode}:${word.original}:$suffix"
        val phonetic = PhoneticPronunciationEngine.pronounce(
            originalText = word.original,
            testament = testament,
            hebrewStyle = s.hebrewPronunciation,
            greekStyle = s.greekPronunciation
        )
        playSpeechRequest(
            SpeechRequest(
                targetId = targetId,
                title = "${word.original} (${phonetic.ifBlank { word.transliteration }})",
                language = if (testament == Testament.OLD) {
                    SpeechLanguage.ORIGINAL_HEBREW
                } else {
                    SpeechLanguage.ORIGINAL_GREEK
                },
                originalText = word.original,
                phoneticPtText = phonetic,
                hebrewStyle = s.hebrewPronunciation,
                greekStyle = s.greekPronunciation,
                speechRate = if (slowMode) 0.72f else s.speechRate,
                voiceEngineMode = s.voiceEngineMode
            )
        )
    }

    fun speakAlphabetEntry(entry: AlphabetEntry, testament: Testament) {
        val s = settings.value
        val targetId = "letter:${testament.shortLabel}:${entry.name}"
        val phonetic = PhoneticPronunciationEngine.pronounce(
            originalText = entry.exampleOriginal,
            testament = testament,
            hebrewStyle = s.hebrewPronunciation,
            greekStyle = s.greekPronunciation
        )
        playSpeechRequest(
            SpeechRequest(
                targetId = targetId,
                title = "${entry.name} · ${entry.exampleOriginal}",
                language = if (testament == Testament.OLD) {
                    SpeechLanguage.ORIGINAL_HEBREW
                } else {
                    SpeechLanguage.ORIGINAL_GREEK
                },
                originalText = entry.exampleOriginal,
                phoneticPtText = phonetic.ifBlank { entry.exampleTranslit },
                hebrewStyle = s.hebrewPronunciation,
                greekStyle = s.greekPronunciation,
                speechRate = 0.85f,
                voiceEngineMode = s.voiceEngineMode
            )
        )
    }

    fun retryLastAudio() {
        val last = audioState.value.lastRequest ?: return
        val s = settings.value
        playSpeechRequest(
            last.copy(
                speechRate = s.speechRate,
                voiceEngineMode = s.voiceEngineMode,
                hebrewStyle = s.hebrewPronunciation,
                greekStyle = s.greekPronunciation
            ),
            allowToggleOff = false
        )
    }

    fun stopAudio() {
        audioJob?.cancel()
        audioPlayer.stop()
    }

    private fun playSpeechRequest(request: SpeechRequest, allowToggleOff: Boolean = true) {
        val current = audioState.value
        if (allowToggleOff &&
            current.targetId == request.targetId &&
            (current.status == AudioStatus.PLAYING || current.status == AudioStatus.LOADING)
        ) {
            stopAudio()
            return
        }
        audioJob?.cancel()
        audioJob = viewModelScope.launch {
            audioPlayer.speak(request)
        }
    }

    fun prepareChapterPtBr(passage: Passage, forceTranslate: Boolean = false) {
        if (!FullBibleStore.needsPtBrTranslation(passage.bookOrder)) {
            translationJob?.cancel()
            activeTranslationPassageId = null
            _chapterTranslationState.value = ChapterTranslationState.Idle
            return
        }

        if (!forceTranslate &&
            activeTranslationPassageId == passage.id &&
            translationJob?.isActive == true
        ) {
            return
        }

        translationJob?.cancel()
        activeTranslationPassageId = passage.id

        translationJob = viewModelScope.launch {
            val total = passage.verses.size
            val inMemory = _chapterTranslations.value[passage.id].orEmpty()
            val cached = if (inMemory.isNotEmpty()) {
                inMemory
            } else {
                ptBrChapterCache.load(passage.bookOrder, passage.chapter)
            }

            if (cached.isNotEmpty()) {
                _chapterTranslations.update { it + (passage.id to cached) }
            }

            val allTranslated = cached.size >= total && total > 0
            if (allTranslated && !forceTranslate) {
                _chapterTranslationState.value = ChapterTranslationState.Ready(
                    fromCache = true,
                    showingOriginal = passage.id in _showOriginalSourceForChapter.value
                )
                return@launch
            }

            _chapterTranslationState.value = ChapterTranslationState.Translating(
                done = cached.size.coerceAtMost(total),
                total = total
            )

            try {
                val translated = geminiStudyService.translateChapterToPtBr(
                    passage = passage,
                    existing = cached,
                    onProgress = { done, count, partial ->
                        _chapterTranslations.update { it + (passage.id to partial) }
                        if (activeTranslationPassageId == passage.id) {
                            _chapterTranslationState.value = ChapterTranslationState.Translating(
                                done = done,
                                total = count
                            )
                        }
                        if (partial.isNotEmpty()) {
                            ptBrChapterCache.save(passage.bookOrder, passage.chapter, partial)
                        }
                    }
                )
                if (translated.isNotEmpty()) {
                    _chapterTranslations.update { it + (passage.id to translated) }
                    ptBrChapterCache.save(passage.bookOrder, passage.chapter, translated)
                    if (activeTranslationPassageId == passage.id) {
                        _chapterTranslationState.value = ChapterTranslationState.Ready(
                            fromCache = false,
                            showingOriginal = passage.id in _showOriginalSourceForChapter.value
                        )
                    }
                } else if (activeTranslationPassageId == passage.id) {
                    _chapterTranslationState.value = ChapterTranslationState.Error(
                        "Não foi possível traduzir este capítulo agora. O texto original continua disponível."
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(AI_TAG, "Falha ao traduzir ${passage.id} para PT-BR", e)
                if (activeTranslationPassageId == passage.id) {
                    _chapterTranslationState.value = ChapterTranslationState.Error(
                        "Sem conexão ou erro ao traduzir para PT-BR. O texto original continua disponível."
                    )
                }
            }
        }
    }

    fun toggleShowOriginalForChapter(passageId: String) {
        var showingOriginalNow = false
        _showOriginalSourceForChapter.update { current ->
            if (passageId in current) {
                showingOriginalNow = false
                current - passageId
            } else {
                showingOriginalNow = true
                current + passageId
            }
        }
        val state = _chapterTranslationState.value
        if (state is ChapterTranslationState.Ready && activeTranslationPassageId == passageId) {
            _chapterTranslationState.value = state.copy(showingOriginal = showingOriginalNow)
        }
    }

    // ---- Bible Translations & Multi-Version Comparison ----

    private val _activeTranslationChapter = MutableStateFlow<Map<Int, String>>(emptyMap())
    val activeTranslationChapter: StateFlow<Map<Int, String>> = _activeTranslationChapter.asStateFlow()

    private val _activeTranslationLoading = MutableStateFlow(false)
    val activeTranslationLoading: StateFlow<Boolean> = _activeTranslationLoading.asStateFlow()

    private val _activeTranslationError = MutableStateFlow<String?>(null)
    val activeTranslationError: StateFlow<String?> = _activeTranslationError.asStateFlow()

    private val _verseComparisonEntries = MutableStateFlow<List<ComparedVerseEntry>>(emptyList())
    val verseComparisonEntries: StateFlow<List<ComparedVerseEntry>> = _verseComparisonEntries.asStateFlow()

    private val _ptTranslationVerseCounts = MutableStateFlow<Map<String, Int>>(emptyMap())
    val ptTranslationVerseCounts: StateFlow<Map<String, Int>> = _ptTranslationVerseCounts.asStateFlow()

    private val _cachedRemoteChapterCounts = MutableStateFlow<Map<String, Int>>(emptyMap())
    val cachedRemoteChapterCounts: StateFlow<Map<String, Int>> = _cachedRemoteChapterCounts.asStateFlow()

    private val _remoteCatalogState = MutableStateFlow<RemoteCatalogUiState>(RemoteCatalogUiState.Idle)
    val remoteCatalogState: StateFlow<RemoteCatalogUiState> = _remoteCatalogState.asStateFlow()

    private val _translationPreviews = MutableStateFlow<Map<String, String>>(emptyMap())
    val translationPreviews: StateFlow<Map<String, String>> = _translationPreviews.asStateFlow()

    private val _chapterCrossRefs = MutableStateFlow<Map<Int, List<ParallelReference>>>(emptyMap())
    val chapterCrossRefs: StateFlow<Map<Int, List<ParallelReference>>> = _chapterCrossRefs.asStateFlow()

    private val _activeVerseParallels = MutableStateFlow<List<ParallelReference>>(emptyList())
    val activeVerseParallels: StateFlow<List<ParallelReference>> = _activeVerseParallels.asStateFlow()

    private val _activeVerseParentheticals = MutableStateFlow<List<ParentheticalNote>>(emptyList())
    val activeVerseParentheticals: StateFlow<List<ParentheticalNote>> = _activeVerseParentheticals.asStateFlow()

    private var activeTranslationLoadJob: Job? = null
    private var comparisonJob: Job? = null
    private var remoteCatalogJob: Job? = null
    private var studyDetailsJob: Job? = null

    private var crossRefsJob: Job? = null

    fun loadCrossRefsForChapter(passage: Passage) {
        crossRefsJob?.cancel()
        _chapterCrossRefs.value = emptyMap()
        if (passage.bookOrder !in 1..66) {
            return
        }
        crossRefsJob = viewModelScope.launch {
            _chapterCrossRefs.value = repository.loadCrossRefsForChapter(
                bookOrder = passage.bookOrder,
                chapter = passage.chapter
            )
        }
    }

    fun loadVerseStudyDetails(passage: Passage, verse: Verse, activeText: String) {
        studyDetailsJob?.cancel()
        val rawRefs = _chapterCrossRefs.value[verse.number].orEmpty()
        _activeVerseParallels.value = rawRefs
        _activeVerseParentheticals.value = emptyList()
        studyDetailsJob = viewModelScope.launch {
            val activeTid = settings.value.activeTranslationId
            val enrichedRefs = repository.loadParallelVersesWithText(rawRefs, activeTid)
            _activeVerseParallels.value = enrichedRefs
            val notes = repository.loadParentheticalsForVerse(
                bookOrder = passage.bookOrder,
                chapter = passage.chapter,
                verseNumber = verse.number,
                activeText = activeText
            )
            _activeVerseParentheticals.value = notes
        }
    }

    fun clearVerseStudyDetails() {
        studyDetailsJob?.cancel()
        _activeVerseParallels.value = emptyList()
        _activeVerseParentheticals.value = emptyList()
    }

    fun setActiveTranslation(translationId: String) {
        viewModelScope.launch {
            repository.setActiveTranslationId(translationId)
        }
    }

    fun toggleComparisonTranslation(translationId: String) {
        viewModelScope.launch {
            val current = settings.value.comparisonTranslationIds
            val updated = if (translationId in current) current - translationId else current + translationId
            repository.setComparisonTranslationIds(updated)
        }
    }

    fun loadActiveTranslationForChapter(passage: Passage, translationId: String) {
        activeTranslationLoadJob?.cancel()
        _activeTranslationChapter.value = emptyMap()
        if (translationId == TranslationCatalog.PRIMARY_PT_ID) {
            _activeTranslationLoading.value = false
            _activeTranslationError.value = null
            return
        }

        val known = TranslationCatalog.findById(translationId)
        val isBundled = known?.isOfflineBundled == true
        activeTranslationLoadJob = viewModelScope.launch {
            _activeTranslationLoading.value = true
            _activeTranslationError.value = null
            if (isBundled) {
                val map = repository.loadPtTranslationChapter(
                    translationId = translationId,
                    bookOrder = passage.bookOrder,
                    chapter = passage.chapter
                )
                _activeTranslationChapter.value = map
                _activeTranslationError.value = if (map.isEmpty()) {
                    "Este livro não está disponível em ${known?.shortCode ?: translationId}. Exibindo tradução padrão."
                } else {
                    null
                }
            } else {
                val result = repository.fetchRemoteTranslationChapter(
                    translationId = translationId,
                    bookOrder = passage.bookOrder,
                    chapter = passage.chapter
                )
                result.onSuccess { map ->
                    _activeTranslationChapter.value = map
                    _activeTranslationError.value = null
                    _cachedRemoteChapterCounts.value = repository.getCachedRemoteChapterCounts()
                }.onFailure { err ->
                    _activeTranslationChapter.value = emptyMap()
                    _activeTranslationError.value = err.message ?: "Capítulo indisponível nesta versão."
                }
            }
            _activeTranslationLoading.value = false
        }
    }

    fun loadVerseComparisons(passage: Passage, verse: Verse) {
        comparisonJob?.cancel()
        val activeId = settings.value.activeTranslationId
        val selectedRemoteIds = settings.value.comparisonTranslationIds
            .filter { id -> TranslationCatalog.findById(id)?.isOfflineBundled != true }

        comparisonJob = viewModelScope.launch {
            val bundledTexts = repository.loadPtTranslationsForVerse(
                bookOrder = passage.bookOrder,
                chapter = passage.chapter,
                verseNumber = verse.number
            )

            val entries = mutableListOf<ComparedVerseEntry>()
            TranslationCatalog.bundledPortuguese.forEach { meta ->
                val txt = bundledTexts[meta.id]
                if (!txt.isNullOrBlank()) {
                    entries.add(
                        ComparedVerseEntry(
                            translationId = meta.id,
                            shortCode = meta.shortCode,
                            title = meta.name,
                            languageLabel = meta.languageLabel,
                            philosophyLabel = meta.philosophy.label,
                            licenseLabel = meta.licenseLabel,
                            text = txt,
                            isBundledOffline = true,
                            isActivePrimary = meta.id == activeId
                        )
                    )
                }
            }

            // Include selected remote/world translations as loading placeholders first
            selectedRemoteIds.forEach { rid ->
                val meta = TranslationCatalog.findById(rid)
                val short = meta?.shortCode ?: rid.uppercase().take(8)
                val title = meta?.name ?: rid
                val lang = meta?.languageLabel ?: "Internacional"
                val phil = meta?.philosophy?.label ?: "Aberta"
                val lic = meta?.licenseLabel ?: "Licença aberta"
                entries.add(
                    ComparedVerseEntry(
                        translationId = rid,
                        shortCode = short,
                        title = title,
                        languageLabel = lang,
                        philosophyLabel = phil,
                        licenseLabel = lic,
                        text = "",
                        isBundledOffline = false,
                        isActivePrimary = rid == activeId,
                        isLoading = true
                    )
                )
            }
            _verseComparisonEntries.value = entries

            if (selectedRemoteIds.isEmpty()) return@launch

            selectedRemoteIds.forEach { rid ->
                val res = repository.fetchRemoteTranslationChapter(
                    translationId = rid,
                    bookOrder = passage.bookOrder,
                    chapter = passage.chapter
                )
                _verseComparisonEntries.update { current ->
                    current.map { item ->
                        if (item.translationId != rid) item
                        else res.fold(
                            onSuccess = { chMap ->
                                val txt = chMap[verse.number].orEmpty()
                                item.copy(
                                    text = txt,
                                    isLoading = false,
                                    errorMessage = if (txt.isBlank()) "Versículo não encontrado nesta edição." else null
                                )
                            },
                            onFailure = { err ->
                                item.copy(
                                    isLoading = false,
                                    errorMessage = err.message ?: "Indisponível offline."
                                )
                            }
                        )
                    }
                }
            }
            _cachedRemoteChapterCounts.value = repository.getCachedRemoteChapterCounts()
        }
    }

    fun clearVerseComparisons() {
        comparisonJob?.cancel()
        _verseComparisonEntries.value = emptyList()
    }

    fun loadTranslationsHub() {
        viewModelScope.launch {
            _ptTranslationVerseCounts.value = repository.getPtTranslationVerseCounts()
            _cachedRemoteChapterCounts.value = repository.getCachedRemoteChapterCounts()
            val john316 = repository.loadPtTranslationsForVerse(43, 3, 16)
            _translationPreviews.update { it + john316 }
        }
        if (_remoteCatalogState.value is RemoteCatalogUiState.Idle) {
            fetchRemoteCatalog(forceRefresh = false)
        }
    }

    fun fetchRemoteCatalog(forceRefresh: Boolean = false) {
        remoteCatalogJob?.cancel()
        remoteCatalogJob = viewModelScope.launch {
            _remoteCatalogState.value = RemoteCatalogUiState.Loading
            repository.fetchRemoteTranslationCatalog(forceRefresh).fold(
                onSuccess = { list ->
                    _remoteCatalogState.value = RemoteCatalogUiState.Success(list)
                },
                onFailure = { err ->
                    _remoteCatalogState.value = RemoteCatalogUiState.Error(
                        err.message ?: "Não foi possível carregar o catálogo online."
                    )
                }
            )
        }
    }

    fun fetchWorldPreview(translationId: String) {
        val known = TranslationCatalog.findById(translationId)
        val bookOrder = if (known?.coversNewTestament == false) 1 else 43
        val chapter = if (known?.coversNewTestament == false) 1 else 3
        val verseNum = if (known?.coversNewTestament == false) 1 else 16
        viewModelScope.launch {
            repository.fetchRemoteTranslationChapter(translationId, bookOrder, chapter).onSuccess { map ->
                val txt = map[verseNum]
                if (!txt.isNullOrBlank()) {
                    _translationPreviews.update { it + (translationId to txt) }
                    _cachedRemoteChapterCounts.value = repository.getCachedRemoteChapterCounts()
                }
            }
        }
    }

    private val _ebdLessonFullTextState = MutableStateFlow(EbdLessonFullTextState())
    val ebdLessonFullTextState: StateFlow<EbdLessonFullTextState> = _ebdLessonFullTextState.asStateFlow()

    private val _ebdSourceState = MutableStateFlow(EbdSourceUiState())
    val ebdSourceState: StateFlow<EbdSourceUiState> = _ebdSourceState.asStateFlow()

    private var ebdLessonLoadJob: Job? = null
    private var ebdSourceSyncJob: Job? = null
    private var ebdSettingsInitialized = false

    fun syncEbdSourceFromPreferences(settings: ReaderSettings) {
        if (!ebdSettingsInitialized || !_ebdSourceState.value.isRefreshing) {
            ebdSettingsInitialized = true
            _ebdSourceState.update { current ->
                current.copy(
                    activeUrl = settings.ebdSourceUrl.ifBlank { EbdSourceUpdater.DEFAULT_SOURCE_URL },
                    lastCheckedAt = settings.ebdLastCheckedAt,
                    lastPageTitle = settings.ebdLastPageTitle,
                    discoveredQuarterlies = EbdSourceUpdater.decodeLinksFromJson(settings.ebdDiscoveredQuarterliesJson),
                    discoveredLessons = EbdSourceUpdater.decodeLinksFromJson(settings.ebdDiscoveredLessonsJson)
                )
            }
        }
    }

    fun loadEbdLessonVerses(lesson: EbdExegeticalLesson) {
        ebdLessonLoadJob?.cancel()
        ebdLessonLoadJob = viewModelScope.launch {
            _ebdLessonFullTextState.value = EbdLessonFullTextState(isLoading = true)
            try {
                val chapterCache = mutableMapOf<Pair<Int, Int>, Passage?>()
                suspend fun getChapter(bookOrder: Int, chapter: Int): Passage? {
                    return chapterCache.getOrPut(bookOrder to chapter) {
                        repository.loadFullChapter(BibleCatalog.chapterId(bookOrder, chapter))
                    }
                }

                val goldenLoaded = lesson.goldenTextRef?.let { ref ->
                    val passage = getChapter(ref.bookOrder, ref.chapter)
                    val verse = passage?.verses?.firstOrNull { it.number == ref.startVerse }
                    if (verse != null) {
                        EbdLoadedVerse(
                            bookOrder = ref.bookOrder,
                            bookAbbrev = ref.bookAbbrev,
                            chapter = ref.chapter,
                            verse = verse,
                            isHebrew = BibleCatalog.getBook(ref.bookOrder)?.testament == Testament.OLD
                        )
                    } else {
                        null
                    }
                }

                val readingLoaded = mutableListOf<EbdLoadedVerse>()
                for (range in lesson.readingRanges) {
                    val passage = getChapter(range.bookOrder, range.chapter) ?: continue
                    val isHebrew = BibleCatalog.getBook(range.bookOrder)?.testament == Testament.OLD
                    passage.verses
                        .filter { range.contains(it.number) }
                        .forEach { verse ->
                            readingLoaded.add(
                                EbdLoadedVerse(
                                    bookOrder = range.bookOrder,
                                    bookAbbrev = range.bookAbbrev,
                                    chapter = range.chapter,
                                    verse = verse,
                                    isHebrew = isHebrew
                                )
                            )
                        }
                }

                _ebdLessonFullTextState.value = EbdLessonFullTextState(
                    isLoading = false,
                    goldenVerse = goldenLoaded,
                    readingVerses = readingLoaded,
                    errorMessage = if (readingLoaded.isEmpty()) {
                        "Não foi possível carregar os versículos offline desta lição."
                    } else {
                        null
                    }
                )
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                _ebdLessonFullTextState.value = EbdLessonFullTextState(
                    isLoading = false,
                    errorMessage = "Erro ao carregar texto bíblico: ${e.message ?: "tente novamente."}"
                )
            }
        }
    }

    fun refreshEbdSource(rawUrl: String) {
        ebdSourceSyncJob?.cancel()
        ebdSourceSyncJob = viewModelScope.launch {
            val targetUrl = rawUrl.trim().ifBlank { EbdSourceUpdater.DEFAULT_SOURCE_URL }
            _ebdSourceState.update {
                it.copy(
                    activeUrl = targetUrl,
                    isRefreshing = true,
                    statusMessage = "Consultando fonte e próximos trimestres/semestres…",
                    errorMessage = null
                )
            }
            val result = EbdSourceUpdater.fetchSource(targetUrl, checkSiteIndex = true)
            result.fold(
                onSuccess = { fetched ->
                    preferences.saveEbdSourceStatus(
                        sourceUrl = fetched.activeUrl,
                        checkedAtMillis = fetched.checkedAtMillis,
                        pageTitle = fetched.pageTitle,
                        quarterliesJson = EbdSourceUpdater.encodeLinksToJson(fetched.quarterlyLinks),
                        lessonsJson = EbdSourceUpdater.encodeLinksToJson(fetched.lessonLinks)
                    )
                    val summaryMsg = buildString {
                        append("Atualizado: ${fetched.lessonLinks.size} lição(ões) e ")
                        append("${fetched.quarterlyLinks.size} revista(s)/período(s) encontrado(s).")
                        if (fetched.notice.isNotBlank()) append(" ${fetched.notice}")
                    }
                    _ebdSourceState.value = EbdSourceUiState(
                        activeUrl = fetched.activeUrl,
                        lastCheckedAt = fetched.checkedAtMillis,
                        lastPageTitle = fetched.pageTitle,
                        discoveredQuarterlies = fetched.quarterlyLinks,
                        discoveredLessons = fetched.lessonLinks,
                        isRefreshing = false,
                        statusMessage = summaryMsg,
                        errorMessage = null
                    )
                },
                onFailure = { error ->
                    _ebdSourceState.update {
                        it.copy(
                            isRefreshing = false,
                            statusMessage = null,
                            errorMessage = error.message ?: "Não foi possível atualizar a fonte agora."
                        )
                    }
                }
            )
        }
    }

    fun resetEbdSourceToDefault() {
        ebdSourceSyncJob?.cancel()
        viewModelScope.launch {
            preferences.resetEbdSourceUrl(EbdSourceUpdater.DEFAULT_SOURCE_URL)
            _ebdSourceState.value = EbdSourceUiState(
                activeUrl = EbdSourceUpdater.DEFAULT_SOURCE_URL,
                statusMessage = "Link restaurado para a fonte padrão (1º Trimestre 2027 — Zacarias)."
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        translationJob?.cancel()
        masoreticChapterJob?.cancel()
        crossRefsJob?.cancel()
        activeTranslationLoadJob?.cancel()
        comparisonJob?.cancel()
        remoteCatalogJob?.cancel()
        studyDetailsJob?.cancel()
        audioJob?.cancel()
        ebdLessonLoadJob?.cancel()
        ebdSourceSyncJob?.cancel()
        audioPlayer.release()
    }
}
