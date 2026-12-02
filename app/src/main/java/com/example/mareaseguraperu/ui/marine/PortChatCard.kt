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
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.mareaseguraperu.R
import com.example.mareaseguraperu.domain.model.ChatMessage
import com.example.mareaseguraperu.domain.model.ChatRole
import com.example.mareaseguraperu.ui.common.ReferenceNote
import com.example.mareaseguraperu.ui.common.SeeMoreButton
import com.example.mareaseguraperu.ui.common.asHeading
import com.example.mareaseguraperu.ui.common.asLiveStatus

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
            Text(stringResource(R.string.chat_title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.asHeading())

            if (state.messages.isEmpty()) {
                Text(
                    stringResource(R.string.chat_intro),
                    style = MaterialTheme.typography.bodyMedium,
                )
                stringArrayResource(R.array.chat_suggestions).forEach { suggestion ->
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
                    Text(stringResource(R.string.chat_waiting))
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
                label = { Text(stringResource(R.string.chat_input_label)) },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { send() }),
                enabled = !state.isWaiting,
            )
            Button(onClick = send, enabled = question.isNotBlank() && !state.isWaiting) { Text(stringResource(R.string.chat_send)) }

            Row(verticalAlignment = Alignment.CenterVertically) {
                ReferenceNote(text = stringResource(R.string.ai_note_short), modifier = Modifier.weight(1f))
                SeeMoreButton(sheetTitle = stringResource(R.string.chat_title)) {
                    Text(stringResource(R.string.chat_disclaimer), style = MaterialTheme.typography.bodyLarge)
                }
            }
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
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                if (isUser) {
                    Text(message.text, style = MaterialTheme.typography.bodyMedium)
                } else {
                    // Respuesta corta a la vista; completa y copiable en "Ver más".
                    Text(
                        message.text,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = PREVIEW_LINES,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row {
                        SeeMoreButton(sheetTitle = stringResource(R.string.chat_answer_title)) {
                            Text(message.text, style = MaterialTheme.typography.bodyLarge)
                            CopyTextButton(text = message.text, label = stringResource(R.string.chat_title))
                        }
                        CopyTextButton(text = message.text, label = stringResource(R.string.chat_title))
                    }
                }
            }
        }
    }
}
