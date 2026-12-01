package com.sportpulse.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Cada lectura GPS guardada en el teléfono (tabla track_point, sección 5).
 * Es la fuente de verdad sin señal: se sube a Firebase por lotes y se marca synced = true.
 */
@Entity(
    tableName = "track_point",
    indices = [Index(value = ["synced", "timestampMs"])],
)
data class TrackPointEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tournamentId: String,
    val lat: Double,
    val lng: Double,
    val timestampMs: Long,
    val accuracyM: Float,
    val synced: Boolean = false,
)
