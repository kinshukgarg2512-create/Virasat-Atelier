package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AtelierProfile
import com.example.data.CoutureOptions
import com.example.ui.components.SectionEyebrow
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.IvoryParchment
import com.example.ui.theme.RoyalBurgundy

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RoleSetupSheet(
    currentProfile: AtelierProfile,
    onDismiss: () -> Unit,
    onSave: (AtelierProfile) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var role by remember(currentProfile) { mutableStateOf(currentProfile.role) }
    var occasion by remember(currentProfile) { mutableStateOf(currentProfile.occasion) }
    var customEvent by remember(currentProfile) { mutableStateOf(currentProfile.customEvent) }
    var venue by remember(currentProfile) { mutableStateOf(currentProfile.venueWeather) }
    var comfort by remember(currentProfile) { mutableStateOf(currentProfile.comfortLevel) }
    var bodyPref by remember(currentProfile) { mutableStateOf(currentProfile.bodyHeightPref.ifBlank { "Prefer Not to Specify" }) }
    var undertone by remember(currentProfile) { mutableStateOf(currentProfile.skinUndertone.ifBlank { "Optional / Skip" }) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SectionEyebrow("Intelligent Role & Occasion Engine")
            Text(
                text = "Calibrate Your Atelier",
                style = MaterialTheme.typography.headlineLarge,
                color = RoyalBurgundy
            )
            Text(
                text = "Every recommendation, fabric pairing, and etiquette rule adapts to who you are at the celebration.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            ChipSection("Your Wedding Role", CoutureOptions.roles, role) { role = it }
            ChipSection("Occasion", CoutureOptions.occasions, occasion) { occasion = it }

            if (occasion == "Custom Event") {
                OutlinedTextField(
                    value = customEvent,
                    onValueChange = { customEvent = it },
                    label = { Text("Custom Event Name") },
                    placeholder = { Text("e.g., Sufi Qawwali Night, Engagement Brunch") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalBurgundy,
                        unfocusedBorderColor = AntiqueGold.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_event_input")
                )
            }

            ChipSection("Weather & Venue", CoutureOptions.venues, venue) { venue = it }
            ChipSection("Comfort & Drape", CoutureOptions.comfortLevels, comfort) { comfort = it }
            ChipSection("Silhouette / Height Preference (Optional)", CoutureOptions.bodyPrefs, bodyPref) { bodyPref = it }
            ChipSection("Skin Undertone (Optional)", CoutureOptions.undertones, undertone) { undertone = it }

            Spacer(modifier = Modifier.height(6.dp))
            Button(
                onClick = {
                    onSave(
                        currentProfile.copy(
                            role = role,
                            occasion = occasion,
                            customEvent = customEvent.trim(),
                            venueWeather = venue,
                            comfortLevel = comfort,
                            bodyHeightPref = bodyPref,
                            skinUndertone = undertone
                        )
                    )
                },
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = RoyalBurgundy,
                    contentColor = IvoryParchment
                ),
                border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.7f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_role_profile_button")
            ) {
                Text("Save Atelier Calibration", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChipSection(
    title: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            options.forEach { opt ->
                val isSelected = opt == selected
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelect(opt) },
                    label = { Text(opt, style = MaterialTheme.typography.labelMedium) },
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
