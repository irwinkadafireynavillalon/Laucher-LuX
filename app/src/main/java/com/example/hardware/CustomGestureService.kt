package com.example.hardware

import android.content.Context
import android.os.Build
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Transform
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.audio.KdfAudioToneManager
import com.example.ui.theme.LauncherMode
import com.example.ui.theme.LuxuryThemePreset
import com.example.ui.theme.UiThemeController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Patrones de gestos deslizantes soportados por el motor de reconocimiento KDF.
 */
enum class SwipePattern(
  val id: String,
  val displayName: String,
  val symbol: String,
  val strokeDescription: String,
  val isCompound: Boolean = false
) {
  SWIPE_UP("swipe_up", "Deslizar Arriba", "↑", "Deslizamiento vertical ascendente"),
  SWIPE_DOWN("swipe_down", "Deslizar Abajo", "↓", "Deslizamiento vertical descendente"),
  SWIPE_LEFT("swipe_left", "Deslizar Izquierda", "←", "Deslizamiento horizontal a la izquierda"),
  SWIPE_RIGHT("swipe_right", "Deslizar Derecha", "→", "Deslizamiento horizontal a la derecha"),
  SWIPE_UP_RIGHT("swipe_up_right", "Diagonal Arriba-Derecha", "↗", "Trazo diagonal hacia arriba a la derecha"),
  SWIPE_DOWN_RIGHT("swipe_down_right", "Diagonal Abajo-Derecha", "↘", "Trazo diagonal hacia abajo a la derecha"),
  SWIPE_UP_LEFT("swipe_up_left", "Diagonal Arriba-Izquierda", "↖", "Trazo diagonal hacia arriba a la izquierda"),
  SWIPE_DOWN_LEFT("swipe_down_left", "Diagonal Abajo-Izquierda", "↙", "Trazo diagonal hacia abajo a la izquierda"),
  PATTERN_V_SHAPE("pattern_v_shape", "Patrón en V", "∨", "Trazo continuo en cuña descendente y ascendente", true),
  PATTERN_Z_SHAPE("pattern_z_shape", "Patrón en Z", "Z", "Trazo en zigzag: derecha, diagonal y derecha", true),
  PATTERN_L_SHAPE("pattern_l_shape", "Patrón en L", "L", "Trazo descendente y giro a la derecha", true),
  PATTERN_CARET("pattern_caret", "Patrón en Pico (^)", "∧", "Trazo ascendente diagonal y caída simétrica", true),
  PATTERN_U_SHAPE("pattern_u_shape", "Patrón en U", "U", "Trazo en herradura: abajo, derecha y arriba", true),
  PATTERN_CIRCLE_CW("pattern_circle_cw", "Giro Circular", "↻", "Trazado circular horario continuo", true),
  DOUBLE_SWIPE_UP("double_swipe_up", "Doble Swipe Arriba", "⇈", "Dos deslizamientos rápidos sucesivos hacia arriba", true),
  DOUBLE_SWIPE_DOWN("double_swipe_down", "Doble Swipe Abajo", "⇊", "Dos deslizamientos rápidos sucesivos hacia abajo", true)
}

/**
 * Acciones asignables a cualquier gesto de deslizamiento.
 */
