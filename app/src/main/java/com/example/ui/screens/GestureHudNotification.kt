package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.hardware.CustomGestureService
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.MetalGold
import com.example.ui.theme.MetalPrimary
import com.example.ui.theme.MetalSecondary
import com.example.ui.theme.TextMain
import com.example.ui.theme.TextSub
import kotlinx.coroutines.delay

/**
 * Píldora HUD animada que confirma en tiempo real la detección y ejecución
 * de cualquier gesto personalizado KDF.
 */
@Composable
fun GestureHudNotification(
  modifier: Modifier = Modifier
) {
  val event by CustomGestureService.lastDetectedEvent.collectAsStateWithLifecycle()
  val showHud by CustomGestureService.showHudPill.collectAsStateWithLifecycle()

  LaunchedEffect(event) {
    if (event != null) {
      delay(2200L)
      CustomGestureService.clearLastEvent()
    }
  }

  Box(
    modifier = modifier
      .fillMaxWidth()
      .padding(top = 10.dp, start = 16.dp, end = 16.dp),
    contentAlignment = Alignment.TopCenter
  ) {
    AnimatedVisibility(
      visible = showHud && event != null,
      enter = slideInVertically(initialOffsetY = { -it }, animationSpec = spring()) + fadeIn(),
      exit = slideOutVertically(targetOffsetY = { -it }, animationSpec = spring()) + fadeOut()
    ) {
      event?.let { ev ->
        Row(
          modifier = Modifier
            .shadow(16.dp, RoundedCornerShape(24.dp), ambientColor = MetalSecondary, spotColor = MetalGold)
            .clip(RoundedCornerShape(24.dp))
            .background(
              Brush.horizontalGradient(
                listOf(
                  DarkSurfaceElevated.copy(alpha = 0.95f),
                  DarkSurfaceElevated.copy(alpha = 0.92f)
                )
              )
            )
            .border(
              width = 1.2.dp,
              brush = Brush.horizontalGradient(listOf(MetalGold, MetalSecondary, MetalPrimary)),
              shape = RoundedCornerShape(24.dp)
            )
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .testTag("gesture_hud_notification_pill"),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.Center
        ) {
          // Badge con el símbolo del patrón reconocido
          Box(
            modifier = Modifier
              .size(28.dp)
              .clip(CircleShape)
              .background(
                Brush.radialGradient(
                  listOf(MetalSecondary, MetalGold.copy(alpha = 0.8f))
                )
              ),
            contentAlignment = Alignment.Center
          ) {
            Text(
              text = ev.pattern.symbol,
              color = Color.Black,
              fontWeight = FontWeight.Black,
              fontSize = 15.sp
            )
          }

          Spacer(modifier = Modifier.width(10.dp))

          Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Default.ElectricBolt,
                contentDescription = null,
                tint = MetalGold,
                modifier = Modifier.size(11.dp)
              )
              Spacer(modifier = Modifier.width(3.dp))
              Text(
                text = "GESTO RECONOCIDO: ${ev.pattern.displayName.uppercase()}",
                color = MetalGold,
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.6.sp
              )
            }
            Text(
              text = ev.message,
              color = TextMain,
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold
            )
          }
        }
      }
    }
  }
}
