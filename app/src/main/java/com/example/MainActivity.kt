package com.example

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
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
import com.example.ui.theme.DeepCrimson
import com.example.ui.theme.FieryCrimson
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.RedDevilTheme
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.MainViewModel
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException

private const val MAIN_TAG = "MainActivity"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent BEFORE any UI or ViewModel creation
        try {
            configureAppCheck(this, intent)
        } catch (t: Throwable) {
            Log.e(MAIN_TAG, "configureAppCheck threw unexpectedly", t)
        }

        try {
            enableEdgeToEdge()
        } catch (t: Throwable) {
            Log.w(MAIN_TAG, "enableEdgeToEdge fallback triggered", t)
        }

        setContent {
            RedDevilTheme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val context = LocalContext.current
    var initAttempt by remember { mutableIntStateOf(0) }
    var guestLanguage by remember { mutableStateOf(AppLanguage.AR) }

    val authResult = remember(context, initAttempt) {
        runCatching {
            if (FirebaseApp.getApps(context).isEmpty()) {
                FirebaseApp.initializeApp(context)
            }
            Firebase.auth
        }
    }
    val firebaseAuth = authResult.getOrNull()

    if (firebaseAuth == null) {
        StartupErrorScreen(
            language = guestLanguage,
            details = authResult.exceptionOrNull()?.localizedMessage ?: "Firebase initialization failed",
            onRetry = { initAttempt++ }
        )
        return
    }

    var currentUser by remember(firebaseAuth) {
        mutableStateOf(runCatching { firebaseAuth.currentUser }.getOrNull())
    }

    DisposableEffect(firebaseAuth) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = runCatching { auth.currentUser }.getOrNull()
        }
        runCatching { firebaseAuth.addAuthStateListener(listener) }
            .onFailure { Log.e(MAIN_TAG, "Failed to attach AuthStateListener", it) }
        onDispose {
            runCatching { firebaseAuth.removeAuthStateListener(listener) }
        }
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
                onAuthSuccess = {
                    currentUser = runCatching { firebaseAuth.currentUser }.getOrNull()
                }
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

@Composable
private fun StartupErrorScreen(
    language: AppLanguage,
    details: String,
    onRetry: () -> Unit,
    onSignOut: (() -> Unit)? = null
) {
    val dir = if (language == AppLanguage.AR) LayoutDirection.Rtl else LayoutDirection.Ltr
    CompositionLocalProvider(
        LocalAppLanguage provides language,
        LocalLayoutDirection provides dir
    ) {
        CyberGlowBackground(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    modifier = Modifier.widthIn(max = 460.dp).fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = ObsidianCard,
                    border = BorderStroke(1.dp, DeepCrimson)
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ErrorOutline,
                            contentDescription = null,
                            tint = FieryCrimson,
                            modifier = Modifier.size(44.dp)
                        )
                        Text(
                            text = if (language == AppLanguage.AR) "تعذر تهيئة خدمات التطبيق" else "Unable to initialize services",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = details,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Button(
                            onClick = onRetry,
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = FieryCrimson, contentColor = TextPrimary)
                        ) {
                            Text(if (language == AppLanguage.AR) "إعادة المحاولة" else "Retry")
                        }
                        if (onSignOut != null) {
                            OutlinedButton(
                                onClick = onSignOut,
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text(if (language == AppLanguage.AR) "تسجيل الخروج" else "Sign Out")
                            }
                        }
                    }
                }
            }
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
    val credentialManager = remember(context) {
        runCatching { CredentialManager.create(context) }.getOrNull()
    }
    var dbInitAttempt by remember(currentUserId) { mutableIntStateOf(0) }
    val firestoreResult = remember(context, currentUserId, dbInitAttempt) {
        runCatching {
            val databaseId = context.applicationContext.getString(R.string.firestore_database_id)
            FirebaseFirestore.getInstance(databaseId)
        }
    }
    val firestore = firestoreResult.getOrNull()
    if (firestore == null) {
        StartupErrorScreen(
            language = initialLanguage,
            details = firestoreResult.exceptionOrNull()?.localizedMessage ?: "Cloud database unavailable",
            onRetry = { dbInitAttempt++ },
            onSignOut = { signOutUser(credentialManager, scope) }
        )
        return
    }

    val viewModel: MainViewModel = viewModel(
        key = "${currentUserId}_$dbInitAttempt",
        factory = viewModelFactory {
            initializer {
                MainViewModel(
                    repository = FirebaseRepository(firestore),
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
            try {
                snackbarHostState.showSnackbar(msg)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Throwable) {
            } finally {
                viewModel.clearBannerFeedback()
            }
        }
    }

    if (showProfile) {
        BackHandler {
            showProfile = false
        }
    } else if (currentTab != AppTab.HOME) {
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
