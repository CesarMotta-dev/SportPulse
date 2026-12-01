package com.sportpulse.domain

import com.sportpulse.domain.model.LiveEntry
import com.sportpulse.domain.ranking.RankingCalculator
import kotlin.test.Test
import kotlin.test.assertEquals

class RankingCalculatorTest {

    private fun entry(id: String, progress: Double, updated: Long, finishedAt: Long? = null) =
        LiveEntry(id, id, progress, 10_000 - progress, updated, finishedAt)

    @Test
    fun ordenaTerminadosLuegoPorAvance() {
        val ranked = RankingCalculator.rank(
            listOf(
                entry("ana", 7_000.0, 100_000),
                entry("beto", 10_000.0, 90_000, finishedAt = 90_000),
                entry("caro", 8_500.0, 100_000),
                entry("dani", 10_000.0, 80_000, finishedAt = 80_000),
            ),
            nowMs = 100_000,
        )
        assertEquals(listOf("dani", "beto", "caro", "ana"), ranked.map { it.entry.participantId })
        assertEquals(listOf(1, 2, 3, 4), ranked.map { it.position })
    }

    @Test
    fun empateDeAvanceGanaQuienLlegoPrimero() {
        val ranked = RankingCalculator.rank(
            listOf(entry("eva", 5_000.0, 60_000), entry("fer", 5_000.0, 55_000)),
            nowMs = 61_000,
        )
        assertEquals(listOf("fer", "eva"), ranked.map { it.entry.participantId })
    }

    @Test
    fun sinActualizarEnMasDe60sSeMarcaSinSenal() {
        val ranked = RankingCalculator.rank(
            listOf(entry("gabo", 3_000.0, 0), entry("hugo", 2_000.0, 95_000), entry("ines", 10_000.0, 0, finishedAt = 0)),
            nowMs = 100_000,
        )
        val stale = ranked.associate { it.entry.participantId to it.stale }
        assertEquals(mapOf("ines" to false, "gabo" to true, "hugo" to false), stale)
    }
}
