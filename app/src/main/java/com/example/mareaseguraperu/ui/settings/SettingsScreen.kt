package com.example.mareaseguraperu.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mareaseguraperu.ui.common.asHeading

/**
 * Pestaña Ajustes. Por ahora solo informa sobre las fuentes de datos; las preferencias llegarán después.
 */
@Composable
fun SettingsScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Ajustes", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, modifier = Modifier.asHeading())
        Text(
            "Pronto podrás elegir unidades de viento y oleaje, y tu puerto y perfil por defecto.",
            style = MaterialTheme.typography.bodyMedium,
        )
        Text("Fuentes de datos", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.asHeading())
        Text(
            "Oleaje, viento y nivel del mar: Open-Meteo. Explicaciones: Gemini. Favoritos: Firebase Firestore. " +
                "La información es referencial; revisa siempre los avisos oficiales de DICAPI y DIHIDRONAV.",
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}
