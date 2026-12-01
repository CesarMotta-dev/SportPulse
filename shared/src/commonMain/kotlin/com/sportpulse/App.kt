package com.sportpulse

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sportpulse.data.firebase.FirebaseSpike
import com.sportpulse.data.local.RoomSpike
import kotlinx.coroutines.launch

/** Pantalla temporal de la Fase 0: ejecuta los spikes técnicos y muestra el resultado. */
@Composable
fun App() {
    MaterialTheme {
        Column(
            modifier = Modifier.safeContentPadding().fillMaxSize().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text("SportPulse · Spikes Fase 0", style = MaterialTheme.typography.titleLarge)
            SpikeRow("ADR-004 · Probar Firebase (Auth + RTDB)") { FirebaseSpike().run() }
            SpikeRow("ADR-005 · Probar Room (base local)") { RoomSpike().run() }
        }
    }
}

@Composable
private fun SpikeRow(label: String, action: suspend () -> String) {
    val scope = rememberCoroutineScope()
    var result by remember { mutableStateOf("Sin ejecutar") }
    var running by remember { mutableStateOf(false) }

    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Button(
            enabled = !running,
            onClick = {
                running = true
                result = "Ejecutando…"
                scope.launch {
                    result = try {
                        action()
                    } catch (e: Throwable) {
                        "FALLO: ${e::class.simpleName}: ${e.message}"
                    }
                    running = false
                }
            },
        ) { Text(label) }
        Text(result)
    }
}
