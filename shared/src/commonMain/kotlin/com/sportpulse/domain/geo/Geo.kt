package com.sportpulse.domain.geo

import com.sportpulse.domain.model.GeoPoint
import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

object Geo {
    const val EARTH_RADIUS_M = 6_371_000.0

    private fun Double.toRad() = this * PI / 180.0

    /** Distancia de círculo máximo (Haversine) en metros. */
    fun haversineM(a: GeoPoint, b: GeoPoint): Double {
        val dLat = (b.lat - a.lat).toRad()
        val dLng = (b.lng - a.lng).toRad()
        val h = sin(dLat / 2) * sin(dLat / 2) +
            cos(a.lat.toRad()) * cos(b.lat.toRad()) * sin(dLng / 2) * sin(dLng / 2)
        return 2 * EARTH_RADIUS_M * asin(sqrt(h.coerceIn(0.0, 1.0)))
    }

    /**
     * Proyecta [p] sobre el segmento [a]-[b] usando un plano local (equirectangular) centrado en [a].
     * Suficientemente preciso para segmentos de ruta de pocos cientos de metros.
     *
     * @return fracción t en [0, 1] a lo largo del segmento y distancia perpendicular en metros.
     */
    fun projectOnSegment(p: GeoPoint, a: GeoPoint, b: GeoPoint): SegmentProjection {
        val cosLat = cos(a.lat.toRad())
        fun x(pt: GeoPoint) = (pt.lng - a.lng).toRad() * cosLat * EARTH_RADIUS_M
        fun y(pt: GeoPoint) = (pt.lat - a.lat).toRad() * EARTH_RADIUS_M

        val bx = x(b); val by = y(b)
        val px = x(p); val py = y(p)
        val len2 = bx * bx + by * by
        val t = if (len2 == 0.0) 0.0 else ((px * bx + py * by) / len2).coerceIn(0.0, 1.0)
        val dx = px - t * bx
        val dy = py - t * by
        return SegmentProjection(t, sqrt(dx * dx + dy * dy))
    }
}

data class SegmentProjection(val t: Double, val distanceM: Double)
