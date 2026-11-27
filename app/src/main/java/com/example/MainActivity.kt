package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.core.AppStrings
import com.example.core.LocalAppLanguage
import com.example.core.configureAppCheck
import com.example.data.AppLanguage
import com.example.data.FirebaseRepository
import com.example.data.RedDevilAiRepository
import com.example.data.UiState
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.signOutUser
import com.example.ui.components.CyberGlowBackground
import com.example.ui.screens.AcademyLibraryScreen
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.AppTab
import com.example.ui.screens.CyberToolsScreen
import com.example.ui.screens.HackerLabScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.theme.FieryCrimson
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.RedDevilTheme
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.MainViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent BEFORE any UI or ViewModel creation
        configureAppCheck(this, intent)
        enableEdgeToEdge()

        setContent {
            RedDevilTheme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var guestLanguage by remember { mutableStateOf(AppLanguage.AR) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        val dir = if (guestLanguage == AppLanguage.AR) LayoutDirection.Rtl else LayoutDirection.Ltr
        CompositionLocalProvider(
            LocalAppLanguage provides guestLanguage,
            LocalLayoutDirection provides dir
        ) {
            AuthScreen(
                language = guestLanguage,
                onLanguageChange = { guestLanguage = it },
                onAuthSuccess = { currentUser = Firebase.auth.currentUser }
            )
        }
    } else {
        val uid = user.uid
        key(uid) {
            AuthenticatedShell(
                currentUserId = uid,
                initialLanguage = guestLanguage
            )
        }
    }
}

private data class NavItem(
    val tab: AppTab,
    val label: String,
    val icon: ImageVector
)

