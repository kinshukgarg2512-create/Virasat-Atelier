package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.AsyncUiState
import com.example.data.AtelierProfile
import com.example.data.CoutureOptions
import com.example.data.LookbookCatalog
import com.example.data.LookbookItem
import com.example.data.MoodboardLook
import com.example.ui.components.ArchSwatchPlate
import com.example.ui.components.CoutureCoachBanner
import com.example.ui.components.SectionEyebrow
import com.example.ui.components.SwatchRow
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.CormorantGaramondFontFamily
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.GoldHairline
import com.example.ui.theme.IvoryParchment
import com.example.ui.theme.RoyalBurgundy

@Composable
fun DiscoverScreen(
    profile: AtelierProfile,
    selectedAesthetic: String,
    roleFilterEnabled: Boolean,
    looks: List<LookbookItem>,
    moodboardState: AsyncUiState<List<MoodboardLook>>,
    columns: Int,
    onSelectAesthetic: (String) -> Unit,
    onToggleRoleFilter: () -> Unit,
    onToggleSave: (LookbookItem, Boolean) -> Unit,
    onRemoveSavedDoc: (String) -> Unit,
    onRemixLook: (LookbookItem) -> Unit
) {
    val savedLooks = (moodboardState as? AsyncUiState.Success)?.data.orEmpty()
    val savedIds = remember(savedLooks) { savedLooks.map { it.lookRefId }.toSet() }
    var showMoodboardDrawer by remember { mutableStateOf(false) }

    val coachTip = remember(profile) {
        when {
            profile.venueWeather.contains("Day", ignoreCase = true) ||
                profile.occasion.equals("Haldi", ignoreCase = true) ->
                "For ${profile.effectiveOccasion} in ${profile.venueWeather}, breathable Chanderi, organza, and mul keep drapes airy without losing royal presence."
            profile.role.contains("Bride", ignoreCase = true) ||
                profile.role.contains("Groom", ignoreCase = true) ->
                "As ${profile.role}, anchor the silhouette with heirloom craft—rich zardozi, balanced borders, and tones that glow in both daylight and evening flash."
            else ->
                "Dressing as ${profile.role} for ${profile.effectiveOccasion}: lean into emerald, champagne, or muted jewel brocades to stand out gracefully without competing with the couple."
        }
    }

    LazyVerticalStaggeredGrid(
        columns = StaggeredGridCells.Fixed(columns),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalItemSpacing = 12.dp
    ) {
        item(span = StaggeredGridItemSpan.FullLine) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        SectionEyebrow("Step 01 · Editorial Lookbook")
                        Text(
                            text = "Discover & Curate",
                            style = MaterialTheme.typography.headlineLarge,
                            color = RoyalBurgundy
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = RoyalBurgundy,
                        border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { showMoodboardDrawer = true }
                            .testTag("open_moodboard_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Favorite,
                                contentDescription = "Open moodboard",
                                tint = AntiqueGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Board (${savedLooks.size})",
                                style = MaterialTheme.typography.labelLarge,
                                color = IvoryParchment
                            )
                        }
                    }
                }

                CoutureCoachBanner(
                    eyebrow = "Couture Director Note · ${profile.role}",
                    message = coachTip
                )

                // Aesthetic filter strip + role toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = roleFilterEnabled,
                        onClick = onToggleRoleFilter,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.FilterList,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text("For My Role") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldAccent,
                            selectedLabelColor = IvoryParchment,
                            selectedLeadingIconColor = IvoryParchment
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = roleFilterEnabled,
                            borderColor = EmeraldAccent.copy(alpha = 0.45f)
                        ),
                        modifier = Modifier.testTag("role_filter_chip")
                    )
                    CoutureOptions.aesthetics.forEach { aesthetic ->
                        val isSelected = aesthetic == selectedAesthetic
                        FilterChip(
                            selected = isSelected,
                            onClick = { onSelectAesthetic(aesthetic) },
                            label = { Text(aesthetic, maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RoyalBurgundy,
                                selectedLabelColor = IvoryParchment,
                                containerColor = MaterialTheme.colorScheme.surface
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

        items(looks, key = { it.refId }) { look ->
            LookbookCard(
                look = look,
                isSaved = look.refId in savedIds,
                onToggleSave = { onToggleSave(look, look.refId in savedIds) },
                onRemix = { onRemixLook(look) }
            )
        }
    }

    if (showMoodboardDrawer) {
        MoodboardSheet(
            savedLooks = savedLooks,
            onDismiss = { showMoodboardDrawer = false },
            onRemove = onRemoveSavedDoc,
            onRemix = { saved ->
                val match = LookbookCatalog.allLooks.firstOrNull { it.refId == saved.lookRefId }
                    ?: LookbookItem(
                        refId = saved.lookRefId,
                        title = saved.title,
                        subtitle = saved.aesthetic,
                        aesthetic = saved.aesthetic,
                        occasions = listOf(saved.occasion),
                        roles = listOf(saved.roleFit),
                        fabricNote = saved.fabricNote,
                        craftTag = saved.aesthetic,
                        stylingHook = saved.stylingHook,
                        imageKey = saved.imageKey,
                        imageRes = LookbookCatalog.drawableForKey(saved.imageKey),
                        paletteHexes = saved.paletteHexes
                    )
                showMoodboardDrawer = false
                onRemixLook(match)
            }
        )
    }
}

@Composable
private fun LookbookCard(
    look: LookbookItem,
    isSaved: Boolean,
    onToggleSave: () -> Unit,
    onRemix: () -> Unit
) {
    val heartTint by animateColorAsState(
        targetValue = if (isSaved) RoyalBurgundy else IvoryParchment,
        label = "heart_tint"
    )

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, GoldHairline),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("look_card_${look.refId}")
    ) {
        Column {
            Box(modifier = Modifier.fillMaxWidth()) {
                if (look.imageRes != null) {
                    val previewPainter = if (LocalInspectionMode.current) {
                        painterResource(look.imageRes)
                    } else null
                    AsyncImage(
                        model = look.imageRes,
                        contentDescription = look.title,
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(if (look.tallCard) 0.74f else 0.88f)
                    )
                } else {
                    ArchSwatchPlate(
                        hexes = look.paletteHexes,
                        craftTag = look.craftTag,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(152.dp)
                    )
                }

                // Heart button with guaranteed 48.dp touch target
                IconButton(
                    onClick = onToggleSave,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .testTag("save_look_${look.refId}")
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(
                                if (isSaved) IvoryParchment.copy(alpha = 0.94f)
                                else RoyalBurgundy.copy(alpha = 0.55f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isSaved) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = if (isSaved) "Remove from moodboard" else "Save to moodboard",
                            tint = heartTint,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Craft badge
                Surface(
                    shape = RoundedCornerShape(50),
                    color = RoyalBurgundy.copy(alpha = 0.82f),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp)
                ) {
                    Text(
                        text = look.craftTag.uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = IvoryParchment,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = look.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = RoyalBurgundy,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = look.subtitle,
                    fontFamily = CormorantGaramondFontFamily,
                    fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = look.fabricNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                SwatchRow(hexes = look.paletteHexes, dotSize = 11.dp)
                Spacer(modifier = Modifier.height(2.dp))
                TextButton(
                    onClick = onRemix,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("remix_look_${look.refId}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = EmeraldAccent,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Remix This Look",
                        style = MaterialTheme.typography.labelLarge,
                        color = EmeraldAccent
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MoodboardSheet(
    savedLooks: List<MoodboardLook>,
    onDismiss: () -> Unit,
    onRemove: (String) -> Unit,
    onRemix: (MoodboardLook) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    SectionEyebrow("Live Cloud Sync")
                    Text(
                        text = "Inspiration Moodboard",
                        style = MaterialTheme.typography.headlineLarge,
                        color = RoyalBurgundy
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close moodboard")
                }
            }

            if (savedLooks.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, GoldHairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.FavoriteBorder,
                            contentDescription = null,
                            tint = AntiqueGold,
                            modifier = Modifier.size(32.dp)
                        )
                        Text(
                            text = "Your moodboard awaits",
                            style = MaterialTheme.typography.titleMedium,
                            color = RoyalBurgundy
                        )
                        Text(
                            text = "Tap the heart on any lookbook plate to curate looks here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                savedLooks.forEach { saved ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, GoldHairline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            val res = LookbookCatalog.drawableForKey(saved.imageKey)
                            if (res != null) {
                                AsyncImage(
                                    model = res,
                                    contentDescription = saved.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                )
                            } else {
                                ArchSwatchPlate(
                                    hexes = saved.paletteHexes,
                                    craftTag = saved.aesthetic.take(8),
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = saved.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = RoyalBurgundy,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${saved.aesthetic} · ${saved.fabricNote}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Button(
                                    onClick = { onRemix(saved) },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = EmeraldAccent,
                                        contentColor = IvoryParchment
                                    ),
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.height(34.dp)
                                ) {
                                    Text("Remix in Studio", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                            IconButton(onClick = { onRemove(saved.id) }) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = "Remove saved look",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
