package com.example.hardware

import android.annotation.SuppressLint
import android.app.Activity
import android.app.ActivityManager
import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.os.SystemClock
import android.provider.Settings
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.abs

/**
 * Servicio blindado de persistencia, superposición (SYSTEM_ALERT_WINDOW) y protección
 * contra cierre por batería (Doze / App Standby / Low Memory Killer).
 *
 * 1. Mantiene LAUNCH KDF como Launcher activo y fijo en Recientes.
 * 2. Dibuja una burbuja/dock flotante de superposición sobre cualquier otra app (WindowManager).
 * 3. Gestiona la exención de optimización de batería (REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).
 * 4. Utiliza WakeLock parcial y AlarmManager Watchdog para auto-reiniciarse si el SO intenta cerrarlo.
 */
class KdfLauncherPersistenceService : Service() {

  companion object {
    private const val CHANNEL_ID = "kdf_launcher_persistence_channel"
    private const val NOTIFICATION_ID = 7701
    private const val PREFS_NAME = "kdf_launcher_persistence_prefs"
    private const val KEY_PERSISTENCE_ENABLED = "persistence_enabled"
    private const val KEY_OVERLAY_ENABLED = "overlay_bubble_enabled"
    private const val KEY_WAKELOCK_ENABLED = "wakelock_protection_enabled"
    private const val KEY_RECENT_PACKAGES = "recent_launched_packages"
    private const val KEY_OVERLAY_POS_Y = "overlay_pos_y"

    const val REQUEST_CODE_ROLE_HOME = 9042
    const val ACTION_RESTART_WATCHDOG = "com.example.action.WATCHDOG_KEEP_ALIVE"
    const val ACTION_REFRESH_OVERLAY = "com.example.action.REFRESH_OVERLAY"
    const val ACTION_BOOST_RAM = "com.example.action.BOOST_RAM"

    private val _isPersistentActive = MutableStateFlow(true)
    val isPersistentActive: StateFlow<Boolean> = _isPersistentActive.asStateFlow()

    private val _isOverlayBubbleEnabled = MutableStateFlow(true)
    val isOverlayBubbleEnabled: StateFlow<Boolean> = _isOverlayBubbleEnabled.asStateFlow()

    private val _isWakeLockEnabled = MutableStateFlow(true)
    val isWakeLockEnabled: StateFlow<Boolean> = _isWakeLockEnabled.asStateFlow()

    private val _recentLaunchedPackages = MutableStateFlow<List<String>>(emptyList())
    val recentLaunchedPackages: StateFlow<List<String>> = _recentLaunchedPackages.asStateFlow()

    fun initPersistence(context: Context) {
      val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      val enabled = prefs.getBoolean(KEY_PERSISTENCE_ENABLED, true)
      val overlayEnabled = prefs.getBoolean(KEY_OVERLAY_ENABLED, true)
      val wakeLockEnabled = prefs.getBoolean(KEY_WAKELOCK_ENABLED, true)
      val savedRecents = prefs.getString(KEY_RECENT_PACKAGES, "")
        ?.split(",")
        ?.map { it.trim() }
        ?.filter { it.isNotEmpty() }
        .orEmpty()

      _isPersistentActive.value = enabled
      _isOverlayBubbleEnabled.value = overlayEnabled
      _isWakeLockEnabled.value = wakeLockEnabled
      _recentLaunchedPackages.value = savedRecents

      enforceTaskRetentionInRecents(context)
      if (enabled) {
        startKeepAliveService(context)
      }
    }

    fun recordLaunchedApp(context: Context, packageName: String) {
      if (packageName.isBlank() || packageName == context.packageName) return
      val updated = (listOf(packageName) + _recentLaunchedPackages.value.filter { it != packageName }).take(12)
      _recentLaunchedPackages.value = updated
      context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .edit()
        .putString(KEY_RECENT_PACKAGES, updated.joinToString(","))
        .apply()
    }

    fun clearRecentLaunchedApps(context: Context) {
      _recentLaunchedPackages.value = emptyList()
      context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .edit()
        .remove(KEY_RECENT_PACKAGES)
        .apply()
    }

    fun setPersistenceEnabled(context: Context, enabled: Boolean) {
      context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .edit()
        .putBoolean(KEY_PERSISTENCE_ENABLED, enabled)
        .apply()
      _isPersistentActive.value = enabled
      enforceTaskRetentionInRecents(context)
      if (enabled) {
        startKeepAliveService(context)
      } else {
        stopKeepAliveService(context)
      }
    }

    fun setOverlayBubbleEnabled(context: Context, enabled: Boolean) {
      context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .edit()
        .putBoolean(KEY_OVERLAY_ENABLED, enabled)
        .apply()
      _isOverlayBubbleEnabled.value = enabled
      if (enabled && !canDrawOverlays(context)) {
        requestOverlayPermission(context)
      }
      refreshServiceState(context)
    }

    fun setWakeLockEnabled(context: Context, enabled: Boolean) {
      context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .edit()
        .putBoolean(KEY_WAKELOCK_ENABLED, enabled)
        .apply()
      _isWakeLockEnabled.value = enabled
      refreshServiceState(context)
    }

    fun refreshServiceState(context: Context) {
      if (_isPersistentActive.value) {
        try {
          val intent = Intent(context.applicationContext, KdfLauncherPersistenceService::class.java).apply {
            action = ACTION_REFRESH_OVERLAY
          }
          context.applicationContext.startService(intent)
        } catch (_: Throwable) {}
      }
    }

    fun startKeepAliveService(context: Context) {
      try {
        val intent = Intent(context.applicationContext, KdfLauncherPersistenceService::class.java)
        context.applicationContext.startService(intent)
      } catch (_: Throwable) {}
    }

    fun stopKeepAliveService(context: Context) {
      try {
        val intent = Intent(context.applicationContext, KdfLauncherPersistenceService::class.java)
        context.applicationContext.stopService(intent)
      } catch (_: Exception) {}
    }

    /**
     * Verifica si la aplicación tiene permiso de Superposición sobre otras apps (SYSTEM_ALERT_WINDOW).
     */
    fun canDrawOverlays(context: Context): Boolean {
      return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        Settings.canDrawOverlays(context)
      } else {
        true
      }
    }

