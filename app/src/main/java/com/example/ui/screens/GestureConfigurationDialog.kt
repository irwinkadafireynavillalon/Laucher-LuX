package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Gesture
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.hardware.CustomGestureService
import com.example.hardware.GestureAction
import com.example.hardware.GestureActionDispatcher
import com.example.hardware.GestureMapping
import com.example.hardware.SwipePattern
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.MetalGold
import com.example.ui.theme.MetalPrimary
import com.example.ui.theme.MetalSecondary
import com.example.ui.theme.TextMain
import com.example.ui.theme.TextSub
import com.example.ui.theme.damaskBackground
import com.example.ui.theme.jewelButton

/**
 * Diálogo de Configuración del Servicio de Reconocimiento de Gestos Personalizados.
 * Permite mapear patrones de swipe (arriba, abajo, diagonales, V, Z, L, U) a acciones como
 * abrir el dashboard, alternar temas KDF, acelerar hardware, etc.
 */
@Composable
fun GestureConfigurationDialog(
  isOpen: Boolean,
  onDismiss: () -> Unit,
  dispatcher: GestureActionDispatcher = GestureActionDispatcher()
) {
  if (!isOpen) return

  val context = LocalContext.current
  val density = LocalDensity.current.density
  val coroutineScope = rememberCoroutineScope()

  val isEnabled by CustomGestureService.isServiceEnabled.collectAsStateWithLifecycle()
  val mappings by CustomGestureService.mappings.collectAsStateWithLifecycle()
  val sensitivity by CustomGestureService.sensitivity.collectAsStateWithLifecycle()
  val minDistanceDp by CustomGestureService.minSwipeDistanceDp.collectAsStateWithLifecycle()
  val haptic by CustomGestureService.hapticFeedback.collectAsStateWithLifecycle()
  val audio by CustomGestureService.audioFeedback.collectAsStateWithLifecycle()
  val showHud by CustomGestureService.showHudPill.collectAsStateWithLifecycle()

  var selectedTab by remember { mutableIntStateOf(0) }
  var patternToEditAction by remember { mutableStateOf<SwipePattern?>(null) }

  Dialog(onDismissRequest = onDismiss) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(640.dp)
        .shadow(24.dp, RoundedCornerShape(20.dp), ambientColor = MetalSecondary, spotColor = MetalGold)
        .clip(RoundedCornerShape(20.dp))
        .background(DarkSurfaceElevated)
        .damaskBackground()
        .border(
          width = 1.4.dp,
          brush = Brush.linearGradient(listOf(MetalGold, MetalSecondary, MetalPrimary)),
          shape = RoundedCornerShape(20.dp)
        )
        .testTag("gesture_configuration_dialog")
    ) {
      Column(modifier = Modifier.fillMaxSize()) {
        // Encabezado
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .background(DarkSurface)
            .padding(horizontal = 16.dp, vertical = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(Brush.radialGradient(listOf(MetalSecondary, MetalGold.copy(alpha = 0.8f)))),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Default.Gesture,
                contentDescription = null,
                tint = Color.Black,
                modifier = Modifier.size(20.dp)
              )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = "GESTOS PERSONALIZADOS",
                color = MetalGold,
                fontSize = 13.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.8.sp
              )
              Text(
                text = "Mapeo de Swipes & Patrones Continuos",
                color = TextSub,
                fontSize = 10.sp
              )
            }
          }

          IconButton(
            onClick = onDismiss,
            modifier = Modifier
              .size(30.dp)
              .jewelButton(cornerRadius = 8.dp)
              .testTag("close_gesture_dialog_button")
          ) {
            Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = MetalSecondary, modifier = Modifier.size(16.dp))
          }
        }

        // Interruptor maestro del servicio
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .background(DarkSurfaceElevated.copy(alpha = 0.95f))
            .padding(horizontal = 16.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = if (isEnabled) "Servicio de Gestos: ACTIVO" else "Servicio de Gestos: INACTIVO",
              color = if (isEnabled) MetalGold else TextSub,
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold
            )
            Text(
              text = "Reconoce trazos en pantalla completa y launcher",
              color = TextSub,
              fontSize = 9.sp
            )
          }

          Switch(
            checked = isEnabled,
            onCheckedChange = { CustomGestureService.updateServiceEnabled(context, it) },
            colors = SwitchDefaults.colors(checkedThumbColor = MetalGold, checkedTrackColor = MetalSecondary)
          )
        }

        // Selector de Pestañas
        TabRow(
          selectedTabIndex = selectedTab,
          containerColor = DarkSurface,
          contentColor = MetalSecondary,
          indicator = { tabPositions ->
            TabRowDefaults.SecondaryIndicator(
              Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
              color = MetalGold,
              height = 2.5.dp
            )
          }
        ) {
          Tab(
            selected = selectedTab == 0,
            onClick = { selectedTab = 0 },
            text = {
              Text(
                text = "Mapeo (${mappings.size})",
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = if (selectedTab == 0) MetalGold else TextSub
              )
            }
          )
          Tab(
            selected = selectedTab == 1,
            onClick = { selectedTab = 1 },
            text = {
              Text(
                text = "Lienzo de Pruebas",
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = if (selectedTab == 1) MetalGold else TextSub
              )
            }
          )
          Tab(
            selected = selectedTab == 2,
            onClick = { selectedTab = 2 },
            text = {
              Text(
                text = "Ajustes",
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = if (selectedTab == 2) MetalGold else TextSub
              )
            }
          )
        }

        HorizontalDivider(color = MetalPrimary.copy(alpha = 0.3f), thickness = 0.8.dp)

        // Contenido de la pestaña
        Box(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
        ) {
          when (selectedTab) {
            0 -> GestureMappingListTab(
              mappings = mappings,
              onTogglePattern = { CustomGestureService.togglePatternEnabled(context, it) },
              onSelectActionToEdit = { patternToEditAction = it }
            )
            1 -> GestureTestCanvasTab(
              density = density,
              mappings = mappings,
              dispatcher = dispatcher
            )
            2 -> GestureSettingsTab(
              sensitivity = sensitivity,
              minDistanceDp = minDistanceDp,
              haptic = haptic,
              audio = audio,
              showHud = showHud,
              onUpdateSensitivity = { CustomGestureService.updateSensitivity(context, it) },
              onUpdateMinDistance = { CustomGestureService.updateMinSwipeDistance(context, it) },
              onUpdateHaptic = { CustomGestureService.updateHapticFeedback(context, it) },
              onUpdateAudio = { CustomGestureService.updateAudioFeedback(context, it) },
              onUpdateShowHud = { CustomGestureService.updateShowHudPill(context, it) },
              onResetDefaults = { CustomGestureService.resetToDefaults(context) }
            )
          }
        }
      }

      // Menú / Modal para elegir acción asignada
      patternToEditAction?.let { pattern ->
        ActionPickerModal(
          pattern = pattern,
          currentAction = mappings.find { it.pattern == pattern }?.action ?: GestureAction.NONE,
          onSelectAction = { newAction ->
            CustomGestureService.assignAction(context, pattern, newAction)
            patternToEditAction = null
          },
          onDismiss = { patternToEditAction = null }
        )
      }
    }
  }
}

