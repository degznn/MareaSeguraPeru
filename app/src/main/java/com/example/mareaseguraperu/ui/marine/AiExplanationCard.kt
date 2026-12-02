package com.example.mareaseguraperu.ui.marine

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mareaseguraperu.R
import com.example.mareaseguraperu.ui.common.asHeading
import com.example.mareaseguraperu.ui.common.asLiveStatus
import com.example.mareaseguraperu.ui.common.copyText

/**
 * Tarjeta que pide a Gemini un análisis de los datos reales del puerto (explicación, ventanas, etc.).
 */
@Composable
fun AiExplanationCard(
    state: AiExplanationState,
    onExplain: () -> Unit,
    modifier: Modifier = Modifier,
    title: String = stringResource(R.string.ai_explain_title),
    description: String = stringResource(R.string.ai_explain_description),
    actionLabel: String = stringResource(R.string.ai_explain_action),
    loadingText: String = stringResource(R.string.ai_explain_loading),
) {
    // La tarjeta crece con suavidad cuando llega la respuesta de la IA.
    OutlinedCard(modifier = modifier.fillMaxWidth().animateContentSize()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.asHeading())

            when (state) {
                AiExplanationState.Idle -> {
                    Text(description, style = MaterialTheme.typography.bodyMedium)
                    Button(onClick = onExplain) { Text(actionLabel) }
                }

                AiExplanationState.Loading -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        Text(loadingText)
                    }
                }

                is AiExplanationState.Success -> {
                    Text(state.text, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.asLiveStatus())
                    Row {
                        CopyTextButton(text = state.text, label = title)
                        TextButton(onClick = onExplain) { Text(stringResource(R.string.ai_regenerate)) }
                    }
                }

                is AiExplanationState.Error -> {
                    Text(
                        state.message,
                        modifier = Modifier.asLiveStatus(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                    Button(onClick = onExplain) { Text(stringResource(R.string.forecast_retry)) }
                }
            }

            Text(
                stringResource(R.string.ai_disclaimer),
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

/** Copia la respuesta de la IA y confirma con el texto del botón. */
@Composable
internal fun CopyTextButton(text: String, label: String) {
    val context = LocalContext.current
    var copied by remember(text) { mutableStateOf(false) }
    TextButton(
        onClick = {
            context.copyText(label, text)
            copied = true
        },
    ) {
        Text(stringResource(if (copied) R.string.ai_copied else R.string.ai_copy))
    }
}
