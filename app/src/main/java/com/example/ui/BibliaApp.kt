package com.example.ui

import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.activity.compose.BackHandler
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.key
import com.example.data.local.FullBibleStore
import com.example.data.model.AuthGateState
import com.example.data.model.BibleCatalog
import com.example.data.model.Passage
import com.example.data.model.Testament
import com.example.data.model.UserProfile
import com.example.ui.components.BooksMenuDrawerSheet
import com.example.ui.screens.AdminUsersScreen
import com.example.ui.screens.AiStudyScreen
import com.example.ui.screens.AlphabetGuideScreen
import com.example.ui.screens.AuthCheckingScreen
import com.example.ui.screens.AuthErrorScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BlockedAccountScreen
import com.example.ui.screens.BookmarksScreen
import com.example.ui.screens.BooksScreen
import com.example.ui.screens.CompleteRegistrationScreen
import com.example.ui.screens.CulturalContextScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MasoreticHubScreen
import com.example.ui.screens.MasoreticSymbolGuideScreen
import com.example.ui.screens.PendingApprovalScreen
import com.example.ui.screens.ReaderScreen
import com.example.ui.screens.ReaderSettingsSheet
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.EbdExegesisScreen
import com.example.ui.screens.ThematicConcordanceScreen
import com.example.ui.screens.TheologicalSchoolsScreen
import com.example.ui.screens.TranslationsHubScreen
import com.example.ui.theme.BibliaOriginalTheme

private object Routes {
    const val HOME = "home"
    const val BOOKS = "books"
    const val SEARCH = "search"
    const val AI_STUDY = "ai_study"
    const val BOOKMARKS = "bookmarks"
    const val READER = "reader/{passageId}?verseId={verseId}"
    const val ALPHABET = "alphabet/{testament}"
    const val CULTURAL_CONTEXT = "cultural_context/{testament}"
    const val MASORETIC_HUB = "masoretic_hub"
    const val MASORETIC_SYMBOLS = "masoretic_symbols?symbolId={symbolId}"
    const val TRANSLATIONS_HUB = "translations_hub"
    const val THEMATIC_CONCORDANCE = "thematic_concordance"
    const val EBD_EXEGESIS = "ebd_exegesis"
    const val THEOLOGICAL_SCHOOLS = "theological_schools?reference={reference}"
    const val ADMIN_USERS = "admin_users"

    fun reader(passageId: String, verseId: String? = null): String =
        if (verseId != null) {
            "reader/${Uri.encode(passageId)}?verseId=${Uri.encode(verseId)}"
        } else {
            "reader/${Uri.encode(passageId)}"
        }

    fun alphabet(testament: Testament): String = "alphabet/${testament.name}"
    fun culturalContext(testament: Testament): String = "cultural_context/${testament.name}"
    fun masoreticSymbols(symbolId: String? = null): String =
        if (!symbolId.isNullOrBlank()) "masoretic_symbols?symbolId=${Uri.encode(symbolId)}" else "masoretic_symbols"
    fun theologicalSchools(reference: String? = null): String =
        if (!reference.isNullOrBlank()) "theological_schools?reference=${Uri.encode(reference)}" else "theological_schools"
}

