package com.example.game

import androidx.compose.ui.graphics.Color
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

data class TrafficEntity(
    val id: Int,
    val type: TrafficType,
    val color: Color,
    var laneX: Float,       // -1.0 (far left oncoming) .. +1.0 (far right legal)
    var distanceAhead: Float, // meters ahead of player (-15 .. 160)
    var speedKmh: Float,
    val isOncoming: Boolean,
    var yieldedOffset: Float = 0f,
    var hitCooldown: Float = 0f,
)

data class CoinEntity(
    var laneX: Float,
    var distanceAhead: Float,
    var collected: Boolean = false,
)

data class FuelStationEntity(
    var distanceAhead: Float,
    var refueledThisPass: Boolean = false,
)

data class SignalGantryEntity(
    var distanceAhead: Float,
    var cycleOffsetSec: Float,
    var violatedThisPass: Boolean = false,
)

enum class SignalLight { GREEN, YELLOW, RED }

enum class RoundEndReason {
    COMPLETED,
    OUT_OF_FUEL,
    CAR_WRECKED,
    TIME_UP,
}

data class HudSnapshot(
    val speedKmh: Int = 0,
    val fuelPercent: Float = 100f,
    val damagePercent: Float = 0f,
    val nitroPercent: Float = 100f,
    val distanceMeters: Int = 0,
    val targetDistanceMeters: Int = 1200,
    val remainingTimeSec: Int = 90,
    val sessionCoins: Int = 0,
    val violationsCount: Int = 0,
    val isWrongSide: Boolean = false,
    val isLowFuel: Boolean = false,
    val isPoliceChase: Boolean = false,
    val policeChaseProgress: Float = 0f, // 0 escaped .. 1 caught
    val nearbyFuelStation: Boolean = false,
    val upcomingSignalLight: SignalLight? = null,
    val upcomingSignalMeters: Int = 999,
    val toastMessage: String? = null,
    val hornPulse: Boolean = false,
    val endReason: RoundEndReason? = null,
    val miniMapVehicles: List<Triple<Float, Float, TrafficType>> = emptyList(),
    val miniMapFuelMeters: Float? = null,
    val miniMapSignalMeters: Float? = null,
)