@Composable
private fun AuthenticatedShell(
    currentUserId: String,
    initialLanguage: AppLanguage
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: MainViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                MainViewModel(
                    repository = FirebaseRepository(db),
                    aiRepository = RedDevilAiRepository(),
                    currentUserId = currentUserId
                )
            }
        }
    )

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val chatMessagesState by viewModel.chatMessagesState.collectAsStateWithLifecycle()
    val progressState by viewModel.progressState.collectAsStateWithLifecycle()
    val reportsState by viewModel.reportsState.collectAsStateWithLifecycle()
    val aiStreamState by viewModel.aiStreamState.collectAsStateWithLifecycle()
    val deviceAudit by viewModel.deviceAudit.collectAsStateWithLifecycle()
    val urlAnalysis by viewModel.urlAnalysis.collectAsStateWithLifecycle()
    val passwordAnalysis by viewModel.passwordAnalysis.collectAsStateWithLifecycle()
    val networkInfo by viewModel.networkInfo.collectAsStateWithLifecycle()
    val terminalLines by viewModel.terminalLines.collectAsStateWithLifecycle()
    val bannerFeedback by viewModel.bannerFeedback.collectAsStateWithLifecycle()

    val profile = (profileState as? UiState.Success)?.data
    var activeLanguage by remember { mutableStateOf(initialLanguage) }
    LaunchedEffect(profile?.preferredLanguage) {
        val code = profile?.preferredLanguage
        if (!code.isNullOrBlank()) {
            activeLanguage = AppLanguage.fromCode(code)
        }
    }

    var currentTab by remember { mutableStateOf(AppTab.HOME) }
    var toolsSubTab by remember { mutableIntStateOf(0) }
    var showProfile by remember { mutableStateOf(false) }
    var aiPrefillPrompt by remember { mutableStateOf<String?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(bannerFeedback) {
        val msg = bannerFeedback
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearBannerFeedback()
        }
    }

    if (!showProfile && currentTab != AppTab.HOME) {
        BackHandler {
            currentTab = AppTab.HOME
        }
    }

    val navItems = listOf(
        NavItem(AppTab.HOME, AppStrings.navHome(activeLanguage), Icons.Filled.Home),
        NavItem(AppTab.AI, AppStrings.navAi(activeLanguage), Icons.Filled.Psychology),
        NavItem(AppTab.TOOLS, AppStrings.navTools(activeLanguage), Icons.Filled.Security),
        NavItem(AppTab.LAB, AppStrings.navLab(activeLanguage), Icons.Filled.Terminal),
        NavItem(AppTab.ACADEMY, AppStrings.navAcademy(activeLanguage), Icons.AutoMirrored.Filled.MenuBook)
    )

    val dir = if (activeLanguage == AppLanguage.AR) LayoutDirection.Rtl else LayoutDirection.Ltr
    CompositionLocalProvider(
        LocalAppLanguage provides activeLanguage,
        LocalLayoutDirection provides dir
    ) {
        CyberGlowBackground(modifier = Modifier.fillMaxSize()) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 600.dp

                Scaffold(
                    containerColor = androidx.compose.ui.graphics.Color.Transparent,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        if (!useRail && !showProfile) {
                            NavigationBar(
                                containerColor = ObsidianSurface,
                                tonalElevation = 4.dp
                            ) {
                                navItems.forEach { item ->
                                    NavigationBarItem(
                                        selected = currentTab == item.tab,
                                        onClick = { currentTab = item.tab },
                                        icon = { Icon(item.icon, contentDescription = item.label) },
                                        label = {
                                            Text(
                                                text = item.label,
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 1
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = TextPrimary,
                                            selectedTextColor = FieryCrimson,
                                            indicatorColor = FieryCrimson.copy(alpha = 0.25f),
                                            unselectedIconColor = TextSecondary,
                                            unselectedTextColor = TextSecondary
                                        )
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (useRail && !showProfile) {
                            NavigationRail(
                                containerColor = ObsidianCard
                            ) {
                                navItems.forEach { item ->
                                    NavigationRailItem(
                                        selected = currentTab == item.tab,
                                        onClick = { currentTab = item.tab },
                                        icon = { Icon(item.icon, contentDescription = item.label) },
                                        label = { Text(item.label, style = MaterialTheme.typography.labelSmall) },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = TextPrimary,
                                            selectedTextColor = FieryCrimson,
                                            indicatorColor = FieryCrimson.copy(alpha = 0.25f),
                                            unselectedIconColor = TextSecondary,
                                            unselectedTextColor = TextSecondary
                                        )
                                    )
                                }
                            }
                        }

                        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                            if (showProfile) {
                                ProfileScreen(
                                    language = activeLanguage,
                                    profileState = profileState,
                                    onLanguageChange = { newLang ->
                                        activeLanguage = newLang
                                        viewModel.updatePreferences(
                                            newLang,
                                            profile?.notificationsEnabled ?: true
                                        )
                                    },
                                    onNotificationsToggle = { enabled ->
                                        viewModel.updatePreferences(activeLanguage, enabled)
                                    },
                                    onSignOut = {
                                        signOutUser(credentialManager, scope)
                                    },
                                    onBack = { showProfile = false }
                                )
                            } else {
                                when (currentTab) {
                                    AppTab.HOME -> HomeDashboardScreen(
                                        language = activeLanguage,
                                        profileState = profileState,
                                        reportsState = reportsState,
                                        onLanguageChange = { newLang ->
                                            activeLanguage = newLang
                                            viewModel.updatePreferences(
                                                newLang,
                                                profile?.notificationsEnabled ?: true
                                            )
                                        },
                                        onNavigateTab = { currentTab = it },
                                        onOpenToolsSubTab = { idx ->
                                            toolsSubTab = idx
                                            currentTab = AppTab.TOOLS
                                        },
                                        onOpenProfile = { showProfile = true }
                                    )

                                    AppTab.AI -> AiAssistantScreen(
                                        language = activeLanguage,
                                        messagesState = chatMessagesState,
                                        aiStreamState = aiStreamState,
                                        prefillPrompt = aiPrefillPrompt,
                                        onClearPrefill = { aiPrefillPrompt = null },
                                        onSendMessage = { prompt, tag ->
                                            viewModel.sendAiMessage(prompt, tag, activeLanguage)
                                        },
                                        onClearChat = { viewModel.clearChatHistory() }
                                    )

                                    AppTab.TOOLS -> CyberToolsScreen(
                                        language = activeLanguage,
                                        selectedSubTab = toolsSubTab,
                                        onSelectSubTab = { toolsSubTab = it },
                                        deviceAudit = deviceAudit,
                                        urlAnalysis = urlAnalysis,
                                        passwordAnalysis = passwordAnalysis,
                                        networkInfo = networkInfo,
                                        reportsState = reportsState,
                                        onRunDeviceAudit = { save ->
                                            viewModel.runDeviceAudit(context, save, activeLanguage)
                                        },
                                        onAnalyzeUrl = { url, save ->
                                            viewModel.analyzeUrl(url, save, activeLanguage)
                                        },
                                        onAnalyzePassword = { pwd ->
                                            viewModel.analyzePassword(pwd)
                                        },
                                        onSavePasswordReport = { res ->
                                            viewModel.savePasswordAuditSummary(res, activeLanguage)
                                        },
                                        onInspectNetwork = { save ->
                                            viewModel.inspectLocalNetwork(context, save, activeLanguage)
                                        },
                                        onSavePhishingDrill = { ok, total ->
                                            viewModel.savePhishingDrillReport(ok, total, activeLanguage)
                                        },
                                        onDeleteReport = { id ->
                                            viewModel.deleteSecurityReport(id)
                                        },
                                        onAskAi = { prompt ->
                                            aiPrefillPrompt = prompt
                                            currentTab = AppTab.AI
                                        }
                                    )

                                    AppTab.LAB -> HackerLabScreen(
                                        language = activeLanguage,
                                        terminalLines = terminalLines,
                                        progressState = progressState,
                                        onRunCommand = { cmd -> viewModel.runTerminalCommand(cmd) },
                                        onSubmitFlag = { challenge, flag ->
                                            viewModel.submitCtfFlag(challenge, flag, activeLanguage)
                                        }
                                    )

                                    AppTab.ACADEMY -> AcademyLibraryScreen(
                                        language = activeLanguage,
                                        progressState = progressState,
                                        onCompleteLesson = { lessonId ->
                                            viewModel.completeLesson(lessonId, activeLanguage)
                                        },
                                        onAskAi = { prompt ->
                                            aiPrefillPrompt = prompt
                                            currentTab = AppTab.AI
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
