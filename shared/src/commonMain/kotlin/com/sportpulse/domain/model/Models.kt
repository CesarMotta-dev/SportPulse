package com.sportpulse.domain.model

/** Punto geográfico en grados decimales (WGS84). */
data class GeoPoint(val lat: Double, val lng: Double)

/** Lectura del GPS tal como llega del sistema operativo. */
data class GpsFix(
    val lat: Double,
    val lng: Double,
    val timestampMs: Long,
    val accuracyM: Float,
    val speedMps: Float? = null,
)

data class Checkpoint(val id: String, val name: String, val atM: Double)

/** Velocidad máxima plausible por deporte: limita cuánto puede avanzar alguien entre dos lecturas. */
enum class Sport(val maxSpeedMps: Double) {
    RUNNING(8.0),
    TRAIL(6.0),
    CYCLING(25.0),
}

/** Avance de un participante calculado en su propio teléfono (sección 6.2 del documento). */
data class ProgressState(
    val progressM: Double,
    val remainingM: Double,
    val offRoute: Boolean,
    val finished: Boolean,
    val lastFixTimestampMs: Long,
    val distanceToRouteM: Double,
)

/** Lo que cada participante publica en live/{tid}/{uid}. */
data class LiveEntry(
    val participantId: String,
    val displayName: String,
    val progressM: Double,
    val remainingM: Double,
    val lastUpdateMs: Long,
    val finishedAtMs: Long? = null,
)

data class RankedEntry(
    val position: Int,
    val entry: LiveEntry,
    /** Sin actualización reciente: se muestra con su último avance conocido. */
    val stale: Boolean,
)