class GameEngine(
    val round: RoundSpec,
    val carSpec: CarSpec,
    ownedCar: OwnedCarSnapshot,
) {
    private val rng = Random(round.number * 7919 + 42)
    private var nextTrafficId = 1

    // Player stats derived from car + upgrades
    val topSpeedKmh = GameCatalog.effectiveTopSpeedKmh(carSpec, ownedCar.engineLevel)
    val accelFactor = GameCatalog.effectiveAcceleration(carSpec, ownedCar.engineLevel)
    val brakeFactor = GameCatalog.effectiveBraking(carSpec, ownedCar.brakeLevel)
    val nitroLevel = ownedCar.nitroLevel

    // Simulation state
    var elapsedSec: Float = 0f
    var roadScrollMeters: Float = 0f
    var distanceMeters: Float = 0f
    var playerX: Float = 0.42f // -1.0 .. +1.0 (legal right lanes are 0.14 .. 0.88)
    var steerInput: Float = 0f // -1 .. +1
    var steerTilt: Float = 0f  // smoothed tilt for visual lean
    var gasPressed: Boolean = false
    var brakePressed: Boolean = false
    var nitroPressed: Boolean = false
    var hornActiveTimer: Float = 0f
    var speedKmh: Float = 18f
    var fuelPercent: Float = ownedCar.fuelPercent.coerceIn(18f, 100f)
    var damagePercent: Float = ownedCar.damagePercent.coerceIn(0f, 80f)
    var nitroPercent: Float = 100f
    var remainingTimeSec: Float = round.timeLimitSeconds.toFloat()
    var sessionCoins: Int = 0
    var violationsCount: Int = 0

    // Police & Violation tracking
    var wrongSideTimer: Float = 0f
    var isWrongSide: Boolean = false
    var isPoliceChase: Boolean = false
    var policeChaseTimer: Float = 0f
    var policeCatchProgress: Float = 0f // 0..1
    var totalFinesCharged: Int = 0
    var pendingFineCallback: Int = 0

    // Effects
    var cameraShake: Float = 0f
    var crashFlash: Float = 0f
    var toastMessage: String? = null
    var toastTimer: Float = 0f
    var endReason: RoundEndReason? = null
    var isPaused: Boolean = false

    // World entities
    val traffic = ArrayList<TrafficEntity>(24)
    val coins = ArrayList<CoinEntity>(24)
    val fuelStations = ArrayList<FuelStationEntity>(6)
    val signals = ArrayList<SignalGantryEntity>(6)

    // Audio event flags polled by UI
    var evtCoin: Boolean = false
    var evtCrash: Boolean = false
    var evtPolice: Boolean = false
    var evtWin: Boolean = false

    private var spawnTimer: Float = 0f
    private var coinSpawnTimer: Float = 0.8f
    private var nextFuelAtMeters: Float = round.fuelStationIntervalMeters.toFloat()
    private var nextSignalAtMeters: Float = round.redLightIntervalMeters.toFloat()

    // Road curve value (-1..1) for visual dynamic bends
    var currentCurve: Float = 0f

    init {
        // Seed initial traffic nicely ahead so the road feels alive on frame 1
        repeat(6) { idx ->
            spawnTrafficEntity(startAhead = 35f + idx * 24f)
        }
        spawnCoinArc(startAhead = 28f)
        // Schedule first fuel station & traffic light
        fuelStations.add(FuelStationEntity(distanceAhead = 420f))
        signals.add(SignalGantryEntity(distanceAhead = 280f, cycleOffsetSec = 2f))
    }

    fun triggerHorn() {
        hornActiveTimer = 0.65f
        showToast("HORN! Slow traffic yielding")
        for (entity in traffic) {
            if (!entity.isOncoming && entity.type.isSlowVehicle && entity.distanceAhead in 6f..55f) {
                val pushDir = if (entity.laneX > playerX) 0.18f else -0.14f
                entity.yieldedOffset = (entity.yieldedOffset + pushDir).coerceIn(-0.22f, 0.28f)
            }
        }
    }

    fun triggerPoliceAlertCheck() {
        if (isPoliceChase) {
            showToast("Escape! Keep legal lane & fast pace")
        } else {
            val status = if (isWrongSide) "WRONG SIDE!" else "Traffic clear — drive safe"
            showToast("Police Patrol: $status")
        }
    }

    fun refuelAtStation(): Boolean {
        val near = isNearFuelStation()
        if (!near) return false
        fuelStations.firstOrNull { it.distanceAhead in -14f..28f }?.refueledThisPass = true
        fuelPercent = 100f
        showToast("Tank Refilled — 100% Fuel!")
        return true
    }

    fun isNearFuelStation(): Boolean =
        fuelStations.any { !it.refueledThisPass && it.distanceAhead in -12f..28f }

    fun signalLightAt(entity: SignalGantryEntity): SignalLight {
        val phase = ((elapsedSec + entity.cycleOffsetSec) % 13f)
        return when {
            phase < 6.5f -> SignalLight.GREEN
            phase < 8.5f -> SignalLight.YELLOW
            else -> SignalLight.RED
        }
    }

    fun update(dtRaw: Float) {
        if (isPaused || endReason != null) return
        val dt = dtRaw.coerceIn(0.001f, 0.05f)
        elapsedSec += dt
        remainingTimeSec = max(0f, remainingTimeSec - dt)
        if (hornActiveTimer > 0f) hornActiveTimer = max(0f, hornActiveTimer - dt)
        if (toastTimer > 0f) {
            toastTimer -= dt
            if (toastTimer <= 0f) toastMessage = null
        }
        cameraShake = max(0f, cameraShake - dt * 2.4f)
        crashFlash = max(0f, crashFlash - dt * 2.8f)

        // Smooth gentle Dhaka / Highway road curve
        currentCurve = sin(distanceMeters * 0.0032f) * (
            when (round.environment) {
                EnvironmentType.HIGHWAY -> 0.55f
                EnvironmentType.COASTAL -> 0.65f
                EnvironmentType.VILLAGE_ROAD -> 0.45f
                else -> 0.25f
            }
            )

        // Speed & Nitro physics
        val nitroActive = nitroPressed && nitroPercent > 2f && gasPressed
        if (nitroActive) {
            val drain = 26f - (nitroLevel - 1) * 2.5f
            nitroPercent = max(0f, nitroPercent - drain * dt)
        } else {
            val recharge = 4.5f + (nitroLevel - 1) * 1.4f
            nitroPercent = min(100f, nitroPercent + recharge * dt)
        }

        val maxSpeedNow = if (nitroActive) topSpeedKmh * 1.24f else topSpeedKmh
        val accelRate = 48f * accelFactor * (if (nitroActive) 1.65f else 1f)
        val brakeRate = 92f * brakeFactor
        val coastDrag = 14f

        when {
            brakePressed -> speedKmh -= brakeRate * dt
            gasPressed -> speedKmh += accelRate * dt
            else -> speedKmh -= coastDrag * dt
        }
        // Subtle off-road drag if touching shoulders
        if (abs(playerX) > 0.88f) {
            speedKmh -= 26f * dt
        }
        speedKmh = speedKmh.coerceIn(0f, maxSpeedNow)

        // Steering response scales smoothly with speed
        val speedRatio = (speedKmh / 90f).coerceIn(0.28f, 1.15f)
        val targetDeltaX = steerInput * 1.18f * speedRatio * dt
        playerX = (playerX + targetDeltaX).coerceIn(-0.95f, 0.95f)
        steerTilt += (steerInput - steerTilt) * min(1f, dt * 10f)

        // Move road forward (scaled so meters feel crisp & brisk on mobile)
        val metersPerSec = (speedKmh / 3.6f) * 1.45f
        val dMeters = metersPerSec * dt
        roadScrollMeters += dMeters
        distanceMeters += dMeters

        // Fuel consumption based on car efficiency + throttle
        val efficiencyPenalty = 1f - (carSpec.fuelEfficiency * 0.45f)
        val burnRate = (0.38f + (speedKmh / 240f) * 1.15f) * (1f + efficiencyPenalty) *
            (if (nitroActive) 1.55f else 1f) * (if (speedKmh > 1f) 1f else 0.08f)
        fuelPercent = max(0f, fuelPercent - burnRate * dt)

        // Wrong-side detection (left two lanes < -0.06)
        val inWrongLane = playerX < -0.08f && speedKmh > 16f
        isWrongSide = inWrongLane
        if (inWrongLane) {
            wrongSideTimer += dt
            if (wrongSideTimer > 1.35f) {
                wrongSideTimer = 0f
                violationsCount++
                activatePoliceChase("WRONG SIDE! Police in pursuit!")
            }
        } else {
            wrongSideTimer = max(0f, wrongSideTimer - dt * 1.5f)
        }

        // Update police chase
        if (isPoliceChase) {
            policeChaseTimer += dt
            // Drive fast in legal lanes to shake pursuit; going slow or wrong-side gets caught
            val deltaCatch = when {
                isWrongSide -> 0.24f
                speedKmh < 55f -> 0.18f
                speedKmh > round.recommendedSpeedKmh + 22f -> -0.14f
                else -> 0.03f
            }
            policeCatchProgress = (policeCatchProgress + deltaCatch * dt).coerceIn(0f, 1f)
            if (policeCatchProgress >= 1f) {
                // Caught by police → fine deducted from coins
                val fine = (220 + round.number * 25).coerceAtMost(850)
                totalFinesCharged += fine
                pendingFineCallback += fine
                isPoliceChase = false
                policeCatchProgress = 0f
                policeChaseTimer = 0f
                speedKmh *= 0.45f
                showToast("FINED -$fine Coins by Traffic Police!")
                evtPolice = true
            } else if (policeChaseTimer > 14f && policeCatchProgress < 0.25f) {
                isPoliceChase = false
                policeCatchProgress = 0f
                policeChaseTimer = 0f
                showToast("Police Chase Escaped!")
            }
        }

        // Update traffic AI & collisions
        updateTraffic(dt, dMeters)

        // Update coins
        updateCoins(dMeters)

        // Update fuel stations
        updateFuelStations(dMeters)

        // Update traffic signals
        updateSignals(dMeters)

        // Spawning
        spawnTimer -= dt
        val desiredInterval = (1.65f - round.trafficDensity * 1.0f).coerceIn(0.55f, 1.5f)
        if (spawnTimer <= 0f && traffic.size < 16) {
            spawnTrafficEntity(startAhead = 148f + rng.nextFloat() * 25f)
            spawnTimer = desiredInterval * (0.7f + rng.nextFloat() * 0.6f)
        }

        coinSpawnTimer -= dt
        if (coinSpawnTimer <= 0f && coins.size < 18) {
            spawnCoinArc(startAhead = 128f)
            coinSpawnTimer = 2.6f + rng.nextFloat() * 1.8f
        }

        // Check end conditions
        when {
            distanceMeters >= round.distanceTargetMeters -> {
                endReason = RoundEndReason.COMPLETED
                evtWin = true
            }
            fuelPercent <= 0f -> {
                endReason = RoundEndReason.OUT_OF_FUEL
            }
            damagePercent >= 100f -> {
                endReason = RoundEndReason.CAR_WRECKED
            }
            remainingTimeSec <= 0f -> {
                endReason = RoundEndReason.TIME_UP
            }
        }
    }

    private fun updateTraffic(dt: Float, dMeters: Float) {
        val iter = traffic.iterator()
        while (iter.hasNext()) {
            val v = iter.next()
            if (v.hitCooldown > 0f) v.hitCooldown -= dt

            val vSpeedMs = (v.speedKmh / 3.6f) * 1.45f
            val relativeMove = if (v.isOncoming) {
                dMeters + vSpeedMs * dt
            } else {
                dMeters - vSpeedMs * dt
            }
            v.distanceAhead -= relativeMove

            // Keep same-direction traffic from overlapping inside same lane
            if (!v.isOncoming) {
                for (other in traffic) {
                    if (other.id == v.id || other.isOncoming) continue
                    val distGap = other.distanceAhead - v.distanceAhead
                    if (distGap in 0f..14f && abs(other.laneX - v.laneX) < 0.22f) {
                        v.speedKmh = min(v.speedKmh, other.speedKmh * 0.96f)
                    }
                }
            }

            // Smooth horn yield drift
            val effectiveLaneX = (v.laneX + v.yieldedOffset).coerceIn(-0.92f, 0.92f)

            // Collision check with player
            if (v.hitCooldown <= 0f && v.distanceAhead in -3.4f..4.6f) {
                val dx = abs(playerX - effectiveLaneX)
                val hitThreshold = v.type.widthFactor * 0.34f + 0.14f
                if (dx < hitThreshold) {
                    val impactDmg = if (v.isOncoming) 28f else 15f
                    damagePercent = (damagePercent + impactDmg).coerceAtMost(100f)
                    speedKmh *= if (v.isOncoming) 0.35f else 0.52f
                    cameraShake = 1.0f
                    crashFlash = 0.85f
                    v.hitCooldown = 1.2f
                    // Push player slightly away from vehicle
                    playerX = (playerX + if (playerX >= effectiveLaneX) 0.18f else -0.18f).coerceIn(-0.94f, 0.94f)
                    evtCrash = true
                    if (v.type == TrafficType.POLICE) {
                        violationsCount++
                        activatePoliceChase("Hit Police Patrol!")
                    } else {
                        showToast("Crash! +${impactDmg.toInt()}% Damage")
                    }
                }
            }

            if (v.distanceAhead < -18f || v.distanceAhead > 210f) {
                iter.remove()
            }
        }
    }

    private fun updateCoins(dMeters: Float) {
        val iter = coins.iterator()
        while (iter.hasNext()) {
            val c = iter.next()
            c.distanceAhead -= dMeters
            if (!c.collected && c.distanceAhead in -2.5f..5.5f && abs(playerX - c.laneX) < 0.27f) {
                c.collected = true
                sessionCoins += 25
                evtCoin = true
            }
            if (c.collected || c.distanceAhead < -10f) {
                iter.remove()
            }
        }
    }

    private fun updateFuelStations(dMeters: Float) {
        val iter = fuelStations.iterator()
        while (iter.hasNext()) {
            val s = iter.next()
            s.distanceAhead -= dMeters
            if (s.distanceAhead < -28f) iter.remove()
        }
        if (distanceMeters >= nextFuelAtMeters && distanceMeters < round.distanceTargetMeters - 220f) {
            fuelStations.add(FuelStationEntity(distanceAhead = 165f))
            nextFuelAtMeters += round.fuelStationIntervalMeters
        }
    }

    private fun updateSignals(dMeters: Float) {
        val iter = signals.iterator()
        while (iter.hasNext()) {
            val g = iter.next()
            val prevAhead = g.distanceAhead
            g.distanceAhead -= dMeters
            if (prevAhead >= 0f && g.distanceAhead < 0f && !g.violatedThisPass) {
                val light = signalLightAt(g)
                if (light == SignalLight.RED && speedKmh > 18f) {
                    g.violatedThisPass = true
                    violationsCount++
                    activatePoliceChase("RED LIGHT VIOLATION!")
                }
            }
            if (g.distanceAhead < -18f) iter.remove()
        }
        if (distanceMeters >= nextSignalAtMeters && distanceMeters < round.distanceTargetMeters - 180f) {
            signals.add(SignalGantryEntity(distanceAhead = 165f, cycleOffsetSec = rng.nextFloat() * 10f))
            nextSignalAtMeters += round.redLightIntervalMeters
        }
    }

    private fun activatePoliceChase(message: String) {
        showToast(message)
        if (!isPoliceChase) {
            isPoliceChase = true
            policeCatchProgress = 0.28f
            policeChaseTimer = 0f
            evtPolice = true
        } else {
            policeCatchProgress = (policeCatchProgress + 0.25f).coerceAtMost(0.95f)
        }
    }

    private fun spawnTrafficEntity(startAhead: Float) {
        val laneIndex = rng.nextInt(4) // 0,1 oncoming | 2,3 legal
        val laneX = when (laneIndex) {
            0 -> -0.66f
            1 -> -0.26f
            2 -> 0.26f
            else -> 0.68f
        }
        // Prevent crowding directly on top of another vehicle
        if (traffic.any { abs(it.distanceAhead - startAhead) < 16f && abs(it.laneX - laneX) < 0.25f }) {
            return
        }
        val isOncoming = laneIndex < 2
        val type = pickTrafficType(isOncoming)
        val color = pickVehicleColor(type)
        val baseSpd = type.baseSpeedKmh * (0.85f + rng.nextFloat() * 0.35f)
        traffic.add(
            TrafficEntity(
                id = nextTrafficId++,
                type = type,
                color = color,
                laneX = laneX,
                distanceAhead = startAhead,
                speedKmh = baseSpd,
                isOncoming = isOncoming,
            ),
        )
    }

    private fun pickTrafficType(isOncoming: Boolean): TrafficType {
        val r = rng.nextFloat()
        if (!isOncoming && r < round.policeChance * 0.24f) {
            return TrafficType.POLICE
        }
        return when (round.environment) {
            EnvironmentType.VILLAGE_ROAD -> when {
                r < 0.34f -> TrafficType.RICKSHAW
                r < 0.60f -> TrafficType.CNG
                r < 0.78f -> TrafficType.MOTORCYCLE
                r < 0.90f -> TrafficType.TRUCK
                else -> TrafficType.PRIVATE_CAR
            }
            EnvironmentType.HIGHWAY, EnvironmentType.BRIDGE -> when {
                r < 0.30f -> TrafficType.PRIVATE_CAR
                r < 0.54f -> TrafficType.BUS
                r < 0.76f -> TrafficType.TRUCK
                r < 0.90f -> TrafficType.MICROBUS
                else -> TrafficType.MOTORCYCLE
            }
            else -> when {
                r < 0.22f -> TrafficType.CNG
                r < 0.38f -> TrafficType.RICKSHAW
                r < 0.56f -> TrafficType.BUS
                r < 0.72f -> TrafficType.PRIVATE_CAR
                r < 0.84f -> TrafficType.MICROBUS
                r < 0.93f -> TrafficType.MOTORCYCLE
                else -> TrafficType.TRUCK
            }
        }
    }

    private fun pickVehicleColor(type: TrafficType): Color {
        return when (type) {
            TrafficType.BUS -> listOf(
                Color(0xFFC62828), // BRTC red
                Color(0xFF00794C), // Dhaka emerald city bus
                Color(0xFF1565C0), // Highway blue bus
                Color(0xFFD98200), // Golden bus
            ).random(rng)
            TrafficType.RICKSHAW -> listOf(
                Color(0xFFD81B60),
                Color(0xFF8E24AA),
                Color(0xFFE53935),
                Color(0xFF00897B),
            ).random(rng)
            TrafficType.MICROBUS -> listOf(Color(0xFFECEFF1), Color(0xFFCFD8DC), Color(0xFF90A4AE)).random(rng)
            TrafficType.MOTORCYCLE -> listOf(Color(0xFFD32F2F), Color(0xFF1976D2), Color(0xFF212121)).random(rng)
            TrafficType.PRIVATE_CAR -> listOf(
                Color(0xFFF5F5F5),
                Color(0xFF37474F),
                Color(0xFF1E88E5),
                Color(0xFFC62828),
                Color(0xFF546E7A),
                Color(0xFF007A57),
            ).random(rng)
            else -> Color(0xFF008F4C)
        }
    }

    private fun spawnCoinArc(startAhead: Float) {
        val lane = if (rng.nextBoolean()) 0.26f else 0.66f
        for (i in 0 until 5) {
            coins.add(CoinEntity(laneX = lane, distanceAhead = startAhead + i * 7.5f))
        }
    }

    fun showToast(msg: String) {
        toastMessage = msg
        toastTimer = 2.4f
    }

    fun snapshotHud(): HudSnapshot {
        val nextSignal = signals.filter { it.distanceAhead > -2f }.minByOrNull { it.distanceAhead }
        val nextFuel = fuelStations.filter { it.distanceAhead > -12f }.minByOrNull { it.distanceAhead }
        return HudSnapshot(
            speedKmh = speedKmh.toInt(),
            fuelPercent = fuelPercent,
            damagePercent = damagePercent,
            nitroPercent = nitroPercent,
            distanceMeters = distanceMeters.toInt().coerceAtMost(round.distanceTargetMeters),
            targetDistanceMeters = round.distanceTargetMeters,
            remainingTimeSec = remainingTimeSec.toInt(),
            sessionCoins = sessionCoins,
            violationsCount = violationsCount,
            isWrongSide = isWrongSide,
            isLowFuel = fuelPercent < 25f,
            isPoliceChase = isPoliceChase,
            policeChaseProgress = policeCatchProgress,
            nearbyFuelStation = isNearFuelStation(),
            upcomingSignalLight = nextSignal?.let { signalLightAt(it) },
            upcomingSignalMeters = nextSignal?.distanceAhead?.toInt() ?: 999,
            toastMessage = toastMessage,
            hornPulse = hornActiveTimer > 0f,
            endReason = endReason,
            miniMapVehicles = traffic
                .filter { it.distanceAhead in -10f..140f }
                .map { Triple(it.laneX + it.yieldedOffset, it.distanceAhead, it.type) },
            miniMapFuelMeters = nextFuel?.distanceAhead,
            miniMapSignalMeters = nextSignal?.distanceAhead,
        )
    }
}
