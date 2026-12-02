package com.example.mareaseguraperu.ui.marine

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.mareaseguraperu.R
import com.example.mareaseguraperu.domain.model.PortNotice
import com.example.mareaseguraperu.ui.common.ReferenceNote
import com.example.mareaseguraperu.ui.common.SeeMoreButton
import com.example.mareaseguraperu.ui.common.asHeading
import com.example.mareaseguraperu.ui.common.asLiveStatus

/**
 * Avisos del puerto leídos de Firestore, con su fecha y fuente. Los de prueba llevan la etiqueta "Aviso de prueba".
 */
@Composable
internal fun PortNoticesCard(
    zoneName: String,
    state: PortNoticesState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedCard(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                stringResource(R.string.notices_title, zoneName),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.asHeading(),
            )
            when (state) {
                PortNoticesState.Loading -> Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    Text(stringResource(R.string.notices_loading), style = MaterialTheme.typography.bodyMedium)
                }

                PortNoticesState.Empty -> Text(
                    stringResource(R.string.notices_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.asLiveStatus(),
                )

                is PortNoticesState.Error -> {
                    Text(
                        state.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.asLiveStatus(),
                    )
                    TextButton(onClick = onRetry) { Text(stringResource(R.string.forecast_retry)) }
                }

                is PortNoticesState.Loaded -> state.notices.forEachIndexed { index, notice ->
                    if (index > 0) HorizontalDivider()
                    NoticeItem(notice)
                }
            }
            ReferenceNote()
        }
    }
}

@Composable
private fun NoticeItem(notice: PortNotice) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        if (notice.isTest) {
            AssistChip(onClick = {}, label = { Text(stringResource(R.string.notices_test_label)) })
        }
        Text(notice.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        Text(notice.body, style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
        val date = notice.publishedLabel()
        Text(
            listOfNotNull(date, notice.source).joinToString(" · "),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        SeeMoreButton(sheetTitle = notice.title) {
            if (notice.isTest) Text(stringResource(R.string.notices_test_label), fontWeight = FontWeight.Bold)
            Text(notice.body, style = MaterialTheme.typography.bodyLarge)
            date?.let { Text(stringResource(R.string.notices_date, it), style = MaterialTheme.typography.bodyMedium) }
            Text(stringResource(R.string.notices_source, notice.source), style = MaterialTheme.typography.bodyMedium)
        }
    }
}
