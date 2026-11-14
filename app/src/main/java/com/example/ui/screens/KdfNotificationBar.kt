package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VolumeMute
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.KdfAudioToneManager
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.MetalGold
import com.example.ui.theme.MetalPrimary
import com.example.ui.theme.MetalSecondary
import com.example.ui.theme.MetalSilver
import com.example.ui.theme.TextMain
import com.example.ui.theme.TextSub
import com.example.ui.theme.UiThemeController
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class KdfNotificationItem(
  val id: String,
  val title: String,
  val subtitle: String,
  val time: String,
  val iconEmoji: String,
  val accentColor: Color,
  val category: String,
  val isDismissible: Boolean = true
)

@Composable
fun KdfNotificationBar(
  batteryPct: Int,
  ramFreeMb: Long,
  ramUsedPct: Int,
  cpuLoad: Int,
  currentTimeStr: String,
  onOpenTonesDialog: () -> Unit,
  onOpenThemeSelector: () -> Unit,
  onOpenAppSettings: () -> Unit,
  onSetDefaultHome: () -> Unit,
  onBoostRam: () -> Unit,
  modifier: Modifier = Modifier
) {
  if (!UiThemeController.showNotificationBar) return

  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  var isExpanded by remember { mutableStateOf(false) }
  var isMuted by remember { mutableStateOf(false) }
  var volumeLevel by remember { mutableFloatStateOf(0.85f) }

  // Dynamic notification list that user can interact with and dismiss
  val notifications = remember {
    mutableStateListOf(
      KdfNotificationItem(
        id = "notif_audio_4k",
        title = "Audio 4K Hi-Res Activo",
        subtitle = "Tono: ${KdfAudioToneManager.TONES.find { it.id == UiThemeController.active4kNotificationToneId }?.name ?: "Royal Gold 4K"} • 48kHz 24-bit",
        time = "Ahora",
        iconEmoji = "🔔",
        accentColor = MetalGold,
        category = "Audio"
      ),
      KdfNotificationItem(
        id = "notif_telemetry",
        title = "Telemetría de Sistema Óptima",
        subtitle = "$ramFreeMb MB RAM disponibles • Uso: $ramUsedPct% • CPU: $cpuLoad%",
        time = "1m",
        iconEmoji = "⚡",
        accentColor = Color(0xFF00FF66),
        category = "Hardware"
      ),
      KdfNotificationItem(
        id = "notif_shield",
        title = "Escudo KDF Activo",
        subtitle = "Protección de sistema en tiempo real • 0 Amenazas detectadas",
        time = "5m",
        iconEmoji = "🛡️",
        accentColor = Color(0xFF10B981),
        category = "Seguridad"
      ),
      KdfNotificationItem(
        id = "notif_theme",
        title = "Estilo Visual Aplicado",
        subtitle = "Tema: ${UiThemeController.currentPreset().name} • Modo: ${UiThemeController.launcherMode.label}",
        time = "10m",
        iconEmoji = "🎨",
        accentColor = MetalSecondary,
        category = "Personalización"
      )
    )
  }

  // Ticker animation cycling through active alert summaries
  var tickerIndex by remember { mutableIntStateOf(0) }
  LaunchedEffect(notifications.size) {
    while (true) {
      delay(4000L)
      if (notifications.isNotEmpty()) {
        tickerIndex = (tickerIndex + 1) % notifications.size
      }
    }
  }

  val activeTickerNotification = if (notifications.isNotEmpty()) {
    notifications[tickerIndex.coerceIn(0, notifications.size - 1)]
  } else {
    null
  }

  // Subtle pulsing animation on notification bell
  val infiniteTransition = rememberInfiniteTransition()
  val bellGlowAlpha by infiniteTransition.animateFloat(
    initialValue = 0.4f,
    targetValue = 1.0f,
    animationSpec = infiniteRepeatable(
      animation = tween(1200, easing = LinearEasing),
      repeatMode = RepeatMode.Reverse
    )
  )

  Column(
    modifier = modifier
      .fillMaxWidth()
      .testTag("kdf_notification_bar_container")
  ) {
    // ================= 1. COMPACT NOTIFICATION BAR =================
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(10.dp))
        .background(DarkSurfaceElevated.copy(alpha = 0.92f))
        .border(
          width = 0.8.dp,
          brush = Brush.horizontalGradient(
            listOf(
              MetalGold.copy(alpha = 0.45f),
              MetalSecondary.copy(alpha = 0.5f),
              MetalSilver.copy(alpha = 0.45f)
            )
          ),
          shape = RoundedCornerShape(10.dp)
        )
        .clickable { isExpanded = !isExpanded }
        .padding(horizontal = 8.dp, vertical = 4.5.dp)
        .testTag("kdf_notification_bar_pill"),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      // Left: Bell Icon + Notification Count Badge + Ticker text
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.weight(1f)
      ) {
        Box(
          modifier = Modifier
            .size(22.dp)
            .clip(CircleShape)
            .background(MetalSecondary.copy(alpha = 0.2f * bellGlowAlpha))
            .border(0.6.dp, MetalGold.copy(alpha = bellGlowAlpha), CircleShape),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            Icons.Default.Notifications,
            contentDescription = "Notificaciones",
            tint = if (isMuted) TextSub else MetalGold,
            modifier = Modifier.size(13.dp)
          )
        }

        Spacer(modifier = Modifier.width(6.dp))

        // Badge pill
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(MetalSecondary.copy(alpha = 0.3f))
            .padding(horizontal = 4.dp, vertical = 1.dp)
        ) {
          Text(
            "${notifications.size}",
            color = MetalGold,
            fontSize = 8.5.sp,
            fontWeight = FontWeight.Black
          )
        }

        Spacer(modifier = Modifier.width(6.dp))

        // Live Ticker text
        Text(
          text = if (activeTickerNotification != null) {
            "${activeTickerNotification.iconEmoji} ${activeTickerNotification.title}: ${activeTickerNotification.subtitle}"
          } else {
            "Sin notificaciones pendientes • Sistema 100% óptimo"
          },
          color = TextMain,
          fontSize = 9.sp,
          fontWeight = FontWeight.Medium,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }

      Spacer(modifier = Modifier.width(6.dp))

      // Right: Wi-Fi, Battery, and Expand Arrow
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
      ) {
        Icon(
          Icons.Default.Wifi,
          contentDescription = "Wi-Fi",
          tint = Color(0xFF00FF66),
          modifier = Modifier.size(12.dp)
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            Icons.Default.BatteryChargingFull,
            contentDescription = "Batería",
            tint = if (batteryPct > 20) Color(0xFF00FF66) else Color(0xFFFF4D6D),
            modifier = Modifier.size(12.dp)
          )
          Spacer(modifier = Modifier.width(2.dp))
          Text(
            "$batteryPct%",
            color = TextMain,
            fontSize = 8.5.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
          )
        }

        Icon(
          if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
          contentDescription = if (isExpanded) "Colapsar" else "Expandir",
          tint = MetalGold,
          modifier = Modifier.size(15.dp)
        )
      }
    }

    // ================= 2. EXPANDABLE NOTIFICATION DRAWER =================
    AnimatedVisibility(
      visible = isExpanded,
      enter = expandVertically(animationSpec = tween(250, easing = FastOutSlowInEasing)) + fadeIn(),
      exit = shrinkVertically(animationSpec = tween(200, easing = FastOutSlowInEasing)) + fadeOut()
    ) {
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 4.dp)
          .border(
            width = 1.2.dp,
            brush = Brush.linearGradient(listOf(MetalSecondary, MetalGold, MetalSilver)),
            shape = RoundedCornerShape(14.dp)
          )
          .testTag("kdf_notification_drawer"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFA090C16))
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp)
        ) {
          // Drawer Header
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                Icons.Default.Notifications,
                contentDescription = null,
                tint = MetalGold,
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                "CENTRO DE NOTIFICACIONES Y ESTADO",
                color = TextMain,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.5.sp
              )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
              if (notifications.isNotEmpty()) {
                Text(
                  "Borrar Todo",
                  color = MetalPrimary,
                  fontSize = 9.sp,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .clickable {
                      notifications.clear()
                      Toast.makeText(context, "Notificaciones limpiadas", Toast.LENGTH_SHORT).show()
                    }
                    .padding(horizontal = 6.dp, vertical = 2.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
              }

              IconButton(
                onClick = { isExpanded = false },
                modifier = Modifier.size(24.dp)
              ) {
                Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = TextSub, modifier = Modifier.size(15.dp))
              }
            }
          }

          Spacer(modifier = Modifier.height(8.dp))

          // Quick System Action Tiles (Audio 4K, Wi-Fi, Bluetooth, RAM Boost, Ajustes)
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            // 4K Audio Toggle & Play
            QuickActionTile(
              label = if (isMuted) "Silencio" else "Sonido 4K",
              subLabel = "Tono KDF",
              icon = if (isMuted) Icons.Default.VolumeMute else Icons.Default.VolumeUp,
              isActive = !isMuted,
              onClick = {
                isMuted = !isMuted
                Toast.makeText(
                  context,
                  if (isMuted) "Modo Silencio Activado" else "Canal de Audio 4K Activado",
                  Toast.LENGTH_SHORT
                ).show()
              }
            )

            // Emit Test 4K Alert Sound
            QuickActionTile(
              label = "Alerta 4K",
              subLabel = "Emitir Sonido",
              icon = Icons.Default.PlayArrow,
              isActive = true,
              onClick = {
                val activeTone = KdfAudioToneManager.TONES.find { it.id == UiThemeController.active4kNotificationToneId }
                  ?: KdfAudioToneManager.TONES.first()
                KdfAudioToneManager.sendTestNotification(context, activeTone, scope)
                Toast.makeText(context, "🔔 Alerta 4K: \"${activeTone.name}\"", Toast.LENGTH_SHORT).show()
              }
            )

            // Turbo RAM Boost
            QuickActionTile(
              label = "Optimizar",
              subLabel = "Depurar RAM",
              icon = Icons.Default.Bolt,
              isActive = true,
              onClick = onBoostRam
            )

            // Android Wi-Fi Settings
            QuickActionTile(
              label = "Wi-Fi",
              subLabel = "Ajustes",
              icon = Icons.Default.Wifi,
              isActive = true,
              onClick = {
                try {
                  context.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS))
                } catch (_: Exception) {}
              }
            )

            // Android Bluetooth Settings
            QuickActionTile(
              label = "Bluetooth",
              subLabel = "Dispositivos",
              icon = Icons.Default.Bluetooth,
              isActive = false,
              onClick = {
                try {
                  context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
                } catch (_: Exception) {}
              }
            )

            // Selector de Temas
            QuickActionTile(
              label = "10 Temas",
              subLabel = "Selector",
              icon = Icons.Default.Palette,
              isActive = true,
              onClick = {
                isExpanded = false
                onOpenThemeSelector()
              }
            )
          }

          Spacer(modifier = Modifier.height(10.dp))

          // Volume Slider Row
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(8.dp))
              .background(DarkSurfaceElevated)
              .padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(
              if (volumeLevel == 0f) Icons.Default.VolumeMute else Icons.Default.VolumeUp,
              contentDescription = null,
              tint = MetalGold,
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Volumen Alertas:", color = TextMain, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.width(6.dp))
            Slider(
              value = volumeLevel,
              onValueChange = { volumeLevel = it },
              modifier = Modifier.weight(1f),
              colors = SliderDefaults.colors(
                thumbColor = MetalGold,
                activeTrackColor = MetalSecondary
              )
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              "${(volumeLevel * 100).toInt()}%",
              color = MetalGold,
              fontSize = 9.sp,
              fontFamily = FontFamily.Monospace,
              fontWeight = FontWeight.Bold
            )
          }

          Spacer(modifier = Modifier.height(10.dp))

          // Active Notification Cards
          if (notifications.isEmpty()) {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
              contentAlignment = Alignment.Center
            ) {
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("✨", fontSize = 24.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Bandeja de notificaciones vacía", color = TextSub, fontSize = 11.sp)
                Text("Todas las alertas del sistema están al día", color = MetalSilver, fontSize = 9.sp)
              }
            }
          } else {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              notifications.forEach { item ->
                NotificationCardItem(
                  item = item,
                  onDismiss = {
                    notifications.remove(item)
                  },
                  onAction = {
                    when (item.id) {
                      "notif_audio_4k" -> {
                        isExpanded = false
                        onOpenTonesDialog()
                      }
                      "notif_telemetry" -> onBoostRam()
                      "notif_theme" -> {
                        isExpanded = false
                        onOpenThemeSelector()
                      }
                      else -> {
                        isExpanded = false
                        onOpenAppSettings()
                      }
                    }
                  }
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(8.dp))

          // Footer info
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              "Canal 4K Activo • Prioridad Alta",
              color = TextSub,
              fontSize = 8.sp,
              fontFamily = FontFamily.Monospace
            )
            Text(
              "Configurable en Ajustes",
              color = MetalPrimary,
              fontSize = 8.5.sp,
              fontWeight = FontWeight.Bold,
              modifier = Modifier
                .clickable {
                  isExpanded = false
                  onOpenAppSettings()
                }
            )
          }
        }
      }
    }
  }
}

