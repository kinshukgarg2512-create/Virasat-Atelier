package com.example.data

import androidx.annotation.DrawableRes
import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

// ---------------------------------------------------------------------------
// Firestore-synced Models (default values + @Keep + @IgnoreExtraProperties)
// ---------------------------------------------------------------------------

@Keep
@IgnoreExtraProperties
data class AtelierProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val role: String = "Wedding Guest",
    val occasion: String = "Sangeet",
    val customEvent: String = "",
    val bodyHeightPref: String = "",
    val skinUndertone: String = "",
    val venueWeather: String = "Evening Ballroom",
    val comfortLevel: String = "Balanced Regal",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val effectiveOccasion: String
        get() = if (occasion == "Custom Event" && customEvent.isNotBlank()) customEvent else occasion
}

@Keep
@IgnoreExtraProperties
data class MoodboardLook(
    @DocumentId val id: String = "",
    val userId: String = "",
    val lookRefId: String = "",
    val title: String = "",
    val aesthetic: String = "",
    val occasion: String = "",
    val roleFit: String = "",
    val fabricNote: String = "",
    val imageKey: String = "",
    val stylingHook: String = "",
    val paletteHexes: List<String> = emptyList(),
    @ServerTimestamp val savedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CoutureSession(
    @DocumentId val id: String = "",
    val userId: String = "",
    val sessionTitle: String = "",
    val role: String = "",
    val occasion: String = "",
    val briefText: String = "",
    val referenceLink: String = "",
    val extractionNote: String = "",
    val remixedLookTitle: String = "",
    val selectedConceptTitle: String = "",
    val selectedConceptSummary: String = "",
    val coachNotes: String = "",
    val tweakSummary: String = "",
    val neckline: String = "Sweetheart",
    val sleeveStyle: String = "Full Fitted",
    val lengthSpec: String = "Hip Length",
    val gheraVolume: String = "Classic Medium",
    val embroideryDensity: String = "Medium",
    val borderWidth: String = "Refined 2 in",
    val colorShade: String = "Signature Royal",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MasterjiTechPack(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val role: String = "",
    val occasion: String = "",
    val silhouette: String = "",
    val colorPaletteLabel: String = "",
    val paletteHexes: List<String> = emptyList(),
    val tweakSummary: String = "",
    val coachNotes: String = "",
    val fabricMeterage: List<String> = emptyList(),
    val embroideryMap: List<String> = emptyList(),
    val stylingChecklist: List<String> = emptyList(),
    val englishInstructions: String = "",
    val hindiInstructions: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

// ---------------------------------------------------------------------------
// In-app Couture Domain Models
// ---------------------------------------------------------------------------

data class LookbookItem(
    val refId: String,
    val title: String,
    val subtitle: String,
    val aesthetic: String,
    val occasions: List<String>,
    val roles: List<String>,
    val fabricNote: String,
    val craftTag: String,
    val stylingHook: String,
    val imageKey: String,
    @DrawableRes val imageRes: Int?,
    val paletteHexes: List<String>,
    val tallCard: Boolean = false
)

data class OutfitConcept(
    val id: String,
    val title: String,
    val silhouette: String,
    val summary: String,
    val whyItFlatters: String,
    val fabricAndClimate: String,
    val etiquetteNote: String,
    val stylingAndDrape: String,
    val colorPaletteLabel: String,
    val paletteHexes: List<String>,
    val defaultNeckline: String,
    val defaultSleeve: String,
    val defaultLength: String,
    val defaultGhera: String,
    val defaultDensity: String,
    val defaultBorder: String,
    val defaultColorShade: String
)

data class TweakSpec(
    val neckline: String = "Sweetheart",
    val sleeveStyle: String = "Full Sheer",
    val lengthSpec: String = "Hip Length",
    val gheraVolume: String = "Balanced Flow",
    val embroideryDensity: String = "Medium",
    val borderWidth: String = "Medium 2.5 in",
    val colorShade: String = "Original Tone"
) {
    fun toSummary(): String = buildString {
        append("Neck: $neckline · ")
        append("Sleeves: $sleeveStyle · ")
        append("Length: $lengthSpec · ")
        append("Volume: $gheraVolume · ")
        append("Work: $embroideryDensity · ")
        append("Border: $borderWidth · ")
        append("Shade: $colorShade")
    }.take(980)
}

data class CoachChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String
)

sealed interface AsyncUiState<out T> {
    data object Idle : AsyncUiState<Nothing>
    data object Loading : AsyncUiState<Nothing>
    data class Success<T>(val data: T) : AsyncUiState<T>
    data class Error(val message: String) : AsyncUiState<Nothing>
}

object CoutureOptions {
    val roles = listOf(
        "Wedding Guest",
        "Close Friend / Plus-One",
        "Bridesmaid / Groomsman",
        "Sister / Brother",
        "Bride / Groom",
        "Festive Attendee"
    )

    val occasions = listOf(
        "Haldi",
        "Mehndi",
        "Sangeet",
        "Cocktail Night",
        "Anand Karaj / Pheras",
        "Reception",
        "Roka",
        "Intimate Home Puja",
        "Custom Event"
    )

    val aesthetics = listOf(
        "All",
        "Royal Rajasthani",
        "Contemporary Indo-Western",
        "Pastel Minimalist",
        "Banarasi Heritage",
        "Old-Money Vintage"
    )

    val venues = listOf(
        "Day Outdoor Garden",
        "Evening Palace Courtyard",
        "Night Ballroom",
        "Winter Royal Night",
        "Intimate Home Morning"
    )

    val comfortLevels = listOf(
        "Light & Easy Movement",
        "Balanced Regal",
        "Statement Couture"
    )

    val bodyPrefs = listOf(
        "Prefer Not to Specify",
        "Petite / Elongating",
        "Tall / Balanced Proportions",
        "Curvy / Sculpted Waist",
        "Straight / Layered Volume"
    )

    val undertones = listOf(
        "Optional / Skip",
        "Warm Golden",
        "Cool Rosy",
        "Neutral Olive",
        "Rich Deep Warm"
    )

    val necklines = listOf("Sweetheart", "High Jewel", "Deep V-Neck", "Square Heritage", "Boat Neck", "Angrakha Overlap")
    val sleeveStyles = listOf("Full Sheer", "Full Fitted", "Elbow Zari", "Cap Sleeve", "Sleeveless Strap", "Flared Bell")
    val lengthSpecs = listOf("Cropped Choli", "Waist Grazing", "Hip Length", "Mid-Thigh Kurti", "Floor Anarkali")
    val gheraVolumes = listOf("Sleek Draped", "Tailored Straight", "Balanced Flow", "Royal Kalidar", "Full Can-Can Flare")
    val embroideryDensities = listOf("Light", "Medium", "Heavy")
    val borderWidths = listOf("Scalloped 1 in", "Medium 2.5 in", "Grand 4.5 in", "Zari Piping Only")
    val colorShades = listOf("Original Tone", "Deeper Jewel", "Muted Pastel", "Warm Antique Gold", "Ivory Pearl Shift", "Royal Burgundy Shift")
}
