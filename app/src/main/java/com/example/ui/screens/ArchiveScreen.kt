package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.outlined.CollectionsBookmark
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.AsyncUiState
import com.example.data.CoutureSession
import com.example.data.LookbookCatalog
import com.example.data.LookbookItem
import com.example.data.MasterjiTechPack
import com.example.data.MoodboardLook
import com.example.ui.components.ArchSwatchPlate
import com.example.ui.components.RoyalCard
import com.example.ui.components.SectionEyebrow
import com.example.ui.components.SwatchRow
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.GoldHairline
import com.example.ui.theme.IvoryParchment
import com.example.ui.theme.RoyalBurgundy

@Composable
fun ArchiveScreen(
    moodboardState: AsyncUiState<List<MoodboardLook>>,
    sessionsState: AsyncUiState<List<CoutureSession>>,
    techPacksState: AsyncUiState<List<MasterjiTechPack>>,
    onRemixSavedLook: (LookbookItem) -> Unit,
    onDeleteMoodboardLook: (String) -> Unit,
    onRestoreSession: (CoutureSession) -> Unit,
    onDeleteSession: (String) -> Unit,
    onOpenTechPack: (MasterjiTechPack) -> Unit,
    onExportPdf: (MasterjiTechPack) -> Unit,
    onDeleteTechPack: (String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0=Tech-Packs, 1=Drafts, 2=Moodboard

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionEyebrow("Cloud-Synced Atelier Archive")
                    Text(
                        text = "Saved Couture Library",
                        style = MaterialTheme.typography.headlineLarge,
                        color = RoyalBurgundy
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Tech-Packs", "Drafts", "Moodboard").forEachIndexed { idx, label ->
                            FilterChip(
                                selected = selectedTab == idx,
                                onClick = { selectedTab = idx },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = RoyalBurgundy,
                                    selectedLabelColor = IvoryParchment
                                ),
                                modifier = Modifier.testTag("archive_tab_$idx")
                            )
                        }
                    }
                }
            }

            when (selectedTab) {
                0 -> when (techPacksState) {
                    is AsyncUiState.Loading -> item { ArchiveLoading() }
                    is AsyncUiState.Error -> item { ArchiveError(techPacksState.message) }
                    is AsyncUiState.Idle -> item { ArchiveEmpty("No tech-packs saved yet.") }
                    is AsyncUiState.Success -> {
                        if (techPacksState.data.isEmpty()) {
                            item { ArchiveEmpty("Finalize a couture look and tap Save to store your printable Masterji Tech-Packs here.") }
                        } else {
                            items(techPacksState.data, key = { it.id }) { pack ->
                                RoyalCard {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${pack.role} · ${pack.occasion}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = EmeraldAccent
                                            )
                                            Text(
                                                text = pack.title,
                                                style = MaterialTheme.typography.titleLarge,
                                                color = RoyalBurgundy
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            SwatchRow(hexes = pack.paletteHexes, dotSize = 12.dp)
                                        }
                                        IconButton(onClick = { onDeleteTechPack(pack.id) }) {
                                            Icon(
                                                imageVector = Icons.Outlined.DeleteOutline,
                                                contentDescription = "Delete tech-pack",
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(
                                            onClick = { onOpenTechPack(pack) },
                                            shape = RoundedCornerShape(50),
                                            border = BorderStroke(1.dp, AntiqueGold)
                                        ) {
                                            Text("Preview", color = RoyalBurgundy)
                                        }
                                        Button(
                                            onClick = { onExportPdf(pack) },
                                            shape = RoundedCornerShape(50),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = EmeraldAccent,
                                                contentColor = IvoryParchment
                                            )
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.PictureAsPdf,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Share PDF")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> when (sessionsState) {
                    is AsyncUiState.Loading -> item { ArchiveLoading() }
                    is AsyncUiState.Error -> item { ArchiveError(sessionsState.message) }
                    is AsyncUiState.Idle -> item { ArchiveEmpty("No drafts saved yet.") }
                    is AsyncUiState.Success -> {
                        if (sessionsState.data.isEmpty()) {
                            item { ArchiveEmpty("Save a draft from the Tweaks studio to resume customizing anytime across devices.") }
                        } else {
                            items(sessionsState.data, key = { it.id }) { sess ->
                                RoyalCard {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${sess.role} · ${sess.occasion}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = AntiqueGold
                                            )
                                            Text(
                                                text = sess.sessionTitle,
                                                style = MaterialTheme.typography.titleLarge,
                                                color = RoyalBurgundy
                                            )
                                            Text(
                                                text = sess.tweakSummary,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        IconButton(onClick = { onDeleteSession(sess.id) }) {
                                            Icon(
                                                imageVector = Icons.Outlined.DeleteOutline,
                                                contentDescription = "Delete draft",
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Button(
                                        onClick = { onRestoreSession(sess) },
                                        shape = RoundedCornerShape(50),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = RoyalBurgundy,
                                            contentColor = IvoryParchment
                                        )
                                    ) {
                                        Text("Resume in Tweak Studio")
                                    }
                                }
                            }
                        }
                    }
                }

                else -> when (moodboardState) {
                    is AsyncUiState.Loading -> item { ArchiveLoading() }
                    is AsyncUiState.Error -> item { ArchiveError(moodboardState.message) }
                    is AsyncUiState.Idle -> item { ArchiveEmpty("No looks saved yet.") }
                    is AsyncUiState.Success -> {
                        if (moodboardState.data.isEmpty()) {
                            item { ArchiveEmpty("Heart looks in the Discover lookbook to build your cloud-synced Inspiration Moodboard.") }
                        } else {
                            items(moodboardState.data, key = { it.id }) { look ->
                                RoyalCard {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        val res = LookbookCatalog.drawableForKey(look.imageKey)
                                        if (res != null) {
                                            AsyncImage(
                                                model = res,
                                                contentDescription = look.title,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .size(64.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                            )
                                        } else {
                                            ArchSwatchPlate(
                                                hexes = look.paletteHexes,
                                                craftTag = look.aesthetic.take(8),
                                                modifier = Modifier
                                                    .size(64.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = look.title,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = RoyalBurgundy
                                            )
                                            Text(
                                                text = "${look.aesthetic} · ${look.fabricNote}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 2
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            OutlinedButton(
                                                onClick = {
                                                    val item = LookbookCatalog.allLooks.firstOrNull { it.refId == look.lookRefId }
                                                        ?: LookbookItem(
                                                            refId = look.lookRefId,
                                                            title = look.title,
                                                            subtitle = look.aesthetic,
                                                            aesthetic = look.aesthetic,
                                                            occasions = listOf(look.occasion),
                                                            roles = listOf(look.roleFit),
                                                            fabricNote = look.fabricNote,
                                                            craftTag = look.aesthetic,
                                                            stylingHook = look.stylingHook,
                                                            imageKey = look.imageKey,
                                                            imageRes = res,
                                                            paletteHexes = look.paletteHexes
                                                        )
                                                    onRemixSavedLook(item)
                                                },
                                                shape = RoundedCornerShape(50),
                                                border = BorderStroke(1.dp, EmeraldAccent),
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                                                modifier = Modifier.height(34.dp)
                                            ) {
                                                Text("Remix in Studio", style = MaterialTheme.typography.labelMedium, color = EmeraldAccent)
                                            }
                                        }
                                        IconButton(onClick = { onDeleteMoodboardLook(look.id) }) {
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
        }
    }
}

@Composable
private fun ArchiveLoading() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = RoyalBurgundy)
    }
}

@Composable
private fun ArchiveError(message: String) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.errorContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Composable
private fun ArchiveEmpty(message: String) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, GoldHairline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.CollectionsBookmark,
                contentDescription = null,
                tint = AntiqueGold,
                modifier = Modifier.size(34.dp)
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
