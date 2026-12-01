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
import kotlinx.coroutines.launch

/** Pantalla temporal de la Fase 0: ejecuta los spikes técnicos y muestra el resultado. */
@Composable
fun App() {
    MaterialTheme {
        val scope = rememberCoroutineScope()
        var firebaseResult by remember { mutableStateOf("Sin ejecutar") }
        var running by remember { mutableStateOf(false) }

        Column(
            modifier = Modifier.safeContentPadding().fillMaxSize().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("SportPulse · Spikes Fase 0", style = MaterialTheme.typography.titleLarge)

            Button(
                enabled = !running,
                onClick = {
                    running = true
                    firebaseResult = "Ejecutando…"
                    scope.launch {
                        firebaseResult = try {
                            FirebaseSpike().run()
                        } catch (e: Throwable) {
                            "FALLO: ${e::class.simpleName}: ${e.message}"
                        }
                        running = false
                    }
                },
            ) { Text("ADR-004 · Probar Firebase (Auth + RTDB)") }

            Text(firebaseResult)
        }
    }
}
