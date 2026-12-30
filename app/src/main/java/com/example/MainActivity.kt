package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.cloud.GoogleAuthHelper
import com.example.cloud.SHARE_APP_LINK
import com.example.data.OwnedCarEntity
import com.example.data.RoundCertificateEntity
import com.example.game.GameCatalog
import com.example.game.GameScreen
import com.example.ui.AuthScreen
import com.example.ui.CertificateScreen
import com.example.ui.CertificatesGalleryScreen
import com.example.ui.GameViewModel
import com.example.ui.GameplayScreen
import com.example.ui.GarageScreen
import com.example.ui.LeaderboardDialog
import com.example.ui.MainMenuScreen
import com.example.ui.MissionsScreen
import com.example.ui.PublishReleaseDialog
import com.example.ui.SettingsScreen
import com.example.ui.ShowroomScreen
import com.example.ui.UpdateAvailableDialog
import com.example.ui.copyTextToClipboard
import com.example.ui.openExternalUpdateUrl
import com.example.ui.shareGameInvite
import com.example.ui.theme.AsphaltBg
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.SurfaceCardHigh
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                DhakaDriveAuthGate()
            }
        }
    }
}

@Composable
fun DhakaDriveAuthGate() {
    var currentUid by remember {
        mutableStateOf(
            try {
                Firebase.auth.currentUser?.uid
            } catch (_: Exception) {
                null
            },
        )
    }

    DisposableEffect(Unit) {
        val auth = try {
            Firebase.auth
        } catch (_: Exception) {
            null
        }
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            currentUid = firebaseAuth.currentUser?.uid
        }
        auth?.addAuthStateListener(listener)
        onDispose {
            auth?.removeAuthStateListener(listener)
        }
    }

    val uid = currentUid
    if (uid == null) {
        AuthScreen(
            onSignedIn = {
                currentUid = try {
                    Firebase.auth.currentUser?.uid
                } catch (_: Exception) {
                    null
                }
            },
        )
    } else {
        key(uid) {
            DhakaDriveApp(
                currentUid = uid,
                vm = viewModel(key = uid),
            )
        }
    }
}

