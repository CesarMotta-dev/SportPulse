package com.sportpulse.data.local

/**
 * Spike ADR-005 (Fase 0): comprobar Room KMP desde código común:
 * insertar lecturas, leerlas pendientes en orden cronológico y marcarlas sincronizadas.
 * Se borra cuando el ADR quede aceptado.
 */
class RoomSpike {

    suspend fun run(): String {
        val db = buildDatabase()
        try {
            val dao = db.trackPointDao()
            val tid = "spike"
            dao.deleteTournament(tid)

            // Insertadas desordenadas a propósito.
            dao.insertAll(
                listOf(
                    TrackPointEntity(tournamentId = tid, lat = 4.6, lng = -74.08, timestampMs = 3_000, accuracyM = 5f),
                    TrackPointEntity(tournamentId = tid, lat = 4.6, lng = -74.08, timestampMs = 1_000, accuracyM = 5f),
                    TrackPointEntity(tournamentId = tid, lat = 4.6, lng = -74.08, timestampMs = 2_000, accuracyM = 5f),
                ),
            )

            val pending = dao.pendingSync(limit = 10)
            val order = pending.map { it.timestampMs }
            if (order != listOf(1_000L, 2_000L, 3_000L)) return "FALLO: orden leído $order"

            dao.markSynced(pending.take(2).map { it.id })
            val left = dao.countPending()
            dao.deleteTournament(tid)

            return if (left == 1) "OK: 3 puntos guardados, orden $order, 2 sincronizados, 1 pendiente"
            else "FALLO: quedaron $left pendientes (se esperaba 1)"
        } finally {
            db.close()
        }
    }
}
