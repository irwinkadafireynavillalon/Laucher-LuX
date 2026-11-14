package com.example.hardware

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Receptor del sistema que garantiza que LAUNCH KDF se inicie automáticamente
 * al encender el dispositivo (BOOT_COMPLETED), al actualizar la app (MY_PACKAGE_REPLACED),
 * al desbloquear la pantalla (USER_PRESENT) o cuando el Watchdog detecta intento de cierre.
 */
class KdfBootAndWatchdogReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent?) {
    val action = intent?.action ?: return
    when (action) {
      Intent.ACTION_BOOT_COMPLETED,
      Intent.ACTION_LOCKED_BOOT_COMPLETED,
      Intent.ACTION_MY_PACKAGE_REPLACED,
      Intent.ACTION_USER_PRESENT,
      "android.intent.action.QUICKBOOT_POWERON",
      KdfLauncherPersistenceService.ACTION_RESTART_WATCHDOG -> {
        KdfLauncherPersistenceService.initPersistence(context.applicationContext)
      }
    }
  }
}
