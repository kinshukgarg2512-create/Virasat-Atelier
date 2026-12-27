package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import com.example.data.AsyncUiState
import com.example.data.CoachChatMessage
import com.example.data.CoutureOptions
import com.example.data.OutfitConcept
import com.example.data.TweakSpec
import com.example.ui.components.CoutureCoachBanner
import com.example.ui.components.GoldOrnamentDivider
import com.example.ui.components.RoyalCard
import com.example.ui.components.SectionEyebrow
import com.example.ui.components.SwatchRow
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.CormorantGaramondFontFamily
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.GoldHairline
import com.example.ui.theme.IvoryParchment
import com.example.ui.theme.RoyalBurgundy

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TweaksScreen(
    conceptsState: AsyncUiState<List<OutfitConcept>>,
    progressLabel: String,
    directorBriefing: String,
    concepts: List<OutfitConcept>,
    selectedConcept: OutfitConcept?,
    tweaks: TweakSpec,
    chatMessages: List<CoachChatMessage>,
    streamingChatDraft: String,
    isChatLoading: Boolean,
    isSavingArchive: Boolean,
    onRetryConcepts: () -> Unit,
    onGoToStudio: () -> Unit,
    onSelectConcept: (OutfitConcept) -> Unit,
    onNecklineChange: (String) -> Unit,
    onSleeveChange: (String) -> Unit,
    onLengthChange: (String) -> Unit,
    onGheraChange: (String) -> Unit,
    onDensityChange: (String) -> Unit,
    onBorderChange: (String) -> Unit,
    onColorShadeChange: (String) -> Unit,
    onSendChat: (String) -> Unit,
    onSaveSession: () -> Unit,
    onGenerateTechPack: () -> Unit
) {
    var chatInput by remember { mutableStateOf("") }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        when (conceptsState) {
            is AsyncUiState.Idle -> {
                Column(
                    modifier = Modifier
                        .widthIn(max = 520.dp)
                        .padding(28.dp)
                        .align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = AntiqueGold,
                        modifier = Modifier.size(44.dp)
                    )
                    Text(
                        text = "Your Precision Tweak Studio",
                        style = MaterialTheme.typography.headlineLarge,
                        color = RoyalBurgundy
                    )
                    Text(
                        text = "First share your idea or remix a look in the Idea Studio so The Couture Director can curate 3 bespoke concepts for you.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = onGoToStudio,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RoyalBurgundy,
                            contentColor = IvoryParchment
                        ),
                        modifier = Modifier.testTag("tweaks_go_to_studio_button")
                    ) {
                        Text("Open Idea Studio")
                    }
                }
            }

            is AsyncUiState.Loading -> {
                Column(
                    modifier = Modifier
                        .padding(28.dp)
                        .align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    CircularProgressIndicator(
                        color = RoyalBurgundy,
                        trackColor = AntiqueGold.copy(alpha = 0.25f)
                    )
                    Text(
                        text = progressLabel,
                        style = MaterialTheme.typography.titleMedium,
                        color = RoyalBurgundy
                    )
                    Text(
                        text = "Balancing silhouette, climate fabric, and wedding etiquette.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            is AsyncUiState.Error -> {
                Column(
                    modifier = Modifier
                        .widthIn(max = 520.dp)
                        .padding(28.dp)
                        .align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Could Not Curate Concepts",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.error
                    )
                    Text(
                        text = conceptsState.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = onRetryConcepts,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RoyalBurgundy,
                            contentColor = IvoryParchment
                        ),
                        modifier = Modifier.testTag("retry_concepts_button")
                    ) {
                        Text("Retry with Couture Director")
                    }
                }
            }

            is AsyncUiState.Success -> {
                Column(
                    modifier = Modifier
                        .widthIn(max = 720.dp)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    SectionEyebrow("Step 03 · Concepts & Precision Tweaks")
                    Text(
                        text = "Select & Sculpt Your Look",
                        style = MaterialTheme.typography.headlineLarge,
                        color = RoyalBurgundy
                    )

                    if (directorBriefing.isNotBlank()) {
                        CoutureCoachBanner(
                            eyebrow = "Couture Director Briefing",
                            message = directorBriefing
                        )
                    }

                    // 2-3 Curated Concepts
                    concepts.forEach { concept ->
                        val isSelected = concept.id == selectedConcept?.id
                        ConceptCard(
                            concept = concept,
                            isSelected = isSelected,
                            onSelect = { onSelectConcept(concept) }
                        )
                    }

                    if (selectedConcept != null) {
                        GoldOrnamentDivider()

                        // Precision Tweak Studio
                        RoyalCard(borderColor = AntiqueGold.copy(alpha = 0.65f)) {
                            SectionEyebrow("Precision Tweak Studio · Zero Drift")
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Customizing: ${selectedConcept.title}",
                                style = MaterialTheme.typography.titleLarge,
                                color = RoyalBurgundy
                            )
                            Text(
                                text = "Adjust any detail below — every other approved decision stays locked.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            TweakPillRow("Neckline Depth", CoutureOptions.necklines, tweaks.neckline, onNecklineChange)
                            TweakPillRow("Sleeve Style", CoutureOptions.sleeveStyles, tweaks.sleeveStyle, onSleeveChange)
                            TweakPillRow("Blouse / Kurti Length", CoutureOptions.lengthSpecs, tweaks.lengthSpec, onLengthChange)
                            TweakPillRow("Flare / Ghera Volume", CoutureOptions.gheraVolumes, tweaks.gheraVolume, onGheraChange)
                            TweakPillRow("Embroidery Density", CoutureOptions.embroideryDensities, tweaks.embroideryDensity, onDensityChange)
                            TweakPillRow("Border Width", CoutureOptions.borderWidths, tweaks.borderWidth, onBorderChange)
                            TweakPillRow("Color Shade Shift", CoutureOptions.colorShades, tweaks.colorShade, onColorShadeChange)

                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Locked Spec: ${tweaks.toSummary()}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = RoyalBurgundy,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        // Conversational Couture Director Chat
                        RoyalCard {
                            Text(
                                text = "Refine with The Couture Director",
                                style = MaterialTheme.typography.titleMedium,
                                color = RoyalBurgundy
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                chatMessages.forEach { msg ->
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (msg.isUser) {
                                            MaterialTheme.colorScheme.primaryContainer
                                        } else {
                                            EmeraldAccent.copy(alpha = 0.08f)
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text(
                                                text = if (msg.isUser) "YOU" else "COUTURE DIRECTOR",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (msg.isUser) RoyalBurgundy else EmeraldAccent
                                            )
                                            Text(
                                                text = msg.text,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                                if (isChatLoading) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = EmeraldAccent.copy(alpha = 0.08f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = streamingChatDraft.ifBlank { "Thinking through proportions & drape…" },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = EmeraldAccent,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = chatInput,
                                    onValueChange = { chatInput = it },
                                    placeholder = { Text("e.g., Border patla rakho aur dupatta sheer rakhna") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(50),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = RoyalBurgundy,
                                        unfocusedBorderColor = AntiqueGold.copy(alpha = 0.55f)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("director_chat_input")
                                )
                                IconButton(
                                    onClick = {
                                        val msg = chatInput.trim()
                                        if (msg.isNotEmpty()) {
                                            chatInput = ""
                                            onSendChat(msg)
                                        }
                                    },
                                    enabled = !isChatLoading,
                                    modifier = Modifier.testTag("send_director_chat_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Send,
                                        contentDescription = "Send refinement",
                                        tint = RoyalBurgundy
                                    )
                                }
                            }
                        }

                        // Action Row: Save Session + Generate Tech-Pack
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = onSaveSession,
                                enabled = !isSavingArchive,
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, AntiqueGold),
                                modifier = Modifier
                                    .height(52.dp)
                                    .testTag("save_session_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.BookmarkAdd,
                                    contentDescription = null,
                                    tint = RoyalBurgundy,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Save Draft", color = RoyalBurgundy)
                            }
                            Button(
                                onClick = onGenerateTechPack,
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = RoyalBurgundy,
                                    contentColor = IvoryParchment
                                ),
                                border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.7f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                                    .testTag("generate_tech_pack_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Description,
                                    contentDescription = null,
                                    tint = AntiqueGold,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Build Tech-Pack", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(22.dp))
                }
            }
        }
    }
}

@Composable
private fun ConceptCard(
    concept: OutfitConcept,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isSelected) 1.8.dp else 1.dp,
            color = if (isSelected) RoyalBurgundy else GoldHairline
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSelect)
            .testTag("concept_card_${concept.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = concept.silhouette.uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = EmeraldAccent
                    )
                    Text(
                        text = concept.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = RoyalBurgundy
                    )
                }
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "Selected concept",
                        tint = RoyalBurgundy,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SwatchRow(hexes = concept.paletteHexes, dotSize = 13.dp)
                Text(
                    text = concept.colorPaletteLabel,
                    fontFamily = CormorantGaramondFontFamily,
                    fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = concept.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            CoachingBullet("Why it flatters", concept.whyItFlatters)
            CoachingBullet("Fabric & climate", concept.fabricAndClimate)
            CoachingBullet("Wedding etiquette", concept.etiquetteNote)
            CoachingBullet("Jewelry & drape", concept.stylingAndDrape)
        }
    }
}

@Composable
private fun CoachingBullet(label: String, detail: String) {
    if (detail.isBlank()) return
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "$label:",
            style = MaterialTheme.typography.labelMedium,
            color = RoyalBurgundy
        )
        Text(
            text = detail,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TweakPillRow(
    title: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    Column(
        modifier = Modifier.padding(bottom = 10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            options.forEach { opt ->
                val isSelected = opt.equals(selected, ignoreCase = true)
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelect(opt) },
                    label = { Text(opt, style = MaterialTheme.typography.labelMedium) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = RoyalBurgundy,
                        selectedLabelColor = IvoryParchment,
                        containerColor = MaterialTheme.colorScheme.background
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = AntiqueGold.copy(alpha = 0.45f),
                        selectedBorderColor = AntiqueGold
                    )
                )
            }
        }
    }
}
