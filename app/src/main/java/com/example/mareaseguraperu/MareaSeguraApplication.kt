package com.example.mareaseguraperu

import android.app.Application
import com.example.mareaseguraperu.di.AppContainer

/**
 * Application de la app: guarda el contenedor de dependencias compartido por todas las pantallas.
 */
class MareaSeguraApplication : Application() {
    val container: AppContainer by lazy { AppContainer(this) }
}
