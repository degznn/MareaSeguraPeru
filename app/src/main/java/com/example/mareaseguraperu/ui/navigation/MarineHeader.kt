package com.example.mareaseguraperu.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mareaseguraperu.R
import com.example.mareaseguraperu.ui.common.asHeading
import com.example.mareaseguraperu.ui.theme.CoastalTeal
import com.example.mareaseguraperu.ui.theme.OceanDeep

/**
 * Encabezado de la app con degradado de océano profundo a agua costera y el puerto que se está consultando.
 */
@Composable
fun MarineHeader(portName: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(OceanDeep, CoastalTeal)))
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp),
    ) {
        Text(
            stringResource(R.string.app_name),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.asHeading(),
        )
        Text(
            stringResource(R.string.header_port, portName),
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White,
        )
    }
}
