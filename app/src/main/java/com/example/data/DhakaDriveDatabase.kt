package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        PlayerProfileEntity::class,
        OwnedCarEntity::class,
        RoundCertificateEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class DhakaDriveDatabase : RoomDatabase() {
    abstract fun dao(): DhakaDriveDao

    companion object {
        @Volatile
        private var INSTANCE: DhakaDriveDatabase? = null

        fun getInstance(context: Context): DhakaDriveDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    DhakaDriveDatabase::class.java,
                    "dhaka_drive.db",
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
