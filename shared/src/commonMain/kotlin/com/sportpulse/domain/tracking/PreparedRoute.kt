package com.sportpulse.domain.tracking

import com.sportpulse.domain.geo.Geo
import com.sportpulse.domain.geo.PolylineCodec
import com.sportpulse.domain.model.Checkpoint
import com.sportpulse.domain.model.GeoPoint

/**
 * Ruta lista para calcular avance (sección 6.1): vértices + distancia acumulada desde el inicio.
 * Se construye una sola vez al descargar el paquete del torneo.
 */
class PreparedRoute(
    val points: List<GeoPoint>,
    val checkpoints: List<Checkpoint> = emptyList(),
) {
    init {
        require(points.size >= 2) { "Una ruta necesita al menos 2 puntos" }
    }

    /** cumulativeM[i] = metros desde points[0] hasta points[i]. */
    val cumulativeM: DoubleArray = DoubleArray(points.size).also { acc ->
        for (i in 1 until points.size) acc[i] = acc[i - 1] + Geo.haversineM(points[i - 1], points[i])
    }

    val totalM: Double get() = cumulativeM[cumulativeM.size - 1]

    val segmentCount: Int get() = points.size - 1

    /** Siguiente punto de control todavía no alcanzado, o null si ya pasó todos. */
    fun nextCheckpoint(progressM: Double): Checkpoint? =
        checkpoints.filter { it.atM > progressM }.minByOrNull { it.atM }

    companion object {
        fun fromPolyline(encoded: String, checkpoints: List<Checkpoint> = emptyList()) =
            PreparedRoute(PolylineCodec.decode(encoded), checkpoints)
    }
}
