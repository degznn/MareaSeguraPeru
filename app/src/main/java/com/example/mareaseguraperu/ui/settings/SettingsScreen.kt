package com.example.mareaseguraperu.ui.settings

import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Card
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mareaseguraperu.BuildConfig
import com.example.mareaseguraperu.R
import com.example.mareaseguraperu.domain.model.AboutInfo
import com.example.mareaseguraperu.domain.model.AppSettings
import com.example.mareaseguraperu.domain.model.CoastalZone
import com.example.mareaseguraperu.domain.model.CoastalZones
import com.example.mareaseguraperu.domain.model.ThemeMode
import com.example.mareaseguraperu.domain.model.UserAudience
import com.example.mareaseguraperu.domain.model.WaveUnit
import com.example.mareaseguraperu.domain.model.WindUnit
import com.example.mareaseguraperu.domain.repository.UserAccount
import com.example.mareaseguraperu.ui.common.PhotoHeader
import com.example.mareaseguraperu.ui.common.ReferenceNote
import com.example.mareaseguraperu.ui.common.SeeMoreButton
import com.example.mareaseguraperu.ui.common.asHeading

/**
 * Pestaña Ajustes: cuenta, unidades, puerto y perfil por defecto (guardados con DataStore); fuentes y créditos en "Ver más".
 */
@Composable
fun SettingsScreen(
    settings: AppSettings,
    onWindUnitSelected: (WindUnit) -> Unit,
    onWaveUnitSelected: (WaveUnit) -> Unit,
    onDefaultZoneSelected: (CoastalZone) -> Unit,
    onDefaultAudienceSelected: (UserAudience) -> Unit,
    onThemeModeSelected: (ThemeMode) -> Unit = {},
    account: UserAccount? = null,
    onOpenAccount: () -> Unit = {},
    onSignOut: () -> Unit = {},
    onSeedTestNotices: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        PhotoHeader(
            photo = R.drawable.photo_big_wave,
            title = stringResource(R.string.settings_title),
            subtitle = stringResource(R.string.settings_subtitle),
            height = 200.dp,
        )
        Column(
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SettingTitle(stringResource(R.string.settings_account_title))
            AccountSection(account = account, onOpenAccount = onOpenAccount, onSignOut = onSignOut)

            SettingsGroup(stringResource(R.string.settings_units_title)) {
                SettingLabel(stringResource(R.string.settings_wind_unit))
                ChoiceRow(WindUnit.entries, selected = settings.windUnit, label = { it.label }, onSelected = onWindUnitSelected)
                SettingLabel(stringResource(R.string.settings_wave_unit))
                ChoiceRow(WaveUnit.entries, selected = settings.waveUnit, label = { it.label }, onSelected = onWaveUnitSelected)
            }

            SettingsGroup(stringResource(R.string.settings_preferences_title)) {
                SettingLabel(stringResource(R.string.settings_default_zone))
                ChoiceRow(
                    CoastalZones.available,
                    selected = settings.defaultZone,
                    label = { it.name },
                    onSelected = onDefaultZoneSelected,
                )
                SettingLabel(stringResource(R.string.settings_default_audience))
                ChoiceRow(UserAudience.entries, selected = settings.defaultAudience, label = { it.label }, onSelected = onDefaultAudienceSelected)
            }

            SettingsGroup(stringResource(R.string.settings_theme)) {
                ChoiceRow(ThemeMode.entries, selected = settings.themeMode, label = { it.label }, onSelected = onThemeModeSelected)
            }

            onSeedTestNotices?.let { seed ->
                SettingTitle(stringResource(R.string.settings_demo_title))
                Text(stringResource(R.string.settings_demo_note), style = MaterialTheme.typography.bodySmall)
                OutlinedButton(onClick = seed) { Text(stringResource(R.string.settings_demo_seed)) }
            }

            SettingTitle(stringResource(R.string.settings_about_title))
            Text(
                stringResource(R.string.app_name) + " · " + AboutInfo.versionLabel(BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
            )
            // Fuentes, créditos y aviso completo en una hoja para no alargar la pantalla.
            Row(verticalAlignment = Alignment.CenterVertically) {
                ReferenceNote(modifier = Modifier.weight(1f))
                SeeMoreButton(sheetTitle = stringResource(R.string.settings_about_sheet)) {
                    Text(stringResource(R.string.settings_sources_title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(stringResource(R.string.settings_sources_body), style = MaterialTheme.typography.bodyMedium)
                    AboutInfo.sources.forEach { source -> Text("• $source", style = MaterialTheme.typography.bodySmall) }
                    Text(stringResource(R.string.settings_photo_credits), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    AboutInfo.photoCredits.forEach { credit -> Text("• $credit", style = MaterialTheme.typography.bodySmall) }
                    Text(stringResource(R.string.settings_about_disclaimer), style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

/** Grupo de ajustes en una tarjeta, como en el diseño: título fuera y opciones dentro. */
@Composable
private fun SettingsGroup(title: String, content: @Composable ColumnScope.() -> Unit) {
    SettingTitle(title)
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp), content = content)
    }
}

@Composable
private fun SettingLabel(text: String) {
    Text(text, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun SettingTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 8.dp).asHeading(),
    )
}

@Composable
private fun <T> ChoiceRow(options: List<T>, selected: T, label: (T) -> String, onSelected: (T) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(options) { option ->
            FilterChip(
                selected = option == selected,
                onClick = { onSelected(option) },
                label = { Text(label(option)) },
            )
        }
    }
}
