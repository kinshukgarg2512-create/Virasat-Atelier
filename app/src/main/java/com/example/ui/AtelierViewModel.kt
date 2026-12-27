package com.example.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.CoutureDirectorAiService
import com.example.data.AsyncUiState
import com.example.data.AtelierProfile
import com.example.data.CoachChatMessage
import com.example.data.CoutureSession
import com.example.data.LookbookCatalog
import com.example.data.LookbookItem
import com.example.data.MasterjiTechPack
import com.example.data.MoodboardLook
import com.example.data.OutfitConcept
import com.example.data.TweakSpec
import com.example.data.VirasatAtelierRepository
import com.example.pdf.TechPackPdfExporter
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

enum class AtelierDestination(val label: String, val stepNumber: Int?) {
    DISCOVER("Discover", 1),
    STUDIO("Studio", 2),
    TWEAKS("Tweaks", 3),
    TECH_PACK("Tech-Pack", 4),
    ARCHIVE("Archive", null)
}

data class AtelierUiState(
    val currentDestination: AtelierDestination = AtelierDestination.DISCOVER,
    val profile: AtelierProfile = AtelierProfile(),
    val showRoleSetupSheet: Boolean = false,
    val selectedAesthetic: String = "All",
    val roleFilterEnabled: Boolean = false,
    // Step 2: Idea Studio
    val remixedLook: LookbookItem? = null,
    val briefText: String = "",
    val referenceLink: String = "",
    val extractionNote: String = "",
    val inspirationPhotoUri: Uri? = null,
    val personalPhotoUri: Uri? = null,
    // Step 3: Concepts & Tweaks
    val directorBriefing: String = "",
    val concepts: List<OutfitConcept> = emptyList(),
    val selectedConceptId: String? = null,
    val tweakSpec: TweakSpec = TweakSpec(),
    val chatMessages: List<CoachChatMessage> = emptyList(),
    val streamingChatDraft: String = "",
    val isChatLoading: Boolean = false,
    // Generation & Save States
    val conceptsState: AsyncUiState<List<OutfitConcept>> = AsyncUiState.Idle,
    val conceptsProgressLabel: String = "The Couture Director is reviewing your brief…",
    val techPackState: AsyncUiState<MasterjiTechPack> = AsyncUiState.Idle,
    val activeTechPack: MasterjiTechPack? = null,
    val activeSessionDocId: String? = null,
    val isExportingPdf: Boolean = false,
    val isSavingArchive: Boolean = false,
    val snackbarMessage: String? = null
) {
    val selectedConcept: OutfitConcept?
        get() = concepts.firstOrNull { it.id == selectedConceptId } ?: concepts.firstOrNull()
}

