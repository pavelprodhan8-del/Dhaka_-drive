package com.example.game

import androidx.compose.ui.graphics.Color
import kotlin.math.roundToInt

object GameCatalog {

    val cars: List<CarSpec> = listOf(
        // Economy (Starter + 3,000+ coins)
        CarSpec(
            id = "dhaka_compact",
            name = "Dhaka Compact",
            tier = CarTier.ECONOMY,
            bodyStyle = CarBodyStyle.HATCHBACK,
            price = 0,
            baseTopSpeedKmh = 135f,
            baseAcceleration = 0.48f,
            baseBraking = 0.52f,
            fuelEfficiency = 0.90f,
            defaultPaintIndex = 0,
            platePrefix = "DHAKA METRO-GA 11",
            subtitle = "Nimble city hatchback built for tight Dhaka lanes",
        ),
        CarSpec(
            id = "nitol_swift",
            name = "Nitol Swift",
            tier = CarTier.ECONOMY,
            bodyStyle = CarBodyStyle.HATCHBACK,
            price = 3000,
            baseTopSpeedKmh = 148f,
            baseAcceleration = 0.56f,
            baseBraking = 0.58f,
            fuelEfficiency = 0.86f,
            defaultPaintIndex = 2,
            platePrefix = "DHAKA METRO-GA 15",
            subtitle = "Best-value commuter with crisp cornering",
        ),
        // Mid-Range
        CarSpec(
            id = "corolla_grande",
            name = "Corolla Grande BD",
            tier = CarTier.MID_RANGE,
            bodyStyle = CarBodyStyle.SEDAN,
            price = 7500,
            baseTopSpeedKmh = 165f,
            baseAcceleration = 0.62f,
            baseBraking = 0.64f,
            fuelEfficiency = 0.80f,
            defaultPaintIndex = 6,
            platePrefix = "DHAKA METRO-GA 22",
            subtitle = "Bangladesh's iconic highway family sedan",
        ),
        CarSpec(
            id = "allion_premier",
            name = "Allion Premier",
            tier = CarTier.MID_RANGE,
            bodyStyle = CarBodyStyle.SEDAN,
            price = 11000,
            baseTopSpeedKmh = 176f,
            baseAcceleration = 0.67f,
            baseBraking = 0.68f,
            fuelEfficiency = 0.78f,
            defaultPaintIndex = 1,
            platePrefix = "DHAKA METRO-GA 28",
            subtitle = "Refined executive sedan with smooth suspension",
        ),
        // SUV
        CarSpec(
            id = "padma_cruiser",
            name = "Padma Cruiser 4x4",
            tier = CarTier.SUV,
            bodyStyle = CarBodyStyle.SUV,
            price = 18000,
            baseTopSpeedKmh = 184f,
            baseAcceleration = 0.70f,
            baseBraking = 0.72f,
            fuelEfficiency = 0.62f,
            defaultPaintIndex = 3,
            platePrefix = "DHAKA METRO-GHA 13",
            subtitle = "Commanding stance built for rural and monsoon roads",
        ),
        CarSpec(
            id = "pajero_sport_bd",
            name = "Bengal Montero",
            tier = CarTier.SUV,
            bodyStyle = CarBodyStyle.SUV,
            price = 24000,
            baseTopSpeedKmh = 196f,
            baseAcceleration = 0.74f,
            baseBraking = 0.75f,
            fuelEfficiency = 0.58f,
            defaultPaintIndex = 4,
            platePrefix = "DHAKA METRO-GHA 19",
            subtitle = "High-torque highway cruiser with armored chassis",
        ),
        // Luxury Sedan
        CarSpec(
            id = "gulshan_royal",
            name = "Gulshan Royal S",
            tier = CarTier.LUXURY,
            bodyStyle = CarBodyStyle.LUXURY,
            price = 35000,
            baseTopSpeedKmh = 215f,
            baseAcceleration = 0.80f,
            baseBraking = 0.82f,
            fuelEfficiency = 0.55f,
            defaultPaintIndex = 5,
            platePrefix = "DHAKA METRO-CHA 11",
            subtitle = "Plush diplomatic saloon with twin exhaust poise",
        ),
        CarSpec(
            id = "crown_majesta",
            name = "Crown Majesta",
            tier = CarTier.LUXURY,
            bodyStyle = CarBodyStyle.LUXURY,
            price = 46000,
            baseTopSpeedKmh = 228f,
            baseAcceleration = 0.83f,
            baseBraking = 0.85f,
            fuelEfficiency = 0.52f,
            defaultPaintIndex = 11,
            platePrefix = "DHAKA METRO-CHA 18",
            subtitle = "Flagship comfort fused with effortless V8 pull",
        ),
        // Sports Car
        CarSpec(
            id = "hatirjheel_gt",
            name = "Hatirjheel GT",
            tier = CarTier.SPORTS,
            bodyStyle = CarBodyStyle.COUPE,
            price = 65000,
            baseTopSpeedKmh = 252f,
            baseAcceleration = 0.88f,
            baseBraking = 0.88f,
            fuelEfficiency = 0.44f,
            defaultPaintIndex = 2,
            platePrefix = "DHAKA METRO-KA 07",
            subtitle = "Low-slung widebody coupe built for night sprints",
        ),
        CarSpec(
            id = "sylhet_apex",
            name = "Sylhet Apex RS",
            tier = CarTier.SPORTS,
            bodyStyle = CarBodyStyle.COUPE,
            price = 85000,
            baseTopSpeedKmh = 270f,
            baseAcceleration = 0.92f,
            baseBraking = 0.91f,
            fuelEfficiency = 0.40f,
            defaultPaintIndex = 9,
            platePrefix = "SYLHET METRO-KA 09",
            subtitle = "Track-tuned aero wing and carbon rear diffuser",
        ),
        // Supercars
        CarSpec(
            id = "bengal_viper",
            name = "Bengal Viper V12",
            tier = CarTier.SUPERCAR,
            bodyStyle = CarBodyStyle.SUPERCAR,
            price = 120000,
            baseTopSpeedKmh = 298f,
            baseAcceleration = 0.96f,
            baseBraking = 0.95f,
            fuelEfficiency = 0.34f,
            defaultPaintIndex = 4,
            platePrefix = "DHAKA METRO-GA 99",
            subtitle = "Mid-engine V12 beast with razor-sharp aero",
        ),
        CarSpec(
            id = "meghna_hyperion",
            name = "Meghna Hyperion",
            tier = CarTier.SUPERCAR,
            bodyStyle = CarBodyStyle.SUPERCAR,
            price = 180000,
            baseTopSpeedKmh = 328f,
            baseAcceleration = 1.00f,
            baseBraking = 0.99f,
            fuelEfficiency = 0.30f,
            defaultPaintIndex = 11,
            platePrefix = "BANGLA HYPER-01",
            subtitle = "Ultimate hypercar conquering all 50 rounds",
        ),
    )