enum class GestureAction(
  val id: String,
  val title: String,
  val subtitle: String,
  val icon: ImageVector
) {
  OPEN_DASHBOARD(
    id = "open_dashboard",
    title = "Abrir Dashboard de Progreso & D3",
    subtitle = "Muestra el panel visual con gráficos de vocabulario y frecuencia diaria",
    icon = Icons.Default.Analytics
  ),
  TOGGLE_THEME(
    id = "toggle_theme",
    title = "Alternar Siguiente Tema KDF",
    subtitle = "Cambia inmediatamente entre los 10 temas de lujo personalizables",
    icon = Icons.Default.Palette
  ),
  OPEN_THEME_SELECTOR(
    id = "open_theme_selector",
    title = "Abrir Selector de 10 Temas",
    subtitle = "Despliega la maqueta interactiva y el catálogo de personalización",
    icon = Icons.Default.ColorLens
  ),
  TOGGLE_LAUNCHER_MODE(
    id = "toggle_launcher_mode",
    title = "Alternar Modo (KDF / Android / iOS)",
    subtitle = "Cambia el diseño entre Estilo KDF, Estilo android y Estilo iOS",
    icon = Icons.Default.Transform
  ),
  TRIGGER_RAM_BOOST(
    id = "trigger_ram_boost",
    title = "Liberar RAM & Acelerar Hardware",
    subtitle = "Limpia la memoria caché y optimiza hilos con el motor de aceleración",
    icon = Icons.Default.Speed
  ),
  TOGGLE_NOTIFICATION_BAR(
    id = "toggle_notification_bar",
    title = "Mostrar/Ocultar Barra Notificaciones",
    subtitle = "Alterna la barra superior con alertas dinámicas y telemetría",
    icon = Icons.Default.Notifications
  ),
  OPEN_DEVICE_SHIELD(
    id = "open_device_shield",
    title = "Abrir Escudo de Seguridad KDF",
    subtitle = "Abre el panel de autocuración, diagnóstico y protección",
    icon = Icons.Default.Shield
  ),
  OPEN_VOICE_AI(
    id = "open_voice_ai",
    title = "Abrir Asistente de Voz IA",
    subtitle = "Inicia la conversación en vivo con sintetizador de voz KDF",
    icon = Icons.Default.GraphicEq
  ),
  OPEN_ORCHESTRATOR(
    id = "open_orchestrator",
    title = "Abrir Orquestador & Generador",
    subtitle = "Accede a la generación visual y ejecución de tareas complejas",
    icon = Icons.Default.Hub
  ),
  PLAY_4K_ALERT_SOUND(
    id = "play_4k_alert_sound",
    title = "Reproducir Tono Notificación 4K",
    subtitle = "Emite el tono sintetizado en ultra alta fidelidad configurado",
    icon = Icons.Default.VolumeUp
  ),
  OPEN_SETTINGS(
    id = "open_settings",
    title = "Abrir Ajustes del Sistema",
    subtitle = "Acceso directo a la configuración completa del launcher",
    icon = Icons.Default.Settings
  ),
  OPEN_HISTORY(
    id = "open_history",
    title = "Abrir Historial de Sesiones",
    subtitle = "Consulta sesiones archivadas y registro de aprendizaje",
    icon = Icons.Default.History
  ),
  NONE(
    id = "none",
    title = "Sin Acción Asignada",
    subtitle = "No ejecuta ninguna acción al detectar este trazo",
    icon = Icons.Default.Block
  )
}

/**
 * Asociación individual de un patrón a una acción.
 */
data class GestureMapping(
  val pattern: SwipePattern,
  val action: GestureAction,
  val isEnabled: Boolean = true
)

/**
 * Evento emitido al detectar y ejecutar exitosamente un gesto.
 */
data class GestureFeedbackEvent(
  val pattern: SwipePattern,
  val action: GestureAction,
  val message: String,
  val timestamp: Long = System.currentTimeMillis()
)

/**
 * Callbacks provistos por la UI raíz (MainActivity / KdfLauncherScreen)
 * para despachar las transiciones de pantalla y acciones del sistema.
 */
data class GestureActionDispatcher(
  val onOpenDashboard: () -> Unit = {},
  val onOpenThemeSelector: () -> Unit = {},
  val onOpenThemeStudio: () -> Unit = {},
  val onOpenDeviceShield: () -> Unit = {},
  val onOpenVoiceAi: () -> Unit = {},
  val onOpenOrchestrator: () -> Unit = {},
  val onOpenSettings: () -> Unit = {},
  val onOpenHistory: () -> Unit = {},
  val onRamBoost: () -> Unit = {}
)

