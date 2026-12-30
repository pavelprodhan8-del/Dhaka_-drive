package com.example.cloud

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

const val SHARE_APP_LINK = "https://ais-pre-ijz4ytb7r4zh7ydjqu7bma-779658179339.asia-northeast1.run.app"

@Keep
@IgnoreExtraProperties
data class CloudPlayerProfile(
    val userId: String = "",
    val playerName: String = "BD Driver",
    val coins: Int = 3500,
    val selectedCarId: String = "dhaka_compact",
    val highestUnlockedRound: Int = 1,
    val completedCount: Int = 0,
    val totalStars: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CloudOwnedCar(
    val carId: String = "",
    val paintIndex: Int = 0,
    val wheelIndex: Int = 0,
    val engineLevel: Int = 1,
    val brakeLevel: Int = 1,
    val nitroLevel: Int = 1,
    val fuelPercent: Double = 100.0,
    val damagePercent: Double = 0.0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CloudCertificate(
    val roundNumber: Int = 1,
    val playerName: String = "BD Driver",
    val roadTitle: String = "",
    val carName: String = "",
    val completionTimeSec: Int = 1,
    val coinsEarned: Int = 0,
    val stars: Int = 1,
    @ServerTimestamp val completedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    val userId: String = "",
    val displayName: String = "BD Driver",
    val highestRound: Int = 1,
    val completedCount: Int = 0,
    val totalStars: Int = 0,
    val selectedCarName: String = "Dhaka Compact",
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AppReleaseConfig(
    val latestVersionCode: Int = 1,
    val latestVersionName: String = "1.0",
    val apkDownloadUrl: String = "",
    val releaseNotes: String = "",
    val mandatory: Boolean = false,
    val updatedAt: Timestamp? = null,
)
