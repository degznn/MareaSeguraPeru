package com.example.mareaseguraperu.ui.common

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log

/**
 * Abre el selector del sistema para compartir un texto (WhatsApp, SMS, correo…).
 */
fun Context.shareText(text: String, chooserTitle: String) {
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    try {
        startActivity(Intent.createChooser(send, chooserTitle))
    } catch (error: ActivityNotFoundException) {
        Log.w("ExternalActions", "No hay apps para compartir texto", error)
    }
}

/**
 * Abre un enlace geo: en la app de mapas instalada.
 */
fun Context.openMap(geoUri: String) {
    try {
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(geoUri)))
    } catch (error: ActivityNotFoundException) {
        Log.w("ExternalActions", "No hay una app de mapas instalada", error)
    }
}

/**
 * Copia un texto al portapapeles, por ejemplo una respuesta de la IA para pegarla en un mensaje.
 */
fun Context.copyText(label: String, text: String) {
    getSystemService(ClipboardManager::class.java)?.setPrimaryClip(ClipData.newPlainText(label, text))
}