/**
 * Servicio Central de Reconocimiento de Gestos KDF.
 * Procesa vectores de desplazamiento táctil, identifica patrones continuos
 * y despacha las acciones mapeadas por el usuario.
 */
object CustomGestureService {
  private const val PREFS_NAME = "kdf_custom_gesture_prefs"

  // Estado del servicio
  private val _isServiceEnabled = MutableStateFlow(true)
  val isServiceEnabled = _isServiceEnabled.asStateFlow()

  private val _mappings = MutableStateFlow<List<GestureMapping>>(defaultMappings())
  val mappings = _mappings.asStateFlow()

  private val _sensitivity = MutableStateFlow(1.0f) // 0.6f (baja) a 1.4f (alta)
  val sensitivity = _sensitivity.asStateFlow()

  private val _minSwipeDistanceDp = MutableStateFlow(50f)
  val minSwipeDistanceDp = _minSwipeDistanceDp.asStateFlow()

  private val _hapticFeedback = MutableStateFlow(true)
  val hapticFeedback = _hapticFeedback.asStateFlow()

  private val _audioFeedback = MutableStateFlow(true)
  val audioFeedback = _audioFeedback.asStateFlow()

  private val _showHudPill = MutableStateFlow(true)
  val showHudPill = _showHudPill.asStateFlow()

  private val _lastDetectedEvent = MutableStateFlow<GestureFeedbackEvent?>(null)
  val lastDetectedEvent = _lastDetectedEvent.asStateFlow()

  // Tracking para doble swipe rápido
  private var lastSwipePattern: SwipePattern? = null
  private var lastSwipeTimeMs = 0L

  /**
   * Mapeo de fábrica predeterminado con acciones lógicas y ergonómicas.
   */
  fun defaultMappings(): List<GestureMapping> {
    return listOf(
      GestureMapping(SwipePattern.SWIPE_UP, GestureAction.OPEN_DASHBOARD),
      GestureMapping(SwipePattern.SWIPE_DOWN_RIGHT, GestureAction.TOGGLE_THEME),
      GestureMapping(SwipePattern.PATTERN_V_SHAPE, GestureAction.OPEN_DASHBOARD),
      GestureMapping(SwipePattern.PATTERN_Z_SHAPE, GestureAction.TOGGLE_THEME),
      GestureMapping(SwipePattern.SWIPE_LEFT, GestureAction.OPEN_THEME_SELECTOR),
      GestureMapping(SwipePattern.SWIPE_RIGHT, GestureAction.OPEN_VOICE_AI),
      GestureMapping(SwipePattern.SWIPE_DOWN, GestureAction.TRIGGER_RAM_BOOST),
      GestureMapping(SwipePattern.PATTERN_L_SHAPE, GestureAction.TOGGLE_LAUNCHER_MODE),
      GestureMapping(SwipePattern.PATTERN_U_SHAPE, GestureAction.OPEN_DEVICE_SHIELD),
      GestureMapping(SwipePattern.PATTERN_CARET, GestureAction.OPEN_SETTINGS),
      GestureMapping(SwipePattern.PATTERN_CIRCLE_CW, GestureAction.PLAY_4K_ALERT_SOUND),
      GestureMapping(SwipePattern.SWIPE_UP_LEFT, GestureAction.OPEN_ORCHESTRATOR),
      GestureMapping(SwipePattern.DOUBLE_SWIPE_UP, GestureAction.TOGGLE_NOTIFICATION_BAR),
      GestureMapping(SwipePattern.DOUBLE_SWIPE_DOWN, GestureAction.TRIGGER_RAM_BOOST),
      GestureMapping(SwipePattern.SWIPE_UP_RIGHT, GestureAction.OPEN_SETTINGS),
      GestureMapping(SwipePattern.SWIPE_DOWN_LEFT, GestureAction.OPEN_HISTORY)
    )
  }

