package com.example.data.remote

import android.content.Context
import com.example.R
import com.example.data.local.DailyTodoEntity
import com.example.data.local.HabitEntity
import com.example.data.local.HabitLogEntity
import com.example.data.local.WeeklyReviewEntity
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class FirestoreSyncDataSource(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(expectedUid: String? = null): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("Pengguna belum masuk dengan Google sebelum sinkronisasi Firestore.")
        }
        if (expectedUid != null && expectedUid != uid) {
            throw IllegalStateException("Sesi akun Google berubah; membatalkan operasi lintas pengguna.")
        }
        return uid
    }

    fun observeHabits(uid: String): Flow<List<HabitEntity>> = observeUserSubcollection(
        uid = uid,
        collectionName = "habits",
        mapper = { snap ->
            snap.toObjects(HabitDto::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .map { it.toEntity() }
        },
    )

    fun observeHabitLogs(uid: String): Flow<List<HabitLogEntity>> = observeUserSubcollection(
        uid = uid,
        collectionName = "habitLogs",
        mapper = { snap ->
            snap.toObjects(HabitLogDto::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .map { it.toEntity() }
        },
    )

    fun observeTodos(uid: String): Flow<List<DailyTodoEntity>> = observeUserSubcollection(
        uid = uid,
        collectionName = "todos",
        mapper = { snap ->
            snap.toObjects(DailyTodoDto::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .map { it.toEntity() }
        },
    )

    fun observeWeeklyReviews(uid: String): Flow<List<WeeklyReviewEntity>> = observeUserSubcollection(
        uid = uid,
        collectionName = "weeklyReviews",
        mapper = { snap ->
            snap.toObjects(WeeklyReviewDto::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .map { it.toEntity() }
        },
    )

    private fun <T> observeUserSubcollection(
        uid: String,
        collectionName: String,
        mapper: (com.google.firebase.firestore.QuerySnapshot) -> List<T>,
    ): Flow<List<T>> = flow {
        val verifiedUid = requireUserId(uid)
        val path = "users/$verifiedUid/$collectionName"
        emitAll(
            db.collection("users").document(verifiedUid).collection(collectionName)
                .snapshots()
                .map(mapper)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == verifiedUid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw firestoreError ?: error
                }
        )
    }

    suspend fun pushHabit(uid: String, entity: HabitEntity): Result<Unit> {
        val path = "users/$uid/habits/${entity.id}"
        return try {
            val verifiedUid = requireUserId(uid)
            val docRef = db.collection("users").document(verifiedUid).collection("habits").document(entity.id)
            val exists = if (entity.remoteKnown) true else docRef.get().await().exists()
            if (exists) {
                docRef.update(HabitDto.toUpdateMap(entity)).await()
            } else {
                docRef.set(HabitDto.toCreateMap(verifiedUid, entity)).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (entity.remoteKnown) OperationType.UPDATE else OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun pushHabitLog(uid: String, entity: HabitLogEntity): Result<Unit> {
        val path = "users/$uid/habitLogs/${entity.id}"
        return try {
            val verifiedUid = requireUserId(uid)
            val docRef = db.collection("users").document(verifiedUid).collection("habitLogs").document(entity.id)
            val exists = if (entity.remoteKnown) true else docRef.get().await().exists()
            if (exists) {
                docRef.update(HabitLogDto.toUpdateMap(entity)).await()
            } else {
                docRef.set(HabitLogDto.toCreateMap(verifiedUid, entity)).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (entity.remoteKnown) OperationType.UPDATE else OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun pushTodo(uid: String, entity: DailyTodoEntity): Result<Unit> {
        val path = "users/$uid/todos/${entity.id}"
        return try {
            val verifiedUid = requireUserId(uid)
            val docRef = db.collection("users").document(verifiedUid).collection("todos").document(entity.id)
            val exists = if (entity.remoteKnown) true else docRef.get().await().exists()
            if (exists) {
                docRef.update(DailyTodoDto.toUpdateMap(entity)).await()
            } else {
                docRef.set(DailyTodoDto.toCreateMap(verifiedUid, entity)).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (entity.remoteKnown) OperationType.UPDATE else OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun pushWeeklyReview(uid: String, entity: WeeklyReviewEntity): Result<Unit> {
        val path = "users/$uid/weeklyReviews/${entity.weekKey}"
        return try {
            val verifiedUid = requireUserId(uid)
            val docRef = db.collection("users").document(verifiedUid).collection("weeklyReviews").document(entity.weekKey)
            val exists = if (entity.remoteKnown) true else docRef.get().await().exists()
            if (exists) {
                docRef.update(WeeklyReviewDto.toUpdateMap(entity)).await()
            } else {
                docRef.set(WeeklyReviewDto.toCreateMap(verifiedUid, entity)).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (entity.remoteKnown) OperationType.UPDATE else OperationType.CREATE, path)
            Result.failure(e)
        }
    }
}
