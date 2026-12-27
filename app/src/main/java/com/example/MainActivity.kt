package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CollectionsBookmark
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import coil.compose.AsyncImage
import com.example.auth.signOutUser
import com.example.data.VirasatAtelierRepository
import com.example.data.configureAppCheck
import com.example.ui.AtelierDestination
import com.example.ui.AtelierViewModel
import com.example.ui.components.AtelierCalibrationPill
import com.example.ui.screens.ArchiveScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.RoleSetupSheet
import com.example.ui.screens.StudioScreen
import com.example.ui.screens.TechPackScreen
import com.example.ui.screens.TweaksScreen
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.CormorantGaramondFontFamily
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.GoldHairline
import com.example.ui.theme.IvoryParchment
import com.example.ui.theme.RoyalBurgundy
import com.example.ui.theme.VirasatAtelierTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Mandatory Firebase App Check wiring with launch intent BEFORE UI/ViewModels
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            VirasatAtelierTheme {
                VirasatAppRoot()
            }
        }
    }
}

@Composable
private fun VirasatAppRoot() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    if (currentUser == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        val uid = currentUser!!.uid
        val displayName = currentUser?.displayName ?: currentUser?.email ?: "Atelier Guest"
        key(uid) {
            VirasatAtelierScaffold(
                currentUserId = uid,
                userDisplayName = displayName
            )
        }
    }
}

