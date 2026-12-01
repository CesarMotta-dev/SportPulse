package com.sportpulse.data.firebase

import com.sportpulse.domain.model.LiveEntry
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.auth.auth
import dev.gitlive.firebase.database.database
import kotlinx.coroutines.flow.first
import kotlin.random.Random

/**
 * Spike ADR-004 (Fase 0): comprobar desde código común que
 * 1) Firebase Auth anónimo funciona, 2) se escribe un LiveEntry en RTDB,
 * 3) se lee de vuelta idéntico. Se borra cuando el ADR quede aceptado.
 */
class FirebaseSpike {

    suspend fun run(): String {
        val auth = Firebase.auth
        val user = auth.currentUser ?: auth.signInAnonymously().user
            ?: return "FALLO: el inicio de sesión anónimo no devolvió usuario"

        val sent = LiveEntry(
            participantId = user.uid,
            displayName = "Spike",
            progressM = Random.nextInt(0, 10_000).toDouble(),
            remainingM = 1_000.0,
            // Rango de un timestamp real: RTDB guarda números como double (precisión exacta hasta 2^53).
            lastUpdateMs = Random.nextLong(1_700_000_000_000, 1_900_000_000_000),
        )
        val ref = Firebase.database.reference("spikes/${user.uid}")

        ref.setValue(LiveEntryDto.fromDomain(sent))
        val received = ref.valueEvents.first().value<LiveEntryDto>().toDomain(user.uid)

        return if (received == sent) {
            "OK: uid=${user.uid.take(6)}…, escrito y leído progressM=${received.progressM}"
        } else {
            "FALLO: se envió $sent pero se leyó $received"
        }
    }
}
