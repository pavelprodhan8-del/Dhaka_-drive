package com.example.data

import com.example.game.ControlMode
import com.example.game.GameCatalog
import com.example.game.GraphicsQuality
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.math.max

class GameRepository(private val dao: DhakaDriveDao) {

    val profileFlow: Flow<PlayerProfileEntity> = dao.observeProfile().map {
        it ?: PlayerProfileEntity()
    }

    val ownedCarsFlow: Flow<List<OwnedCarEntity>> = dao.observeOwnedCars()

    val certificatesFlow: Flow<List<RoundCertificateEntity>> = dao.observeCertificates()

    suspend fun ensureInitialized() {
        if (dao.getProfileOnce() == null) {
            dao.upsertProfile(PlayerProfileEntity())
        }
        val starter = dao.getOwnedCarOnce("dhaka_compact")
        if (starter == null) {
            val spec = GameCatalog.carById("dhaka_compact")
            dao.upsertOwnedCar(
                OwnedCarEntity(
                    carId = spec.id,
                    paintIndex = spec.defaultPaintIndex,
                    wheelIndex = 0,
                    engineLevel = 1,
                    brakeLevel = 1,
                    nitroLevel = 1,
                    fuelPercent = 100f,
                    damagePercent = 0f,
                ),
            )
        }
    }

    suspend fun buyCar(carId: String): Boolean {
        val profile = dao.getProfileOnce() ?: return false
        if (dao.getOwnedCarOnce(carId) != null) return true
        val spec = GameCatalog.carById(carId)
        if (profile.coins < spec.price) return false
        dao.upsertProfile(profile.copy(coins = profile.coins - spec.price, selectedCarId = carId))
        dao.upsertOwnedCar(
            OwnedCarEntity(
                carId = spec.id,
                paintIndex = spec.defaultPaintIndex,
                wheelIndex = 0,
                engineLevel = 1,
                brakeLevel = 1,
                nitroLevel = 1,
                fuelPercent = 100f,
                damagePercent = 0f,
            ),
        )
        return true
    }

    suspend fun selectCar(carId: String) {
        val profile = dao.getProfileOnce() ?: return
        if (dao.getOwnedCarOnce(carId) != null) {
            dao.upsertProfile(profile.copy(selectedCarId = carId))
        }
    }

    suspend fun purchasePaint(carId: String, paintIndex: Int): Boolean {
        val profile = dao.getProfileOnce() ?: return false
        val car = dao.getOwnedCarOnce(carId) ?: return false
        if (car.paintIndex == paintIndex) return true
        val paint = GameCatalog.paintByIndex(paintIndex)
        if (profile.coins < paint.price) return false
        dao.upsertProfile(profile.copy(coins = profile.coins - paint.price))
        dao.upsertOwnedCar(car.copy(paintIndex = paintIndex))
        return true
    }

    suspend fun purchaseWheel(carId: String, wheelIndex: Int): Boolean {
        val profile = dao.getProfileOnce() ?: return false
        val car = dao.getOwnedCarOnce(carId) ?: return false
        if (car.wheelIndex == wheelIndex) return true
        val wheel = GameCatalog.wheelByIndex(wheelIndex)
        if (profile.coins < wheel.price) return false
        dao.upsertProfile(profile.copy(coins = profile.coins - wheel.price))
        dao.upsertOwnedCar(car.copy(wheelIndex = wheelIndex))
        return true
    }

    suspend fun upgradeEngine(carId: String): Boolean {
        val profile = dao.getProfileOnce() ?: return false
        val car = dao.getOwnedCarOnce(carId) ?: return false
        if (car.engineLevel >= GameCatalog.maxUpgradeLevel) return false
        val cost = GameCatalog.engineUpgradeCost(car.engineLevel)
        if (profile.coins < cost) return false
        dao.upsertProfile(profile.copy(coins = profile.coins - cost))
        dao.upsertOwnedCar(car.copy(engineLevel = car.engineLevel + 1))
        return true
    }

    suspend fun upgradeBrake(carId: String): Boolean {
        val profile = dao.getProfileOnce() ?: return false
        val car = dao.getOwnedCarOnce(carId) ?: return false
        if (car.brakeLevel >= GameCatalog.maxUpgradeLevel) return false
        val cost = GameCatalog.brakeUpgradeCost(car.brakeLevel)
        if (profile.coins < cost) return false
        dao.upsertProfile(profile.copy(coins = profile.coins - cost))
        dao.upsertOwnedCar(car.copy(brakeLevel = car.brakeLevel + 1))
        return true
    }

