package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import com.example.data.AsyncUiState
import com.example.data.MasterjiTechPack
import com.example.ui.components.GoldOrnamentDivider
import com.example.ui.components.RoyalCard
import com.example.ui.components.SectionEyebrow
import com.example.ui.components.SwatchRow
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.CormorantGaramondFontFamily
import com.example.ui.theme.DeepBurgundy
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.GoldHairline
import com.example.ui.theme.GoldLight
import com.example.ui.theme.IvoryParchment
import com.example.ui.theme.RoyalBurgundy

@Composable
fun TechPackScreen(
    techPackState: AsyncUiState<MasterjiTechPack>,
    isSavingArchive: Boolean,
    isExportingPdf: Boolean,
    onRetry: () -> Unit,
    onGoToTweaks: () -> Unit,
    onSaveToArchive: () -> Unit,
    onExportPdf: (MasterjiTechPack) -> Unit
) {
    // 0 = Both Languages, 1 = English Only, 2 = Hindi Masterji Only
    var langMode by remember { mutableIntStateOf(0) }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        when (techPackState) {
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
                        imageVector = Icons.Outlined.Description,
                        contentDescription = null,
                        tint = AntiqueGold,
                        modifier = Modifier.size(44.dp)
                    )
                    Text(
                        text = "Masterji Tech-Pack Blueprint",
                        style = MaterialTheme.typography.headlineLarge,
                        color = RoyalBurgundy
                    )
                    Text(
                        text = "Finalize your concept and tweaks in Step 3 to generate a printable dual-language English & Simple Tailor Hindi blueprint.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = onGoToTweaks,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RoyalBurgundy,
                            contentColor = IvoryParchment
                        ),
                        modifier = Modifier.testTag("techpack_go_to_tweaks_button")
                    ) {
                        Text("Return to Tweaks")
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
                        text = "Drafting Masterji Tech-Pack…",
                        style = MaterialTheme.typography.titleMedium,
                        color = RoyalBurgundy
                    )
                    Text(
                        text = "Calculating fabric meterage, aster lining, embroidery map & Hindi stitching notes.",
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
                        text = "Blueprint Generation Failed",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.error
                    )
                    Text(
                        text = techPackState.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = onRetry,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RoyalBurgundy,
                            contentColor = IvoryParchment
                        ),
                        modifier = Modifier.testTag("retry_techpack_button")
                    ) {
                        Text("Retry Tech-Pack")
                    }
                }
            }

            is AsyncUiState.Success -> {
                val pack = techPackState.data
                Column(
                    modifier = Modifier
                        .widthIn(max = 720.dp)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    SectionEyebrow("Step 04 · Bilingual Boutique Blueprint")
                    Text(
                        text = "Masterji Tech-Pack",
                        style = MaterialTheme.typography.headlineLarge,
                        color = RoyalBurgundy
                    )

                    // Executive Royal Header Card
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = RoyalBurgundy,
                        border = BorderStroke(1.2.dp, AntiqueGold),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "VIRASAT ATELIER  ·  BESPOKE SPECIFICATION",
                                style = MaterialTheme.typography.labelMedium,
                                color = AntiqueGold
                            )
                            Text(
                                text = pack.title,
                                style = MaterialTheme.typography.headlineLarge,
                                color = IvoryParchment
                            )
                            Text(
                                text = "Conceptualized & Directed by Kinshuk Garg",
                                fontFamily = CormorantGaramondFontFamily,
                                fontStyle = FontStyle.Italic,
                                color = GoldLight
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SwatchRow(hexes = pack.paletteHexes, dotSize = 14.dp)
                                Text(
                                    text = "${pack.colorPaletteLabel} · ${pack.role} · ${pack.occasion}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = GoldLight
                                )
                            }
                        }
                    }

                    // Primary PDF + Cloud Archive actions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onSaveToArchive,
                            enabled = !isSavingArchive,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, AntiqueGold),
                            modifier = Modifier
                                .height(50.dp)
                                .testTag("save_techpack_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.BookmarkAdd,
                                contentDescription = null,
                                tint = RoyalBurgundy,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isSavingArchive) "Saving…" else "Save",
                                color = RoyalBurgundy
                            )
                        }
                        Button(
                            onClick = { onExportPdf(pack) },
                            enabled = !isExportingPdf,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldAccent,
                                contentColor = IvoryParchment
                            ),
                            border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.7f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("export_pdf_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PictureAsPdf,
                                contentDescription = null,
                                tint = GoldLight,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isExportingPdf) "Preparing PDF…" else "Export Printable PDF",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }

                    if (pack.tweakSummary.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, GoldHairline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Locked Spec · ${pack.tweakSummary}",
                                style = MaterialTheme.typography.bodySmall,
                                color = DeepBurgundy,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    RoyalCard {
                        Text(
                            text = "Style Coach Execution Notes",
                            style = MaterialTheme.typography.titleMedium,
                            color = RoyalBurgundy
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = pack.coachNotes,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    if (pack.fabricMeterage.isNotEmpty()) {
                        RoyalCard {
                            Text(
                                text = "Fabric Meterage & Lining (Aster)",
                                style = MaterialTheme.typography.titleMedium,
                                color = RoyalBurgundy
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            pack.fabricMeterage.forEach { item ->
                                SpecBullet(item, RoyalBurgundy)
                            }
                        }
                    }

                    if (pack.embroideryMap.isNotEmpty()) {
                        RoyalCard {
                            Text(
                                text = "Embroidery & Work Placement Map",
                                style = MaterialTheme.typography.titleMedium,
                                color = EmeraldAccent
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            pack.embroideryMap.forEach { item ->
                                SpecBullet(item, EmeraldAccent)
                            }
                        }
                    }

                    if (pack.stylingChecklist.isNotEmpty()) {
                        RoyalCard {
                            Text(
                                text = "Styling, Drape & Footwear Balance",
                                style = MaterialTheme.typography.titleMedium,
                                color = RoyalBurgundy
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            pack.stylingChecklist.forEach { item ->
                                Row(
                                    modifier = Modifier.padding(vertical = 3.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = AntiqueGold,
                                        modifier = Modifier
                                            .padding(top = 2.dp)
                                            .size(16.dp)
                                    )
                                    Text(
                                        text = item,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    GoldOrnamentDivider()

                    // Bilingual Instructions Toggle
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Dual-Language", "English", "मास्टरजी हिंदी").forEachIndexed { idx, label ->
                            FilterChip(
                                selected = langMode == idx,
                                onClick = { langMode = idx },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = RoyalBurgundy,
                                    selectedLabelColor = IvoryParchment
                                )
                            )
                        }
                    }

                    if (langMode == 0 || langMode == 1) {
                        RoyalCard {
                            SectionEyebrow("English Boutique Blueprint")
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = pack.englishInstructions,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    if (langMode == 0 || langMode == 2) {
                        RoyalCard(
                            containerColor = EmeraldAccent.copy(alpha = 0.06f),
                            borderColor = EmeraldAccent.copy(alpha = 0.35f)
                        ) {
                            Text(
                                text = "SIMPLE TAILOR HINDI · मास्टरजी के लिए निर्देश",
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldAccent
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = pack.hindiInstructions,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(22.dp))
                }
            }
        }
    }
}

@Composable
private fun SpecBullet(text: String, accent: androidx.compose.ui.graphics.Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .padding(top = 6.dp)
                .size(6.dp)
                .background(accent, RoundedCornerShape(2.dp))
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
    }
}