/**
 * Pestaña 0: Lista completa de mapeos de gestos con switch y selector de acción.
 */
@Composable
private fun GestureMappingListTab(
  mappings: List<GestureMapping>,
  onTogglePattern: (SwipePattern) -> Unit,
  onSelectActionToEdit: (SwipePattern) -> Unit
) {
  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .padding(12.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp)
  ) {
    items(mappings, key = { it.pattern.id }) { mapping ->
      val pattern = mapping.pattern
      val action = mapping.action

      Card(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(12.dp))
          .border(
            width = 0.8.dp,
            color = if (mapping.isEnabled) MetalSecondary.copy(alpha = 0.5f) else Color.DarkGray,
            shape = RoundedCornerShape(12.dp)
          ),
        colors = CardDefaults.cardColors(containerColor = DarkSurface.copy(alpha = 0.9f))
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(10.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          // Insignia del símbolo de trazo
          Box(
            modifier = Modifier
              .size(36.dp)
              .clip(CircleShape)
              .background(
                if (mapping.isEnabled) {
                  Brush.linearGradient(listOf(MetalGold, MetalSecondary))
                } else {
                  Brush.linearGradient(listOf(Color.Gray, Color.DarkGray))
                }
              ),
            contentAlignment = Alignment.Center
          ) {
            Text(
              text = pattern.symbol,
              color = Color.Black,
              fontWeight = FontWeight.Black,
              fontSize = 18.sp
            )
          }

          Spacer(modifier = Modifier.width(10.dp))

          // Nombre del patrón y acción asignada
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = pattern.displayName,
              color = if (mapping.isEnabled) TextMain else TextSub.copy(alpha = 0.6f),
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold
            )
            Text(
              text = pattern.strokeDescription,
              color = TextSub,
              fontSize = 9.sp,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Botón interactivo para cambiar la acción
            Row(
              modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(MetalSecondary.copy(alpha = 0.15f))
                .border(0.6.dp, MetalSecondary.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                .clickable { onSelectActionToEdit(pattern) }
                .padding(horizontal = 6.dp, vertical = 3.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                imageVector = action.icon,
                contentDescription = null,
                tint = MetalGold,
                modifier = Modifier.size(12.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = action.title,
                color = MetalGold,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }
          }

          Spacer(modifier = Modifier.width(8.dp))

          // Switch de habilitación del patrón individual
          Switch(
            checked = mapping.isEnabled,
            onCheckedChange = { onTogglePattern(pattern) },
            colors = SwitchDefaults.colors(checkedThumbColor = MetalGold, checkedTrackColor = MetalSecondary)
          )
        }
      }
    }
  }
}