    suspend fun upgradeNitro(carId: String): Boolean {
        val profile = dao.getProfileOnce() ?: return false
        val car = dao.getOwnedCarOnce(carId) ?: return false
        if (car.nitroLevel >= GameCatalog.maxUpgradeLevel) return false
        val cost = GameCatalog.nitroUpgradeCost(car.nitroLevel)
        if (profile.coins < cost) return false
        dao.upsertProfile(profile.copy(coins = profile.coins - cost))
        dao.upsertOwnedCar(car.copy(nitroLevel = car.nitroLevel + 1))
        return true
    }

    suspend fun refuelCar(carId: String, targetPercent: Float = 100f): Int {
        val profile = dao.getProfileOnce() ?: return 0
        val car = dao.getOwnedCarOnce(carId) ?: return 0
        val needed = (targetPercent - car.fuelPercent).coerceAtLeast(0f)
        if (needed <= 0.5f) return 0
        val fullCost = GameCatalog.refuelCost(car.fuelPercent)
        val paid = fullCost.coerceAtMost(profile.coins)
        if (paid <= 0 && fullCost > 0) return -1
        val fraction = if (fullCost > 0) paid.toFloat() / fullCost.toFloat() else 1f
        val newFuel = (car.fuelPercent + needed * fraction).coerceIn(0f, 100f)
        dao.upsertProfile(profile.copy(coins = profile.coins - paid))
        dao.upsertOwnedCar(car.copy(fuelPercent = newFuel))
        return paid
    }

    suspend fun repairCar(carId: String): Int {
        val profile = dao.getProfileOnce() ?: return 0
        val car = dao.getOwnedCarOnce(carId) ?: return 0
        if (car.damagePercent <= 0.5f) return 0
        val fullCost = GameCatalog.repairCost(car.damagePercent)
        val paid = fullCost.coerceAtMost(profile.coins)
        if (paid <= 0 && fullCost > 0) return -1
        val fraction = if (fullCost > 0) paid.toFloat() / fullCost.toFloat() else 1f
        val newDamage = (car.damagePercent * (1f - fraction)).coerceIn(0f, 100f)
        dao.upsertProfile(profile.copy(coins = profile.coins - paid))
        dao.upsertOwnedCar(car.copy(damagePercent = newDamage))
        return paid
    }

    suspend fun deductCoins(amount: Int): Int {
        val profile = dao.getProfileOnce() ?: return 0
        val deducted = amount.coerceIn(0, profile.coins)
        dao.upsertProfile(profile.copy(coins = profile.coins - deducted))
        return deducted
    }

    suspend fun addCoins(amount: Int) {
        if (amount <= 0) return
        val profile = dao.getProfileOnce() ?: return
        dao.upsertProfile(profile.copy(coins = profile.coins + amount))
    }

    suspend fun persistCarCondition(carId: String, fuelPercent: Float, damagePercent: Float) {
        val car = dao.getOwnedCarOnce(carId) ?: return
        dao.upsertOwnedCar(
            car.copy(
                fuelPercent = fuelPercent.coerceIn(0f, 100f),
                damagePercent = damagePercent.coerceIn(0f, 100f),
            ),
        )
    }

    suspend fun completeRound(
        roundNumber: Int,
        distanceMeters: Int,
        collectedCoins: Int,
        timeSeconds: Int,
        violationsCount: Int,
        damagePercent: Float,
        fuelPercent: Float,
        carId: String,
    ): RoundCertificateEntity {
        val profile = dao.getProfileOnce() ?: PlayerProfileEntity()
        val roundSpec = GameCatalog.roundByNumber(roundNumber)
        val totalCoinsEarned = roundSpec.coinReward + collectedCoins
        val stars = when {
            violationsCount == 0 && damagePercent < 20f -> 3
            violationsCount <= 1 && damagePercent < 55f -> 2
            else -> 1
        }
        val nextUnlocked = (roundNumber + 1).coerceAtMost(50)
        dao.upsertProfile(
            profile.copy(
                coins = profile.coins + totalCoinsEarned,
                highestUnlockedRound = max(profile.highestUnlockedRound, nextUnlocked),
                lastPlayedRound = roundNumber,
            ),
        )
        persistCarCondition(carId, fuelPercent, damagePercent)
        val existing = dao.getCertificateOnce(roundNumber)
        val cert = RoundCertificateEntity(
            roundNumber = roundNumber,
            playerName = profile.playerName,
            completedAtMillis = System.currentTimeMillis(),
            distanceMeters = distanceMeters,
            coinsEarned = if (existing == null) totalCoinsEarned else max(existing.coinsEarned, totalCoinsEarned),
            bestTimeSeconds = if (existing == null) timeSeconds else minOf(existing.bestTimeSeconds, timeSeconds),
            violationsCount = if (existing == null) violationsCount else minOf(existing.violationsCount, violationsCount),
            stars = if (existing == null) stars else max(existing.stars, stars),
        )
        dao.upsertCertificate(cert)
        return cert
    }

