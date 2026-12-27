package com.example.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.data.AtelierProfile
import com.example.data.CoachChatMessage
import com.example.data.CoutureOptions
import com.example.data.MasterjiTechPack
import com.example.data.OutfitConcept
import com.example.data.TweakSpec
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject

private const val TAG = "CoutureDirectorAI"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

private val DIRECTOR_SYSTEM_INSTRUCTION = content {
    text(
        """
        You are The Couture Director at Virasat Atelier (conceptualized and directed by Kinshuk Garg),
        an elite celebrity Indian wedding fashion director blending royal vintage heritage (Sabyasachi-level
        craft literacy) with contemporary runway restraint.
        - Speak with warmth, precision, authority, and sharp aesthetic intelligence.
        - Seamlessly understand Hinglish, Hindi (Devanagari or Roman), and English.
        - Always tailor silhouettes, fabrics, colors, drape, and etiquette specifically to the user's
          Wedding Role (never assuming they are the bride), Occasion, Weather/Venue, Comfort, and Body/Undertone.
        - Protect continuity: when asked for a specific tweak (e.g., full sleeves or lighter embroidery),
          preserve every other approved aspect of the outfit.
        - Never invent brand URLs or claim to have watched external video links — explicitly coach from
          the user's extraction note and attached images when a Reel/Shorts link is provided.
        """.trimIndent()
    )
}

class CoutureDirectorAiService {

