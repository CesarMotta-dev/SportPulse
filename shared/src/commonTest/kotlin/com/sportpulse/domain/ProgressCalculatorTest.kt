package com.sportpulse.domain

import com.sportpulse.domain.model.GeoPoint
import com.sportpulse.domain.model.GpsFix
import com.sportpulse.domain.model.ProgressState
import com.sportpulse.domain.model.Sport
import com.sportpulse.domain.tracking.PreparedRoute
import com.sportpulse.domain.tracking.ProgressCalculator
import com.sportpulse.domain.tracking.ProgressResult
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

/**
 * Valores esperados verificados con una réplica independiente del algoritmo.
 * Rutas sobre el ecuador: 0.001° de longitud ≈ 111.19 m.
 */
class ProgressCalculatorTest {

    // Recta de ~1111.95 m.
    private val straight = PreparedRoute(listOf(GeoPoint(0.0, 0.0), GeoPoint(0.0, 0.01)))

    // Ida y vuelta: sale, llega a 0.01 y regresa al mismo punto (~2223.90 m).
    private val outAndBack = PreparedRoute(listOf(GeoPoint(0.0, 0.0), GeoPoint(0.0, 0.01), GeoPoint(0.0, 0.0)))

    private fun fix(lat: Double, lng: Double, ts: Long, acc: Float = 5f) = GpsFix(lat, lng, ts, acc)

    private fun state(progress: Double, ts: Long, route: PreparedRoute = straight) = ProgressState(
        progressM = progress,
        remainingM = route.totalM - progress,
        offRoute = false,
        finished = false,
        lastFixTimestampMs = ts,
        distanceToRouteM = 0.0,
    )

    private fun ProgressResult.updated() = assertIs<ProgressResult.Updated>(this).state

    @Test
    fun longitudTotalDeLaRuta() {
        assertEquals(1111.95, straight.totalM, 0.01)
        assertEquals(2223.90, outAndBack.totalM, 0.01)
    }

    @Test
    fun proyectaSobreLaRutaAunqueElGpsEsteDesplazado11Metros() {
        val s = ProgressCalculator(straight, Sport.RUNNING).update(null, fix(0.0001, 0.004, 0)).updated()
        assertEquals(444.78, s.progressM, 0.01)
        assertEquals(667.17, s.remainingM, 0.01)
        assertEquals(11.12, s.distanceToRouteM, 0.01)
        assertFalse(s.offRoute)
    }

    @Test
    fun masDe50MetrosDeLaRutaEsFueraDeRutaYNoAvanza() {
        val s = ProgressCalculator(straight, Sport.RUNNING).update(null, fix(0.001, 0.002, 0)).updated()
        assertTrue(s.offRoute)
        assertEquals(0.0, s.progressM)
    }

    @Test
    fun elAvanceNuncaRetrocede() {
        val calc = ProgressCalculator(straight, Sport.RUNNING)
        val first = calc.update(null, fix(0.0, 0.003, 0)).updated()
        assertEquals(333.58, first.progressM, 0.01)
        val second = calc.update(first, fix(0.0, 0.0025, 1_000)).updated()
        assertEquals(first.progressM, second.progressM)
    }

    @Test
    fun unSaltoImposibleSeIgnora() {
        // 800 m en 5 s corriendo (máx. 8 m/s): fuera de la ventana de búsqueda.
        val s = ProgressCalculator(straight, Sport.RUNNING)
            .update(state(100.0, 0), fix(0.0, 0.009, 5_000)).updated()
        assertTrue(s.offRoute)
        assertEquals(100.0, s.progressM)
    }

    @Test
    fun idaYVueltaAlSalirTomaElTramoDeIda() {
        val s = ProgressCalculator(outAndBack, Sport.RUNNING).update(null, fix(0.0, 0.002, 0)).updated()
        assertEquals(222.39, s.progressM, 0.01)
    }

    @Test
    fun idaYVueltaAlRegresarTomaElTramoDeVuelta() {
        // Mismo punto físico que el caso anterior, pero con 1900 m ya recorridos.
        val s = ProgressCalculator(outAndBack, Sport.RUNNING)
            .update(state(1900.0, 0, outAndBack), fix(0.0, 0.002, 10_000)).updated()
        assertEquals(2001.51, s.progressM, 0.01)
        assertEquals(222.39, s.remainingM, 0.01)
    }

    @Test
    fun cercaDelFinalMarcaTerminado() {
        val s = ProgressCalculator(straight, Sport.RUNNING)
            .update(state(1100.0, 0), fix(0.0, 0.00999, 3_000)).updated()
        assertTrue(s.finished)
        assertEquals(straight.totalM, s.progressM)
        assertEquals(0.0, s.remainingM)
    }

    @Test
    fun descartaLecturasConMalaPrecision() {
        val prev = state(300.0, 0)
        val r = ProgressCalculator(straight, Sport.RUNNING).update(prev, fix(0.0, 0.004, 1_000, acc = 45f))
        assertIs<ProgressResult.Rejected>(r)
        assertEquals(prev, r.state)
    }
}