    suspend fun updateSettings(
        playerName: String? = null,
        soundEnabled: Boolean? = null,
        vibrationEnabled: Boolean? = null,
        controlMode: ControlMode? = null,
        graphicsQuality: GraphicsQuality? = null,
        lastPlayedRound: Int? = null,
    ) {
        val profile = dao.getProfileOnce() ?: PlayerProfileEntity()
        dao.upsertProfile(
            profile.copy(
                playerName = playerName?.trim()?.take(24)?.ifEmpty { profile.playerName } ?: profile.playerName,
                soundEnabled = soundEnabled ?: profile.soundEnabled,
                vibrationEnabled = vibrationEnabled ?: profile.vibrationEnabled,
                controlMode = controlMode?.name ?: profile.controlMode,
                graphicsQuality = graphicsQuality?.name ?: profile.graphicsQuality,
                lastPlayedRound = lastPlayedRound ?: profile.lastPlayedRound,
            ),
        )
    }

    suspend fun emergencyRefuelAndRepair(carId: String) {
        val car = dao.getOwnedCarOnce(carId) ?: return
        dao.upsertOwnedCar(car.copy(fuelPercent = 65f, damagePercent = 0f))
    }

    suspend fun resetProgress() {
        dao.clearCertificates()
        dao.clearOwnedCars()
        dao.clearProfile()
        ensureInitialized()
    }

    suspend fun getProfileOnce(): PlayerProfileEntity =
        dao.getProfileOnce() ?: PlayerProfileEntity()

    suspend fun getOwnedCarOnce(carId: String): OwnedCarEntity? =
        dao.getOwnedCarOnce(carId)

    suspend fun mergeCloudProfile(
        playerName: String,
        coins: Int,
        selectedCarId: String,
        highestUnlockedRound: Int,
    ) {
        val local = dao.getProfileOnce() ?: PlayerProfileEntity()
        val mergedCoins = max(local.coins, coins)
        val mergedRound = max(local.highestUnlockedRound, highestUnlockedRound.coerceIn(1, 50))
        val mergedName = if (local.playerName == "BD Driver" && playerName.isNotBlank()) playerName.take(24) else local.playerName
        val mergedCar = if (dao.getOwnedCarOnce(selectedCarId) != null) selectedCarId else local.selectedCarId
        dao.upsertProfile(
            local.copy(
                playerName = mergedName,
                coins = mergedCoins,
                highestUnlockedRound = mergedRound,
                selectedCarId = mergedCar,
            ),
        )
    }

    suspend fun mergeCloudCar(car: OwnedCarEntity) {
        val local = dao.getOwnedCarOnce(car.carId)
        if (local == null) {
            dao.upsertOwnedCar(car)
        } else {
            dao.upsertOwnedCar(
                local.copy(
                    engineLevel = max(local.engineLevel, car.engineLevel),
                    brakeLevel = max(local.brakeLevel, car.brakeLevel),
                    nitroLevel = max(local.nitroLevel, car.nitroLevel),
                ),
            )
        }
    }

    suspend fun mergeCloudCertificate(cert: RoundCertificateEntity) {
        val local = dao.getCertificateOnce(cert.roundNumber)
        if (local == null) {
            dao.upsertCertificate(cert)
        } else {
            dao.upsertCertificate(
                local.copy(
                    stars = max(local.stars, cert.stars),
                    coinsEarned = max(local.coinsEarned, cert.coinsEarned),
                    bestTimeSeconds = minOf(local.bestTimeSeconds, cert.bestTimeSeconds),
                ),
            )
        }
    }
}