  /**
   * Carga la configuración de gestos desde SharedPreferences.
   */
  fun loadFromPreferences(context: Context) {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    _isServiceEnabled.value = prefs.getBoolean("service_enabled", true)
    _sensitivity.value = prefs.getFloat("sensitivity", 1.0f)
    _minSwipeDistanceDp.value = prefs.getFloat("min_distance_dp", 50f)
    _hapticFeedback.value = prefs.getBoolean("haptic_feedback", true)
    _audioFeedback.value = prefs.getBoolean("audio_feedback", true)
    _showHudPill.value = prefs.getBoolean("show_hud_pill", true)

    val currentDefaults = defaultMappings()
    val loaded = currentDefaults.map { defaultMap ->
      val actionId = prefs.getString("action_${defaultMap.pattern.id}", defaultMap.action.id)
      val enabled = prefs.getBoolean("enabled_${defaultMap.pattern.id}", defaultMap.isEnabled)
      val action = GestureAction.entries.find { it.id == actionId } ?: defaultMap.action
      GestureMapping(defaultMap.pattern, action, enabled)
    }
    _mappings.value = loaded
  }

  /**
   * Guarda las asignaciones y preferencias.
   */
  private fun saveToPreferences(context: Context) {
    val editor = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
    editor.putBoolean("service_enabled", _isServiceEnabled.value)
    editor.putFloat("sensitivity", _sensitivity.value)
    editor.putFloat("min_distance_dp", _minSwipeDistanceDp.value)
    editor.putBoolean("haptic_feedback", _hapticFeedback.value)
    editor.putBoolean("audio_feedback", _audioFeedback.value)
    editor.putBoolean("show_hud_pill", _showHudPill.value)

    _mappings.value.forEach { map ->
      editor.putString("action_${map.pattern.id}", map.action.id)
      editor.putBoolean("enabled_${map.pattern.id}", map.isEnabled)
    }
    editor.apply()
  }

  fun updateServiceEnabled(context: Context, enabled: Boolean) {
    _isServiceEnabled.value = enabled
    saveToPreferences(context)
  }

  fun updateSensitivity(context: Context, value: Float) {
    _sensitivity.value = value.coerceIn(0.5f, 1.5f)
    saveToPreferences(context)
  }

  fun updateMinSwipeDistance(context: Context, value: Float) {
    _minSwipeDistanceDp.value = value.coerceIn(30f, 120f)
    saveToPreferences(context)
  }

  fun updateHapticFeedback(context: Context, enabled: Boolean) {
    _hapticFeedback.value = enabled
    saveToPreferences(context)
  }

  fun updateAudioFeedback(context: Context, enabled: Boolean) {
    _audioFeedback.value = enabled
    saveToPreferences(context)
  }

  fun updateShowHudPill(context: Context, enabled: Boolean) {
    _showHudPill.value = enabled
    saveToPreferences(context)
  }

  fun assignAction(context: Context, pattern: SwipePattern, action: GestureAction) {
    _mappings.value = _mappings.value.map {
      if (it.pattern == pattern) it.copy(action = action) else it
    }
    saveToPreferences(context)
  }

  fun togglePatternEnabled(context: Context, pattern: SwipePattern) {
    _mappings.value = _mappings.value.map {
      if (it.pattern == pattern) it.copy(isEnabled = !it.isEnabled) else it
    }
    saveToPreferences(context)
  }

  fun resetToDefaults(context: Context) {
    _mappings.value = defaultMappings()
    saveToPreferences(context)
  }