/**
 * Pestaña 1: Lienzo táctil interactivo para practicar y probar el reconocimiento
 * de gestos en tiempo real con estela neón.
 */
@Composable
private fun GestureTestCanvasTab(
  density: Float,
  mappings: List<GestureMapping>,
  dispatcher: GestureActionDispatcher
) {
  val context = LocalContext.current
  val coroutineScope = rememberCoroutineScope()

  val touchPoints = remember { mutableStateListOf<Offset>() }
  var recognizedPattern by remember { mutableStateOf<SwipePattern?>(null) }
  var recognizedAction by remember { mutableStateOf<GestureAction?>(null) }
  var strokeStatusMessage by remember { mutableStateOf("Desliza tu dedo en el recuadro para probar un gesto...") }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(12.dp)
  ) {
    // Encabezado informativo
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .background(DarkSurface, RoundedCornerShape(8.dp))
        .padding(8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.Draw, contentDescription = null, tint = MetalGold, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = "PADRÓN DE PRUEBAS INTERACTIVO",
          color = MetalGold,
          fontSize = 11.sp,
          fontWeight = FontWeight.Bold
        )
      }

      if (touchPoints.isNotEmpty()) {
        IconButton(
          onClick = {
            touchPoints.clear()
            recognizedPattern = null
            recognizedAction = null
            strokeStatusMessage = "Lienzo despejado. Traza un nuevo patrón."
          },
          modifier = Modifier.size(24.dp)
        ) {
          Icon(Icons.Default.Delete, contentDescription = "Limpiar", tint = TextSub, modifier = Modifier.size(15.dp))
        }
      }
    }

    Spacer(modifier = Modifier.height(8.dp))

    // Canvas interactivo para dibujar
    Box(
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth()
        .clip(RoundedCornerShape(14.dp))
        .background(Color(0xFF07050E))
        .border(1.2.dp, Brush.horizontalGradient(listOf(MetalGold, MetalSecondary)), RoundedCornerShape(14.dp))
        .pointerInput(Unit) {
          detectDragGestures(
            onDragStart = { offset ->
              touchPoints.clear()
              touchPoints.add(offset)
              recognizedPattern = null
              recognizedAction = null
              strokeStatusMessage = "Detectando trayectoria..."
            },
            onDrag = { change, _ ->
              change.consume()
              touchPoints.add(change.position)
            },
            onDragEnd = {
              if (touchPoints.size >= 4) {
                val detected = CustomGestureService.recognizeStroke(touchPoints.toList(), density)
                recognizedPattern = detected
                if (detected != null) {
                  val assigned = mappings.find { it.pattern == detected }?.action ?: GestureAction.NONE
                  recognizedAction = assigned
                  strokeStatusMessage = "¡Patrón Reconocido: ${detected.displayName}!"
                } else {
                  strokeStatusMessage = "Trazo demasiado corto o patrón no reconocido. Intenta con más amplitud."
                }
              }
            },
            onDragCancel = {
              touchPoints.clear()
              strokeStatusMessage = "Trazo cancelado."
            }
          )
        }
        .testTag("gesture_test_touch_canvas")
    ) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        if (touchPoints.size > 1) {
          val path = Path()
          path.moveTo(touchPoints.first().x, touchPoints.first().y)
          for (i in 1 until touchPoints.size) {
            path.lineTo(touchPoints[i].x, touchPoints[i].y)
          }

          // Resplandor exterior (glow)
          drawPath(
            path = path,
            color = MetalSecondary.copy(alpha = 0.45f),
            style = Stroke(width = 16f, cap = StrokeCap.Round, join = StrokeJoin.Round)
          )

          // Trazo central brillante
          drawPath(
            path = path,
            brush = Brush.linearGradient(listOf(MetalGold, MetalSecondary, MetalPrimary)),
            style = Stroke(width = 6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
          )

          // Punto inicial y final destacados
          drawCircle(
            color = MetalGold,
            radius = 7f,
            center = touchPoints.first()
          )
          drawCircle(
            color = Color.White,
            radius = 9f,
            center = touchPoints.last()
          )
        }
      }

      // Mensaje de ayuda centrado si el lienzo está vacío
      if (touchPoints.isEmpty()) {
        Column(
          modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center
        ) {
          Text(
            text = "Dibuja aquí cualquier trazo:",
            color = TextSub,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "↑ Swipe Arriba  |  ↘ Diagonal Abajo  |  ∨ Patrón V  |  Z Zigzag",
            color = MetalGold.copy(alpha = 0.8f),
            fontSize = 10.sp,
            textAlign = TextAlign.Center
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(8.dp))

    // Tarjeta de resultado de la prueba
    Card(
      modifier = Modifier.fillMaxWidth(),
      colors = CardDefaults.cardColors(containerColor = DarkSurfaceElevated),
      shape = RoundedCornerShape(10.dp)
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = strokeStatusMessage,
            color = if (recognizedPattern != null) MetalGold else TextMain,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
          )
          recognizedAction?.let { act ->
            Text(
              text = "Acción asignada: ${act.title}",
              color = TextSub,
              fontSize = 9.sp
            )
          }
        }

        // Botón para probar la ejecución real de la acción
        if (recognizedPattern != null && recognizedAction != null && recognizedAction != GestureAction.NONE) {
          Button(
            onClick = {
              recognizedPattern?.let { pat ->
                CustomGestureService.dispatchGesture(context, pat, dispatcher, coroutineScope)
              }
            },
            colors = ButtonDefaults.buttonColors(containerColor = MetalSecondary),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.testTag("test_execute_gesture_action_button")
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.Black, modifier = Modifier.size(14.dp))
              Spacer(modifier = Modifier.width(3.dp))
              Text("Ejecutar", color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
          }
        }
      }
    }
  }
}

