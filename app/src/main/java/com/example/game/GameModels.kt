package com.example.game

import androidx.compose.ui.graphics.Color

enum class CarTier(val displayName: String) {
    ECONOMY("Economy"),
    MID_RANGE("Mid-Range"),
    SUV("SUV"),
    LUXURY("Luxury Sedan"),
    SPORTS("Sports Car"),
    SUPERCAR("Supercar"),
}

enum class CarBodyStyle {
    HATCHBACK,
    SEDAN,
    SUV,
    LUXURY,
    COUPE,
    SUPERCAR,
}

enum class WheelStyle(val displayName: String, val price: Int) {
    STEEL_STD("Standard Steel", 0),
    FIVE_SPOKE("5-Spoke Alloy", 450),
    SPORT_MESH("Sport Mesh", 800),
    TWIN_CHROME("Twin-Blade Chrome", 1200),
    GOLD_FORGED("Gold Forged", 1800),
    AERO_CARBON("Aero Carbon", 2500),
}

enum class EnvironmentType(val displayName: String) {
    DHAKA_CITY("Dhaka City"),
    HIGHWAY("Express Highway"),
    VILLAGE_ROAD("Village Road"),
    BRIDGE("Padma Bridge"),
    COASTAL("Cox's Bazar"),
}

enum class BridgeStyle(val displayName: String) {
    NONE("Open Road"),
    FLYOVER_CURVE("Concrete Flyover"),
    PADMA_TRUSS("Steel Truss Bridge"),
    JAMUNA_ARCH("Arch River Bridge"),
    CABLE_STAYED("Cable-Stayed Bridge"),
    TUNNEL_PORTAL("Express Tunnel"),
    STEEL_GIRDERS("Heritage Steel Bridge"),
    COASTAL_CAUSEWAY("Coastal Causeway"),
}

enum class WeatherType(val displayName: String) {
    DAY("Clear Day"),
    DUSK("Golden Dusk"),
    NIGHT("Night"),
    RAIN("Monsoon Rain"),
    FOG("Morning Fog"),
}

enum class CameraMode(val displayName: String) {
    CHASE("Chase"),
    LOW("Bumper"),
    HIGH("High"),
}

enum class ControlMode(val displayName: String) {
    WHEEL("Steering Wheel"),
    ARROWS("Arrow Buttons"),
}

enum class GraphicsQuality(val displayName: String) {
    HIGH("Ultra HD"),
    BALANCED("Balanced"),
    LOW("Low-End Saver"),
}

enum class TrafficType(
    val widthFactor: Float,
    val heightFactor: Float,
    val baseSpeedKmh: Float,
    val isSlowVehicle: Boolean,
) {
    PRIVATE_CAR(0.76f, 0.56f, 58f, false),
    MICROBUS(0.84f, 0.72f, 52f, false),
    BUS(0.96f, 1.05f, 44f, false),
    TRUCK(0.94f, 0.98f, 38f, true),
    CNG(0.58f, 0.54f, 36f, true),
    RICKSHAW(0.50f, 0.58f, 18f, true),
    MOTORCYCLE(0.32f, 0.44f, 64f, false),
    POLICE(0.78f, 0.58f, 68f, false),
}

data class CarSpec(
    val id: String,
    val name: String,
    val tier: CarTier,
    val bodyStyle: CarBodyStyle,
    val price: Int,
    val baseTopSpeedKmh: Float,
    val baseAcceleration: Float, // 0..1 normalized
    val baseBraking: Float,      // 0..1 normalized
    val fuelEfficiency: Float,   // 0..1 normalized (higher burns less fuel)
    val defaultPaintIndex: Int,
    val platePrefix: String,
    val subtitle: String,
)

data class PaintSpec(
    val index: Int,
    val name: String,
    val primaryColor: Color,
    val highlightColor: Color,
    val shadowColor: Color,
    val price: Int,
)

data class RoundSpec(
    val number: Int,
    val title: String,
    val environment: EnvironmentType,
    val weather: WeatherType,
    val distanceTargetMeters: Int,
    val timeLimitSeconds: Int,
    val missionDescription: String,
    val coinReward: Int,
    val trafficDensity: Float,    // 0.3..1.0
    val policeChance: Float,      // 0..1
    val redLightIntervalMeters: Int,
    val fuelStationIntervalMeters: Int,
    val recommendedSpeedKmh: Int,
    val bridgeStyle: BridgeStyle = BridgeStyle.NONE,
    val roadName: String = title,
    val landmarkName: String = environment.displayName,
    val roadAccentColor: Color = Color(0xFF00A878),
)

data class OwnedCarSnapshot(
    val carId: String,
    val paintIndex: Int,
    val wheelIndex: Int,
    val engineLevel: Int,
    val brakeLevel: Int,
    val nitroLevel: Int,
    val fuelPercent: Float,
    val damagePercent: Float,
)

sealed interface GameScreen {
    data object MainMenu : GameScreen
    data object Showroom : GameScreen
    data object Garage : GameScreen
    data object Missions : GameScreen
    data object CertificatesGallery : GameScreen
    data object Settings : GameScreen
    data class Gameplay(val roundNumber: Int, val sessionId: Int = 0) : GameScreen
    data class CertificateView(
        val roundNumber: Int,
        val fromGameplay: Boolean,
    ) : GameScreen
}