  /**
   * Algoritmo de reconocimiento: analiza una secuencia de coordenadas táctiles (List<Offset>)
   * y determina si concuerda con un patrón geométrico o deslizamiento direccional.
   */
  fun recognizeStroke(points: List<Offset>, displayDensity: Float): SwipePattern? {
    if (points.size < 4) return null

    val start = points.first()
    val end = points.last()
    val totalDx = end.x - start.x
    val totalDy = end.y - start.y
    val directDistancePx = sqrt(totalDx * totalDx + totalDy * totalDy)

    val minDistancePx = _minSwipeDistanceDp.value * displayDensity * (1.0f / _sensitivity.value)
    var pathLengthPx = 0f
    for (i in 0 until points.size - 1) {
      val p1 = points[i]
      val p2 = points[i + 1]
      pathLengthPx += sqrt((p2.x - p1.x) * (p2.x - p1.x) + (p2.y - p1.y) * (p2.y - p1.y))
    }

    if (pathLengthPx < minDistancePx * 0.75f) return null

    // 1. Análisis de curvatura / giro circular
    val circularity = detectCircleGesture(points)
    if (circularity) {
      return checkDoubleSwipe(SwipePattern.PATTERN_CIRCLE_CW)
    }

    // 2. Detección de vértices (cambios significativos de dirección para V, L, Z, U, ^)
    val cornerPattern = detectCompoundStroke(points, directDistancePx, pathLengthPx)
    if (cornerPattern != null) {
      return checkDoubleSwipe(cornerPattern)
    }

    // 3. Deslizamientos unilineales (cardinales o diagonales)
    if (directDistancePx >= minDistancePx) {
      val angleRad = atan2(totalDy, totalDx)
      val angleDeg = Math.toDegrees(angleRad.toDouble()).toFloat()

      val singlePattern = when {
        // Derecha (-22.5° a +22.5°)
        angleDeg in -22.5f..22.5f -> SwipePattern.SWIPE_RIGHT
        // Diagonal Abajo-Derecha (+22.5° a +67.5°)
        angleDeg in 22.5f..67.5f -> SwipePattern.SWIPE_DOWN_RIGHT
        // Abajo (+67.5° a +112.5°)
        angleDeg in 67.5f..112.5f -> SwipePattern.SWIPE_DOWN
        // Diagonal Abajo-Izquierda (+112.5° a +157.5°)
        angleDeg in 112.5f..157.5f -> SwipePattern.SWIPE_DOWN_LEFT
        // Izquierda (+157.5° a 180° o -180° a -157.5°)
        angleDeg >= 157.5f || angleDeg <= -157.5f -> SwipePattern.SWIPE_LEFT
        // Diagonal Arriba-Izquierda (-157.5° a -112.5°)
        angleDeg in -157.5f..-112.5f -> SwipePattern.SWIPE_UP_LEFT
        // Arriba (-112.5° a -67.5°)
        angleDeg in -112.5f..-67.5f -> SwipePattern.SWIPE_UP
        // Diagonal Arriba-Derecha (-67.5° a -22.5°)
        angleDeg in -67.5f..-22.5f -> SwipePattern.SWIPE_UP_RIGHT
        else -> null
      }

      if (singlePattern != null) {
        return checkDoubleSwipe(singlePattern)
      }
    }

    return null
  }

  /**
   * Verifica si el patrón recibido constituye un doble deslizamiento consecutivo
   * en la misma dirección dentro de una ventana de 450ms.
   */
  private fun checkDoubleSwipe(pattern: SwipePattern): SwipePattern {
    val now = SystemClock.uptimeMillis()
    val isQuickSuccession = (lastSwipePattern == pattern) && (now - lastSwipeTimeMs < 450L)

    lastSwipePattern = pattern
    lastSwipeTimeMs = now

    if (isQuickSuccession) {
      return when (pattern) {
        SwipePattern.SWIPE_UP -> SwipePattern.DOUBLE_SWIPE_UP
        SwipePattern.SWIPE_DOWN -> SwipePattern.DOUBLE_SWIPE_DOWN
        else -> pattern
      }
    }
    return pattern
  }