    private val conceptsSchema = Schema.obj(
        properties = mapOf(
            "directorBriefing" to Schema.string(
                description = "2-3 sentence proactive fashion director coaching overview addressing the user's role, climate, and vision."
            ),
            "concepts" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "id" to Schema.string(description = "Unique slug like concept_1"),
                        "title" to Schema.string(description = "Evocative couture outfit name"),
                        "silhouette" to Schema.string(description = "e.g., Indo-Western Cape Set, Draped Saree, Chanderi Anarkali, Sharara"),
                        "summary" to Schema.string(description = "Crisp 2-sentence visual description"),
                        "whyItFlatters" to Schema.string(description = "Specific silhouette coaching tailored to role/body/comfort"),
                        "fabricAndClimate" to Schema.string(description = "Exact breathable or rich fabrics for venue/weather"),
                        "etiquetteNote" to Schema.string(description = "How it stands out gracefully without overshadowing the couple"),
                        "stylingAndDrape" to Schema.string(description = "Jewelry, dupatta drape, and footwear balance"),
                        "colorPaletteLabel" to Schema.string(description = "Poetic 2-4 word palette title"),
                        "paletteHexes" to Schema.array(
                            items = Schema.string(description = "Hex code like #4A0E22"),
                            description = "3 curated hex swatches"
                        ),
                        "defaultNeckline" to Schema.string(),
                        "defaultSleeve" to Schema.string(),
                        "defaultLength" to Schema.string(),
                        "defaultGhera" to Schema.string(),
                        "defaultDensity" to Schema.enumeration(listOf("Light", "Medium", "Heavy")),
                        "defaultBorder" to Schema.string(),
                        "defaultColorShade" to Schema.string()
                    )
                ),
                description = "Exactly 3 distinct curated couture outfit concepts"
            )
        )
    )

    private val techPackSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Executive outfit tech-pack title"),
            "silhouette" to Schema.string(),
            "colorPaletteLabel" to Schema.string(),
            "paletteHexes" to Schema.array(items = Schema.string(), description = "3 hex color codes"),
            "coachNotes" to Schema.string(description = "Concise Couture Director execution & fitting notes"),
            "fabricMeterage" to Schema.array(
                items = Schema.string(),
                description = "5-7 exact fabric and lining (Aster) meterage specifications, e.g. 'Main Kurta: 2.75m Katan Silk'"
            ),
            "embroideryMap" to Schema.array(
                items = Schema.string(),
                description = "4-6 placement zones mentioning craft (Gota Patti, Zardozi, Resham, Sequin) and density"
            ),
            "stylingChecklist" to Schema.array(
                items = Schema.string(),
                description = "4-5 jewelry, dupatta drape, potli, and footwear balance items"
            ),
            "englishInstructions" to Schema.string(
                description = "Detailed structured cutting, darting, lining, closure, and finishing notes in clear English for a boutique."
            ),
            "hindiInstructions" to Schema.string(
                description = "Clear, simple, practical Masterji-friendly Tailor Hindi (Hinglish/Devanagari-friendly simple Hindi written in clear Devanagari with common tailor terms like aster, kalidar, piping, concealed zip) covering exact cutting and stitching steps."
            )
        )
    )

    private fun jsonModel(modelName: String, level: ThinkingLevel, schema: Schema, maxTokens: Int = 8192): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = DIRECTOR_SYSTEM_INSTRUCTION,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
                maxOutputTokens = maxTokens
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private fun textModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = DIRECTOR_SYSTEM_INSTRUCTION,
            generationConfig = generationConfig {
                maxOutputTokens = 2048
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryConceptsModel by lazy {
        jsonModel("gemini-4-hydrogen", ThinkingLevel.LOW, conceptsSchema)
    }
    private val fallbackConceptsModel by lazy {
        jsonModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, conceptsSchema)
    }

    private val primaryTechPackModel by lazy {
        jsonModel("gemini-4-hydrogen", ThinkingLevel.LOW, techPackSchema)
    }
    private val fallbackTechPackModel by lazy {
        jsonModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, techPackSchema)
    }

    private val primaryChatModel by lazy {
        textModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }
    private val fallbackChatModel by lazy {
        textModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_REGEX.containsMatchIn(msg) ||
                TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; failing over to gemini-3.5-flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(TAG, "Primary model transient failure; failing over", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun generateOutfitConcepts(
        profile: AtelierProfile,
        briefText: String,
        remixedLookTitle: String?,
        remixedLookFabric: String?,
        referenceLink: String,
        extractionNote: String,
        inspirationPhoto: Bitmap?,
        personalPhoto: Bitmap?,
        onProgressText: (String) -> Unit = {}
    ): Pair<String, List<OutfitConcept>> {
        val promptContent: Content = content {
            val promptBuilder = StringBuilder().apply {
                appendLine("Generate 3 distinct, couture-grade outfit concepts tailored to this client.")
                appendLine("CLIENT CALIBRATION:")
                appendLine("- Wedding Role: ${profile.role}")
                appendLine("- Occasion: ${profile.effectiveOccasion}")
                appendLine("- Venue / Weather: ${profile.venueWeather}")
                appendLine("- Comfort Level: ${profile.comfortLevel}")
                if (profile.bodyHeightPref.isNotBlank() && profile.bodyHeightPref != "Prefer Not to Specify") {
                    appendLine("- Body / Height Preference: ${profile.bodyHeightPref}")
                }
                if (profile.skinUndertone.isNotBlank() && profile.skinUndertone != "Optional / Skip") {
                    appendLine("- Skin Undertone: ${profile.skinUndertone}")
                }
                if (!remixedLookTitle.isNullOrBlank()) {
                    appendLine("- Remixed Lookbook Reference: $remixedLookTitle (${remixedLookFabric.orEmpty()})")
                }
                if (referenceLink.isNotBlank()) {
                    appendLine("- Video Reference Link (note only, cannot fetch video): $referenceLink")
                }
                if (extractionNote.isNotBlank()) {
                    appendLine("- What to Extract from Reference: $extractionNote")
                }
                appendLine("- Client Raw Idea (English/Hindi/Hinglish): ${briefText.ifBlank { "Curate 3 flattering options for my role and occasion." }}")
                if (inspirationPhoto != null) {
                    appendLine("- Attached Image 1: Outfit/Pinterest inspiration photo. Analyze silhouette, embroidery, and palette.")
                }
                if (personalPhoto != null) {
                    appendLine("- Attached Image ${if (inspirationPhoto != null) "2" else "1"}: Client's personal photo. Coach gently on flattering neckline, proportions, and undertone harmony without commenting critically on appearance.")
                }
                appendLine()
                appendLine("Use default option labels drawn closely from:")
                appendLine("- Necklines: ${CoutureOptions.necklines.joinToString(", ")}")
                appendLine("- Sleeves: ${CoutureOptions.sleeveStyles.joinToString(", ")}")
                appendLine("- Lengths: ${CoutureOptions.lengthSpecs.joinToString(", ")}")
                appendLine("- Ghera: ${CoutureOptions.gheraVolumes.joinToString(", ")}")
                appendLine("- Borders: ${CoutureOptions.borderWidths.joinToString(", ")}")
            }
            text(promptBuilder.toString())
            if (inspirationPhoto != null) image(inspirationPhoto)
            if (personalPhoto != null) image(personalPhoto)
        }

        val rawJson = runWithFallback(primaryConceptsModel, fallbackConceptsModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(promptContent).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onProgressText("Curating concept ${buffer.length / 400 + 1}…")
                }
            }
            buffer.toString()
        }

        val root = JSONObject(rawJson)
        val briefing = root.optString("directorBriefing", "Curated bespoke directions aligned to your role and venue.")
        val arr = root.getJSONArray("concepts")
        val concepts = buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                add(
                    OutfitConcept(
                        id = obj.optString("id", "concept_${i + 1}"),
                        title = obj.getString("title"),
                        silhouette = obj.optString("silhouette", "Bespoke Couture Ensemble"),
                        summary = obj.optString("summary"),
                        whyItFlatters = obj.optString("whyItFlatters"),
                        fabricAndClimate = obj.optString("fabricAndClimate"),
                        etiquetteNote = obj.optString("etiquetteNote"),
                        stylingAndDrape = obj.optString("stylingAndDrape"),
                        colorPaletteLabel = obj.optString("colorPaletteLabel", "Royal Vintage Palette"),
                        paletteHexes = obj.optJSONArray("paletteHexes").toStringList()
                            .ifEmpty { listOf("#4A0E22", "#C5A059", "#F8F4EC") },
                        defaultNeckline = obj.optString("defaultNeckline", "Sweetheart"),
                        defaultSleeve = obj.optString("defaultSleeve", "Full Sheer"),
                        defaultLength = obj.optString("defaultLength", "Hip Length"),
                        defaultGhera = obj.optString("defaultGhera", "Balanced Flow"),
                        defaultDensity = obj.optString("defaultDensity", "Medium"),
                        defaultBorder = obj.optString("defaultBorder", "Medium 2.5 in"),
                        defaultColorShade = obj.optString("defaultColorShade", "Original Tone")
                    )
                )
            }
        }
        return briefing to concepts
    }

    suspend fun streamDirectorTweakReply(
        profile: AtelierProfile,
        concept: OutfitConcept,
        tweaks: TweakSpec,
        history: List<CoachChatMessage>,
        userRequest: String,
        onChunk: (String) -> Unit
    ): String {
        val chatHistory = history.takeLast(6).map { msg ->
            content(if (msg.isUser) "user" else "model") { text(msg.text) }
        }
        val contextualPrompt = """
            CONTEXT (Preserve everything not explicitly changed):
            - Role: ${profile.role} | Occasion: ${profile.effectiveOccasion} | Venue: ${profile.venueWeather}
            - Selected Outfit Base: ${concept.title} (${concept.silhouette})
            - Locked Specs: ${tweaks.toSummary()}
            
            USER REFINEMENT (English/Hindi/Hinglish):
            $userRequest
            
            Respond in 3-5 crisp, elevated sentences as The Couture Director: confirm what stays unchanged,
            explain how the requested tweak improves drape/proportions/comfort, and mention one concrete tailor tip.
        """.trimIndent()

        return runWithFallback(primaryChatModel, fallbackChatModel) { model ->
            val chat = model.startChat(history = chatHistory)
            val buffer = StringBuilder()
            chat.sendMessageStream(contextualPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onChunk(buffer.toString())
                }
            }
            buffer.toString()
        }
    }

    suspend fun generateTechPack(
        profile: AtelierProfile,
        concept: OutfitConcept,
        tweaks: TweakSpec,
        chatNotes: String
    ): MasterjiTechPack {
        val prompt = """
            Create a complete, boutique-ready bilingual Masterji Tech-Pack JSON for this finalized outfit.
            - Outfit Title: ${concept.title}
            - Silhouette: ${concept.silhouette}
            - Base Summary: ${concept.summary}
            - Role: ${profile.role} | Occasion: ${profile.effectiveOccasion} | Venue/Weather: ${profile.venueWeather}
            - Comfort Level: ${profile.comfortLevel}
            - Color Palette: ${concept.colorPaletteLabel} (${concept.paletteHexes.joinToString(", ")})
            - Locked Precision Tweaks: ${tweaks.toSummary()}
            - Recent Director Chat Notes: ${chatNotes.ifBlank { "No additional chat overrides." }}
            
            Ensure fabricMeterage specifies outer fabric AND lining (Aster) meterage accurately.
            Ensure embroideryMap places Gota Patti / Zardozi / Resham / Sequin cleanly across neckline, cuffs, hem, and dupatta.
            Ensure hindiInstructions is written in crystal-clear, respectful Simple Tailor Hindi (easy for a local Masterji to read and cut immediately).
        """.trimIndent()

        val rawJson = runWithFallback(primaryTechPackModel, fallbackTechPackModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        val root = JSONObject(rawJson)
        return MasterjiTechPack(
            title = root.optString("title", "${concept.title} Tech-Pack"),
            role = profile.role,
            occasion = profile.effectiveOccasion,
            silhouette = root.optString("silhouette", concept.silhouette),
            colorPaletteLabel = root.optString("colorPaletteLabel", concept.colorPaletteLabel),
            paletteHexes = root.optJSONArray("paletteHexes").toStringList().ifEmpty { concept.paletteHexes },
            tweakSummary = tweaks.toSummary(),
            coachNotes = root.optString("coachNotes", concept.whyItFlatters),
            fabricMeterage = root.optJSONArray("fabricMeterage").toStringList(),
            embroideryMap = root.optJSONArray("embroideryMap").toStringList(),
            stylingChecklist = root.optJSONArray("stylingChecklist").toStringList(),
            englishInstructions = root.optString("englishInstructions", "Cut and finish per locked spec."),
            hindiInstructions = root.optString("hindiInstructions", "Nirdesh ke anusaar cutting aur silai karein.")
        )
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return buildList {
            for (i in 0 until length()) {
                val value = optString(i).trim()
                if (value.isNotEmpty()) add(value)
            }
        }
    }
}
