package com.sportpulse.domain.tracking

import com.sportpulse.domain.geo.Geo
import com.sportpulse.domain.model.GeoPoint
import com.sportpulse.domain.model.GpsFix
import com.sportpulse.domain.model.ProgressState
import com.sportpulse.domain.model.Sport

/** Umbrales del algoritmo 6.2. Valores iniciales; se ajustarán con pruebas de campo. */
data class ProgressConfig(
    /** Lecturas con precisión peor que esto se descartan. */
    val maxAccuracyM: Float = 30f,
    /** Más lejos que esto de la ruta = "fuera de ruta" y el avance no se mueve. */
    val offRouteM: Double = 50.0,
    /** Cuánto hacia atrás se busca desde el último avance. */
    val searchBehindM: Double = 50.0,
    /** Margen extra hacia adelante, además de velocidad máxima × tiempo transcurrido. */
    val searchAheadMarginM: Double = 100.0,
    /** Ventana de búsqueda para la primera lectura (cerca de la salida). */
    val initialWindowM: Double = 500.0,
    /** A esta distancia del final se considera terminado. */
    val finishToleranceM: Double = 15.0,
)

sealed interface ProgressResult {
    val state: ProgressState?

    /** Lectura aplicada: nuevo estado (puede venir marcado fuera de ruta). */
    data class Updated(override val state: ProgressState) : ProgressResult

    /** Lectura descartada por baja precisión: el estado anterior no cambia. */
    data class Rejected(override val state: ProgressState?, val reason: String) : ProgressResult
}

/**
 * Calcula el avance sobre la ruta a partir de lecturas GPS (sección 6.2).
 * Clase pura y sin estado propio: el estado anterior entra como parámetro,
 * así que es determinista y se prueba igual en Android e iOS.
 */
class ProgressCalculator(
    private val route: PreparedRoute,
    private val sport: Sport,
    private val config: ProgressConfig = ProgressConfig(),
) {

    fun update(previous: ProgressState?, fix: GpsFix): ProgressResult {
        if (fix.accuracyM > config.maxAccuracyM) {
            return ProgressResult.Rejected(previous, "Precisión ${fix.accuracyM} m > ${config.maxAccuracyM} m")
        }
        if (previous?.finished == true) return ProgressResult.Updated(previous)

        val prevProgress = previous?.progressM ?: 0.0
        val (windowStart, windowEnd) = if (previous == null) {
            0.0 to config.initialWindowM
        } else {
            val dtS = ((fix.timestampMs - previous.lastFixTimestampMs) / 1000.0).coerceAtLeast(0.0)
            (prevProgress - config.searchBehindM) to
                (prevProgress + sport.maxSpeedMps * dtS + config.searchAheadMarginM)
        }

        val match = bestMatch(GeoPoint(fix.lat, fix.lng), windowStart, windowEnd)

        val offRoute = match.distanceM > config.offRouteM
        // El avance nunca retrocede: el ruido del GPS no puede "devolver" a nadie en el ranking.
        val newProgress = if (offRoute) prevProgress else maxOf(prevProgress, match.progressM)
        val finished = newProgress >= route.totalM - config.finishToleranceM

        return ProgressResult.Updated(
            ProgressState(
                progressM = if (finished) route.totalM else newProgress,
                remainingM = if (finished) 0.0 else route.totalM - newProgress,
                offRoute = offRoute,
                finished = finished,
                lastFixTimestampMs = fix.timestampMs,
                distanceToRouteM = match.distanceM,
            ),
        )
    }

    private data class Match(val progressM: Double, val distanceM: Double)

    /** Proyección más cercana entre los segmentos que se solapan con [windowStart, windowEnd]. */
    private fun bestMatch(p: GeoPoint, windowStart: Double, windowEnd: Double): Match {
        val cum = route.cumulativeM
        var best = Match(progressM = windowStart.coerceIn(0.0, route.totalM), distanceM = Double.MAX_VALUE)
        for (i in 0 until route.segmentCount) {
            val segStart = cum[i]
            val segEnd = cum[i + 1]
            if (segEnd < windowStart || segStart > windowEnd) continue

            val proj = Geo.projectOnSegment(p, route.points[i], route.points[i + 1])
            val rawAlong = segStart + proj.t * (segEnd - segStart)
            // Limitar el punto proyectado a la parte del segmento que cae dentro de la ventana.
            val along = rawAlong.coerceIn(maxOf(segStart, windowStart), minOf(segEnd, windowEnd))
            val distance = if (along == rawAlong) proj.distanceM else Geo.haversineM(p, pointAt(i, along))
            if (distance < best.distanceM) best = Match(along, distance)
        }
        return best
    }

    /** Punto de la ruta a [alongM] metros del inicio, dentro del segmento [segment]. */
    private fun pointAt(segment: Int, alongM: Double): GeoPoint {
        val a = route.points[segment]
        val b = route.points[segment + 1]
        val len = route.cumulativeM[segment + 1] - route.cumulativeM[segment]
        val t = if (len == 0.0) 0.0 else (alongM - route.cumulativeM[segment]) / len
        return GeoPoint(a.lat + (b.lat - a.lat) * t, a.lng + (b.lng - a.lng) * t)
    }
}
