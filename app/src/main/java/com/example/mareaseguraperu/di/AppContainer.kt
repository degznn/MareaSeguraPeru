package com.example.mareaseguraperu.di

import android.content.Context
import com.example.mareaseguraperu.data.cloud.CloudOwnerPath
import com.example.mareaseguraperu.data.cloud.FirebaseAuthRepository
import com.example.mareaseguraperu.data.cloud.FirestoreFavoritesDataSource
import com.example.mareaseguraperu.data.cloud.FirestorePortAlertRepository
import com.example.mareaseguraperu.data.cloud.FirestorePortNoticeRepository
import com.example.mareaseguraperu.data.cloud.FirestoreProfileRepository
import com.example.mareaseguraperu.data.local.DataStoreSettingsRepository
import com.example.mareaseguraperu.data.local.InstallationId
import com.example.mareaseguraperu.data.local.MareaSeguraDatabaseProvider
import com.example.mareaseguraperu.data.repository.CachedMarineRepository
import com.example.mareaseguraperu.data.repository.GeminiExplanationRepository
import com.example.mareaseguraperu.data.repository.OpenMeteoMarineRepository
import com.example.mareaseguraperu.data.repository.RoomFavoriteZoneRepository
import com.example.mareaseguraperu.data.repository.SyncedFavoriteZoneRepository
import com.example.mareaseguraperu.domain.repository.AuthRepository
import com.example.mareaseguraperu.domain.repository.FavoriteZoneRepository
import com.example.mareaseguraperu.domain.repository.MarineExplanationRepository
import com.example.mareaseguraperu.domain.repository.MarineRepository
import com.example.mareaseguraperu.domain.repository.PortAlertRepository
import com.example.mareaseguraperu.domain.repository.PortNoticeRepository
import com.example.mareaseguraperu.domain.repository.ProfileRepository
import com.example.mareaseguraperu.domain.repository.SettingsRepository

/**
 * Contenedor simple de dependencias: crea una sola vez cada repositorio y los comparte en toda la app.
 * Las pruebas no lo usan; pasan repositorios falsos directamente al ViewModel.
 */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    private val database by lazy { MareaSeguraDatabaseProvider.get(appContext) }
    private val installationId by lazy { InstallationId.get(appContext) }

    val authRepository: AuthRepository by lazy { FirebaseAuthRepository() }

    /** Con sesión, los datos en la nube siguen a la cuenta; sin sesión, a esta instalación. */
    private val cloudOwner: () -> String = { CloudOwnerPath.of(authRepository.account.value?.uid, installationId) }

    val marineRepository: MarineRepository by lazy {
        CachedMarineRepository(remote = OpenMeteoMarineRepository(), dao = database.cachedForecastDao())
    }

    val favoriteRepository: FavoriteZoneRepository by lazy {
        SyncedFavoriteZoneRepository(
            local = RoomFavoriteZoneRepository(database.favoriteZoneDao()),
            cloud = FirestoreFavoritesDataSource(cloudOwner),
        )
    }

    val explanationRepository: MarineExplanationRepository by lazy { GeminiExplanationRepository() }

    val settingsRepository: SettingsRepository by lazy { DataStoreSettingsRepository(appContext) }

    val alertRepository: PortAlertRepository by lazy { FirestorePortAlertRepository(cloudOwner) }

    val profileRepository: ProfileRepository by lazy { FirestoreProfileRepository() }

    val noticeRepository: PortNoticeRepository by lazy { FirestorePortNoticeRepository() }
}
