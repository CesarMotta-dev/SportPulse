package com.sportpulse.data.local

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.sqlite.driver.bundled.BundledSQLiteDriver

@Database(entities = [TrackPointEntity::class], version = 1)
@ConstructedBy(SportPulseDatabaseConstructor::class)
abstract class SportPulseDatabase : RoomDatabase() {
    abstract fun trackPointDao(): TrackPointDao
}

// Room genera las implementaciones `actual` para cada plataforma.
@Suppress("KotlinNoActualForExpect")
expect object SportPulseDatabaseConstructor : RoomDatabaseConstructor<SportPulseDatabase> {
    override fun initialize(): SportPulseDatabase
}

/** Builder específico de cada plataforma (ruta del archivo de la base). */
expect fun databaseBuilder(): RoomDatabase.Builder<SportPulseDatabase>

/** Misma versión de SQLite en Android e iOS gracias al driver empaquetado. */
fun buildDatabase(builder: RoomDatabase.Builder<SportPulseDatabase> = databaseBuilder()): SportPulseDatabase =
    builder.setDriver(BundledSQLiteDriver()).build()
