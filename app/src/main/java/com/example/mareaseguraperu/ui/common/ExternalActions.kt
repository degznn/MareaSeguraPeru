package com.example.mareaseguraperu.ui.common

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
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