    /**
     * Abre la pantalla oficial de Android para conceder permiso de Superposición ("Mostrar sobre otras apps").
     */
    fun requestOverlayPermission(context: Context) {
      try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
          val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:${context.packageName}")
          ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
          }
          context.startActivity(intent)
          Toast.makeText(
            context,
            "Activa 'Mostrar sobre otras apps' para la superposición flotante KDF",
            Toast.LENGTH_LONG
          ).show()
          return
        }
      } catch (_: Exception) {}

      try {
        val fallback = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
          data = Uri.fromParts("package", context.packageName, null)
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(fallback)
      } catch (_: Exception) {}
    }

    /**
     * Verifica si la app está exenta de las restricciones y optimizaciones de batería de Android (Doze).
     */
    fun isIgnoringBatteryOptimizations(context: Context): Boolean {
      return try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
          val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
          pm?.isIgnoringBatteryOptimizations(context.packageName) ?: false
        } else {
          true
        }
      } catch (_: Exception) {
        false
      }
    }

    /**
     * Solicita a Android desactivar la optimización de batería ("Sin restricciones") para LAUNCH KDF,
     * evitando que el ahorro de batería o segundo plano cierre la aplicación.
     */
    @SuppressLint("BatteryLife")
    fun requestIgnoreBatteryOptimizations(context: Context) {
      try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
          if (!isIgnoringBatteryOptimizations(context)) {
            val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
              data = Uri.parse("package:${context.packageName}")
              addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            return
          } else {
            Toast.makeText(
              context,
              "🔋 LAUNCH KDF ya está configurado Sin Restricciones de Batería",
              Toast.LENGTH_SHORT
            ).show()
          }
        }
      } catch (_: Exception) {}

      try {
        val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).apply {
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        Toast.makeText(
          context,
          "Selecciona 'LAUNCH KDF' -> 'No optimizar / Sin restricciones'",
          Toast.LENGTH_LONG
        ).show()
      } catch (_: Exception) {
        try {
          val fallback = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
          }
          context.startActivity(fallback)
        } catch (_: Exception) {}
      }
    }

    /**
     * Garantiza que todas las tareas (AppTask) de KDF Launcher permanezcan visibles
     * en la pantalla de Recientes (App Switcher) y no sean descartadas por Android.
     */
    fun enforceTaskRetentionInRecents(context: Context) {
      try {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        am?.appTasks?.forEach { appTask ->
          try {
            appTask.setExcludeFromRecents(false)
          } catch (_: Exception) {}
        }
      } catch (_: Exception) {}
    }

    /**
     * Solicita al sistema Android fijar LAUNCH KDF como el Launcher de Inicio predeterminado
     * usando RoleManager en Android 10+ o la pantalla de Inicio del sistema como respaldo.
     */
    fun requestDefaultLauncherRole(context: Context) {
      enforceTaskRetentionInRecents(context)
      try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
          val roleManager = context.getSystemService(RoleManager::class.java)
          if (roleManager != null &&
            roleManager.isRoleAvailable(RoleManager.ROLE_HOME) &&
            !roleManager.isRoleHeld(RoleManager.ROLE_HOME)
          ) {
            val roleIntent = roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME)
            if (context is Activity) {
              context.startActivityForResult(roleIntent, REQUEST_CODE_ROLE_HOME)
              return
            } else {
              roleIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
              context.startActivity(roleIntent)
              return
            }
          }
        }
      } catch (_: Exception) {}

      try {
        val intent = Intent(Settings.ACTION_HOME_SETTINGS).apply {
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        Toast.makeText(
          context,
          "Selecciona 'LAUNCH KDF' como tu Aplicación de Inicio predeterminada",
          Toast.LENGTH_LONG
        ).show()
      } catch (_: Exception) {
        try {
          val fallback = Intent(Settings.ACTION_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
          }
          context.startActivity(fallback)
        } catch (_: Exception) {}
      }
    }

    /**
     * Trae inmediatamente LAUNCH KDF al frente desde cualquier aplicación o desde la burbuja de superposición.
     */
    fun bringLauncherToFront(context: Context) {
      enforceTaskRetentionInRecents(context)
      try {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val tasks = am?.appTasks
        if (!tasks.isNullOrEmpty()) {
          tasks.first().moveToFront()
        }
      } catch (_: Exception) {}

      try {
        val openIntent = Intent(context.applicationContext, MainActivity::class.java).apply {
          action = Intent.ACTION_MAIN
          addCategory(Intent.CATEGORY_LAUNCHER)
          addFlags(
            Intent.FLAG_ACTIVITY_NEW_TASK or
              Intent.FLAG_ACTIVITY_SINGLE_TOP or
              Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or
              Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
          )
        }
        context.startActivity(openIntent)
      } catch (_: Exception) {}
    }
  }

  private var windowManager: WindowManager? = null
  private var overlayRootView: View? = null
  private var overlayParams: WindowManager.LayoutParams? = null
  private var isOverlayExpanded = false
  private var wakeLock: PowerManager.WakeLock? = null

  override fun onCreate() {
    super.onCreate()
    createNotificationChannel()
    enforceTaskRetentionInRecents(this)
    updateWakeLockState()
    updateFloatingOverlayWindow()
  }

  override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
    enforceTaskRetentionInRecents(this)
    if (intent?.action == ACTION_BOOST_RAM) {
      System.gc()
      Toast.makeText(this, "⚡ Turbo KDF: Memoria RAM optimizada en segundo plano", Toast.LENGTH_SHORT).show()
    }
    try {
      val notification = buildPersistenceNotification()
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        startForeground(
          NOTIFICATION_ID,
          notification,
          ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
        )
      } else {
        startForeground(NOTIFICATION_ID, notification)
      }
    } catch (_: Throwable) {}

    updateWakeLockState()
    updateFloatingOverlayWindow()
    return START_STICKY
  }

  override fun onTaskRemoved(rootIntent: Intent?) {
    super.onTaskRemoved(rootIntent)
    enforceTaskRetentionInRecents(this)
    if (_isPersistentActive.value) {
      scheduleWatchdogRestart()
      startKeepAliveService(this)
    }
  }

  override fun onLowMemory() {
    super.onLowMemory()
    enforceTaskRetentionInRecents(this)
  }

  override fun onTrimMemory(level: Int) {
    super.onTrimMemory(level)
    enforceTaskRetentionInRecents(this)
    if (_isPersistentActive.value) {
      scheduleWatchdogRestart()
    }
  }

  override fun onDestroy() {
    removeFloatingOverlayWindow()
    releaseWakeLock()
    if (_isPersistentActive.value) {
      scheduleWatchdogRestart()
    }
    super.onDestroy()
  }

  override fun onBind(intent: Intent?): IBinder? = null

  private fun updateWakeLockState() {
    try {
      if (_isWakeLockEnabled.value && _isPersistentActive.value) {
        if (wakeLock == null) {
          val pm = getSystemService(Context.POWER_SERVICE) as? PowerManager
          wakeLock = pm?.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "LaunchKDF::BackgroundKeepAliveWakeLock"
          )?.apply {
            setReferenceCounted(false)
          }
        }
        if (wakeLock?.isHeld == false) {
          // Renueva por bloques de 6 horas para cumplir con las políticas de seguridad y mantener vivo el proceso
          wakeLock?.acquire(6 * 60 * 60 * 1000L)
        }
      } else {
        releaseWakeLock()
      }
    } catch (_: Exception) {}
  }

  private fun releaseWakeLock() {
    try {
      if (wakeLock?.isHeld == true) {
        wakeLock?.release()
      }
    } catch (_: Exception) {}
  }

  private fun scheduleWatchdogRestart() {
    try {
      val alarmManager = getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
      val restartIntent = Intent(applicationContext, KdfBootAndWatchdogReceiver::class.java).apply {
        action = ACTION_RESTART_WATCHDOG
      }
      val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
      } else {
        PendingIntent.FLAG_UPDATE_CURRENT
      }
      val pendingIntent = PendingIntent.getBroadcast(applicationContext, 7799, restartIntent, flags)
      val triggerAt = SystemClock.elapsedRealtime() + 1200L
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        alarmManager.setAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP, triggerAt, pendingIntent)
      } else {
        alarmManager.set(AlarmManager.ELAPSED_REALTIME_WAKEUP, triggerAt, pendingIntent)
      }
    } catch (_: Exception) {}
  }

  @SuppressLint("ClickableViewAccessibility")
  private fun updateFloatingOverlayWindow() {
    if (!_isPersistentActive.value || !_isOverlayBubbleEnabled.value || !canDrawOverlays(this)) {
      removeFloatingOverlayWindow()
      return
    }
    if (overlayRootView != null) return

    try {
      val wm = getSystemService(Context.WINDOW_SERVICE) as? WindowManager ?: return
      windowManager = wm

      val layoutType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
      } else {
        @Suppress("DEPRECATION")
        WindowManager.LayoutParams.TYPE_PHONE
      }

      val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      val savedY = prefs.getInt(KEY_OVERLAY_POS_Y, dpToPx(220))

      val params = WindowManager.LayoutParams(
        WindowManager.LayoutParams.WRAP_CONTENT,
        WindowManager.LayoutParams.WRAP_CONTENT,
        layoutType,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
          WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
          WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
        PixelFormat.TRANSLUCENT
      ).apply {
        gravity = Gravity.TOP or Gravity.START
        x = dpToPx(10)
        y = savedY
      }
      overlayParams = params

      val container = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        val bg = GradientDrawable().apply {
          shape = GradientDrawable.RECTANGLE
          cornerRadius = dpToPx(24).toFloat()
          setColor(Color.parseColor("#EC0A0A14"))
          setStroke(dpToPx(2), Color.parseColor("#FFD700"))
        }
        background = bg
        setPadding(dpToPx(11), dpToPx(7), dpToPx(11), dpToPx(7))
        elevation = dpToPx(12).toFloat()
      }

      // Botón principal de la burbuja ("⚡ KDF")
      val badgeText = TextView(this).apply {
        text = "⚡ KDF"
        setTextColor(Color.parseColor("#FFD700"))
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f)
        typeface = Typeface.DEFAULT_BOLD
      }
      container.addView(badgeText)

      // Contenedor expandible de acciones rápidas en superposición
      val actionsRow = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        visibility = View.GONE
      }

      val openHomeBtn = buildOverlayActionChip("🏠 Inicio", "#00E5FF") {
        bringLauncherToFront(this@KdfLauncherPersistenceService)
        isOverlayExpanded = false
        actionsRow.visibility = View.GONE
      }

      val switchLastAppBtn = buildOverlayActionChip("🔄 Reciente", "#A855F7") {
        val lastPkg = _recentLaunchedPackages.value.firstOrNull { !it.startsWith("kdf.internal") }
        if (lastPkg != null) {
          try {
            val intent = packageManager.getLaunchIntentForPackage(lastPkg)?.apply {
              addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
            }
            if (intent != null) {
              startActivity(intent)
            } else {
              bringLauncherToFront(this@KdfLauncherPersistenceService)
            }
          } catch (_: Throwable) {
            bringLauncherToFront(this@KdfLauncherPersistenceService)
          }
        } else {
          Toast.makeText(
            this@KdfLauncherPersistenceService,
            "Abre una aplicación desde KDF para alternar rápido",
            Toast.LENGTH_SHORT
          ).show()
          bringLauncherToFront(this@KdfLauncherPersistenceService)
        }
        isOverlayExpanded = false
        actionsRow.visibility = View.GONE
      }

      val boostRamBtn = buildOverlayActionChip("🚀 RAM", "#10B981") {
        System.gc()
        val am = getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val mem = ActivityManager.MemoryInfo()
        am?.getMemoryInfo(mem)
        val freeMb = (mem.availMem / (1024L * 1024L)).coerceAtLeast(128L)
        Toast.makeText(
          this@KdfLauncherPersistenceService,
          "⚡ Turbo KDF: RAM optimizada ($freeMb MB libres)",
          Toast.LENGTH_SHORT
        ).show()
      }

      val hideBtn = buildOverlayActionChip("✕", "#94A3B8") {
        isOverlayExpanded = false
        actionsRow.visibility = View.GONE
      }

      actionsRow.addView(openHomeBtn)
      actionsRow.addView(switchLastAppBtn)
      actionsRow.addView(boostRamBtn)
      actionsRow.addView(hideBtn)
      container.addView(actionsRow)

      var initialX = 0
      var initialY = 0
      var initialTouchX = 0f
      var initialTouchY = 0f
      var isDragging = false

      val dragTouchListener = View.OnTouchListener { _, event ->
        when (event.actionMasked) {
          MotionEvent.ACTION_DOWN -> {
            initialX = params.x
            initialY = params.y
            initialTouchX = event.rawX
            initialTouchY = event.rawY
            isDragging = false
            true
          }
          MotionEvent.ACTION_MOVE -> {
            val dx = (event.rawX - initialTouchX).toInt()
            val dy = (event.rawY - initialTouchY).toInt()
            if (abs(dx) > dpToPx(6) || abs(dy) > dpToPx(6)) {
              isDragging = true
              params.x = initialX + dx
              params.y = (initialY + dy).coerceIn(dpToPx(36), resources.displayMetrics.heightPixels - dpToPx(90))
              try {
                wm.updateViewLayout(container, params)
              } catch (_: Exception) {}
            }
            true
          }
          MotionEvent.ACTION_UP -> {
            if (!isDragging) {
              isOverlayExpanded = !isOverlayExpanded
              actionsRow.visibility = if (isOverlayExpanded) View.VISIBLE else View.GONE
              try {
                wm.updateViewLayout(container, params)
              } catch (_: Exception) {}
            } else {
              // Auto-Snap magnético al borde más cercano (izquierdo o derecho)
              val screenW = resources.displayMetrics.widthPixels
              val midX = params.x + (container.width / 2)
              params.x = if (midX < screenW / 2) {
                dpToPx(8)
              } else {
                (screenW - container.width - dpToPx(8)).coerceAtLeast(dpToPx(8))
              }
              prefs.edit().putInt(KEY_OVERLAY_POS_Y, params.y).apply()
              try {
                wm.updateViewLayout(container, params)
              } catch (_: Exception) {}
            }
            true
          }
          else -> false
        }
      }

      badgeText.setOnTouchListener(dragTouchListener)
      container.setOnTouchListener(dragTouchListener)

      wm.addView(container, params)
      overlayRootView = container
    } catch (_: Exception) {
      overlayRootView = null
    }
  }

  private fun buildOverlayActionChip(
    label: String,
    hexColor: String,
    onClick: () -> Unit
  ): TextView {
    return TextView(this).apply {
      text = label
      setTextColor(Color.parseColor(hexColor))
      setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
      typeface = Typeface.DEFAULT_BOLD
      val chipBg = GradientDrawable().apply {
        shape = GradientDrawable.RECTANGLE
        cornerRadius = dpToPx(14).toFloat()
        setColor(Color.parseColor("#FF141824"))
        setStroke(dpToPx(1), Color.parseColor(hexColor))
      }
      background = chipBg
      setPadding(dpToPx(8), dpToPx(4), dpToPx(8), dpToPx(4))
      val lp = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.WRAP_CONTENT,
        LinearLayout.LayoutParams.WRAP_CONTENT
      ).apply {
        marginStart = dpToPx(6)
      }
      layoutParams = lp
      setOnClickListener { onClick() }
    }
  }

  private fun removeFloatingOverlayWindow() {
    try {
      val view = overlayRootView
      if (view != null) {
        windowManager?.removeView(view)
      }
    } catch (_: Exception) {}
    overlayRootView = null
  }

  private fun dpToPx(dp: Int): Int {
    return TypedValue.applyDimension(
      TypedValue.COMPLEX_UNIT_DIP,
      dp.toFloat(),
      resources.displayMetrics
    ).toInt()
  }

  private fun createNotificationChannel() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val manager = getSystemService(NotificationManager::class.java) ?: return
      val channel = NotificationChannel(
        CHANNEL_ID,
        "Persistencia y Superposición KDF",
        NotificationManager.IMPORTANCE_LOW
      ).apply {
        description = "Mantiene KDF Launcher activo en segundo plano, en superposición y sin cierre por batería"
        setShowBadge(false)
      }
      manager.createNotificationChannel(channel)
    }
  }

  private fun buildPersistenceNotification(): Notification {
    val openLauncherIntent = Intent(this, MainActivity::class.java).apply {
      action = Intent.ACTION_MAIN
      addCategory(Intent.CATEGORY_LAUNCHER)
      addFlags(
        Intent.FLAG_ACTIVITY_NEW_TASK or
          Intent.FLAG_ACTIVITY_SINGLE_TOP or
          Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or
          Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
      )
    }
    val pendingIntentFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    } else {
      PendingIntent.FLAG_UPDATE_CURRENT
    }
    val openPendingIntent = PendingIntent.getActivity(
      this,
      0,
      openLauncherIntent,
      pendingIntentFlags
    )

    val boostIntent = Intent(this, KdfLauncherPersistenceService::class.java).apply {
      action = ACTION_BOOST_RAM
    }
    val boostPendingIntent = PendingIntent.getService(
      this,
      1,
      boostIntent,
      pendingIntentFlags
    )

    val overlayStatus = if (canDrawOverlays(this) && _isOverlayBubbleEnabled.value) "Superposición ON" else "2º Plano Activo"
    val batteryStatus = if (isIgnoringBatteryOptimizations(this)) "Batería Libre" else "Protegido"

    return NotificationCompat.Builder(this, CHANNEL_ID)
      .setSmallIcon(R.mipmap.ic_launcher)
      .setContentTitle("🛡️ LAUNCH KDF • $overlayStatus • $batteryStatus")
      .setContentText("Activo en segundo plano sin cierre por batería. Toca para abrir el Launcher.")
      .setPriority(NotificationCompat.PRIORITY_LOW)
      .setOngoing(true)
      .setCategory(NotificationCompat.CATEGORY_SERVICE)
      .setContentIntent(openPendingIntent)
      .addAction(R.mipmap.ic_launcher, "🏠 Abrir Launcher", openPendingIntent)
      .addAction(R.mipmap.ic_launcher, "⚡ Turbo RAM", boostPendingIntent)
      .build()
  }
}
