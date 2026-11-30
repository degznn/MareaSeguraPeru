package com.example.mareaseguraperu.data.local

import android.content.Context
import java.util.UUID

/**
 * Identificador anónimo de esta instalación. Permite guardar favoritos en la nube sin pedir una cuenta.
 */
object InstallationId {
    private const val PREFERENCES = "marea_segura_installation"
    private const val KEY_ID = "installation_id"

    @Synchronized
    fun get(context: Context): String {
        val preferences = context.applicationContext.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
        return preferences.getString(KEY_ID, null) ?: UUID.randomUUID().toString().also { id ->
            preferences.edit().putString(KEY_ID, id).apply()
        }
    }
}