    val paints: List<PaintSpec> = listOf(
        PaintSpec(0, "Pearl White", Color(0xFFF1F5F3), Color(0xFFFFFFFF), Color(0xFFB7C2BC), 0),
        PaintSpec(1, "Dhaka Emerald", Color(0xFF007A57), Color(0xFF2CC795), Color(0xFF004531), 250),
        PaintSpec(2, "Signal Crimson", Color(0xFFD92638), Color(0xFFFF6878), Color(0xFF82101B), 250),
        PaintSpec(3, "Midnight Onyx", Color(0xFF22282B), Color(0xFF536067), Color(0xFF0E1113), 300),
        PaintSpec(4, "Sunset Amber", Color(0xFFF58216), Color(0xFFFFBF69), Color(0xFF9E4B00), 350),
        PaintSpec(5, "Royal Sapphire", Color(0xFF1A56C4), Color(0xFF66A0FF), Color(0xFF0D2E6B), 350),
        PaintSpec(6, "Titanium Silver", Color(0xFF9DAAB2), Color(0xFFDCE5EB), Color(0xFF5E6B73), 300),
        PaintSpec(7, "Padma Teal", Color(0xFF008B8B), Color(0xFF4FD8D8), Color(0xFF004F4F), 400),
        PaintSpec(8, "Copper Bronze", Color(0xFFA85D2F), Color(0xFFE09768), Color(0xFF5E3114), 450),
        PaintSpec(9, "Volt Lime", Color(0xFF64B800), Color(0xFFB0FA43), Color(0xFF396B00), 500),
        PaintSpec(10, "Ruby Rose", Color(0xFFC2326B), Color(0xFFFF7AA9), Color(0xFF70143A), 500),
        PaintSpec(11, "Imperial Gold", Color(0xFFD6A000), Color(0xFFFFE066), Color(0xFF7D5A00), 750),
    )

