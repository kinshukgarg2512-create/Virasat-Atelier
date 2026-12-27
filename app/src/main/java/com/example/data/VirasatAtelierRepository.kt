package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class VirasatAtelierRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Please sign in with Google to sync your atelier.")

    // --- Atelier Profile (Role & Occasion Calibration) ---

    fun observeProfile(): Flow<AtelierProfile?> = flow {
        val uid = requireUserId()
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap ->
                    if (!snap.exists()) null
                    else snap.toObject(
                        AtelierProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val fsError = unwrapFirestoreError(error)
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsError ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveProfile(profile: AtelierProfile): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val existing = docRef.get().await()
            if (existing.exists()) {
                val updates = mapOf(
                    "role" to profile.role.take(80).ifBlank { "Wedding Guest" },
                    "occasion" to profile.occasion.take(80).ifBlank { "Sangeet" },
                    "customEvent" to profile.customEvent.take(80),
                    "bodyHeightPref" to profile.bodyHeightPref.take(80),
                    "skinUndertone" to profile.skinUndertone.take(60),
                    "venueWeather" to profile.venueWeather.take(80),
                    "comfortLevel" to profile.comfortLevel.take(60),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updates).await()
            } else {
                val payload = mapOf(
                    "userId" to uid,
                    "role" to profile.role.take(80).ifBlank { "Wedding Guest" },
                    "occasion" to profile.occasion.take(80).ifBlank { "Sangeet" },
                    "customEvent" to profile.customEvent.take(80),
                    "bodyHeightPref" to profile.bodyHeightPref.take(80),
                    "skinUndertone" to profile.skinUndertone.take(60),
                    "venueWeather" to profile.venueWeather.take(80),
                    "comfortLevel" to profile.comfortLevel.take(60),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    // --- Inspiration Moodboard ---

    fun observeMoodboard(): Flow<List<MoodboardLook>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/moodboard"
        emitAll(
            db.collection("users").document(uid).collection("moodboard")
                .orderBy("savedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        MoodboardLook::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val fsError = unwrapFirestoreError(error)
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun toggleMoodboardLook(look: LookbookItem, currentlySaved: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/moodboard/${look.refId}"
        return try {
            val uid = requireUserId()
            val docId = sanitizeDocId(look.refId)
            val docRef = db.collection("users").document(uid).collection("moodboard").document(docId)
            docPath = docRef.path
            if (currentlySaved) {
                docRef.delete().await()
            } else {
                val payload = mapOf(
                    "userId" to uid,
                    "lookRefId" to look.refId.take(80),
                    "title" to look.title.take(120),
                    "aesthetic" to look.aesthetic.take(80),
                    "occasion" to look.occasions.firstOrNull().orEmpty().ifBlank { "Wedding" }.take(80),
                    "roleFit" to look.roles.joinToString(", ").ifBlank { "All Roles" }.take(100),
                    "fabricNote" to look.fabricNote.take(200),
                    "imageKey" to look.imageKey.take(80),
                    "stylingHook" to look.stylingHook.take(240),
                    "paletteHexes" to look.paletteHexes.take(6),
                    "savedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun removeMoodboardLook(docId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/moodboard/$docId"
        return try {
            val uid = requireUserId()
            require(docId.isNotBlank())
            val docRef = db.collection("users").document(uid).collection("moodboard").document(docId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // --- Couture Studio Sessions ---

    fun observeSessions(): Flow<List<CoutureSession>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/sessions"
        emitAll(
            db.collection("users").document(uid).collection("sessions")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CoutureSession::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val fsError = unwrapFirestoreError(error)
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveSession(session: CoutureSession, existingId: String? = null): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/sessions"
        return try {
            val uid = requireUserId()
            val collection = db.collection("users").document(uid).collection("sessions")
            val docRef = if (!existingId.isNullOrBlank()) collection.document(existingId) else collection.document()
            docPath = docRef.path

            val cleanTitle = session.sessionTitle.trim().ifBlank { "Couture Draft" }.take(140)
            if (!existingId.isNullOrBlank() && docRef.get().await().exists()) {
                val updates = mapOf(
                    "sessionTitle" to cleanTitle,
                    "role" to session.role.take(80).ifBlank { "Wedding Guest" },
                    "occasion" to session.occasion.take(80).ifBlank { "Wedding" },
                    "briefText" to session.briefText.take(2000),
                    "referenceLink" to session.referenceLink.take(400),
                    "extractionNote" to session.extractionNote.take(500),
                    "remixedLookTitle" to session.remixedLookTitle.take(140),
                    "selectedConceptTitle" to session.selectedConceptTitle.take(160),
                    "selectedConceptSummary" to session.selectedConceptSummary.take(1200),
                    "coachNotes" to session.coachNotes.take(2500),
                    "tweakSummary" to session.tweakSummary.take(1000),
                    "neckline" to session.neckline.take(80),
                    "sleeveStyle" to session.sleeveStyle.take(80),
                    "lengthSpec" to session.lengthSpec.take(80),
                    "gheraVolume" to session.gheraVolume.take(80),
                    "embroideryDensity" to session.embroideryDensity.take(40),
                    "borderWidth" to session.borderWidth.take(60),
                    "colorShade" to session.colorShade.take(100),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updates).await()
            } else {
                val payload = mapOf(
                    "userId" to uid,
                    "sessionTitle" to cleanTitle,
                    "role" to session.role.take(80).ifBlank { "Wedding Guest" },
                    "occasion" to session.occasion.take(80).ifBlank { "Wedding" },
                    "briefText" to session.briefText.take(2000),
                    "referenceLink" to session.referenceLink.take(400),
                    "extractionNote" to session.extractionNote.take(500),
                    "remixedLookTitle" to session.remixedLookTitle.take(140),
                    "selectedConceptTitle" to session.selectedConceptTitle.take(160),
                    "selectedConceptSummary" to session.selectedConceptSummary.take(1200),
                    "coachNotes" to session.coachNotes.take(2500),
                    "tweakSummary" to session.tweakSummary.take(1000),
                    "neckline" to session.neckline.take(80),
                    "sleeveStyle" to session.sleeveStyle.take(80),
                    "lengthSpec" to session.lengthSpec.take(80),
                    "gheraVolume" to session.gheraVolume.take(80),
                    "embroideryDensity" to session.embroideryDensity.take(40),
                    "borderWidth" to session.borderWidth.take(60),
                    "colorShade" to session.colorShade.take(100),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteSession(sessionId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/sessions/$sessionId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("sessions").document(sessionId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // --- Bilingual Masterji Tech-Packs ---

    fun observeTechPacks(): Flow<List<MasterjiTechPack>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/tech_packs"
        emitAll(
            db.collection("users").document(uid).collection("tech_packs")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        MasterjiTechPack::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val fsError = unwrapFirestoreError(error)
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveTechPack(pack: MasterjiTechPack): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/tech_packs"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("tech_packs").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "title" to pack.title.trim().ifBlank { "Bespoke Couture Tech-Pack" }.take(160),
                "role" to pack.role.take(80).ifBlank { "Wedding Guest" },
                "occasion" to pack.occasion.take(80).ifBlank { "Wedding" },
                "silhouette" to pack.silhouette.take(120),
                "colorPaletteLabel" to pack.colorPaletteLabel.take(160),
                "paletteHexes" to pack.paletteHexes.take(6),
                "tweakSummary" to pack.tweakSummary.take(1000),
                "coachNotes" to pack.coachNotes.take(3000),
                "fabricMeterage" to pack.fabricMeterage.take(20),
                "embroideryMap" to pack.embroideryMap.take(20),
                "stylingChecklist" to pack.stylingChecklist.take(20),
                "englishInstructions" to pack.englishInstructions.ifBlank { "Tailor cutting instructions pending." }.take(5000),
                "hindiInstructions" to pack.hindiInstructions.ifBlank { "Masterji ke liye cutting aur silai nirdesh." }.take(5000),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteTechPack(packId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/tech_packs/$packId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("tech_packs").document(packId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    private fun unwrapFirestoreError(error: Throwable): FirebaseFirestoreException? =
        generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()

    private fun sanitizeDocId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120).ifBlank { "look_saved" }
}
