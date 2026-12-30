package com.example

import com.example.game.CarTier
import com.example.game.EnvironmentType
import com.example.game.GameCatalog
import com.example.game.GameEngine
import com.example.game.OwnedCarSnapshot
import com.example.game.RoundEndReason
import com.example.game.WeatherType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GameEngineUnitTest {

    @Test
    fun catalogHasAllRequiredContent() {
        assertEquals(50, GameCatalog.rounds.size)
        assertTrue(GameCatalog.cars.size >= 12)
        assertTrue(GameCatalog.paints.size >= 12)
        assertTrue(GameCatalog.wheels.size >= 6)
        assertTrue(GameCatalog.cars.any { it.tier == CarTier.ECONOMY && it.price == 3000 })
        assertEquals(EnvironmentType.DHAKA_CITY, GameCatalog.roundByNumber(1).environment)
        assertEquals(EnvironmentType.HIGHWAY, GameCatalog.roundByNumber(3).environment)
        assertEquals(EnvironmentType.VILLAGE_ROAD, GameCatalog.roundByNumber(4).environment)
        assertEquals(WeatherType.NIGHT, GameCatalog.roundByNumber(5).weather)
        assertTrue(GameCatalog.rounds.size >= 30)
        assertEquals(50, GameCatalog.rounds.map { it.roadName }.toSet().size)
        assertEquals(50, GameCatalog.rounds.map { it.landmarkName }.toSet().size)
    }

    @Test
    fun engineAcceleratesConsumesFuelAndCompletesRound() {
        val round = GameCatalog.roundByNumber(1)
        val car = GameCatalog.carById("dhaka_compact")
        val owned = OwnedCarSnapshot(
            carId = car.id,
            paintIndex = 0,
            wheelIndex = 0,
            engineLevel = 5,
            brakeLevel = 3,
            nitroLevel = 5,
            fuelPercent = 100f,
            damagePercent = 0f,
        )
        val engine = GameEngine(round, car, owned)
        engine.traffic.clear() // isolate kinematics & completion check
        engine.gasPressed = true
        engine.nitroPressed = true

        val initialFuel = engine.fuelPercent
        for (i in 0 until 2400) {
            engine.traffic.clear()
            engine.update(0.03f)
            if (engine.endReason != null) break
        }
        assertTrue("Fuel should decrease while driving", engine.fuelPercent < initialFuel)
        assertEquals("Expected completion but got ${engine.endReason} at ${engine.distanceMeters}m fuel=${engine.fuelPercent}", RoundEndReason.COMPLETED, engine.endReason)
    }

    @Test
    fun wrongSideDrivingTriggersPoliceChase() {
        val round = GameCatalog.roundByNumber(2)
        val car = GameCatalog.carById("nitol_swift")
        val owned = OwnedCarSnapshot(car.id, 0, 0, 1, 1, 1, 100f, 0f)
        val engine = GameEngine(round, car, owned)
        engine.traffic.clear()
        engine.playerX = -0.55f
        engine.speedKmh = 60f
        engine.gasPressed = true

        for (i in 0 until 60) {
            engine.update(0.04f)
        }
        assertTrue("Expected wrong side detection", engine.isWrongSide)
        assertTrue("Expected police chase after wrong-side driving", engine.isPoliceChase)
        assertTrue("Expected violation count incremented", engine.violationsCount >= 1)
    }
}