    val wheels: List<WheelStyle> = WheelStyle.entries

    val maxUpgradeLevel = 5

    fun engineUpgradeCost(currentLevel: Int): Int = when (currentLevel) {
        1 -> 500
        2 -> 1100
        3 -> 2200
        4 -> 4000
        else -> 0
    }

    fun brakeUpgradeCost(currentLevel: Int): Int = when (currentLevel) {
        1 -> 400
        2 -> 900
        3 -> 1800
        4 -> 3200
        else -> 0
    }

    fun nitroUpgradeCost(currentLevel: Int): Int = when (currentLevel) {
        1 -> 600
        2 -> 1300
        3 -> 2600
        4 -> 4800
        else -> 0
    }

    fun carById(id: String): CarSpec = cars.find { it.id == id } ?: cars.first()

    fun paintByIndex(index: Int): PaintSpec = paints.getOrElse(index) { paints.first() }

    fun wheelByIndex(index: Int): WheelStyle = wheels.getOrElse(index) { WheelStyle.STEEL_STD }

    fun effectiveTopSpeedKmh(car: CarSpec, engineLevel: Int): Float =
        car.baseTopSpeedKmh + (engineLevel - 1) * 14f

    fun effectiveAcceleration(car: CarSpec, engineLevel: Int): Float =
        (car.baseAcceleration + (engineLevel - 1) * 0.06f).coerceAtMost(1.25f)

    fun effectiveBraking(car: CarSpec, brakeLevel: Int): Float =
        (car.baseBraking + (brakeLevel - 1) * 0.07f).coerceAtMost(1.3f)

    fun refuelCost(currentFuelPercent: Float): Int {
        val missing = (100f - currentFuelPercent).coerceIn(0f, 100f)
        return (missing * 2.2f).roundToInt().coerceAtLeast(if (missing > 1f) 15 else 0)
    }

    fun repairCost(currentDamagePercent: Float): Int {
        val dmg = currentDamagePercent.coerceIn(0f, 100f)
        return (dmg * 3.5f).roundToInt().coerceAtLeast(if (dmg > 1f) 20 else 0)
    }

    val rounds: List<RoundSpec> = buildRounds()

    fun roundByNumber(number: Int): RoundSpec =
        rounds.find { it.number == number } ?: rounds.first()