@Composable
private fun QuickActionTile(
  label: String,
  subLabel: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  isActive: Boolean,
  onClick: () -> Unit
) {
  Box(
    modifier = Modifier
      .clip(RoundedCornerShape(8.dp))
      .background(if (isActive) MetalSecondary.copy(alpha = 0.22f) else DarkSurfaceElevated)
      .border(
        width = 0.8.dp,
        color = if (isActive) MetalSecondary else MetalPrimary.copy(alpha = 0.3f),
        shape = RoundedCornerShape(8.dp)
      )
      .clickable { onClick() }
      .padding(horizontal = 10.dp, vertical = 6.dp)
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Box(
        modifier = Modifier
          .size(24.dp)
          .clip(CircleShape)
          .background(if (isActive) MetalSecondary else DarkSurface),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          icon,
          contentDescription = label,
          tint = if (isActive) Color.Black else MetalPrimary,
          modifier = Modifier.size(13.dp)
        )
      }
      Spacer(modifier = Modifier.width(6.dp))
      Column {
        Text(label, color = TextMain, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
        Text(subLabel, color = TextSub, fontSize = 7.5.sp)
      }
    }
  }
}

@Composable
private fun NotificationCardItem(
  item: KdfNotificationItem,
  onDismiss: () -> Unit,
  onAction: () -> Unit
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(10.dp))
      .background(DarkSurfaceElevated.copy(alpha = 0.8f))
      .border(0.6.dp, item.accentColor.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
      .clickable { onAction() }
      .padding(8.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.weight(1f)
    ) {
      Box(
        modifier = Modifier
          .size(30.dp)
          .clip(RoundedCornerShape(8.dp))
          .background(item.accentColor.copy(alpha = 0.16f))
          .border(0.7.dp, item.accentColor, RoundedCornerShape(8.dp)),
        contentAlignment = Alignment.Center
      ) {
        Text(item.iconEmoji, fontSize = 14.sp)
      }

      Spacer(modifier = Modifier.width(8.dp))

      Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(item.title, color = TextMain, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
          Spacer(modifier = Modifier.width(4.dp))
          Text("• ${item.time}", color = TextSub, fontSize = 8.sp)
        }
        Text(
          item.subtitle,
          color = TextSub,
          fontSize = 8.5.sp,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
      Box(
        modifier = Modifier
          .clip(RoundedCornerShape(4.dp))
          .background(item.accentColor.copy(alpha = 0.18f))
          .clickable { onAction() }
          .padding(horizontal = 6.dp, vertical = 2.dp)
      ) {
        Text("Abrir", color = item.accentColor, fontSize = 8.sp, fontWeight = FontWeight.Bold)
      }

      Spacer(modifier = Modifier.width(4.dp))

      IconButton(
        onClick = onDismiss,
        modifier = Modifier.size(20.dp)
      ) {
        Icon(Icons.Default.Close, contentDescription = "Descartar", tint = TextSub, modifier = Modifier.size(12.dp))
      }
    }
  }
}
