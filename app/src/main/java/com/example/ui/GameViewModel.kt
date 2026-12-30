package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.cloud.AppReleaseConfig
import com.example.cloud.CloudRepository
import com.example.cloud.GoogleAuthHelper
import com.example.cloud.LeaderboardEntry
import com.example.data.DhakaDriveDatabase
import com.example.data.GameRepository
import com.example.data.OwnedCarEntity
import com.example.data.PlayerProfileEntity
import com.example.data.RoundCertificateEntity
import com.example.game.ControlMode
import com.example.game.GameCatalog
import com.example.game.GameScreen
import com.example.game.GraphicsQuality
import com.example.game.OwnedCarSnapshot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GameRepository(DhakaDriveDatabase.getInstance(application).dao())
    private val cloudRepository = CloudRepository(application)

    val profile: StateFlow<PlayerProfileEntity> = repository.profileFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PlayerProfileEntity())

    val ownedCars: StateFlow<List<OwnedCarEntity>> = repository.ownedCarsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val certificates: StateFlow<List<RoundCertificateEntity>> = repository.certificatesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val leaderboard: StateFlow<List<LeaderboardEntry>> = cloudRepository.observeLeaderboard()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val latestRelease: StateFlow<AppReleaseConfig?> = cloudRepository.observeLatestRelease()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _availableUpdate = MutableStateFlow<AppReleaseConfig?>(null)
    val availableUpdate: StateFlow<AppReleaseConfig?> = _availableUpdate.asStateFlow()

    private val _screen = MutableStateFlow<GameScreen>(GameScreen.MainMenu)
    val screen: StateFlow<GameScreen> = _screen.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
            val currentLocal = repository.getProfileOnce()
            if (currentLocal.playerName == "BD Driver") {
                GoogleAuthHelper.currentDriverNameFromAuth()?.let { authName ->
                    repository.updateSettings(playerName = authName)
                }
            }
            pullAndMergeCloudData()
            checkForUpdate(silent = true)
        }
        viewModelScope.launch {
            latestRelease.collect { release ->
                if (release != null && release.latestVersionCode > BuildConfig.VERSION_CODE) {
                    _availableUpdate.value = release
                }
            }
        }
    }

    fun navigateTo(target: GameScreen) {
        _screen.value = target
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun dismissUpdate() {
        _availableUpdate.value = null
    }

    fun postFeedback(msg: String) {
        _feedbackMessage.value = msg
    }

    private suspend fun pullAndMergeCloudData() {
        cloudRepository.fetchCloudOwnedCars().onSuccess { cars ->
            cars.forEach { cc ->
                repository.mergeCloudCar(
                    OwnedCarEntity(
                        carId = cc.carId,
                        paintIndex = cc.paintIndex,
                        wheelIndex = cc.wheelIndex,
                        engineLevel = cc.engineLevel,
                        brakeLevel = cc.brakeLevel,
                        nitroLevel = cc.nitroLevel,
                        fuelPercent = cc.fuelPercent.toFloat(),
                        damagePercent = cc.damagePercent.toFloat(),
                    ),
                )
            }
        }
        cloudRepository.fetchCloudCertificates().onSuccess { certs ->
            certs.forEach { cc ->
                val spec = GameCatalog.roundByNumber(cc.roundNumber)
                repository.mergeCloudCertificate(
                    RoundCertificateEntity(
                        roundNumber = cc.roundNumber,
                        playerName = cc.playerName,
                        completedAtMillis = cc.completedAt?.toDate()?.time ?: System.currentTimeMillis(),
                        distanceMeters = spec.distanceTargetMeters,
                        coinsEarned = cc.coinsEarned,
                        bestTimeSeconds = cc.completionTimeSec,
                        violationsCount = 0,
                        stars = cc.stars,
                    ),
                )
            }
        }
        cloudRepository.fetchCloudProfile().onSuccess { cp ->
            if (cp != null) {
                repository.mergeCloudProfile(
                    playerName = cp.playerName,
                    coins = cp.coins,
                    selectedCarId = cp.selectedCarId,
                    highestUnlockedRound = cp.highestUnlockedRound,
                )
            }
        }
        syncCurrentProfileToCloud()
    }

    private suspend fun syncCurrentProfileToCloud() {
        val currentProfile = repository.getProfileOnce()
        val certs = certificates.value
        val totalStars = certs.sumOf { it.stars }
        cloudRepository.syncProfileAndLeaderboard(
            profile = currentProfile,
            completedCount = certs.size,
            totalStars = totalStars,
        )
    }

    fun syncNow() {
        viewModelScope.launch {
            val currentProfile = repository.getProfileOnce()
            val certs = certificates.value
            val cars = ownedCars.value
            cars.forEach { cloudRepository.syncOwnedCar(it) }
            certs.forEach { cloudRepository.syncCertificate(it, currentProfile.selectedCarId) }
            val result = cloudRepository.syncProfileAndLeaderboard(
                profile = currentProfile,
                completedCount = certs.size,
                totalStars = certs.sumOf { it.stars },
            )
            postFeedback(if (result.isSuccess) "Synced to cloud!" else "Offline — will sync later")
        }
    }

    fun checkForUpdate(silent: Boolean = false) {
        viewModelScope.launch {
            val res = cloudRepository.fetchLatestRelease()
            res.onSuccess { release ->
                if (release != null && release.latestVersionCode > BuildConfig.VERSION_CODE) {
                    _availableUpdate.value = release
                } else if (!silent) {
                    postFeedback("You are on the latest version (v${BuildConfig.VERSION_NAME})")
                }
            }.onFailure {
                if (!silent) {
                    postFeedback("Could not check updates right now")
                }
            }
        }
    }

    fun publishReleaseUpdate(
        versionCode: Int,
        versionName: String,
        apkUrl: String,
        notes: String,
        mandatory: Boolean,
        onDone: () -> Unit,
    ) {
        viewModelScope.launch {
            val res = cloudRepository.publishReleaseConfig(
                versionCode = versionCode,
                versionName = versionName,
                apkDownloadUrl = apkUrl,
                releaseNotes = notes,
                mandatory = mandatory,
            )
            res.onSuccess {
                postFeedback("Update v$versionName published to all players!")
                onDone()
            }.onFailure { err ->
                postFeedback(err.message ?: "Publish failed — admin account required")
            }
        }
    }

    fun getOwnedCarSnapshot(carId: String): OwnedCarSnapshot {
        val found = ownedCars.value.find { it.carId == carId }
        val spec = GameCatalog.carById(carId)
        return OwnedCarSnapshot(
            carId = carId,
            paintIndex = found?.paintIndex ?: spec.defaultPaintIndex,
            wheelIndex = found?.wheelIndex ?: 0,
            engineLevel = found?.engineLevel ?: 1,
            brakeLevel = found?.brakeLevel ?: 1,
            nitroLevel = found?.nitroLevel ?: 1,
            fuelPercent = found?.fuelPercent ?: 100f,
            damagePercent = found?.damagePercent ?: 0f,
        )
    }

    fun buyOrSelectCar(carId: String) {
        viewModelScope.launch {
            val isOwned = ownedCars.value.any { it.carId == carId }
            val spec = GameCatalog.carById(carId)
            if (isOwned) {
                repository.selectCar(carId)
                postFeedback("${spec.name} selected!")
                syncCurrentProfileToCloud()
            } else {
                val ok = repository.buyCar(carId)
                if (ok) {
                    postFeedback("Purchased ${spec.name}!")
                    repository.getOwnedCarOnce(carId)?.let { cloudRepository.syncOwnedCar(it) }
                    syncCurrentProfileToCloud()
                } else {
                    postFeedback("Need ${spec.price - profile.value.coins} more coins")
                }
            }
        }
    }

    fun buyPaint(carId: String, paintIndex: Int) {
        viewModelScope.launch {
            val ok = repository.purchasePaint(carId, paintIndex)
            val paint = GameCatalog.paintByIndex(paintIndex)
            postFeedback(if (ok) "Applied ${paint.name}" else "Not enough coins for ${paint.name}")
            if (ok) {
                repository.getOwnedCarOnce(carId)?.let { cloudRepository.syncOwnedCar(it) }
                syncCurrentProfileToCloud()
            }
        }
    }

    fun buyWheel(carId: String, wheelIndex: Int) {
        viewModelScope.launch {
            val ok = repository.purchaseWheel(carId, wheelIndex)
            val wheel = GameCatalog.wheelByIndex(wheelIndex)
            postFeedback(if (ok) "Fitted ${wheel.displayName}" else "Not enough coins for ${wheel.displayName}")
            if (ok) {
                repository.getOwnedCarOnce(carId)?.let { cloudRepository.syncOwnedCar(it) }
                syncCurrentProfileToCloud()
            }
        }
    }

    fun upgradeEngine(carId: String) {
        viewModelScope.launch {
            val ok = repository.upgradeEngine(carId)
            postFeedback(if (ok) "Engine upgraded!" else "Cannot upgrade — check coins or max level")
            if (ok) {
                repository.getOwnedCarOnce(carId)?.let { cloudRepository.syncOwnedCar(it) }
                syncCurrentProfileToCloud()
            }
        }
    }

    fun upgradeBrake(carId: String) {
        viewModelScope.launch {
            val ok = repository.upgradeBrake(carId)
            postFeedback(if (ok) "Brakes upgraded!" else "Cannot upgrade — check coins or max level")
            if (ok) {
                repository.getOwnedCarOnce(carId)?.let { cloudRepository.syncOwnedCar(it) }
                syncCurrentProfileToCloud()
            }
        }
    }

    fun upgradeNitro(carId: String) {
        viewModelScope.launch {
            val ok = repository.upgradeNitro(carId)
            postFeedback(if (ok) "Nitro upgraded!" else "Cannot upgrade — check coins or max level")
            if (ok) {
                repository.getOwnedCarOnce(carId)?.let { cloudRepository.syncOwnedCar(it) }
                syncCurrentProfileToCloud()
            }
        }
    }

    fun refuelCar(carId: String) {
        viewModelScope.launch {
            val paid = repository.refuelCar(carId)
            when {
                paid > 0 -> {
                    postFeedback("Tank refueled (-$paid coins)")
                    repository.getOwnedCarOnce(carId)?.let { cloudRepository.syncOwnedCar(it) }
                    syncCurrentProfileToCloud()
                }
                paid == 0 -> postFeedback("Fuel tank is already full!")
                else -> postFeedback("Not enough coins to refuel")
            }
        }
    }

    fun repairCar(carId: String) {
        viewModelScope.launch {
            val paid = repository.repairCar(carId)
            when {
                paid > 0 -> {
                    postFeedback("Body repaired (-$paid coins)")
                    repository.getOwnedCarOnce(carId)?.let { cloudRepository.syncOwnedCar(it) }
                    syncCurrentProfileToCloud()
                }
                paid == 0 -> postFeedback("Car is already in top shape!")
                else -> postFeedback("Not enough coins to repair")
            }
        }
    }

    fun emergencyRecoverAndPlay(carId: String, roundNumber: Int) {
        viewModelScope.launch {
            repository.emergencyRefuelAndRepair(carId)
        }
    }

    fun deductFineOrStationCost(amount: Int) {
        viewModelScope.launch {
            repository.deductCoins(amount)
        }
    }

    fun saveCarCondition(carId: String, fuelPercent: Float, damagePercent: Float) {
        viewModelScope.launch {
            repository.persistCarCondition(carId, fuelPercent, damagePercent)
        }
    }

    fun onRoundCompleted(
        roundNumber: Int,
        distanceMeters: Int,
        collectedCoins: Int,
        timeSeconds: Int,
        violationsCount: Int,
        damagePercent: Float,
        fuelPercent: Float,
        carId: String,
    ) {
        viewModelScope.launch {
            val cert = repository.completeRound(
                roundNumber = roundNumber,
                distanceMeters = distanceMeters,
                collectedCoins = collectedCoins,
                timeSeconds = timeSeconds,
                violationsCount = violationsCount,
                damagePercent = damagePercent,
                fuelPercent = fuelPercent,
                carId = carId,
            )
            cloudRepository.syncCertificate(cert, carId)
            repository.getOwnedCarOnce(carId)?.let { cloudRepository.syncOwnedCar(it) }
            syncCurrentProfileToCloud()
            _screen.value = GameScreen.CertificateView(roundNumber = roundNumber, fromGameplay = true)
        }
    }

    fun updatePlayerName(name: String) {
        viewModelScope.launch {
            repository.updateSettings(playerName = name)
            syncCurrentProfileToCloud()
            postFeedback("Driver name saved!")
        }
    }

    fun updateSound(enabled: Boolean) {
        viewModelScope.launch { repository.updateSettings(soundEnabled = enabled) }
    }

    fun updateVibration(enabled: Boolean) {
        viewModelScope.launch { repository.updateSettings(vibrationEnabled = enabled) }
    }

    fun updateControlMode(mode: ControlMode) {
        viewModelScope.launch { repository.updateSettings(controlMode = mode) }
    }

    fun updateGraphicsQuality(quality: GraphicsQuality) {
        viewModelScope.launch { repository.updateSettings(graphicsQuality = quality) }
    }

    fun resetAllProgress() {
        viewModelScope.launch {
            repository.resetProgress()
            syncCurrentProfileToCloud()
            postFeedback("Progress reset to new driver")
        }
    }
}