private data class TopDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val topDestinations = listOf(
    TopDestination(Routes.HOME, "Início", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    TopDestination(Routes.BOOKS, "Livros", Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook, "nav_books"),
    TopDestination(Routes.SEARCH, "Busca", Icons.Filled.Search, Icons.Outlined.Search, "nav_search"),
    TopDestination(Routes.AI_STUDY, "Estudo IA", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_ai_study"),
    TopDestination(Routes.BOOKMARKS, "Salvos", Icons.Filled.Bookmark, Icons.Outlined.BookmarkBorder, "nav_bookmarks")
)

@Composable
fun BibliaApp(vm: BibliaViewModel = viewModel()) {
    val context = LocalContext.current
    val authVm: AuthViewModel = viewModel(factory = AuthViewModel.factory(context))
    val settings by vm.settings.collectAsStateWithLifecycle()
    val gateState by authVm.gateState.collectAsStateWithLifecycle()
    val authTab by authVm.authTab.collectAsStateWithLifecycle()
    val authBusy by authVm.isBusy.collectAsStateWithLifecycle()
    val authError by authVm.authError.collectAsStateWithLifecycle()
    val regName by authVm.regName.collectAsStateWithLifecycle()
    val regChurch by authVm.regChurch.collectAsStateWithLifecycle()
    val regNote by authVm.regNote.collectAsStateWithLifecycle()
    val adminState by authVm.adminState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        authVm.attemptAutoSignIn(context)
    }

    BibliaOriginalTheme(themeMode = settings.themeMode) {
        when (val state = gateState) {
            is AuthGateState.Checking -> AuthCheckingScreen()
            is AuthGateState.SignedOut -> AuthScreen(
                selectedTab = authTab,
                regName = regName,
                regChurch = regChurch,
                regNote = regNote,
                isBusy = authBusy,
                errorMessage = authError,
                onSelectTab = authVm::selectAuthTab,
                onRegNameChange = authVm::updateRegName,
                onRegChurchChange = authVm::updateRegChurch,
                onRegNoteChange = authVm::updateRegNote,
                onGoogleSignIn = { fromSignup -> authVm.signInWithGoogle(context, fromSignup) }
            )
            is AuthGateState.NeedsRegistration -> CompleteRegistrationScreen(
                email = state.email,
                regName = regName,
                regChurch = regChurch,
                regNote = regNote,
                isBusy = authBusy,
                errorMessage = authError,
                onRegNameChange = authVm::updateRegName,
                onRegChurchChange = authVm::updateRegChurch,
                onRegNoteChange = authVm::updateRegNote,
                onSubmit = authVm::completeRegistration,
                onSignOut = authVm::signOut
            )
            is AuthGateState.PendingApproval -> PendingApprovalScreen(
                profile = state.profile,
                welcomeMessage = state.welcomeMessage,
                isBusy = authBusy,
                errorMessage = authError,
                onRefresh = authVm::refreshAccessStatus,
                onSignOut = authVm::signOut
            )
            is AuthGateState.Blocked -> BlockedAccountScreen(
                profile = state.profile,
                onSignOut = authVm::signOut
            )
            is AuthGateState.Error -> AuthErrorScreen(
                message = state.message,
                onRetry = authVm::refreshAccessStatus,
                onSignOut = authVm::signOut
            )
            is AuthGateState.Approved -> {
                key(state.profile.userId) {
                    BibliaAuthenticatedApp(
                        vm = vm,
                        currentUserProfile = state.profile,
                        adminState = adminState,
                        onAdminSearchChange = authVm::updateAdminSearchQuery,
                        onAdminSelectFilter = authVm::selectAdminFilter,
                        onToggleRequireApproval = authVm::setRequireApproval,
                        onSetUserStatus = authVm::setUserStatus,
                        onToggleAdminRole = authVm::toggleUserAdminRole,
                        onSaveAdminNote = authVm::saveAdminNote,
                        onDeleteUser = authVm::deleteUser,
                        onClearAdminFeedback = authVm::clearAdminFeedback,
                        onRefreshAdminUsers = authVm::refreshAdminUsers,
                        onEnsureAdminUsersLoaded = authVm::ensureAdminUsersLoaded,
                        onSignOut = authVm::signOut
                    )
                }
            }
        }
    }
}

@Composable
internal fun BibliaAuthenticatedApp(
    vm: BibliaViewModel = viewModel(),
    currentUserProfile: UserProfile? = null,
    adminState: AdminPanelUiState = AdminPanelUiState(),
    onAdminSearchChange: (String) -> Unit = {},
    onAdminSelectFilter: (com.example.data.model.AdminUserFilter) -> Unit = {},
    onToggleRequireApproval: (Boolean) -> Unit = {},
    onSetUserStatus: (UserProfile, String) -> Unit = { _, _ -> },
    onToggleAdminRole: (UserProfile) -> Unit = {},
    onSaveAdminNote: (UserProfile, String) -> Unit = { _, _ -> },
    onDeleteUser: (UserProfile) -> Unit = {},
    onClearAdminFeedback: () -> Unit = {},
    onRefreshAdminUsers: () -> Unit = {},
    onEnsureAdminUsersLoaded: () -> Unit = {},
    onSignOut: () -> Unit = {}
) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val markers by vm.markersByVerseId.collectAsStateWithLifecycle()
    val libraryFilter by vm.selectedLibraryFilter.collectAsStateWithLifecycle()
    val searchQuery by vm.searchQuery.collectAsStateWithLifecycle()
    val searchResults by vm.searchResults.collectAsStateWithLifecycle()
    val searchTotalMatches by vm.searchTotalMatches.collectAsStateWithLifecycle()
    val wordMatchMode by vm.wordMatchMode.collectAsStateWithLifecycle()
    val searchTestamentFilter by vm.searchTestamentFilter.collectAsStateWithLifecycle()
    val searchBookFilter by vm.searchBookFilter.collectAsStateWithLifecycle()
    val searchLanguageScope by vm.searchLanguageScope.collectAsStateWithLifecycle()
    val wordCountSummary by vm.wordCountSummary.collectAsStateWithLifecycle()
    val isSearching by vm.isSearching.collectAsStateWithLifecycle()
    val totalVersesCount by vm.totalVersesCount.collectAsStateWithLifecycle()
    val bookmarksFilter by vm.bookmarksFilter.collectAsStateWithLifecycle()
    val bookmarkedEntries by vm.bookmarkedEntries.collectAsStateWithLifecycle()
    val verseAnalysisState by vm.verseAnalysisState.collectAsStateWithLifecycle()
    val verseAnalysisFocus by vm.verseAnalysisFocus.collectAsStateWithLifecycle()
    val schoolsAnalysisLens by vm.schoolsAnalysisLens.collectAsStateWithLifecycle()
    val chapterCulturalState by vm.chapterCulturalState.collectAsStateWithLifecycle()
    val aiChatState by vm.aiChatState.collectAsStateWithLifecycle()
    val audioState by vm.audioState.collectAsStateWithLifecycle()
    val chapterTranslations by vm.chapterTranslations.collectAsStateWithLifecycle()
    val chapterTranslationState by vm.chapterTranslationState.collectAsStateWithLifecycle()
    val showOriginalSourceForChapter by vm.showOriginalSourceForChapter.collectAsStateWithLifecycle()
    val masoreticChapterData by vm.masoreticChapterData.collectAsStateWithLifecycle()
    val masoreticBookSummaries by vm.masoreticBookSummaries.collectAsStateWithLifecycle()
    val ketivQereVerses by vm.ketivQereVerses.collectAsStateWithLifecycle()
    val masoreticHubSelectedBook by vm.masoreticHubSelectedBook.collectAsStateWithLifecycle()
    val masoreticHubLoading by vm.masoreticHubLoading.collectAsStateWithLifecycle()
    val masoreticPreviewVerse by vm.masoreticPreviewVerse.collectAsStateWithLifecycle()
    val activeTranslationChapter by vm.activeTranslationChapter.collectAsStateWithLifecycle()
    val activeTranslationLoading by vm.activeTranslationLoading.collectAsStateWithLifecycle()
    val activeTranslationError by vm.activeTranslationError.collectAsStateWithLifecycle()
    val verseComparisonEntries by vm.verseComparisonEntries.collectAsStateWithLifecycle()
    val ptTranslationVerseCounts by vm.ptTranslationVerseCounts.collectAsStateWithLifecycle()
    val cachedRemoteChapterCounts by vm.cachedRemoteChapterCounts.collectAsStateWithLifecycle()
    val remoteCatalogState by vm.remoteCatalogState.collectAsStateWithLifecycle()
    val translationPreviews by vm.translationPreviews.collectAsStateWithLifecycle()
    val chapterCrossRefs by vm.chapterCrossRefs.collectAsStateWithLifecycle()
    val activeVerseParallels by vm.activeVerseParallels.collectAsStateWithLifecycle()
    val activeVerseParentheticals by vm.activeVerseParentheticals.collectAsStateWithLifecycle()

    var showHomeSettings by remember { mutableStateOf(false) }

    BibliaOriginalTheme(themeMode = settings.themeMode) {
        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route
        val isTopLevel = currentRoute in topDestinations.map { it.route }

        val openPassage: (String, String?) -> Unit = { passageId, verseId ->
            vm.markPassageOpened(passageId)
            navController.navigate(Routes.reader(passageId, verseId))
        }

        val navigateTopLevel: (String) -> Unit = { route ->
            navController.navigate(route) {
                popUpTo(Routes.HOME) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }

        val bookmarksCount = markers.size
        val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
        val drawerScope = rememberCoroutineScope()
        val openBooksMenu: () -> Unit = {
            drawerScope.launch { drawerState.open() }
        }
        val activePassageIdForDrawer = if (currentRoute == Routes.READER) {
            backStackEntry?.arguments?.getString("passageId") ?: settings.lastPassageId
        } else {
            settings.lastPassageId
        }
        val drawerGesturesEnabled = isTopLevel || currentRoute == Routes.READER

        BackHandler(enabled = drawerState.isOpen) {
            drawerScope.launch { drawerState.close() }
        }

        ModalNavigationDrawer(
            drawerState = drawerState,
            gesturesEnabled = drawerGesturesEnabled,
            drawerContent = {
                BooksMenuDrawerSheet(
                    allBooks = vm.allBooks,
                    activePassageId = activePassageIdForDrawer,
                    curatedChaptersByBook = vm.curatedChaptersByBook,
                    onSelectChapter = { bookOrder, chapter ->
                        val targetId = BibleCatalog.chapterId(bookOrder, chapter)
                        vm.stopAudio()
                        vm.markPassageOpened(targetId)
                        drawerScope.launch { drawerState.close() }
                        if (currentRoute == Routes.READER) {
                            navController.navigate(Routes.reader(targetId)) {
                                popUpTo(Routes.READER) { inclusive = true }
                            }
                        } else {
                            navController.navigate(Routes.reader(targetId))
                        }
                    },
                    loadVerseNumbers = vm::getVerseNumbers,
                    onSelectVerse = { bookOrder, chapter, verse ->
                        val targetId = BibleCatalog.chapterId(bookOrder, chapter)
                        val targetVerseId = FullBibleStore.fullVerseId(bookOrder, chapter, verse)
                        vm.stopAudio()
                        vm.markPassageOpened(targetId)
                        drawerScope.launch { drawerState.close() }
                        if (currentRoute == Routes.READER) {
                            navController.navigate(Routes.reader(targetId, targetVerseId)) {
                                popUpTo(Routes.READER) { inclusive = true }
                            }
                        } else {
                            navController.navigate(Routes.reader(targetId, targetVerseId))
                        }
                    },
                    onClose = {
                        drawerScope.launch { drawerState.close() }
                    }
                )
            }
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 600.dp

                Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    if (isTopLevel && !useRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            topDestinations.forEach { dest ->
                                val selected = currentRoute == dest.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(dest.route) },
                                    modifier = Modifier.testTag(dest.testTag),
                                    icon = {
                                        val icon = if (selected) dest.selectedIcon else dest.unselectedIcon
                                        if (dest.route == Routes.BOOKMARKS && bookmarksCount > 0) {
                                            BadgedBox(
                                                badge = {
                                                    Badge { Text("$bookmarksCount") }
                                                }
                                            ) {
                                                Icon(icon, contentDescription = dest.label)
                                            }
                                        } else {
                                            Icon(icon, contentDescription = dest.label)
                                        }
                                    },
                                    label = { Text(dest.label) }
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(if (isTopLevel) innerPadding else androidx.compose.foundation.layout.PaddingValues(0.dp))
                ) {
                    if (isTopLevel && useRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier
                                .fillMaxHeight()
                                .windowInsetsPadding(WindowInsets.navigationBars)
                        ) {
                            topDestinations.forEach { dest ->
                                val selected = currentRoute == dest.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(dest.route) },
                                    modifier = Modifier.testTag(dest.testTag),
                                    icon = {
                                        val icon = if (selected) dest.selectedIcon else dest.unselectedIcon
                                        if (dest.route == Routes.BOOKMARKS && bookmarksCount > 0) {
                                            BadgedBox(badge = { Badge { Text("$bookmarksCount") } }) {
                                                Icon(icon, contentDescription = dest.label)
                                            }
                                        } else {
                                            Icon(icon, contentDescription = dest.label)
                                        }
                                    },
                                    label = { Text(dest.label) }
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        NavHost(
                            navController = navController,
                            startDestination = Routes.HOME
                        ) {
                            composable(Routes.HOME) {
                                val lastPassage = vm.getPassage(settings.lastPassageId)
                                    ?: BibleCatalog.parseChapterId(settings.lastPassageId)?.let { (b, c) ->
                                        BibleCatalog.getBook(b)?.let { book ->
                                            Passage(
                                                id = settings.lastPassageId,
                                                testament = book.testament,
                                                bookNamePt = book.namePt,
                                                bookNameOriginal = book.nameOriginal,
                                                bookTranslit = book.translit,
                                                chapter = c,
                                                title = "Capítulo $c",
                                                subtitle = book.section.label,
                                                verseRangeLabel = "",
                                                verses = emptyList(),
                                                bookOrder = book.order,
                                                section = book.section
                                            )
                                        }
                                    }
                                    ?: vm.allPassages.first()
                                HomeScreen(
                                    lastPassage = lastPassage,
                                    featuredVerse = vm.featuredVerse,
                                    otCount = vm.oldTestamentCount,
                                    ntCount = vm.newTestamentCount,
                                    apocryphaCount = vm.apocryphaCount,
                                    totalVersesCount = totalVersesCount,
                                    bookmarksCount = bookmarksCount,
                                    onOpenPassage = openPassage,
                                    onExploreTestament = { testament ->
                                        vm.setLibraryFilter(testament)
                                        navigateTopLevel(Routes.BOOKS)
                                    },
                                    onOpenAlphabetGuide = { testament ->
                                        navController.navigate(Routes.alphabet(testament))
                                    },
                                    onOpenCulturalContext = { testament ->
                                        navController.navigate(Routes.culturalContext(testament))
                                    },
                                    onOpenAiStudy = {
                                        navigateTopLevel(Routes.AI_STUDY)
                                    },
                                    onOpenSearch = {
                                        navigateTopLevel(Routes.SEARCH)
                                    },
                                    onOpenMasoreticHub = {
                                        navController.navigate(Routes.MASORETIC_HUB)
                                    },
                                    onOpenMasoreticSymbols = {
                                        navController.navigate(Routes.masoreticSymbols())
                                    },
                                    onOpenTranslationsHub = {
                                        navController.navigate(Routes.TRANSLATIONS_HUB)
                                    },
                                    onOpenThematicConcordance = {
                                        navController.navigate(Routes.THEMATIC_CONCORDANCE)
                                    },
                                    onOpenEbdExegesis = {
                                        navController.navigate(Routes.EBD_EXEGESIS)
                                    },
                                    onOpenTheologicalSchools = {
                                        navController.navigate(Routes.theologicalSchools())
                                    },
                                    onOpenThemeSettings = { showHomeSettings = true },
                                    onOpenBooksMenu = openBooksMenu,
                                    currentUserProfile = currentUserProfile,
                                    pendingUsersCount = adminState.pendingCount,
                                    onOpenAdminPanel = {
                                        if (currentUserProfile?.hasAdminPrivilege == true) {
                                            navController.navigate(Routes.ADMIN_USERS)
                                        }
                                    },
                                    onSignOut = onSignOut
                                )
                            }

                            composable(Routes.BOOKS) {
                                BooksScreen(
                                    allBooks = vm.allBooks,
                                    curatedChaptersByBook = vm.curatedChaptersByBook,
                                    selectedFilter = libraryFilter,
                                    lastPassageId = settings.lastPassageId,
                                    onSelectFilter = vm::setLibraryFilter,
                                    onOpenChapter = { bookOrder, chapter ->
                                        openPassage(BibleCatalog.chapterId(bookOrder, chapter), null)
                                    },
                                    loadVerseNumbers = vm::getVerseNumbers,
                                    onOpenVerse = { bookOrder, chapter, verse ->
                                        openPassage(
                                            BibleCatalog.chapterId(bookOrder, chapter),
                                            FullBibleStore.fullVerseId(bookOrder, chapter, verse)
                                        )
                                    }
                                )
                            }

                            composable(Routes.SEARCH) {
                                SearchScreen(
                                    query = searchQuery,
                                    results = searchResults,
                                    totalMatches = searchTotalMatches,
                                    wordCountSummary = wordCountSummary,
                                    wordMatchMode = wordMatchMode,
                                    testamentFilter = searchTestamentFilter,
                                    bookFilter = searchBookFilter,
                                    languageScope = searchLanguageScope,
                                    isSearching = isSearching,
                                    onQueryChange = vm::updateSearchQuery,
                                    onMatchModeChange = vm::setWordMatchMode,
                                    onLanguageScopeChange = vm::setSearchLanguageScope,
                                    onTestamentFilterChange = vm::setSearchTestamentFilter,
                                    onBookFilterChange = vm::setSearchBookFilter,
                                    onOpenThematicConcordance = {
                                        navController.navigate(Routes.THEMATIC_CONCORDANCE)
                                    },
                                    onOpenVerse = openPassage
                                )
                            }

                            composable(Routes.AI_STUDY) {
                                AiStudyScreen(
                                    chatState = aiChatState,
                                    onSendMessage = vm::sendAiChatMessage,
                                    onRetry = vm::retryLastAiChatMessage,
                                    onClearChat = vm::clearAiChat,
                                    onOpenTheologicalSchools = {
                                        navController.navigate(Routes.theologicalSchools())
                                    }
                                )
                            }

                            composable(Routes.BOOKMARKS) {
                                BookmarksScreen(
                                    entries = bookmarkedEntries,
                                    selectedFilter = bookmarksFilter,
                                    onSelectFilter = vm::setBookmarksFilter,
                                    onOpenVerse = openPassage,
                                    onRemoveMarker = vm::removeMarker
                                )
                            }

                            composable(
                                route = Routes.READER,
                                arguments = listOf(
                                    navArgument("passageId") { type = NavType.StringType },
                                    navArgument("verseId") {
                                        type = NavType.StringType
                                        nullable = true
                                        defaultValue = null
                                    }
                                )
                            ) { entry ->
                                val passageId = entry.arguments?.getString("passageId") ?: "ch_1_1"
                                val verseId = entry.arguments?.getString("verseId")
                                var loadedPassage by remember(passageId) {
                                    mutableStateOf<Passage?>(vm.getPassage(passageId))
                                }
                                var isLoadingChapter by remember(passageId) {
                                    mutableStateOf(true)
                                }
                                var retryTrigger by remember(passageId) {
                                    mutableStateOf(0)
                                }

                                LaunchedEffect(passageId, retryTrigger) {
                                    isLoadingChapter = true
                                    vm.markPassageOpened(passageId)
                                    val full = vm.loadFullChapter(passageId)
                                    if (full != null) {
                                        loadedPassage = full
                                    }
                                    isLoadingChapter = false
                                }

                                val passage = loadedPassage
                                if (passage == null && isLoadingChapter) {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator()
                                    }
                                } else if (passage == null) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(24.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        androidx.compose.foundation.layout.Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)
                                        ) {
                                            Text(
                                                text = "Não foi possível carregar este capítulo.",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.onBackground
                                            )
                                            androidx.compose.material3.Button(
                                                onClick = { retryTrigger++ },
                                                modifier = Modifier.testTag("reader_retry_chapter_button")
                                            ) {
                                                Text("Tentar novamente")
                                            }
                                        }
                                    }
                                } else {
                                    val activePassage = passage
                                    val (prevId, nextId) = vm.getAdjacentPassageIds(activePassage.id)
                                    LaunchedEffect(activePassage.id, settings.activeTranslationId) {
                                        vm.prepareChapterPtBr(activePassage)
                                        vm.loadMasoreticChapter(activePassage)
                                        vm.loadCrossRefsForChapter(activePassage)
                                        vm.loadActiveTranslationForChapter(activePassage, settings.activeTranslationId)
                                    }
                                    ReaderScreen(
                                        passage = activePassage,
                                        focusVerseId = verseId,
                                        loadVerseNumbers = vm::getVerseNumbers,
                                        previousPassageId = prevId,
                                        nextPassageId = nextId,
                                        curatedChapters = vm.curatedChaptersByBook[activePassage.bookOrder].orEmpty(),
                                        settings = settings,
                                        markers = markers,
                                        audioState = audioState,
                                        translatedVersesPtBr = chapterTranslations[activePassage.id].orEmpty(),
                                        translationState = chapterTranslationState,
                                        showOriginalSource = activePassage.id in showOriginalSourceForChapter,
                                        onTranslateChapter = { vm.prepareChapterPtBr(activePassage, forceTranslate = true) },
                                        onToggleShowOriginalSource = { vm.toggleShowOriginalForChapter(activePassage.id) },
                                        onBack = {
                                            vm.stopAudio()
                                            navController.popBackStack()
                                        },
                                        onOpenPassage = { targetId ->
                                            vm.stopAudio()
                                            vm.markPassageOpened(targetId)
                                            navController.navigate(Routes.reader(targetId)) {
                                                popUpTo(Routes.READER) { inclusive = true }
                                            }
                                        },
                                        onOpenAlphabetGuide = { testament ->
                                            navController.navigate(Routes.alphabet(testament))
                                        },
                                        onOpenCulturalContext = { testament ->
                                            navController.navigate(Routes.culturalContext(testament))
                                        },
                                        onFetchLexiconPtBr = vm::fetchLexiconEntryPtBr,
                                        onCountOccurrences = { term ->
                                            vm.stopAudio()
                                            vm.searchWordOccurrences(term)
                                            navigateTopLevel(Routes.SEARCH)
                                        },
                                        onOpenBooksMenu = openBooksMenu,
                                        onToggleBookmark = vm::toggleBookmark,
                                        onSetHighlight = vm::setHighlight,
                                        onThemeChange = vm::setThemeMode,
                                        onDisplayModeChange = vm::setDisplayMode,
                                        onFontScaleChange = vm::setFontScale,
                                        onShowOriginalChange = vm::setShowOriginalScript,
                                        onShowNotesChange = vm::setShowStudyNotes,
                                        onHebrewPronunciationChange = vm::setHebrewPronunciation,
                                        onGreekPronunciationChange = vm::setGreekPronunciation,
                                        onPronunciationTextModeChange = vm::setPronunciationTextMode,
                                        onVoiceEngineModeChange = vm::setVoiceEngineMode,
                                        onSpeechRateChange = vm::setSpeechRate,
                                        onSpeakVerseOriginal = vm::speakVerseOriginal,
                                        onSpeakVersePortuguese = vm::speakVersePortuguese,
                                        onSpeakWord = { word, slow ->
                                            vm.speakWord(word, activePassage.testament, slow)
                                        },
                                        onCycleSpeechRate = vm::cycleSpeechRate,
                                        onRetryAudio = vm::retryLastAudio,
                                        onStopAudio = vm::stopAudio,
                                        verseAnalysisFocus = verseAnalysisFocus,
                                        schoolsAnalysisLens = schoolsAnalysisLens,
                                        verseAnalysisState = verseAnalysisState,
                                        onAnalyzeVerse = vm::analyzeVerse,
                                        onClearVerseAnalysis = vm::clearVerseAnalysis,
                                        onOpenTheologicalSchools = { ref ->
                                            navController.navigate(Routes.theologicalSchools(ref))
                                        },
                                        chapterCulturalState = chapterCulturalState,
                                        onAnalyzeChapterCulture = vm::analyzeChapterCulturalContext,
                                        onClearChapterCulture = vm::clearChapterCulturalContext,
                                        masoreticChapterData = masoreticChapterData,
                                        onMasoreticDisplayModeChange = vm::setMasoreticDisplayMode,
                                        onPronunciationViewModeChange = vm::setPronunciationViewMode,
                                        onSpeakHebrewTradition = { targetId, title, hebrewText, style ->
                                            vm.speakHebrewTradition(targetId, title, hebrewText, style)
                                        },
                                        onOpenMasoreticSymbolGuide = { symbolId ->
                                            navController.navigate(Routes.masoreticSymbols(symbolId))
                                        },
                                        onOpenMasoreticHub = {
                                            navController.navigate(Routes.MASORETIC_HUB)
                                        },
                                        onAskAiAboutMasoretic = { prompt ->
                                            vm.sendAiChatMessage(prompt)
                                            navigateTopLevel(Routes.AI_STUDY)
                                        },
                                        activeTranslationChapter = activeTranslationChapter,
                                        activeTranslationLoading = activeTranslationLoading,
                                        activeTranslationError = activeTranslationError,
                                        verseComparisonEntries = verseComparisonEntries,
                                        cachedRemoteChapterCounts = cachedRemoteChapterCounts,
                                        onSelectActiveTranslation = vm::setActiveTranslation,
                                        onLoadVerseComparisons = vm::loadVerseComparisons,
                                        onClearVerseComparisons = vm::clearVerseComparisons,
                                        onOpenTranslationsHub = {
                                            navController.navigate(Routes.TRANSLATIONS_HUB)
                                        },
                                        chapterCrossRefs = chapterCrossRefs,
                                        activeVerseParallels = activeVerseParallels,
                                        activeVerseParentheticals = activeVerseParentheticals,
                                        onLoadVerseStudyDetails = vm::loadVerseStudyDetails,
                                        onClearVerseStudyDetails = vm::clearVerseStudyDetails,
                                        onOpenThematicConcordance = {
                                            navController.navigate(Routes.THEMATIC_CONCORDANCE)
                                        },
                                        onOpenParallelVerse = { targetPassageId, targetVerseId ->
                                            vm.stopAudio()
                                            vm.markPassageOpened(targetPassageId)
                                            navController.navigate(Routes.reader(targetPassageId, targetVerseId))
                                        }
                                    )
                                }
                            }

                            composable(
                                route = Routes.ALPHABET,
                                arguments = listOf(
                                    navArgument("testament") { type = NavType.StringType }
                                )
                            ) { entry ->
                                val testamentName = entry.arguments?.getString("testament")
                                val initial = Testament.entries.firstOrNull { it.name == testamentName }
                                    ?: Testament.OLD
                                AlphabetGuideScreen(
                                    initialTestament = initial,
                                    hebrewAlphabet = vm.hebrewAlphabet,
                                    greekAlphabet = vm.greekAlphabet,
                                    settings = settings,
                                    audioState = audioState,
                                    onSpeakEntry = vm::speakAlphabetEntry,
                                    onCycleSpeechRate = vm::cycleSpeechRate,
                                    onRetryAudio = vm::retryLastAudio,
                                    onStopAudio = vm::stopAudio,
                                    onBack = {
                                        vm.stopAudio()
                                        navController.popBackStack()
                                    }
                                )
                            }

                            composable(
                                route = Routes.CULTURAL_CONTEXT,
                                arguments = listOf(
                                    navArgument("testament") { type = NavType.StringType }
                                )
                            ) { entry ->
                                val testamentName = entry.arguments?.getString("testament")
                                val initial = Testament.entries.firstOrNull { it.name == testamentName }
                                    ?: Testament.OLD
                                CulturalContextScreen(
                                    initialTestament = initial,
                                    onOpenPassage = { targetId -> openPassage(targetId, null) },
                                    onAskAiAboutTopic = { prompt ->
                                        vm.sendAiChatMessage(prompt)
                                        navigateTopLevel(Routes.AI_STUDY)
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(Routes.MASORETIC_HUB) {
                                MasoreticHubScreen(
                                    bookSummaries = masoreticBookSummaries,
                                    ketivQereVerses = ketivQereVerses,
                                    selectedBookOrder = masoreticHubSelectedBook,
                                    isLoading = masoreticHubLoading,
                                    previewVerse = masoreticPreviewVerse,
                                    audioState = audioState,
                                    onLoadData = { bookOrder -> vm.loadMasoreticHub(bookOrder) },
                                    onOpenChapterInMode = { bookOrder, chapter, verseId, mode ->
                                        vm.setMasoreticDisplayMode(mode)
                                        openPassage(BibleCatalog.chapterId(bookOrder, chapter), verseId)
                                    },
                                    onOpenSymbolGuide = { symbolId ->
                                        navController.navigate(Routes.masoreticSymbols(symbolId))
                                    },
                                    onSpeakHebrewStyle = { targetId, title, hebrewText, style ->
                                        vm.speakHebrewTradition(targetId, title, hebrewText, style)
                                    },
                                    onCycleSpeechRate = vm::cycleSpeechRate,
                                    onRetryAudio = vm::retryLastAudio,
                                    onStopAudio = vm::stopAudio,
                                    onBack = {
                                        vm.stopAudio()
                                        navController.popBackStack()
                                    }
                                )
                            }

                            composable(Routes.TRANSLATIONS_HUB) {
                                LaunchedEffect(Unit) {
                                    vm.loadTranslationsHub()
                                }
                                TranslationsHubScreen(
                                    activeTranslationId = settings.activeTranslationId,
                                    comparisonIds = settings.comparisonTranslationIds,
                                    ptVerseCounts = ptTranslationVerseCounts,
                                    cachedRemoteCounts = cachedRemoteChapterCounts,
                                    previews = translationPreviews,
                                    remoteCatalogState = remoteCatalogState,
                                    onSetActiveTranslation = vm::setActiveTranslation,
                                    onToggleComparison = vm::toggleComparisonTranslation,
                                    onFetchWorldPreview = vm::fetchWorldPreview,
                                    onRefreshRemoteCatalog = { vm.fetchRemoteCatalog(forceRefresh = true) },
                                    onOpenSampleReader = {
                                        openPassage(settings.lastPassageId, null)
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(Routes.THEMATIC_CONCORDANCE) {
                                ThematicConcordanceScreen(
                                    onOpenVerse = { targetPassageId, targetVerseId ->
                                        openPassage(targetPassageId, targetVerseId)
                                    },
                                    onSearchStrong = { strongCode ->
                                        vm.searchWordOccurrences(strongCode)
                                        navigateTopLevel(Routes.SEARCH)
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(Routes.EBD_EXEGESIS) {
                                val ebdFullTextState by vm.ebdLessonFullTextState.collectAsStateWithLifecycle()
                                val ebdSourceState by vm.ebdSourceState.collectAsStateWithLifecycle()
                                LaunchedEffect(settings.ebdSourceUrl, settings.ebdLastCheckedAt) {
                                    vm.syncEbdSourceFromPreferences(settings)
                                }
                                EbdExegesisScreen(
                                    fullTextState = ebdFullTextState,
                                    sourceState = ebdSourceState,
                                    onLoadLessonFullText = { lesson ->
                                        vm.loadEbdLessonVerses(lesson)
                                    },
                                    onRefreshSource = { url ->
                                        vm.refreshEbdSource(url)
                                    },
                                    onResetSource = {
                                        vm.resetEbdSourceToDefault()
                                    },
                                    onOpenBibleVerse = { bookOrder, chapter, verse ->
                                        openPassage(
                                            BibleCatalog.chapterId(bookOrder, chapter),
                                            FullBibleStore.fullVerseId(bookOrder, chapter, verse)
                                        )
                                    },
                                    onOpenZechariahVerse = { chapter, verse ->
                                        openPassage(
                                            BibleCatalog.chapterId(38, chapter),
                                            FullBibleStore.fullVerseId(38, chapter, verse)
                                        )
                                    },
                                    onAnalyzeLessonInAiStudy = { prompt ->
                                        vm.sendAiChatMessage(prompt)
                                        navigateTopLevel(Routes.AI_STUDY)
                                    },
                                    onOpenTheologicalSchools = { reference ->
                                        navController.navigate(Routes.theologicalSchools(reference))
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(
                                route = Routes.THEOLOGICAL_SCHOOLS,
                                arguments = listOf(
                                    navArgument("reference") {
                                        type = NavType.StringType
                                        nullable = true
                                        defaultValue = null
                                    }
                                )
                            ) { backStackEntry ->
                                val initialRef = backStackEntry.arguments?.getString("reference")
                                    ?.let { Uri.decode(it) }
                                    .orEmpty()
                                TheologicalSchoolsScreen(
                                    initialReference = initialRef,
                                    onBack = { navController.popBackStack() },
                                    onAnalyzeInAiStudy = { prompt ->
                                        vm.sendAiChatMessage(prompt)
                                        navigateTopLevel(Routes.AI_STUDY)
                                    }
                                )
                            }

                            composable(Routes.ADMIN_USERS) {
                                if (currentUserProfile?.hasAdminPrivilege == true) {
                                    AdminUsersScreen(
                                        currentUserId = currentUserProfile.userId,
                                        state = adminState,
                                        onSearchChange = onAdminSearchChange,
                                        onSelectFilter = onAdminSelectFilter,
                                        onToggleRequireApproval = onToggleRequireApproval,
                                        onSetUserStatus = onSetUserStatus,
                                        onToggleAdminRole = onToggleAdminRole,
                                        onSaveAdminNote = onSaveAdminNote,
                                        onDeleteUser = onDeleteUser,
                                        onClearFeedback = onClearAdminFeedback,
                                        onRefreshUsers = onRefreshAdminUsers,
                                        onEnsureLoaded = onEnsureAdminUsersLoaded,
                                        onBack = { navController.popBackStack() }
                                    )
                                } else {
                                    LaunchedEffect(Unit) {
                                        navController.popBackStack()
                                    }
                                }
                            }

                            composable(
                                route = Routes.MASORETIC_SYMBOLS,
                                arguments = listOf(
                                    navArgument("symbolId") {
                                        type = NavType.StringType
                                        nullable = true
                                        defaultValue = null
                                    }
                                )
                            ) { entry ->
                                val symbolId = entry.arguments?.getString("symbolId")
                                MasoreticSymbolGuideScreen(
                                    initialSymbolId = symbolId,
                                    audioState = audioState,
                                    onSpeakHebrewStyle = { targetId, title, hebrewText, style ->
                                        vm.speakHebrewTradition(targetId, title, hebrewText, style, usePauses = false)
                                    },
                                    onOpenExamplePassage = { passageId ->
                                        openPassage(passageId, null)
                                    },
                                    onCycleSpeechRate = vm::cycleSpeechRate,
                                    onRetryAudio = vm::retryLastAudio,
                                    onStopAudio = vm::stopAudio,
                                    onBack = {
                                        vm.stopAudio()
                                        navController.popBackStack()
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
        }

        if (showHomeSettings) {
            ReaderSettingsSheet(
                settings = settings,
                onThemeChange = vm::setThemeMode,
                onDisplayModeChange = vm::setDisplayMode,
                onFontScaleChange = vm::setFontScale,
                onShowOriginalChange = vm::setShowOriginalScript,
                onShowNotesChange = vm::setShowStudyNotes,
                onHebrewPronunciationChange = vm::setHebrewPronunciation,
                onGreekPronunciationChange = vm::setGreekPronunciation,
                onPronunciationTextModeChange = vm::setPronunciationTextMode,
                onVoiceEngineModeChange = vm::setVoiceEngineMode,
                onSpeechRateChange = vm::setSpeechRate,
                onDismiss = { showHomeSettings = false }
            )
        }
    }
}
