package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Gesture
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.hardware.CustomGestureService
import com.example.hardware.GestureActionDispatcher
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.MetalGold
import com.example.ui.theme.MetalPrimary
import com.example.ui.theme.MetalSecondary
import com.example.ui.theme.UiThemeController

/**
 * Píldora flotante interactiva de reconocimiento rápido de gestos KDF.
 * Permite deslizar en cualquier dirección para ejecutar acciones asignadas
 * (abrir dashboard, alternar temas, liberar memoria) y muestra una estela
 * neón en pantalla mientras se traza.
 */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun KdfGestureFloatingPill(
  onOpenGestureConfig: () -> Unit,
  dispatcher: GestureActionDispatcher,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val density = LocalDensity.current.density
  val coroutineScope = rememberCoroutineScope()
  val isServiceEnabled by CustomGestureService.isServiceEnabled.collectAsStateWithLifecycle()

  if (!isServiceEnabled) return

  val activeTrailPoints = remember { mutableStateListOf<Offset>() }
  var isDragging by remember { mutableStateOf(false) }

  val scaleAnim by animateFloatAsState(
    targetValue = if (isDragging) 1.15f else 1.0f,
    animationSpec = spring(),
    label = "pill_scale"
  )

  Box(
    modifier = modifier,
    contentAlignment = Alignment.Center
  ) {
    // Si se está realizando un trazo, dibuja la estela brillante en pantalla
    if (activeTrailPoints.size > 1) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val path = Path()
        path.moveTo(activeTrailPoints.first().x, activeTrailPoints.first().y)
        for (i in 1 until activeTrailPoints.size) {
          path.lineTo(activeTrailPoints[i].x, activeTrailPoints[i].y)
        }

        // Resplandor exterior (glow)
        drawPath(
          path = path,
          color = MetalSecondary.copy(alpha = 0.55f),
          style = Stroke(width = 18f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Trazo de núcleo metálico
        drawPath(
          path = path,
          brush = Brush.linearGradient(listOf(MetalGold, MetalSecondary, MetalPrimary)),
          style = Stroke(width = 6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Cabeza del trazo
        drawCircle(
          color = Color.White,
          radius = 10f,
          center = activeTrailPoints.last()
        )
      }
    }

    // Píldora táctil
    Row(
      modifier = Modifier
        .scale(scaleAnim)
        .shadow(12.dp, RoundedCornerShape(50), ambientColor = MetalSecondary, spotColor = MetalGold)
        .clip(RoundedCornerShape(50))
        .background(
          Brush.horizontalGradient(
            listOf(
              DarkSurfaceElevated.copy(alpha = 0.95f),
              DarkSurfaceElevated.copy(alpha = 0.88f)
            )
          )
        )
        .border(
          width = 1.2.dp,
          brush = Brush.horizontalGradient(listOf(MetalGold, MetalSecondary)),
          shape = RoundedCornerShape(50)
        )
        .combinedClickable(
          onClick = onOpenGestureConfig,
          onLongClick = {
            // Pulsación larga: cambia al siguiente tema al instante
            UiThemeController.toggleNextTheme(context)
          }
        )
        .pointerInput(Unit) {
          detectDragGestures(
            onDragStart = { offset ->
              isDragging = true
              activeTrailPoints.clear()
              activeTrailPoints.add(offset)
            },
            onDrag = { change, _ ->
              change.consume()
              activeTrailPoints.add(change.position)
            },
            onDragEnd = {
              isDragging = false
              if (activeTrailPoints.size >= 4) {
                val detected = CustomGestureService.recognizeStroke(activeTrailPoints.toList(), density)
                if (detected != null) {
                  CustomGestureService.dispatchGesture(context, detected, dispatcher, coroutineScope)
                }
              }
              activeTrailPoints.clear()
            },
            onDragCancel = {
              isDragging = false
              activeTrailPoints.clear()
            }
          )
        }
        .padding(horizontal = 10.dp, vertical = 6.dp)
        .testTag("kdf_gesture_floating_pill"),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center
    ) {
      Box(
        modifier = Modifier
          .size(20.dp)
          .clip(CircleShape)
          .background(Brush.radialGradient(listOf(MetalSecondary, MetalGold))),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = Icons.Default.Gesture,
          contentDescription = null,
          tint = Color.Black,
          modifier = Modifier.size(13.dp)
        )
      }

      Spacer(modifier = Modifier.width(6.dp))

      Text(
        text = "SWIPE KDF",
        color = MetalGold,
        fontSize = 9.sp,
        fontWeight = FontWeight.Black,
        letterSpacing = 0.6.sp
      )

      Spacer(modifier = Modifier.width(3.dp))

      Icon(
        imageVector = Icons.Default.ElectricBolt,
        contentDescription = null,
        tint = MetalSecondary,
        modifier = Modifier.size(10.dp)
      )
    }
  }
}