/**
 * Pestaña 2: Ajustes de sensibilidad, distancia mínima, háptica y restablecimiento.
 */
@Composable
private fun GestureSettingsTab(
  sensitivity: Float,
  minDistanceDp: Float,
  haptic: Boolean,
  audio: Boolean,
  showHud: Boolean,
  onUpdateSensitivity: (Float) -> Unit,
  onUpdateMinDistance: (Float) -> Unit,
  onUpdateHaptic: (Boolean) -> Unit,
  onUpdateAudio: (Boolean) -> Unit,
  onUpdateShowHud: (Boolean) -> Unit,
  onResetDefaults: () -> Unit
) {
  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .padding(14.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        shape = RoundedCornerShape(10.dp)
      ) {
        Column(modifier = Modifier.padding(12.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text("Sensibilidad de Detección", color = TextMain, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(String.format("%.1fx", sensitivity), color = MetalGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
          }
          Slider(
            value = sensitivity,
            onValueChange = onUpdateSensitivity,
            valueRange = 0.5f..1.5f,
            steps = 9,
            colors = SliderDefaults.colors(thumbColor = MetalGold, activeTrackColor = MetalSecondary)
          )
          Text(
            text = "Valores altos permiten detectar swipes más veloces con menor esfuerzo.",
            color = TextSub,
            fontSize = 9.sp
          )
        }
      }
    }

    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        shape = RoundedCornerShape(10.dp)
      ) {
        Column(modifier = Modifier.padding(12.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text("Distancia Mínima de Swipe", color = TextMain, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text("${minDistanceDp.toInt()} dp", color = MetalGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
          }
          Slider(
            value = minDistanceDp,
            onValueChange = onUpdateMinDistance,
            valueRange = 30f..120f,
            steps = 8,
            colors = SliderDefaults.colors(thumbColor = MetalGold, activeTrackColor = MetalSecondary)
          )
          Text(
            text = "Evita activaciones accidentales al hacer scroll o pulsar botones.",
            color = TextSub,
            fontSize = 9.sp
          )
        }
      }
    }

    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        shape = RoundedCornerShape(10.dp)
      ) {
        Column(modifier = Modifier.padding(12.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text("Respuesta Háptica (Vibración)", color = TextMain, fontSize = 11.sp, fontWeight = FontWeight.Bold)
              Text("Micro-pulso táctil al reconocer un patrón", color = TextSub, fontSize = 9.sp)
            }
            Switch(
              checked = haptic,
              onCheckedChange = onUpdateHaptic,
              colors = SwitchDefaults.colors(checkedThumbColor = MetalGold)
            )
          }

          HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MetalPrimary.copy(alpha = 0.2f))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text("Audio 4K de Confirmación", color = TextMain, fontSize = 11.sp, fontWeight = FontWeight.Bold)
              Text("Tono sintetizado en alta resolución", color = TextSub, fontSize = 9.sp)
            }
            Switch(
              checked = audio,
              onCheckedChange = onUpdateAudio,
              colors = SwitchDefaults.colors(checkedThumbColor = MetalGold)
            )
          }

          HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MetalPrimary.copy(alpha = 0.2f))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text("Píldora HUD Flotante en Pantalla", color = TextMain, fontSize = 11.sp, fontWeight = FontWeight.Bold)
              Text("Muestra un aviso con el nombre de la acción ejecutada", color = TextSub, fontSize = 9.sp)
            }
            Switch(
              checked = showHud,
              onCheckedChange = onUpdateShowHud,
              colors = SwitchDefaults.colors(checkedThumbColor = MetalGold)
            )
          }
        }
      }
    }

    item {
      OutlinedButton(
        onClick = onResetDefaults,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp)
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Default.RestartAlt, contentDescription = null, tint = MetalGold, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Restablecer Mapeo de Fábrica", color = MetalGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}

/**
 * Modal para seleccionar una acción de la lista completa de GestureAction.
 */
@Composable
private fun ActionPickerModal(
  pattern: SwipePattern,
  currentAction: GestureAction,
  onSelectAction: (GestureAction) -> Unit,
  onDismiss: () -> Unit
) {
  Dialog(onDismissRequest = onDismiss) {
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .height(520.dp)
        .border(1.2.dp, MetalGold, RoundedCornerShape(16.dp)),
      shape = RoundedCornerShape(16.dp),
      colors = CardDefaults.cardColors(containerColor = DarkSurfaceElevated)
    ) {
      Column(modifier = Modifier.fillMaxSize()) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .background(DarkSurface)
            .padding(12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Column {
            Text("ASIGNAR ACCIÓN AL GESTO", color = MetalGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text(pattern.displayName, color = TextMain, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
          }
          IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
            Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = TextSub)
          }
        }

        LazyColumn(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .padding(10.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          items(GestureAction.entries) { action ->
            val isSelected = action == currentAction

            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(if (isSelected) MetalSecondary.copy(alpha = 0.25f) else DarkSurface)
                .border(
                  width = if (isSelected) 1.dp else 0.5.dp,
                  color = if (isSelected) MetalGold else Color.DarkGray,
                  shape = RoundedCornerShape(8.dp)
                )
                .clickable { onSelectAction(action) }
                .padding(10.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Box(
                modifier = Modifier
                  .size(28.dp)
                  .clip(CircleShape)
                  .background(if (isSelected) MetalGold else DarkSurfaceElevated),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = action.icon,
                  contentDescription = null,
                  tint = if (isSelected) Color.Black else MetalSecondary,
                  modifier = Modifier.size(16.dp)
                )
              }

              Spacer(modifier = Modifier.width(10.dp))

              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = action.title,
                  color = if (isSelected) MetalGold else TextMain,
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold
                )
                Text(
                  text = action.subtitle,
                  color = TextSub,
                  fontSize = 9.sp,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
              }

              if (isSelected) {
                Icon(Icons.Default.Check, contentDescription = null, tint = MetalGold, modifier = Modifier.size(18.dp))
              }
            }
          }
        }
      }
    }
  }
}
