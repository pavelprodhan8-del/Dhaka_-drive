package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "player_profile")
data class PlayerProfileEntity(
    @PrimaryKey val id: Int = 1,
    val playerName: String = "Driver BD",
    val coins: Int = 3500,
    val selectedCarId: String = "dhaka_compact",
    val highestUnlockedRound: Int = 1,
    val lastPlayedRound: Int = 1,
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val controlMode: String = "WHEEL",
    val graphicsQuality: String = "HIGH",
)

@Entity(tableName = "owned_cars")
data class OwnedCarEntity(
    @PrimaryKey val carId: String,
    val paintIndex: Int = 0,
    val wheelIndex: Int = 0,
    val engineLevel: Int = 1,
    val brakeLevel: Int = 1,
    val nitroLevel: Int = 1,
    val fuelPercent: Float = 100f,
    val damagePercent: Float = 0f,
)

@Entity(tableName = "round_certificates")
data class RoundCertificateEntity(
    @PrimaryKey val roundNumber: Int,
    val playerName: String,
    val completedAtMillis: Long,
    val distanceMeters: Int,
    val coinsEarned: Int,
    val bestTimeSeconds: Int,
    val violationsCount: Int,
    val stars: Int,
)