class AtelierViewModel(
    private val repository: VirasatAtelierRepository,
    private val aiService: CoutureDirectorAiService = CoutureDirectorAiService()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AtelierUiState())
    val uiState: StateFlow<AtelierUiState> = _uiState.asStateFlow()

    val moodboardState: StateFlow<AsyncUiState<List<MoodboardLook>>> =
        repository.observeMoodboard()
            .map<List<MoodboardLook>, AsyncUiState<List<MoodboardLook>>> { AsyncUiState.Success(it) }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                emit(AsyncUiState.Error((fsError ?: error).localizedMessage ?: "Unable to sync moodboard."))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AsyncUiState.Loading)

    val sessionsState: StateFlow<AsyncUiState<List<CoutureSession>>> =
        repository.observeSessions()
            .map<List<CoutureSession>, AsyncUiState<List<CoutureSession>>> { AsyncUiState.Success(it) }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                emit(AsyncUiState.Error((fsError ?: error).localizedMessage ?: "Unable to load saved sessions."))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AsyncUiState.Loading)

    val techPacksState: StateFlow<AsyncUiState<List<MasterjiTechPack>>> =
        repository.observeTechPacks()
            .map<List<MasterjiTechPack>, AsyncUiState<List<MasterjiTechPack>>> { AsyncUiState.Success(it) }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                emit(AsyncUiState.Error((fsError ?: error).localizedMessage ?: "Unable to load tech-packs."))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AsyncUiState.Loading)

    init {
        viewModelScope.launch {
            repository.observeProfile()
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    Log.w("AtelierVM", "Profile stream interrupted: ${(fsError ?: error).message}")
                }
                .collect { loaded ->
                    if (loaded != null) {
                        _uiState.update { it.copy(profile = loaded) }
                    } else {
                        // First-time user calibration sheet
                        _uiState.update { it.copy(showRoleSetupSheet = true) }
                    }
                }
        }
    }

    fun navigateTo(destination: AtelierDestination) {
        _uiState.update { it.copy(currentDestination = destination) }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun openRoleSetup() {
        _uiState.update { it.copy(showRoleSetupSheet = true) }
    }

    fun dismissRoleSetup() {
        _uiState.update { it.copy(showRoleSetupSheet = false) }
    }

    fun saveRoleProfile(profile: AtelierProfile) {
        _uiState.update { it.copy(profile = profile, showRoleSetupSheet = false) }
        viewModelScope.launch {
            repository.saveProfile(profile)
                .onSuccess {
                    _uiState.update {
                        it.copy(snackbarMessage = "Styled for ${profile.role} · ${profile.effectiveOccasion}")
                    }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(snackbarMessage = e.localizedMessage ?: "Could not save profile calibration.")
                    }
                }
        }
    }

    fun selectAesthetic(aesthetic: String) {
        _uiState.update { it.copy(selectedAesthetic = aesthetic) }
    }

    fun toggleRoleFilter() {
        _uiState.update { it.copy(roleFilterEnabled = !it.roleFilterEnabled) }
    }

    fun toggleMoodboard(look: LookbookItem, isCurrentlySaved: Boolean) {
        viewModelScope.launch {
            repository.toggleMoodboardLook(look, isCurrentlySaved)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            snackbarMessage = if (isCurrentlySaved) "Removed from Moodboard" else "Saved to Moodboard"
                        )
                    }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(snackbarMessage = e.localizedMessage ?: "Moodboard sync failed.")
                    }
                }
        }
    }

    fun removeMoodboardLook(docId: String) {
        viewModelScope.launch {
            repository.removeMoodboardLook(docId)
                .onFailure { e ->
                    _uiState.update { it.copy(snackbarMessage = e.localizedMessage ?: "Could not remove look.") }
                }
        }
    }

    fun remixLook(look: LookbookItem) {
        _uiState.update { state ->
            val seededBrief = if (state.briefText.isBlank()) {
                "Remix '${look.title}' (${look.fabricNote}) for my ${state.profile.effectiveOccasion}. Keep the heritage poise, adjust comfort for ${state.profile.venueWeather}."
            } else state.briefText
            state.copy(
                remixedLook = look,
                briefText = seededBrief,
                currentDestination = AtelierDestination.STUDIO,
                snackbarMessage = "Loaded '${look.title}' into Idea Studio"
            )
        }
    }

    fun clearRemixedLook() {
        _uiState.update { it.copy(remixedLook = null) }
    }

    fun updateBriefText(text: String) {
        _uiState.update { it.copy(briefText = text) }
    }

    fun updateReferenceLink(link: String) {
        _uiState.update { it.copy(referenceLink = link) }
    }

    fun updateExtractionNote(note: String) {
        _uiState.update { it.copy(extractionNote = note) }
    }

    fun setInspirationPhoto(uri: Uri?) {
        _uiState.update { it.copy(inspirationPhotoUri = uri) }
    }

    fun setPersonalPhoto(uri: Uri?) {
        _uiState.update { it.copy(personalPhotoUri = uri) }
    }

    fun applyStarterPrompt(prompt: String) {
        _uiState.update { it.copy(briefText = prompt) }
    }

    fun generateConcepts(context: Context) {
        val current = _uiState.value
        val hasInput = current.briefText.isNotBlank() ||
            current.remixedLook != null ||
            current.inspirationPhotoUri != null ||
            current.personalPhotoUri != null ||
            current.extractionNote.isNotBlank()
        if (!hasInput) {
            _uiState.update {
                it.copy(snackbarMessage = "Add a brief, remix a look, or attach a reference photo first.")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    conceptsState = AsyncUiState.Loading,
                    conceptsProgressLabel = "Preparing references for The Couture Director…",
                    currentDestination = AtelierDestination.TWEAKS
                )
            }
            try {
                val inspoBitmap = current.inspirationPhotoUri?.let { decodeScaledBitmap(context, it) }
                val personalBitmap = current.personalPhotoUri?.let { decodeScaledBitmap(context, it) }

                val (briefing, concepts) = aiService.generateOutfitConcepts(
                    profile = current.profile,
                    briefText = current.briefText,
                    remixedLookTitle = current.remixedLook?.title,
                    remixedLookFabric = current.remixedLook?.fabricNote,
                    referenceLink = current.referenceLink,
                    extractionNote = current.extractionNote,
                    inspirationPhoto = inspoBitmap,
                    personalPhoto = personalBitmap,
                    onProgressText = { label ->
                        _uiState.update { it.copy(conceptsProgressLabel = label) }
                    }
                )
                val first = concepts.firstOrNull()
                val initialTweaks = if (first != null) {
                    TweakSpec(
                        neckline = first.defaultNeckline,
                        sleeveStyle = first.defaultSleeve,
                        lengthSpec = first.defaultLength,
                        gheraVolume = first.defaultGhera,
                        embroideryDensity = first.defaultDensity,
                        borderWidth = first.defaultBorder,
                        colorShade = first.defaultColorShade
                    )
                } else current.tweakSpec

                _uiState.update {
                    it.copy(
                        directorBriefing = briefing,
                        concepts = concepts,
                        selectedConceptId = first?.id,
                        tweakSpec = initialTweaks,
                        conceptsState = AsyncUiState.Success(concepts),
                        chatMessages = listOf(
                            CoachChatMessage(
                                id = UUID.randomUUID().toString(),
                                isUser = false,
                                text = briefing
                            )
                        )
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e("AtelierVM", "Concept generation timed out", e)
                _uiState.update {
                    it.copy(conceptsState = AsyncUiState.Error("The Couture Director timed out. Please retry."))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("AtelierVM", "Concept generation failed", e)
                _uiState.update {
                    it.copy(
                        conceptsState = AsyncUiState.Error(
                            e.localizedMessage ?: "Failed to curate concepts. Please check connectivity and retry."
                        )
                    )
                }
            }
        }
    }

    fun selectConcept(concept: OutfitConcept) {
        _uiState.update { state ->
            state.copy(
                selectedConceptId = concept.id,
                tweakSpec = TweakSpec(
                    neckline = concept.defaultNeckline,
                    sleeveStyle = concept.defaultSleeve,
                    lengthSpec = concept.defaultLength,
                    gheraVolume = concept.defaultGhera,
                    embroideryDensity = concept.defaultDensity,
                    borderWidth = concept.defaultBorder,
                    colorShade = concept.defaultColorShade
                )
            )
        }
    }

    // State-preserving precision micro-tweaks (changing one keeps the rest untouched)
    fun updateNeckline(value: String) = _uiState.update { it.copy(tweakSpec = it.tweakSpec.copy(neckline = value)) }
    fun updateSleeveStyle(value: String) = _uiState.update { it.copy(tweakSpec = it.tweakSpec.copy(sleeveStyle = value)) }
    fun updateLengthSpec(value: String) = _uiState.update { it.copy(tweakSpec = it.tweakSpec.copy(lengthSpec = value)) }
    fun updateGheraVolume(value: String) = _uiState.update { it.copy(tweakSpec = it.tweakSpec.copy(gheraVolume = value)) }
    fun updateEmbroideryDensity(value: String) = _uiState.update { it.copy(tweakSpec = it.tweakSpec.copy(embroideryDensity = value)) }
    fun updateBorderWidth(value: String) = _uiState.update { it.copy(tweakSpec = it.tweakSpec.copy(borderWidth = value)) }
    fun updateColorShade(value: String) = _uiState.update { it.copy(tweakSpec = it.tweakSpec.copy(colorShade = value)) }

    fun sendDirectorChat(message: String) {
        val trimmed = message.trim()
        val concept = _uiState.value.selectedConcept ?: return
        if (trimmed.isEmpty()) return

        val userMsg = CoachChatMessage(UUID.randomUUID().toString(), true, trimmed)
        _uiState.update {
            it.copy(
                chatMessages = it.chatMessages + userMsg,
                streamingChatDraft = "",
                isChatLoading = true
            )
        }
        viewModelScope.launch {
            try {
                val state = _uiState.value
                val reply = aiService.streamDirectorTweakReply(
                    profile = state.profile,
                    concept = concept,
                    tweaks = state.tweakSpec,
                    history = state.chatMessages,
                    userRequest = trimmed,
                    onChunk = { partial ->
                        _uiState.update { it.copy(streamingChatDraft = partial) }
                    }
                )
                val finalReply = reply.ifBlank { "Refinement noted—your base silhouette remains preserved." }
                _uiState.update {
                    it.copy(
                        chatMessages = it.chatMessages + CoachChatMessage(
                            id = UUID.randomUUID().toString(),
                            isUser = false,
                            text = finalReply
                        ),
                        streamingChatDraft = "",
                        isChatLoading = false
                    )
                }
            } catch (e: TimeoutCancellationException) {
                _uiState.update {
                    it.copy(
                        isChatLoading = false,
                        streamingChatDraft = "",
                        snackbarMessage = "Director reply timed out. Please try again."
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("AtelierVM", "Director chat failed", e)
                _uiState.update {
                    it.copy(
                        isChatLoading = false,
                        streamingChatDraft = "",
                        snackbarMessage = e.localizedMessage ?: "Could not reach The Couture Director."
                    )
                }
            }
        }
    }

    fun saveCurrentSession() {
        val state = _uiState.value
        val concept = state.selectedConcept
        val session = CoutureSession(
            sessionTitle = concept?.title ?: state.remixedLook?.title ?: "${state.profile.effectiveOccasion} Look",
            role = state.profile.role,
            occasion = state.profile.effectiveOccasion,
            briefText = state.briefText,
            referenceLink = state.referenceLink,
            extractionNote = state.extractionNote,
            remixedLookTitle = state.remixedLook?.title.orEmpty(),
            selectedConceptTitle = concept?.title.orEmpty(),
            selectedConceptSummary = concept?.summary.orEmpty(),
            coachNotes = state.directorBriefing,
            tweakSummary = state.tweakSpec.toSummary(),
            neckline = state.tweakSpec.neckline,
            sleeveStyle = state.tweakSpec.sleeveStyle,
            lengthSpec = state.tweakSpec.lengthSpec,
            gheraVolume = state.tweakSpec.gheraVolume,
            embroideryDensity = state.tweakSpec.embroideryDensity,
            borderWidth = state.tweakSpec.borderWidth,
            colorShade = state.tweakSpec.colorShade
        )
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingArchive = true) }
            repository.saveSession(session, state.activeSessionDocId)
                .onSuccess { docId ->
                    _uiState.update {
                        it.copy(
                            activeSessionDocId = docId,
                            isSavingArchive = false,
                            snackbarMessage = "Studio session synced to your cloud Archive."
                        )
                    }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isSavingArchive = false,
                            snackbarMessage = e.localizedMessage ?: "Could not save session."
                        )
                    }
                }
        }
    }

    fun loadSessionIntoStudio(session: CoutureSession) {
        val restoredConcept = if (session.selectedConceptTitle.isNotBlank()) {
            OutfitConcept(
                id = "restored_${session.id}",
                title = session.selectedConceptTitle,
                silhouette = "Saved Couture Draft",
                summary = session.selectedConceptSummary,
                whyItFlatters = session.coachNotes,
                fabricAndClimate = "Tailored for ${session.occasion}",
                etiquetteNote = "Balanced for ${session.role}",
                stylingAndDrape = "Refined from your saved archive",
                colorPaletteLabel = session.colorShade,
                paletteHexes = listOf("#4A0E22", "#C5A059", "#F8F4EC"),
                defaultNeckline = session.neckline,
                defaultSleeve = session.sleeveStyle,
                defaultLength = session.lengthSpec,
                defaultGhera = session.gheraVolume,
                defaultDensity = session.embroideryDensity,
                defaultBorder = session.borderWidth,
                defaultColorShade = session.colorShade
            )
        } else null

        _uiState.update { state ->
            state.copy(
                activeSessionDocId = session.id.ifBlank { null },
                briefText = session.briefText,
                referenceLink = session.referenceLink,
                extractionNote = session.extractionNote,
                directorBriefing = session.coachNotes,
                concepts = if (restoredConcept != null) listOf(restoredConcept) else state.concepts,
                selectedConceptId = restoredConcept?.id ?: state.selectedConceptId,
                conceptsState = if (restoredConcept != null) AsyncUiState.Success(listOf(restoredConcept)) else state.conceptsState,
                tweakSpec = TweakSpec(
                    neckline = session.neckline,
                    sleeveStyle = session.sleeveStyle,
                    lengthSpec = session.lengthSpec,
                    gheraVolume = session.gheraVolume,
                    embroideryDensity = session.embroideryDensity,
                    borderWidth = session.borderWidth,
                    colorShade = session.colorShade
                ),
                currentDestination = AtelierDestination.TWEAKS,
                snackbarMessage = "Restored '${session.sessionTitle}'"
            )
        }
    }

    fun deleteSession(sessionId: String) {
        viewModelScope.launch {
            repository.deleteSession(sessionId)
                .onSuccess {
                    _uiState.update { it.copy(snackbarMessage = "Session deleted.") }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(snackbarMessage = e.localizedMessage ?: "Delete failed.") }
                }
        }
    }

    fun generateMasterjiTechPack() {
        val state = _uiState.value
        val concept = state.selectedConcept
        if (concept == null) {
            _uiState.update {
                it.copy(snackbarMessage = "Curate and select an outfit concept in Tweaks first.")
            }
            return
        }
        val chatNotes = state.chatMessages.filter { !it.isUser }.takeLast(2).joinToString(" ") { it.text }
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    techPackState = AsyncUiState.Loading,
                    currentDestination = AtelierDestination.TECH_PACK
                )
            }
            try {
                val pack = aiService.generateTechPack(
                    profile = state.profile,
                    concept = concept,
                    tweaks = state.tweakSpec,
                    chatNotes = chatNotes
                )
                _uiState.update {
                    it.copy(
                        activeTechPack = pack,
                        techPackState = AsyncUiState.Success(pack)
                    )
                }
            } catch (e: TimeoutCancellationException) {
                _uiState.update {
                    it.copy(techPackState = AsyncUiState.Error("Tech-Pack generation timed out. Please retry."))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("AtelierVM", "Tech-Pack generation failed", e)
                _uiState.update {
                    it.copy(
                        techPackState = AsyncUiState.Error(
                            e.localizedMessage ?: "Could not generate Masterji Tech-Pack."
                        )
                    )
                }
            }
        }
    }

    fun saveTechPackToArchive() {
        val pack = _uiState.value.activeTechPack ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingArchive = true) }
            repository.saveTechPack(pack)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isSavingArchive = false,
                            snackbarMessage = "Masterji Tech-Pack saved to cloud Archive."
                        )
                    }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isSavingArchive = false,
                            snackbarMessage = e.localizedMessage ?: "Could not save tech-pack."
                        )
                    }
                }
        }
    }

    fun openArchivedTechPack(pack: MasterjiTechPack) {
        _uiState.update {
            it.copy(
                activeTechPack = pack,
                techPackState = AsyncUiState.Success(pack),
                currentDestination = AtelierDestination.TECH_PACK
            )
        }
    }

    fun deleteTechPack(packId: String) {
        viewModelScope.launch {
            repository.deleteTechPack(packId)
                .onSuccess { _uiState.update { it.copy(snackbarMessage = "Tech-Pack deleted.") } }
                .onFailure { e -> _uiState.update { it.copy(snackbarMessage = e.localizedMessage ?: "Delete failed.") } }
        }
    }

    fun exportTechPackPdf(context: Context, pack: MasterjiTechPack) {
        viewModelScope.launch {
            _uiState.update { it.copy(isExportingPdf = true) }
            TechPackPdfExporter.exportAndShare(context, pack)
                .onSuccess {
                    _uiState.update { it.copy(isExportingPdf = false) }
                }
                .onFailure { e ->
                    Log.e("AtelierVM", "PDF export failed", e)
                    _uiState.update {
                        it.copy(
                            isExportingPdf = false,
                            snackbarMessage = e.localizedMessage ?: "Could not generate PDF."
                        )
                    }
                }
        }
    }

    fun filteredLookbook(): List<LookbookItem> {
        val state = _uiState.value
        val byAesthetic = if (state.selectedAesthetic == "All") {
            LookbookCatalog.allLooks
        } else {
            LookbookCatalog.allLooks.filter { it.aesthetic == state.selectedAesthetic }
        }
        if (!state.roleFilterEnabled) return byAesthetic
        val roleMatches = byAesthetic.filter { look ->
            look.roles.any { it.contains(state.profile.role.split(" ").first(), ignoreCase = true) } ||
                look.occasions.any { it.equals(state.profile.occasion, ignoreCase = true) }
        }
        return roleMatches.ifEmpty { byAesthetic }
    }

    private suspend fun decodeScaledBitmap(context: Context, uri: Uri): Bitmap? =
        withContext(Dispatchers.IO) {
            try {
                val maxDim = 1024
                val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, boundsOpts)
                }
                var sample = 1
                while (boundsOpts.outWidth / sample > maxDim || boundsOpts.outHeight / sample > maxDim) {
                    sample *= 2
                }
                val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
                context.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, decodeOpts)
                }
            } catch (e: Exception) {
                Log.w("AtelierVM", "Could not decode image URI: ${e.message}")
                null
            }
        }
}
