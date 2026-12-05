package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.data.model.AppNotification
import com.example.data.model.KaizenTicket
import com.example.data.model.KaznuSeedData
import com.example.data.model.UserProfileDoc
import com.example.data.model.UserRole
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class KaizenFirestoreRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Требуется авторизация Google для синхронизации с Firestore.")
    }

    fun observeTicketsForRole(uid: String, role: UserRole): Flow<List<KaizenTicket>> = flow {
        require(uid.isNotBlank()) { "UID не может быть пустым" }
        val query = when (role) {
            UserRole.ADMIN -> db.collection("tickets")
            UserRole.STAFF -> db.collection("tickets").whereEqualTo("executorUid", uid)
            UserRole.USER -> db.collection("tickets").whereEqualTo("authorId", uid)
        }
        emitAll(
            query.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        KaizenTicket::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.ticketNumber }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, "tickets")
                    }
                    throw error
                }
        )
    }

    fun observeNotifications(uid: String): Flow<List<AppNotification>> = flow {
        require(uid.isNotBlank()) { "UID не может быть пустым" }
        val path = "users/$uid/notifications"
        emitAll(
            db.collection("users").document(uid).collection("notifications")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        AppNotification::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun getOrCreateProfile(
        uid: String,
        defaultName: String,
        defaultDepartment: String
    ): Result<UserProfileDoc> {
        val path = "users/$uid"
        return try {
            val activeUid = requireUserId()
            check(activeUid == uid)
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (snap.exists()) {
                val existing = snap.toObject(UserProfileDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                if (existing != null) return Result.success(existing)
            }
            val newProfile = UserProfileDoc(
                userId = uid,
                fullName = defaultName.take(80).ifBlank { "Пользователь КазНУ" },
                department = defaultDepartment.take(80),
                selectedViewRole = UserRole.USER.name,
                staffMemberId = "ahmetov"
            )
            docRef.set(newProfile.toCreateMap()).await()
            Result.success(newProfile)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfileRole(uid: String, role: UserRole, staffMemberId: String): Result<Unit> {
        val path = "users/$uid"
        return try {
            val activeUid = requireUserId()
            check(activeUid == uid)
            db.collection("users").document(uid).update(
                mapOf(
                    "selectedViewRole" to role.name,
                    "staffMemberId" to staffMemberId.take(40),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun createTicket(ticket: KaizenTicket): Result<Unit> {
        var path = "tickets"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("tickets").document()
            path = docRef.path
            val sanitized = ticket.copy(
                id = "",
                authorId = uid,
                title = ticket.title.trim().take(150),
                category = ticket.category.trim().take(60),
                description = ticket.description.trim().take(1500),
                location = ticket.location.trim().take(150),
                proposedSolution = ticket.proposedSolution.trim().take(1000),
                expectedEffect = ticket.expectedEffect.trim().take(1000),
                photoUri = ticket.photoUri.take(500),
                authorName = ticket.authorName.trim().take(80).ifBlank { "Пользователь КазНУ" }
            )
            docRef.set(sanitized.toCreateMap()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateTicketFields(ticketId: String, fields: Map<String, Any>): Result<Unit> {
        val path = "tickets/$ticketId"
        return try {
            requireUserId()
            require(ticketId.isNotBlank())
            val payload = fields.toMutableMap()
            payload["updatedAt"] = FieldValue.serverTimestamp()
            db.collection("tickets").document(ticketId).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun addNotification(uid: String, notif: AppNotification): Result<Unit> {
        var path = "users/$uid/notifications"
        return try {
            val activeUid = requireUserId()
            check(activeUid == uid)
            val docRef = db.collection("users").document(uid).collection("notifications").document()
            path = docRef.path
            docRef.set(notif.copy(userId = uid).toCreateMap()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun markNotificationRead(uid: String, notifId: String): Result<Unit> {
        val path = "users/$uid/notifications/$notifId"
        return try {
            val activeUid = requireUserId()
            check(activeUid == uid)
            db.collection("users").document(uid).collection("notifications").document(notifId)
                .update(mapOf("readFlag" to true))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun seedDemoDataForUser(uid: String, fullName: String): Result<Unit> {
        return try {
            val activeUid = requireUserId()
            check(activeUid == uid)
            val demoTickets = KaznuSeedData.buildDemoTickets(
                studentUid = uid,
                studentName = fullName
            )
            demoTickets.forEach { t ->
                val docId = "seed_${uid.take(12)}_${t.ticketNumber.lowercase().replace("-", "_")}"
                val payload = t.copy(
                    authorId = uid,
                    executorUid = uid
                ).toCreateMap()
                db.collection("tickets").document(docId).set(payload).await()
            }
            KaznuSeedData.buildDemoNotifications(uid).forEachIndexed { idx, notif ->
                val nId = "seed_notif_${idx + 1}"
                db.collection("users").document(uid).collection("notifications").document(nId)
                    .set(notif.toCreateMap()).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "tickets")
            Result.failure(e)
        }
    }
}
