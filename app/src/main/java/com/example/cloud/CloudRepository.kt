package com.example.cloud

import android.content.Context
import com.example.R
import com.example.data.OwnedCarEntity
import com.example.data.PlayerProfileEntity
import com.example.data.RoundCertificateEntity
import com.example.game.GameCatalog
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class CloudRepository(context: Context) {

    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(
        context.applicationContext.getString(R.string.firestore_database_id),
    )

    private fun currentUid(): String? = try {
        Firebase.auth.currentUser?.uid
    } catch (_: Exception) {
        null
    }

    private fun requireUid(): String = currentUid() ?: throw IllegalStateException("Not signed in")

    suspend fun fetchCloudProfile(): Result<CloudPlayerProfile?> = try {
        val uid = requireUid()
        val snap = db.collection("users").document(uid).get().await()
        Result.success(snap.toObject(CloudPlayerProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.GET, "users/${currentUid()}")
        Result.failure(e)
    }

    suspend fun fetchCloudOwnedCars(): Result<List<CloudOwnedCar>> = try {
        val uid = requireUid()
        val snaps = db.collection("users").document(uid).collection("ownedCars").get().await()
        val cars = snaps.documents.mapNotNull {
            it.toObject(CloudOwnedCar::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }
        Result.success(cars)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.LIST, "users/${currentUid()}/ownedCars")
        Result.failure(e)
    }

    suspend fun fetchCloudCertificates(): Result<List<CloudCertificate>> = try {
        val uid = requireUid()
        val snaps = db.collection("users").document(uid).collection("certificates").get().await()
        val certs = snaps.documents.mapNotNull {
            it.toObject(CloudCertificate::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }
        Result.success(certs)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.LIST, "users/${currentUid()}/certificates")
        Result.failure(e)
    }

    suspend fun syncProfileAndLeaderboard(
        profile: PlayerProfileEntity,
        completedCount: Int,
        totalStars: Int,
    ): Result<Unit> = try {
        val uid = requireUid()
        val ref = db.collection("users").document(uid)
        val snap = ref.get().await()
        val safeName = profile.playerName.trim().ifEmpty { "BD Driver" }.take(40)
        val safeCoins = profile.coins.coerceIn(0, 10_000_000)
        val safeRound = profile.highestUnlockedRound.coerceIn(1, 50)
        val safeCompleted = completedCount.coerceIn(0, 50)
        val safeStars = totalStars.coerceIn(0, 150)

        if (!snap.exists()) {
            val createMap = mapOf<String, Any?>(
                "userId" to uid,
                "playerName" to safeName,
                "coins" to safeCoins,
                "selectedCarId" to profile.selectedCarId.take(64),
                "highestUnlockedRound" to safeRound,
                "completedCount" to safeCompleted,
                "totalStars" to safeStars,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            ).filterValues { it != null }
            ref.set(createMap).await()
        } else {
            val updateMap = mapOf<String, Any?>(
                "playerName" to safeName,
                "coins" to safeCoins,
                "selectedCarId" to profile.selectedCarId.take(64),
                "highestUnlockedRound" to safeRound,
                "completedCount" to safeCompleted,
                "totalStars" to safeStars,
                "updatedAt" to FieldValue.serverTimestamp(),
            ).filterValues { it != null }
            ref.update(updateMap).await()
        }

        // Sync public leaderboard entry (zero PII / email!)
        val carName = GameCatalog.carById(profile.selectedCarId).name.take(64)
        val lbMap = mapOf<String, Any?>(
            "userId" to uid,
            "displayName" to safeName,
            "highestRound" to safeRound,
            "completedCount" to safeCompleted,
            "totalStars" to safeStars,
            "selectedCarName" to carName,
            "updatedAt" to FieldValue.serverTimestamp(),
        ).filterValues { it != null }
        db.collection("leaderboard").document(uid).set(lbMap, SetOptions.merge()).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, "users/${currentUid()}")
        Result.failure(e)
    }

    suspend fun syncOwnedCar(car: OwnedCarEntity): Result<Unit> = try {
        val uid = requireUid()
        val ref = db.collection("users").document(uid).collection("ownedCars").document(car.carId)
        val snap = ref.get().await()
        if (!snap.exists()) {
            val map = mapOf<String, Any?>(
                "carId" to car.carId.take(64),
                "paintIndex" to car.paintIndex.coerceIn(0, 20),
                "wheelIndex" to car.wheelIndex.coerceIn(0, 10),
                "engineLevel" to car.engineLevel.coerceIn(1, 5),
                "brakeLevel" to car.brakeLevel.coerceIn(1, 5),
                "nitroLevel" to car.nitroLevel.coerceIn(1, 5),
                "fuelPercent" to car.fuelPercent.toDouble().coerceIn(0.0, 100.0),
                "damagePercent" to car.damagePercent.toDouble().coerceIn(0.0, 100.0),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            ).filterValues { it != null }
            ref.set(map).await()
        } else {
            val map = mapOf<String, Any?>(
                "paintIndex" to car.paintIndex.coerceIn(0, 20),
                "wheelIndex" to car.wheelIndex.coerceIn(0, 10),
                "engineLevel" to car.engineLevel.coerceIn(1, 5),
                "brakeLevel" to car.brakeLevel.coerceIn(1, 5),
                "nitroLevel" to car.nitroLevel.coerceIn(1, 5),
                "fuelPercent" to car.fuelPercent.toDouble().coerceIn(0.0, 100.0),
                "damagePercent" to car.damagePercent.toDouble().coerceIn(0.0, 100.0),
                "updatedAt" to FieldValue.serverTimestamp(),
            ).filterValues { it != null }
            ref.update(map).await()
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, "users/${currentUid()}/ownedCars/${car.carId}")
        Result.failure(e)
    }

    suspend fun syncCertificate(cert: RoundCertificateEntity, carId: String): Result<Unit> = try {
        val uid = requireUid()
        val roundId = "round_${cert.roundNumber}"
        val ref = db.collection("users").document(uid).collection("certificates").document(roundId)
        val snap = ref.get().await()
        val spec = GameCatalog.roundByNumber(cert.roundNumber)
        val carName = GameCatalog.carById(carId).name.take(64)
        if (!snap.exists()) {
            val map = mapOf<String, Any?>(
                "roundNumber" to cert.roundNumber.coerceIn(1, 50),
                "playerName" to cert.playerName.trim().ifEmpty { "BD Driver" }.take(40),
                "roadTitle" to "${spec.roadName} • ${spec.landmarkName}".take(80),
                "carName" to carName,
                "completionTimeSec" to cert.bestTimeSeconds.coerceIn(1, 3600),
                "coinsEarned" to cert.coinsEarned.coerceIn(0, 100_000),
                "stars" to cert.stars.coerceIn(1, 3),
                "completedAt" to FieldValue.serverTimestamp(),
            ).filterValues { it != null }
            ref.set(map).await()
        } else {
            val map = mapOf<String, Any?>(
                "playerName" to cert.playerName.trim().ifEmpty { "BD Driver" }.take(40),
                "roadTitle" to "${spec.roadName} • ${spec.landmarkName}".take(80),
                "carName" to carName,
                "completionTimeSec" to cert.bestTimeSeconds.coerceIn(1, 3600),
                "coinsEarned" to cert.coinsEarned.coerceIn(0, 100_000),
                "stars" to cert.stars.coerceIn(1, 3),
            ).filterValues { it != null }
            ref.update(map).await()
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, "users/${currentUid()}/certificates/round_${cert.roundNumber}")
        Result.failure(e)
    }

    fun observeLeaderboard(): Flow<List<LeaderboardEntry>> =
        db.collection("leaderboard")
            .orderBy("highestRound", Query.Direction.DESCENDING)
            .limit(50)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull {
                    it.toObject(LeaderboardEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
            }
            .catch { error ->
                if (error is CancellationException) throw error
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                handleFirestoreError(fsError ?: (error as? Exception ?: Exception(error)), OperationType.LIST, "leaderboard")
                emit(emptyList())
            }

    suspend fun fetchLatestRelease(): Result<AppReleaseConfig?> = try {
        val snap = db.collection("app_config").document("latest_release").get().await()
        if (!snap.exists()) {
            Result.success(null)
        } else {
            Result.success(snap.toObject(AppReleaseConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE))
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.GET, "app_config/latest_release")
        Result.failure(e)
    }

    fun observeLatestRelease(): Flow<AppReleaseConfig?> =
        db.collection("app_config").document("latest_release")
            .snapshots()
            .map { snap ->
                if (!snap.exists()) null
                else snap.toObject(AppReleaseConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                if (error is CancellationException) throw error
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                handleFirestoreError(fsError ?: (error as? Exception ?: Exception(error)), OperationType.GET, "app_config/latest_release")
                emit(null)
            }

    suspend fun publishReleaseConfig(
        versionCode: Int,
        versionName: String,
        apkDownloadUrl: String,
        releaseNotes: String,
        mandatory: Boolean,
    ): Result<Unit> = try {
        val cleanUrl = apkDownloadUrl.trim()
        require(cleanUrl.isEmpty() || cleanUrl.startsWith("https://")) {
            "Direct APK link must start with https://"
        }
        require(versionCode in 1..100_000) { "Version code must be between 1 and 100000" }
        val cleanName = versionName.trim().ifEmpty { "1.0" }.take(32)
        val payload = mapOf<String, Any?>(
            "latestVersionCode" to versionCode,
            "latestVersionName" to cleanName,
            "apkDownloadUrl" to cleanUrl.take(500),
            "releaseNotes" to releaseNotes.trim().take(1000),
            "mandatory" to mandatory,
            "updatedAt" to FieldValue.serverTimestamp(),
        ).filterValues { it != null }
        db.collection("app_config").document("latest_release").set(payload).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, "app_config/latest_release")
        Result.failure(e)
    }
}