    private fun buildRounds(): List<RoundSpec> {
        val areaNames = listOf(
            "Gulshan Morning Cruise",
            "Motijheel Office Rush",
            "Dhaka–Mawa Expressway",
            "Bikrampur Village Road",
            "Hatirjheel Night Loop",
            "Banani Flyover Dash",
            "Kuril Highway Sprint",
            "Savars Monsoon Drive",
            "Farmgate Signal Run",
            "Padma Bridge Crossing",
            "Uttara Sector Cruise",
            "Mirpur Bus Corridor",
            "Dhanmondi Lake Mist",
            "Narayanganj Freight Way",
            "Gazipur Night Express",
            "Mohakhali Overpass",
            "Badda Traffic Test",
            "Keraniganj Rural Bend",
            "Tangail Highway Run",
            "Cox's Bazar Marine Drive",
            "Shahbagh Signal Gauntlet",
            "Rampura Bridge Dash",
            "Airport Road Rain Run",
            "Manikganj Village Fog",
            "Sreemangal Night Hills",
            "Bashundhara Gate Rush",
            "Chattogram Port Road",
            "Sylhet Tea Trail",
            "Mymensingh Mist Run",
            "Padma Night Crossing",
            "Khilkhet Jam Escape",
            "Jatrabari Flyover",
            "Bogura Express Night",
            "Cumilla Monsoon Lane",
            "Inani Beach Sunrise",
            "Agargaon Metro Run",
            "Gabtoli Truck Highway",
            "Rajshahi Rural Sprint",
            "Rangpur Fog Corridor",
            "Teknaf Coastal Run",
            "Tejgaon Industrial Dash",
            "Barishal Ferry Approach",
            "Khulna Storm Drive",
            "Jessore Night Convoy",
            "Padma Storm Crossing",
            "Paltan Rush Hour",
            "Dhaka Grand Ring Road",
            "Bangladesh Express Cup",
            "Midnight Police Gauntlet",
            "Grand Dhaka Championship",
        )

        val roadEntries = listOf(
            Triple("Gulshan Avenue N8", "Gulshan Lake Bridge", BridgeStyle.CABLE_STAYED),
            Triple("Motijheel C/A Road", "Mayor Hanif Flyover", BridgeStyle.FLYOVER_CURVE),
            Triple("Dhaka–Mawa Expressway", "Dhaleshwari Toll Bridge", BridgeStyle.JAMUNA_ARCH),
            Triple("Bikrampur Village Way", "Muktarpur River Span", BridgeStyle.STEEL_GIRDERS),
            Triple("Hatirjheel Link Road", "Hatirjheel Viaduct", BridgeStyle.CABLE_STAYED),
            Triple("Banani–Airport Highway", "Banani Overpass", BridgeStyle.FLYOVER_CURVE),
            Triple("Kuril–Purbachal 300ft", "Kuril Flyover Loop", BridgeStyle.FLYOVER_CURVE),
            Triple("Savar–Nabinagar Rd", "Aminbazar Bridge", BridgeStyle.JAMUNA_ARCH),
            Triple("Farmgate Kazi Nazrul", "Bijoy Sarani Flyover", BridgeStyle.FLYOVER_CURVE),
            Triple("Padma Approach N8", "Padma Multipurpose Bridge", BridgeStyle.PADMA_TRUSS),
            Triple("Uttara Sector 11 Way", "Tongi River Bridge", BridgeStyle.STEEL_GIRDERS),
            Triple("Mirpur–Agargaon Link", "Mirpur Metro Viaduct", BridgeStyle.FLYOVER_CURVE),
            Triple("Dhanmondi Satmasjid Rd", "Dhanmondi Lake Arch", BridgeStyle.JAMUNA_ARCH),
            Triple("Narayanganj N1 Freight", "Kanchpur Second Bridge", BridgeStyle.PADMA_TRUSS),
            Triple("Gazipur Joydebpur Rd", "Chandra Flyover", BridgeStyle.FLYOVER_CURVE),
            Triple("Mohakhali Bus Corridor", "Mohakhali Flyover", BridgeStyle.FLYOVER_CURVE),
            Triple("Badda–Rampura Way", "U-Loop Overpass", BridgeStyle.CABLE_STAYED),
            Triple("Keraniganj Rural Rd", "Buriganga 2nd Bridge", BridgeStyle.STEEL_GIRDERS),
            Triple("Tangail N4 Highway", "Bangabandhu Jamuna Bridge", BridgeStyle.PADMA_TRUSS),
            Triple("Marine Drive Cox's", "Rejukhal Coastal Bridge", BridgeStyle.COASTAL_CAUSEWAY),
            Triple("Shahbagh Heritage Ave", "Moghbazar–Mouchak Flyover", BridgeStyle.FLYOVER_CURVE),
            Triple("Rampura Canal Road", "Aftabnagar Bridge", BridgeStyle.CABLE_STAYED),
            Triple("Airport Elevated Exp.", "Dhaka Elevated Expressway", BridgeStyle.FLYOVER_CURVE),
            Triple("Manikganj River Rd", "Aricha Ghat Approach", BridgeStyle.JAMUNA_ARCH),
            Triple("Sreemangal Tea Rd", "Lawachara Valley Span", BridgeStyle.STEEL_GIRDERS),
            Triple("Bashundhara R/A Gate", "Purbachal Kanchan Bridge", BridgeStyle.CABLE_STAYED),
            Triple("Chattogram Port Access", "Shah Amanat Bridge", BridgeStyle.CABLE_STAYED),
            Triple("Sylhet–Tamabil Hwy", "Keane Heritage Bridge", BridgeStyle.STEEL_GIRDERS),
            Triple("Mymensingh N3 Route", "Shambhuganj Bridge", BridgeStyle.JAMUNA_ARCH),
            Triple("Padma Night Deck", "Padma Bridge Lower Span", BridgeStyle.PADMA_TRUSS),
            Triple("Khilkhet Rail Crossing", "Khilkhet Overpass", BridgeStyle.FLYOVER_CURVE),
            Triple("Jatrabari–Demra Rd", "Sultana Kamal Bridge", BridgeStyle.JAMUNA_ARCH),
            Triple("Bogura N5 Express", "Sherpur Karatoya Bridge", BridgeStyle.STEEL_GIRDERS),
            Triple("Cumilla–Daudkandi Hwy", "Meghna–Gumti Bridge", BridgeStyle.PADMA_TRUSS),
            Triple("Inani Beach Highway", "Teknaf Sea Causeway", BridgeStyle.COASTAL_CAUSEWAY),
            Triple("Agargaon Ring Rd", "Sher-e-Bangla Tunnel", BridgeStyle.TUNNEL_PORTAL),
            Triple("Gabtoli–Paturia Hwy", "Turag Steel Girder", BridgeStyle.STEEL_GIRDERS),
            Triple("Rajshahi Padma Rd", "Lalon Shah Bridge", BridgeStyle.PADMA_TRUSS),
            Triple("Rangpur Teesta Hwy", "Teesta Road Bridge", BridgeStyle.JAMUNA_ARCH),
            Triple("Karnaphuli Shore Way", "Karnaphuli Tunnel", BridgeStyle.TUNNEL_PORTAL),
            Triple("Tejgaon Link Express", "Tejgaon Overpass", BridgeStyle.FLYOVER_CURVE),
            Triple("Barishal–Kuakata Hwy", "Payra Cable Bridge", BridgeStyle.CABLE_STAYED),
            Triple("Khulna Rupsha Bypass", "Khan Jahan Ali Bridge", BridgeStyle.JAMUNA_ARCH),
            Triple("Jessore–Benapole Rd", "Bhairab Steel Bridge", BridgeStyle.STEEL_GIRDERS),
            Triple("Padma Monsoon Deck", "Mawa Storm Span", BridgeStyle.PADMA_TRUSS),
            Triple("Paltan–Press Club Rd", "Gulistan Express Deck", BridgeStyle.FLYOVER_CURVE),
            Triple("Outer Dhaka Ring", "3rd Shitalakshya Bridge", BridgeStyle.CABLE_STAYED),
            Triple("Ashuganj–B.Baria Hwy", "Syed Nazrul Islam Bridge", BridgeStyle.PADMA_TRUSS),
            Triple("Patenga Marine Tunnel", "Bay Express Tunnel", BridgeStyle.TUNNEL_PORTAL),
            Triple("Grand Bengal Circuit", "Hardinge Centennial Span", BridgeStyle.STEEL_GIRDERS),
        )

        val curbAccents = listOf(
            Color(0xFF00A878),
            Color(0xFFF5B700),
            Color(0xFF29B6F6),
            Color(0xFFE53935),
            Color(0xFFFF7043),
            Color(0xFF66BB6A),
            Color(0xFFAB47BC),
            Color(0xFFFFCA28),
        )

        return (1..50).map { round ->
            val (roadName, landmarkName, bridgeStyle) = roadEntries[round - 1]
            val env = when (round) {
                1 -> EnvironmentType.DHAKA_CITY
                2 -> EnvironmentType.DHAKA_CITY
                3 -> EnvironmentType.HIGHWAY
                4 -> EnvironmentType.VILLAGE_ROAD
                5 -> EnvironmentType.DHAKA_CITY
                else -> when (bridgeStyle) {
                    BridgeStyle.PADMA_TRUSS, BridgeStyle.STEEL_GIRDERS, BridgeStyle.JAMUNA_ARCH -> EnvironmentType.BRIDGE
                    BridgeStyle.COASTAL_CAUSEWAY, BridgeStyle.TUNNEL_PORTAL -> EnvironmentType.COASTAL
                    BridgeStyle.CABLE_STAYED -> if (round % 2 == 0) EnvironmentType.BRIDGE else EnvironmentType.DHAKA_CITY
                    BridgeStyle.FLYOVER_CURVE -> if (round % 3 == 0) EnvironmentType.HIGHWAY else EnvironmentType.DHAKA_CITY
                    BridgeStyle.NONE -> EnvironmentType.VILLAGE_ROAD
                }
            }
            val weather = when (round) {
                1 -> WeatherType.DAY
                2 -> WeatherType.DAY
                3 -> WeatherType.DAY
                4 -> WeatherType.DAY
                5 -> WeatherType.NIGHT
                else -> when (round % 5) {
                    1 -> WeatherType.DAY
                    2 -> WeatherType.DUSK
                    3 -> WeatherType.RAIN
                    4 -> WeatherType.FOG
                    else -> WeatherType.NIGHT
                }
            }
            val progress = (round - 1) / 49f
            val distance = 1100 + (round - 1) * 125
            val timeLimit = 70 + (distance / 32) - (progress * 18).roundToInt()
            val density = (0.34f + progress * 0.62f).coerceIn(0.32f, 0.96f)
            val policeChance = when {
                round == 1 -> 0.15f
                round <= 4 -> 0.30f
                else -> (0.35f + progress * 0.55f).coerceIn(0.3f, 0.92f)
            }
            val reward = 450 + round * 95 + (if (round % 5 == 0) 400 else 0)
            val redLightInterval = (780 - (progress * 260).roundToInt()).coerceAtLeast(480)
            val fuelInterval = (980 + (progress * 320).roundToInt()).coerceAtMost(1350)
            val recSpeed = (65 + progress * 75).roundToInt()
            val accent = curbAccents[(round - 1) % curbAccents.size]

            val mission = when (round) {
                1 -> "Smooth easy city drive across $landmarkName to ${distance}m."
                2 -> "Navigate busy Dhaka buses, CNGs & rickshaws on $landmarkName to ${distance}m."
                3 -> "Cruise $roadName over $landmarkName to reach ${distance}m in time."
                4 -> "Dodge slow rural rickshaws toward $landmarkName to ${distance}m."
                5 -> "Master night driving across $landmarkName to ${distance}m."
                else -> "$roadName • $landmarkName (${weather.displayName}). Reach ${distance}m cleanly."
            }

            RoundSpec(
                number = round,
                title = areaNames[round - 1],
                environment = env,
                weather = weather,
                distanceTargetMeters = distance,
                timeLimitSeconds = timeLimit.coerceAtLeast(50),
                missionDescription = mission,
                coinReward = reward,
                trafficDensity = density,
                policeChance = policeChance,
                redLightIntervalMeters = redLightInterval,
                fuelStationIntervalMeters = fuelInterval,
                recommendedSpeedKmh = recSpeed,
                bridgeStyle = bridgeStyle,
                roadName = roadName,
                landmarkName = landmarkName,
                roadAccentColor = accent,
            )
        }
    }
}
