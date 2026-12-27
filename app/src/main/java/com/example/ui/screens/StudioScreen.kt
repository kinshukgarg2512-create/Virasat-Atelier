package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.AtelierProfile
import com.example.data.LookbookItem
import com.example.ui.components.CoutureCoachBanner
import com.example.ui.components.RoyalCard
import com.example.ui.components.SectionEyebrow
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.GoldHairline
import com.example.ui.theme.IvoryParchment
import com.example.ui.theme.RoyalBurgundy

@Composable
fun StudioScreen(
    profile: AtelierProfile,
    remixedLook: LookbookItem?,
    briefText: String,
    referenceLink: String,
    extractionNote: String,
    inspirationPhotoUri: Uri?,
    personalPhotoUri: Uri?,
    isGenerating: Boolean,
    onBriefChange: (String) -> Unit,
    onReferenceLinkChange: (String) -> Unit,
    onExtractionNoteChange: (String) -> Unit,
    onInspirationPhotoPicked: (Uri?) -> Unit,
    onPersonalPhotoPicked: (Uri?) -> Unit,
    onClearRemixedLook: () -> Unit,
    onStarterPrompt: (String) -> Unit,
    onGenerateConcepts: () -> Unit
) {
    // Zero-permission Android Photo Pickers (Google Play policy compliant)
    val inspoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) onInspirationPhotoPicked(uri) }

    val personalPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) onPersonalPhotoPicked(uri) }

    val starterPrompts = listOf(
        "Mujhe friend ki shaadi attend karni hai, heavy lehenga nahi chahiye, classy Indo-western aur full sleeves rakhna",
        "Daytime Anand Karaj ke liye pastel minimal look with airy organza drape and subtle pearl work",
        "Winter evening Sangeet mein dance-friendly emerald ya burgundy silhouette jo regal lage"
    )

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SectionEyebrow("Step 02 · Multi-Modal Idea Studio")
            Text(
                text = "Brief The Couture Director",
                style = MaterialTheme.typography.headlineLarge,
                color = RoyalBurgundy
            )

            CoutureCoachBanner(
                eyebrow = "Languages Welcome",
                message = "Write naturally in English, Hindi, or Hinglish. Attach a saved outfit photo, your own photo for undertone coaching, or drop a Reel/Shorts link with what to borrow."
            )

            if (remixedLook != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "REMIXING LOOKBOOK REFERENCE",
                                style = MaterialTheme.typography.labelMedium,
                                color = RoyalBurgundy
                            )
                            Text(
                                text = "${remixedLook.title} · ${remixedLook.fabricNote}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        IconButton(onClick = onClearRemixedLook) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Clear remixed look",
                                tint = RoyalBurgundy
                            )
                        }
                    }
                }
            }

            // Natural Language Brief Composer
            RoyalCard {
                Text(
                    text = "Your Raw Idea (Hinglish · हिंदी · English)",
                    style = MaterialTheme.typography.titleSmall,
                    color = RoyalBurgundy
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = briefText,
                    onValueChange = onBriefChange,
                    placeholder = {
                        Text("e.g., Mujhe sister ke sangeet ke liye deep wine Anarkali chahiye with sheer full sleeves…")
                    },
                    minLines = 4,
                    maxLines = 7,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalBurgundy,
                        unfocusedBorderColor = AntiqueGold.copy(alpha = 0.55f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("studio_brief_input")
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Quick Starters",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    starterPrompts.forEachIndexed { idx, prompt ->
                        AssistChip(
                            onClick = { onStarterPrompt(prompt) },
                            label = {
                                Text(
                                    text = when (idx) {
                                        0 -> "Hinglish Guest Indo-Western"
                                        1 -> "Pastel Anand Karaj"
                                        else -> "Winter Sangeet Regal"
                                    },
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            ),
                            border = BorderStroke(1.dp, GoldHairline)
                        )
                    }
                }
            }

            // 3-Slot Reference Dropzone
            RoyalCard {
                Text(
                    text = "Reference Dropzone (Optional)",
                    style = MaterialTheme.typography.titleSmall,
                    color = RoyalBurgundy
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Photos stay securely on your device and are analyzed directly for style coaching.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PhotoDropSlot(
                        title = "Outfit / Pinterest",
                        subtitle = "Gallery Photo",
                        icon = Icons.Outlined.AddPhotoAlternate,
                        uri = inspirationPhotoUri,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("pick_inspiration_photo"),
                        onPick = {
                            inspoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        onClear = { onInspirationPhotoPicked(null) }
                    )
                    PhotoDropSlot(
                        title = "Your Photo",
                        subtitle = "Undertone & Fit",
                        icon = Icons.Outlined.PersonOutline,
                        uri = personalPhotoUri,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("pick_personal_photo"),
                        onPick = {
                            personalPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        onClear = { onPersonalPhotoPicked(null) }
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                OutlinedTextField(
                    value = referenceLink,
                    onValueChange = onReferenceLinkChange,
                    label = { Text("Instagram Reel or YouTube Shorts Link") },
                    placeholder = { Text("https://instagram.com/reel/...") },
                    leadingIcon = {
                        Icon(Icons.Outlined.Link, contentDescription = null, tint = EmeraldAccent)
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalBurgundy,
                        unfocusedBorderColor = AntiqueGold.copy(alpha = 0.55f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reference_link_input")
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = extractionNote,
                    onValueChange = onExtractionNoteChange,
                    label = { Text("What should we borrow from this reference?") },
                    placeholder = { Text("e.g., Is video wale suit ka neck design aur color combination chahiye") },
                    minLines = 2,
                    maxLines = 3,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalBurgundy,
                        unfocusedBorderColor = AntiqueGold.copy(alpha = 0.55f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("extraction_note_input")
                )
            }

            Button(
                onClick = onGenerateConcepts,
                enabled = !isGenerating,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = RoyalBurgundy,
                    contentColor = IvoryParchment
                ),
                border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.75f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("generate_concepts_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = AntiqueGold,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isGenerating) "Curating Couture Concepts…" else "Curate 3 Couture Concepts",
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun PhotoDropSlot(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    uri: Uri?,
    modifier: Modifier = Modifier,
    onPick: () -> Unit,
    onClear: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.6f)),
        modifier = modifier
            .height(124.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onPick)
    ) {
        if (uri != null) {
            Box(modifier = Modifier.fillMaxSize()) {
                AsyncImage(
                    model = uri,
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                IconButton(
                    onClick = onClear,
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = RoyalBurgundy.copy(alpha = 0.85f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Remove photo",
                            tint = IvoryParchment,
                            modifier = Modifier
                                .padding(4.dp)
                                .size(14.dp)
                        )
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = RoyalBurgundy,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = RoyalBurgundy
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