@Composable
private fun VirasatAtelierScaffold(
    currentUserId: String,
    userDisplayName: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    val atelierViewModel: AtelierViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                AtelierViewModel(VirasatAtelierRepository(context.applicationContext))
            }
        }
    )

    val uiState by atelierViewModel.uiState.collectAsStateWithLifecycle()
    val moodboardState by atelierViewModel.moodboardState.collectAsStateWithLifecycle()
    val sessionsState by atelierViewModel.sessionsState.collectAsStateWithLifecycle()
    val techPacksState by atelierViewModel.techPacksState.collectAsStateWithLifecycle()

    var showAccountMenu by remember { mutableStateOf(false) }

    // Graceful hardware back handling between steps
    BackHandler(enabled = uiState.currentDestination != AtelierDestination.DISCOVER) {
        val previous = when (uiState.currentDestination) {
            AtelierDestination.TECH_PACK -> AtelierDestination.TWEAKS
            AtelierDestination.TWEAKS -> AtelierDestination.STUDIO
            AtelierDestination.STUDIO, AtelierDestination.ARCHIVE -> AtelierDestination.DISCOVER
            AtelierDestination.DISCOVER -> AtelierDestination.DISCOVER
        }
        atelierViewModel.navigateTo(previous)
    }

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            atelierViewModel.clearSnackbar()
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 700.dp
        val lookbookColumns = if (maxWidth >= 900.dp) 3 else 2

        val navContent: @Composable () -> Unit = {
            Column(modifier = Modifier.fillMaxSize()) {
                // Royal Editorial Header with Creator Credit & Role Calibration Pill
                Surface(
                    color = MaterialTheme.colorScheme.background.copy(alpha = 0.96f),
                    border = BorderStroke(0.5.dp, GoldHairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, AntiqueGold)
                                ) {
                                    AsyncImage(
                                        model = R.drawable.img_virasat_emblem_1798379207314,
                                        contentDescription = "Virasat Atelier crest",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Virasat Atelier",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = RoyalBurgundy,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Conceptualized & Directed by Kinshuk Garg",
                                        fontFamily = CormorantGaramondFontFamily,
                                        fontStyle = FontStyle.Italic,
                                        fontSize = 12.sp,
                                        color = EmeraldAccent,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Box {
                                IconButton(
                                    onClick = { showAccountMenu = true },
                                    modifier = Modifier.testTag("account_menu_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Logout,
                                        contentDescription = "Account menu",
                                        tint = RoyalBurgundy,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                DropdownMenu(
                                    expanded = showAccountMenu,
                                    onDismissRequest = { showAccountMenu = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text(userDisplayName, maxLines = 1) },
                                        enabled = false,
                                        onClick = {}
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Calibrate Role & Occasion") },
                                        onClick = {
                                            showAccountMenu = false
                                            atelierViewModel.openRoleSetup()
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Sign Out") },
                                        onClick = {
                                            showAccountMenu = false
                                            signOutUser(credentialManager, scope)
                                        }
                                    )
                                }
                            }
                        }

                        AtelierCalibrationPill(
                            role = uiState.profile.role,
                            occasion = "${uiState.profile.effectiveOccasion} · ${uiState.profile.venueWeather}",
                            onClick = { atelierViewModel.openRoleSetup() },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    Crossfade(
                        targetState = uiState.currentDestination,
                        label = "atelier_step"
                    ) { dest ->
                        when (dest) {
                            AtelierDestination.DISCOVER -> DiscoverScreen(
                                profile = uiState.profile,
                                selectedAesthetic = uiState.selectedAesthetic,
                                roleFilterEnabled = uiState.roleFilterEnabled,
                                looks = atelierViewModel.filteredLookbook(),
                                moodboardState = moodboardState,
                                columns = lookbookColumns,
                                onSelectAesthetic = atelierViewModel::selectAesthetic,
                                onToggleRoleFilter = atelierViewModel::toggleRoleFilter,
                                onToggleSave = atelierViewModel::toggleMoodboard,
                                onRemoveSavedDoc = atelierViewModel::removeMoodboardLook,
                                onRemixLook = atelierViewModel::remixLook
                            )

                            AtelierDestination.STUDIO -> StudioScreen(
                                profile = uiState.profile,
                                remixedLook = uiState.remixedLook,
                                briefText = uiState.briefText,
                                referenceLink = uiState.referenceLink,
                                extractionNote = uiState.extractionNote,
                                inspirationPhotoUri = uiState.inspirationPhotoUri,
                                personalPhotoUri = uiState.personalPhotoUri,
                                isGenerating = uiState.conceptsState is com.example.data.AsyncUiState.Loading,
                                onBriefChange = atelierViewModel::updateBriefText,
                                onReferenceLinkChange = atelierViewModel::updateReferenceLink,
                                onExtractionNoteChange = atelierViewModel::updateExtractionNote,
                                onInspirationPhotoPicked = atelierViewModel::setInspirationPhoto,
                                onPersonalPhotoPicked = atelierViewModel::setPersonalPhoto,
                                onClearRemixedLook = atelierViewModel::clearRemixedLook,
                                onStarterPrompt = atelierViewModel::applyStarterPrompt,
                                onGenerateConcepts = { atelierViewModel.generateConcepts(context) }
                            )

                            AtelierDestination.TWEAKS -> TweaksScreen(
                                conceptsState = uiState.conceptsState,
                                progressLabel = uiState.conceptsProgressLabel,
                                directorBriefing = uiState.directorBriefing,
                                concepts = uiState.concepts,
                                selectedConcept = uiState.selectedConcept,
                                tweaks = uiState.tweakSpec,
                                chatMessages = uiState.chatMessages,
                                streamingChatDraft = uiState.streamingChatDraft,
                                isChatLoading = uiState.isChatLoading,
                                isSavingArchive = uiState.isSavingArchive,
                                onRetryConcepts = { atelierViewModel.generateConcepts(context) },
                                onGoToStudio = { atelierViewModel.navigateTo(AtelierDestination.STUDIO) },
                                onSelectConcept = atelierViewModel::selectConcept,
                                onNecklineChange = atelierViewModel::updateNeckline,
                                onSleeveChange = atelierViewModel::updateSleeveStyle,
                                onLengthChange = atelierViewModel::updateLengthSpec,
                                onGheraChange = atelierViewModel::updateGheraVolume,
                                onDensityChange = atelierViewModel::updateEmbroideryDensity,
                                onBorderChange = atelierViewModel::updateBorderWidth,
                                onColorShadeChange = atelierViewModel::updateColorShade,
                                onSendChat = atelierViewModel::sendDirectorChat,
                                onSaveSession = atelierViewModel::saveCurrentSession,
                                onGenerateTechPack = atelierViewModel::generateMasterjiTechPack
                            )

                            AtelierDestination.TECH_PACK -> TechPackScreen(
                                techPackState = uiState.techPackState,
                                isSavingArchive = uiState.isSavingArchive,
                                isExportingPdf = uiState.isExportingPdf,
                                onRetry = atelierViewModel::generateMasterjiTechPack,
                                onGoToTweaks = { atelierViewModel.navigateTo(AtelierDestination.TWEAKS) },
                                onSaveToArchive = atelierViewModel::saveTechPackToArchive,
                                onExportPdf = { pack -> atelierViewModel.exportTechPackPdf(context, pack) }
                            )

                            AtelierDestination.ARCHIVE -> ArchiveScreen(
                                moodboardState = moodboardState,
                                sessionsState = sessionsState,
                                techPacksState = techPacksState,
                                onRemixSavedLook = atelierViewModel::remixLook,
                                onDeleteMoodboardLook = atelierViewModel::removeMoodboardLook,
                                onRestoreSession = atelierViewModel::loadSessionIntoStudio,
                                onDeleteSession = atelierViewModel::deleteSession,
                                onOpenTechPack = atelierViewModel::openArchivedTechPack,
                                onExportPdf = { pack -> atelierViewModel.exportTechPackPdf(context, pack) },
                                onDeleteTechPack = atelierViewModel::deleteTechPack
                            )
                        }
                    }
                }
            }
        }

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (!isExpanded) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets.navigationBars,
                        tonalElevation = 3.dp
                    ) {
                        AtelierDestination.entries.forEach { dest ->
                            val selected = uiState.currentDestination == dest
                            NavigationBarItem(
                                selected = selected,
                                onClick = { atelierViewModel.navigateTo(dest) },
                                icon = {
                                    Icon(
                                        imageVector = destinationIcon(dest, selected),
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = RoyalBurgundy,
                                    selectedTextColor = RoyalBurgundy,
                                    indicatorColor = AntiqueGold.copy(alpha = 0.25f),
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag("nav_${dest.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            if (isExpanded) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        Spacer(modifier = Modifier.weight(1f))
                        AtelierDestination.entries.forEach { dest ->
                            val selected = uiState.currentDestination == dest
                            NavigationRailItem(
                                selected = selected,
                                onClick = { atelierViewModel.navigateTo(dest) },
                                icon = {
                                    Icon(
                                        imageVector = destinationIcon(dest, selected),
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = RoyalBurgundy,
                                    selectedTextColor = RoyalBurgundy,
                                    indicatorColor = AntiqueGold.copy(alpha = 0.25f)
                                )
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        navContent()
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    navContent()
                }
            }
        }
    }

    if (uiState.showRoleSetupSheet) {
        RoleSetupSheet(
            currentProfile = uiState.profile,
            onDismiss = { atelierViewModel.dismissRoleSetup() },
            onSave = { atelierViewModel.saveRoleProfile(it) }
        )
    }
}

private fun destinationIcon(dest: AtelierDestination, selected: Boolean): ImageVector = when (dest) {
    AtelierDestination.DISCOVER -> if (selected) Icons.Filled.Explore else Icons.Outlined.Explore
    AtelierDestination.STUDIO -> if (selected) Icons.Filled.AutoAwesome else Icons.Outlined.AutoAwesome
    AtelierDestination.TWEAKS -> if (selected) Icons.Filled.Tune else Icons.Outlined.Tune
    AtelierDestination.TECH_PACK -> if (selected) Icons.Filled.Description else Icons.Outlined.Description
    AtelierDestination.ARCHIVE -> if (selected) Icons.Filled.CollectionsBookmark else Icons.Outlined.CollectionsBookmark
}
