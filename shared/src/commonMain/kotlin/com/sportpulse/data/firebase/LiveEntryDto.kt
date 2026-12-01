package com.sportpulse.data.firebase

import com.sportpulse.domain.model.LiveEntry
import kotlinx.serialization.Serializable

/**
 * Forma exacta del nodo live/{tid}/{uid} en Realtime Database (sección 5).
 * Vive en data para que domain no dependa de kotlinx.serialization ni de Firebase.
 */
@Serializable
data class LiveEntryDto(
    val displayName: String = "",
    val progressM: Double = 0.0,
    val remainingM: Double = 0.0,
    val ts: Long = 0,
    val finishedAt: Long? = null,
) {
    fun toDomain(participantId: String) = LiveEntry(
        participantId = participantId,
        displayName = displayName,
        progressM = progressM,
        remainingM = remainingM,
        lastUpdateMs = ts,
        finishedAtMs = finishedAt,
    )

    companion object {
        fun fromDomain(e: LiveEntry) = LiveEntryDto(
            displayName = e.displayName,
            progressM = e.progressM,
            remainingM = e.remainingM,
            ts = e.lastUpdateMs,
            finishedAt = e.finishedAtMs,
        )
    }
}