@Composable
fun DhakaDriveApp(
    currentUid: String,
    vm: GameViewModel,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val profile by vm.profile.collectAsStateWithLifecycle()
    val ownedCars by vm.ownedCars.collectAsStateWithLifecycle()
    val certificates by vm.certificates.collectAsStateWithLifecycle()
    val leaderboard by vm.leaderboard.collectAsStateWithLifecycle()
    val latestRelease by vm.latestRelease.collectAsStateWithLifecycle()
    val availableUpdate by vm.availableUpdate.collectAsStateWithLifecycle()
    val screen by vm.screen.collectAsStateWithLifecycle()
    val feedback by vm.feedbackMessage.collectAsStateWithLifecycle()

    var showLeaderboard by remember { mutableStateOf(false) }
    var showPublishDialog by remember { mutableStateOf(false) }
    val directApkUrl = latestRelease?.apkDownloadUrl?.takeIf { it.startsWith("https://") }
    val isAdmin = remember(currentUid) { GoogleAuthHelper.isVerifiedAdmin() }
    val signedInEmail = remember(currentUid) { GoogleAuthHelper.currentUserEmail() }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(feedback) {
        val msg = feedback
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            vm.clearFeedback()
        }
    }

    val activeOwnedCarEntity = ownedCars.find { it.carId == profile.selectedCarId }
        ?: OwnedCarEntity(
            carId = profile.selectedCarId,
            paintIndex = GameCatalog.carById(profile.selectedCarId).defaultPaintIndex,
        )

    Box(modifier = Modifier.fillMaxSize()) {
        when (val current = screen) {
            GameScreen.MainMenu -> MainMenuScreen(
                profile = profile,
                earnedCertificatesCount = certificates.size,
                onPlay = { vm.navigateTo(GameScreen.Gameplay(profile.highestUnlockedRound.coerceIn(1, 50))) },
                onShowroom = { vm.navigateTo(GameScreen.Showroom) },
                onGarage = { vm.navigateTo(GameScreen.Garage) },
                onMissions = { vm.navigateTo(GameScreen.Missions) },
                onCertificates = { vm.navigateTo(GameScreen.CertificatesGallery) },
                onSettings = { vm.navigateTo(GameScreen.Settings) },
                onOpenLeaderboard = { showLeaderboard = true },
                onShareApp = { shareGameInvite(context, directApkUrl) },
            )

            GameScreen.Showroom -> ShowroomScreen(
                profile = profile,
                ownedCars = ownedCars,
                onBuyOrSelect = { vm.buyOrSelectCar(it) },
                onBack = { vm.navigateTo(GameScreen.MainMenu) },
            )

            GameScreen.Garage -> GarageScreen(
                profile = profile,
                ownedCar = activeOwnedCarEntity,
                onBuyPaint = { vm.buyPaint(activeOwnedCarEntity.carId, it) },
                onBuyWheel = { vm.buyWheel(activeOwnedCarEntity.carId, it) },
                onUpgradeEngine = { vm.upgradeEngine(activeOwnedCarEntity.carId) },
                onUpgradeBrake = { vm.upgradeBrake(activeOwnedCarEntity.carId) },
                onUpgradeNitro = { vm.upgradeNitro(activeOwnedCarEntity.carId) },
                onRefuel = { vm.refuelCar(activeOwnedCarEntity.carId) },
                onRepair = { vm.repairCar(activeOwnedCarEntity.carId) },
                onBack = { vm.navigateTo(GameScreen.MainMenu) },
            )

            GameScreen.Missions -> MissionsScreen(
                profile = profile,
                certificates = certificates,
                onPlayRound = { vm.navigateTo(GameScreen.Gameplay(it)) },
                onOpenCertificate = { vm.navigateTo(GameScreen.CertificateView(it, fromGameplay = false)) },
                onBack = { vm.navigateTo(GameScreen.MainMenu) },
            )

            GameScreen.CertificatesGallery -> CertificatesGalleryScreen(
                profile = profile,
                certificates = certificates,
                onInspectCertificate = { vm.navigateTo(GameScreen.CertificateView(it, fromGameplay = false)) },
                onBack = { vm.navigateTo(GameScreen.MainMenu) },
            )

            GameScreen.Settings -> SettingsScreen(
                profile = profile,
                signedInEmail = signedInEmail,
                isAdmin = isAdmin,
                directApkUrl = directApkUrl,
                onSaveName = { vm.updatePlayerName(it) },
                onToggleSound = { vm.updateSound(it) },
                onToggleVibration = { vm.updateVibration(it) },
                onSelectControlMode = { vm.updateControlMode(it) },
                onSelectGraphics = { vm.updateGraphicsQuality(it) },
                onCheckUpdates = { vm.checkForUpdate(silent = false) },
                onDownloadApk = { directApkUrl?.let { openExternalUpdateUrl(context, it) } },
                onCopyShareLink = {
                    val link = directApkUrl ?: SHARE_APP_LINK
                    copyTextToClipboard(context, "Dhaka Drive Link", link)
                    vm.postFeedback(if (directApkUrl != null) "Direct APK link copied!" else "Game link copied!")
                },
                onOpenPublishDialog = { showPublishDialog = true },
                onSyncCloud = { vm.syncNow() },
                onShareApp = { shareGameInvite(context, directApkUrl) },
                onSignOut = {
                    scope.launch {
                        GoogleAuthHelper.signOutSafely(context)
                    }
                },
                onResetProgress = { vm.resetAllProgress() },
                onBack = { vm.navigateTo(GameScreen.MainMenu) },
            )

            is GameScreen.Gameplay -> GameplayScreen(
                roundNumber = current.roundNumber,
                sessionId = current.sessionId,
                profile = profile,
                ownedCar = vm.getOwnedCarSnapshot(profile.selectedCarId),
                onRoundComplete = { r, d, coins, timeSec, violations, dmg, fuel, carId ->
                    vm.onRoundCompleted(r, d, coins, timeSec, violations, dmg, fuel, carId)
                },
                onFineOrFuelDeduct = { vm.deductFineOrStationCost(it) },
                onSaveCondition = { carId, fuel, dmg -> vm.saveCarCondition(carId, fuel, dmg) },
                onEmergencyRecover = {
                    vm.emergencyRecoverAndPlay(profile.selectedCarId, current.roundNumber)
                    vm.navigateTo(GameScreen.Gameplay(current.roundNumber, current.sessionId + 1))
                },
                onExitToMenu = { vm.navigateTo(GameScreen.MainMenu) },
                onRestart = {
                    vm.navigateTo(GameScreen.Gameplay(current.roundNumber, current.sessionId + 1))
                },
            )

            is GameScreen.CertificateView -> {
                val cert = certificates.find { it.roundNumber == current.roundNumber }
                    ?: RoundCertificateEntity(
                        roundNumber = current.roundNumber,
                        playerName = profile.playerName,
                        completedAtMillis = System.currentTimeMillis(),
                        distanceMeters = GameCatalog.roundByNumber(current.roundNumber).distanceTargetMeters,
                        coinsEarned = GameCatalog.roundByNumber(current.roundNumber).coinReward,
                        bestTimeSeconds = 45,
                        violationsCount = 0,
                        stars = 3,
                    )
                CertificateScreen(
                    certificate = cert,
                    fromGameplay = current.fromGameplay,
                    onNextRound = { vm.navigateTo(GameScreen.Gameplay(it)) },
                    onMainMenu = { vm.navigateTo(GameScreen.MainMenu) },
                    onBack = {
                        if (current.fromGameplay) vm.navigateTo(GameScreen.MainMenu)
                        else vm.navigateTo(GameScreen.CertificatesGallery)
                    },
                )
            }
        }

        if (showLeaderboard) {
            LeaderboardDialog(
                entries = leaderboard,
                currentUid = currentUid,
                onDismiss = { showLeaderboard = false },
            )
        }

        val pendingUpdate = availableUpdate
        if (pendingUpdate != null) {
            UpdateAvailableDialog(
                release = pendingUpdate,
                onUpdateNow = { openExternalUpdateUrl(context, pendingUpdate.apkDownloadUrl) },
                onDismiss = { vm.dismissUpdate() },
            )
        }

        if (showPublishDialog) {
            PublishReleaseDialog(
                currentRelease = latestRelease,
                onPublish = { code, verName, url, notes, mandatory ->
                    vm.publishReleaseUpdate(code, verName, url, notes, mandatory) {
                        showPublishDialog = false
                    }
                },
                onDismiss = { showPublishDialog = false },
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 18.dp),
        ) { data ->
            Snackbar(
                snackbarData = data,
                containerColor = SurfaceCardHigh,
                contentColor = EmeraldBright,
                actionColor = AsphaltBg,
            )
        }
    }
}