  /**
   * Detecta trazos continuos compuestos (V, Z, L, U, Pico ^).
   */
  private fun detectCompoundStroke(points: List<Offset>, directDist: Float, pathLength: Float): SwipePattern? {
    if (pathLength < 80f) return null

    // Buscamos puntos de inflexión con cambio angular
    val step = (points.size / 6).coerceAtLeast(1)
    val sampled = mutableListOf<Offset>()
    for (i in points.indices step step) {
      sampled.add(points[i])
    }
    if (sampled.last() != points.last()) {
      sampled.add(points.last())
    }

    if (sampled.size < 3) return null

    val start = sampled.first()
    val mid = sampled[sampled.size / 2]
    val end = sampled.last()

    // 1. Patrón en V: desciende en diagonal y asciende en diagonal
    val dy1 = mid.y - start.y
    val dy2 = end.y - mid.y
    val dx1 = mid.x - start.x
    val dx2 = end.x - mid.x

    if (dy1 > 35f && dy2 < -35f && dx1 > -15f && dx2 > -15f) {
      return SwipePattern.PATTERN_V_SHAPE
    }

    // 2. Patrón en Pico (^): asciende y desciende
    if (dy1 < -35f && dy2 > 35f && dx1 > -15f && dx2 > -15f) {
      return SwipePattern.PATTERN_CARET
    }

    // 3. Patrón en L: desciende predominantemente y luego va hacia la derecha
    if (dy1 > 40f && kotlin.math.abs(dx1) < dy1 * 0.7f && dx2 > 40f && kotlin.math.abs(dy2) < dx2 * 0.7f) {
      return SwipePattern.PATTERN_L_SHAPE
    }

    // 4. Patrón en U: desciende, horizontal derecha, asciende
    if (sampled.size >= 4) {
      val pQuarter = sampled[sampled.size / 4]
      val pThreeQuarter = sampled[sampled.size * 3 / 4]
      if (pQuarter.y - start.y > 30f && end.y - pThreeQuarter.y < -30f && end.x - start.x > 30f) {
        return SwipePattern.PATTERN_U_SHAPE
      }
    }

    // 5. Patrón en Z: derecha, diagonal descendente izquierda, derecha
    if (sampled.size >= 4) {
      val p1 = sampled[sampled.size / 3]
      val p2 = sampled[sampled.size * 2 / 3]
      val stroke1Dx = p1.x - start.x
      val stroke2Dx = p2.x - p1.x
      val stroke2Dy = p2.y - p1.y
      val stroke3Dx = end.x - p2.x

      if (stroke1Dx > 30f && stroke2Dx < -20f && stroke2Dy > 30f && stroke3Dx > 30f) {
        return SwipePattern.PATTERN_Z_SHAPE
      }
    }

    return null
  }

  /**
   * Detecta si el trazado conforma un giro circular o elíptico en sentido horario.
   */
  private fun detectCircleGesture(points: List<Offset>): Boolean {
    if (points.size < 12) return false

    var centerX = 0f
    var centerY = 0f
    points.forEach {
      centerX += it.x
      centerY += it.y
    }
    centerX /= points.size
    centerY /= points.size

    var angleSum = 0.0
    for (i in 0 until points.size - 1) {
      val a1 = atan2((points[i].y - centerY).toDouble(), (points[i].x - centerX).toDouble())
      val a2 = atan2((points[i + 1].y - centerY).toDouble(), (points[i + 1].x - centerX).toDouble())
      var diff = a2 - a1
      while (diff < -PI) diff += 2 * PI
      while (diff > PI) diff -= 2 * PI
      angleSum += diff
    }

    val startEndDist = sqrt((points.last().x - points.first().x) * (points.last().x - points.first().x) +
      (points.last().y - points.first().y) * (points.last().y - points.first().y))

    // Sentido horario: angleSum entre 4.5 y 8.0 rad (~360°)
    return angleSum > 4.2 && angleSum < 8.2 && startEndDist < 140f
  }

