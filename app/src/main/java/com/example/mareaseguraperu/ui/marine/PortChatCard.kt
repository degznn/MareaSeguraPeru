package com.example.mareaseguraperu.ui.marine

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.mareaseguraperu.domain.model.ChatMessage
import com.example.mareaseguraperu.domain.model.ChatRole
import com.example.mareaseguraperu.ui.common.asHeading
import com.example.mareaseguraperu.ui.common.asLiveStatus

private val suggestedQuestions = listOf(
    "¿A qué hora habrá menos viento hoy?",
    "¿Cómo cambia el oleaje mañana?",
    "¿Cuándo es la próxima pleamar?",
)

/**
 * Mini chat "Pregúntale al puerto": Gemini responde con el pronóstico real del puerto como contexto.
 */
@Composable
fun PortChatCard(state: PortChatState, onAsk: (String) -> Unit, modifier: Modifier = Modifier) {
    var question by rememberSaveable { mutableStateOf("") }
    val send = {
        if (question.isNotBlank() && !state.isWaiting) {
            onAsk(question)
            question = ""
        }
    }

    // La tarjeta crece con suavidad cuando llega la respuesta de la IA.
    OutlinedCard(modifier = modifier.fillMaxWidth().animateContentSize()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("Pregúntale al puerto", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.asHeading())

            if (state.messages.isEmpty()) {
                Text(
                    "Haz una pregunta sobre el viento, el oleaje o las mareas de este puerto.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                suggestedQuestions.forEach { suggestion ->
                    SuggestionChip(onClick = { onAsk(suggestion) }, label = { Text(suggestion) })
                }
            } else {
                state.messages.forEach { message -> ChatBubble(message) }
            }

            if (state.isWaiting) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    Text("Gemini está revisando el pronóstico...")
                }
            }
            state.errorMessage?.let { error ->
                Text(
                    error,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.asLiveStatus(),
                )
            }

            OutlinedTextField(
                value = question,
                onValueChange = { question = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Tu pregunta") },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { send() }),
                enabled = !state.isWaiting,
            )
            Button(onClick = send, enabled = question.isNotBlank() && !state.isWaiting) { Text("Preguntar") }

            Text(
                "Respuestas generadas por IA con datos de Open-Meteo. Son referenciales: confirma siempre los avisos " +
                    "oficiales de la Capitanía de Puerto.",
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun ChatBubble(message: ChatMessage) {
    val isUser = message.role == ChatRole.USER
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = if (isUser) Alignment.CenterEnd else Alignment.CenterStart,
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (isUser) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.widthIn(max = 300.dp),
        ) {
            Text(
                message.text,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}
