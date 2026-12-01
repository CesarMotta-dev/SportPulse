package com.sportpulse.domain.ranking

import com.sportpulse.domain.model.LiveEntry
import com.sportpulse.domain.model.RankedEntry

/** Ranking de la sección 6.3. Puro y determinista: mismo resultado en Android e iOS. */
object RankingCalculator {

    const val DEFAULT_STALE_AFTER_MS = 60_000L

    private val order = compareBy<LiveEntry>(
        // 1. Terminados primero (false < true, por eso se invierte).
        { it.finishedAtMs == null },
        // 2. Entre terminados, el que llegó antes.
        { it.finishedAtMs ?: Long.MAX_VALUE },
        // 3. Entre los que siguen en carrera, más avance primero.
        { -it.progressM },
        // 4. Empate: quien llegó antes a ese avance.
        { it.lastUpdateMs },
        // 5. Desempate estable.
        { it.participantId },
    )

    fun rank(
        entries: Collection<LiveEntry>,
        nowMs: Long,
        staleAfterMs: Long = DEFAULT_STALE_AFTER_MS,
    ): List<RankedEntry> =
        entries.sortedWith(order).mapIndexed { i, e ->
            RankedEntry(
                position = i + 1,
                entry = e,
                stale = e.finishedAtMs == null && nowMs - e.lastUpdateMs > staleAfterMs,
            )
        }
}
