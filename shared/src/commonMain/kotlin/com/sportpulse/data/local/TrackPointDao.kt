package com.sportpulse.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface TrackPointDao {

    @Insert
    suspend fun insertAll(points: List<TrackPointEntity>)

    /** Lote pendiente de subir, en orden cronológico (sección 6.4). */
    @Query("SELECT * FROM track_point WHERE synced = 0 ORDER BY timestampMs LIMIT :limit")
    suspend fun pendingSync(limit: Int): List<TrackPointEntity>

    @Query("UPDATE track_point SET synced = 1 WHERE id IN (:ids)")
    suspend fun markSynced(ids: List<Long>)

    @Query("SELECT COUNT(*) FROM track_point WHERE synced = 0")
    suspend fun countPending(): Int

    @Query("DELETE FROM track_point WHERE tournamentId = :tournamentId")
    suspend fun deleteTournament(tournamentId: String)
}
