package com.sportpulse.domain

import com.sportpulse.domain.geo.Geo
import com.sportpulse.domain.geo.PolylineCodec
import com.sportpulse.domain.model.GeoPoint
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GeoTest {

    @Test
    fun unGradoDeLongitudEnElEcuadorMide111195Metros() {
        assertEquals(111_194.93, Geo.haversineM(GeoPoint(0.0, 0.0), GeoPoint(0.0, 1.0)), 0.01)
    }

    @Test
    fun decodificaElEjemploOficialDeGoogle() {
        val points = PolylineCodec.decode("_p~iF~ps|U_ulLnnqC_mqNvxq`@")
        assertEquals(
            listOf(GeoPoint(38.5, -120.2), GeoPoint(40.7, -120.95), GeoPoint(43.252, -126.453)),
            points,
        )
    }

    @Test
    fun codificarYDecodificarConservaLosPuntos() {
        val original = listOf(GeoPoint(4.59808, -74.07602), GeoPoint(4.60115, -74.06644), GeoPoint(4.6097, -74.0817))
        val roundTrip = PolylineCodec.decode(PolylineCodec.encode(original))
        original.zip(roundTrip).forEach { (a, b) ->
            assertTrue(abs(a.lat - b.lat) < 1e-5 && abs(a.lng - b.lng) < 1e-5)
        }
    }
}
