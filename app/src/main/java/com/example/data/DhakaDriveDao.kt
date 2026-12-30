package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DhakaDriveDao {

    @Query("SELECT * FROM player_profile WHERE id = 1")
    fun observeProfile(): Flow<PlayerProfileEntity?>

    @Query("SELECT * FROM player_profile WHERE id = 1")
    suspend fun getProfileOnce(): PlayerProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: PlayerProfileEntity)

    @Query("SELECT * FROM owned_cars")
    fun observeOwnedCars(): Flow<List<OwnedCarEntity>>

    @Query("SELECT * FROM owned_cars WHERE carId = :carId")
    suspend fun getOwnedCarOnce(carId: String): OwnedCarEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOwnedCar(car: OwnedCarEntity)

    @Query("SELECT * FROM round_certificates ORDER BY roundNumber ASC")
    fun observeCertificates(): Flow<List<RoundCertificateEntity>>

    @Query("SELECT * FROM round_certificates WHERE roundNumber = :roundNumber")
    suspend fun getCertificateOnce(roundNumber: Int): RoundCertificateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCertificate(cert: RoundCertificateEntity)

    @Query("DELETE FROM owned_cars")
    suspend fun clearOwnedCars()

    @Query("DELETE FROM round_certificates")
    suspend fun clearCertificates()

    @Query("DELETE FROM player_profile")
    suspend fun clearProfile()
}