  /**
   * Despacha y ejecuta la acción asignada a un patrón.
   */
  fun dispatchGesture(
    context: Context,
    pattern: SwipePattern,
    dispatcher: GestureActionDispatcher,
    coroutineScope: CoroutineScope
  ): Boolean {
    if (!_isServiceEnabled.value) return false

    val mapping = _mappings.value.find { it.pattern == pattern } ?: return false
    if (!mapping.isEnabled || mapping.action == GestureAction.NONE) return false

    // 1. Respuesta Háptica
    if (_hapticFeedback.value) {
      triggerHaptic(context)
    }

    // 2. Respuesta Sonora 4K
    if (_audioFeedback.value) {
      coroutineScope.launch(Dispatchers.Default) {
        val tone = KdfAudioToneManager.TONES.find { it.id == "android_pop_4k" }
          ?: KdfAudioToneManager.TONES.first()
        KdfAudioToneManager.previewTone(context, tone, coroutineScope)
      }
    }

    // 3. Ejecutar acción asignada
    val action = mapping.action
    var executionMessage = "Gesto ${pattern.symbol} ejecutó: ${action.title}"

    when (action) {
      GestureAction.OPEN_DASHBOARD -> {
        dispatcher.onOpenDashboard()
      }
      GestureAction.TOGGLE_THEME -> {
        val nextPreset = UiThemeController.toggleNextTheme(context)
        executionMessage = "Tema cambiado a: ${nextPreset.name}"
      }
      GestureAction.OPEN_THEME_SELECTOR -> {
        dispatcher.onOpenThemeSelector()
      }
      GestureAction.TOGGLE_LAUNCHER_MODE -> {
        val nextMode = UiThemeController.toggleNextLauncherMode(context)
        executionMessage = "Estilo cambiado a: ${nextMode.label}"
      }
      GestureAction.TRIGGER_RAM_BOOST -> {
        System.gc()
        dispatcher.onRamBoost()
        executionMessage = "⚡ Hardware Acelerado y Caché RAM liberada"
      }
      GestureAction.TOGGLE_NOTIFICATION_BAR -> {
        val current = UiThemeController.showNotificationBar
        UiThemeController.updateShowNotificationBar(context, !current)
        executionMessage = if (!current) "Barra Notificaciones Activada" else "Barra Notificaciones Oculta"
      }
      GestureAction.OPEN_DEVICE_SHIELD -> {
        dispatcher.onOpenDeviceShield()
      }
      GestureAction.OPEN_VOICE_AI -> {
        dispatcher.onOpenVoiceAi()
      }
      GestureAction.OPEN_ORCHESTRATOR -> {
        dispatcher.onOpenOrchestrator()
      }
      GestureAction.PLAY_4K_ALERT_SOUND -> {
        coroutineScope.launch(Dispatchers.Default) {
          val activeId = UiThemeController.active4kNotificationToneId
          val tone = KdfAudioToneManager.TONES.find { it.id == activeId }
            ?: KdfAudioToneManager.TONES.first()
          KdfAudioToneManager.previewTone(context, tone, coroutineScope)
        }
        executionMessage = "Tono 4K reproducido"
      }
      GestureAction.OPEN_SETTINGS -> {
        dispatcher.onOpenSettings()
      }
      GestureAction.OPEN_HISTORY -> {
        dispatcher.onOpenHistory()
      }
      GestureAction.NONE -> {
        return false
      }
    }

    // 4. Actualizar estado del HUD
    if (_showHudPill.value) {
      _lastDetectedEvent.value = GestureFeedbackEvent(
        pattern = pattern,
        action = action,
        message = executionMessage
      )
    }

    return true
  }

  fun clearLastEvent() {
    _lastDetectedEvent.value = null
  }

  private fun triggerHaptic(context: Context) {
    try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        val vibrator = vibratorManager?.defaultVibrator
        vibrator?.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK))
      } else {
        @Suppress("DEPRECATION")
        val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
          vibrator?.vibrate(VibrationEffect.createOneShot(35, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
          @Suppress("DEPRECATION")
          vibrator?.vibrate(35)
        }
      }
    } catch (_: Exception) {
      // Ignorar si el dispositivo no soporta vibración
    }
  }
}
