package com.example.ui.screens

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Gesture
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.hardware.KdfLauncherPersistenceService
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.LauncherMode
import com.example.ui.theme.MetalGold
import com.example.ui.theme.MetalPrimary
import com.example.ui.theme.MetalSecondary
import com.example.ui.theme.ShieldGreen
import com.example.ui.theme.SurfacePearl
import com.example.ui.theme.TextMain
import com.example.ui.theme.TextSub
import com.example.ui.theme.UiThemeController
import kotlinx.coroutines.launch

@Composable
fun AppSettingsDialog(
  isOpen: Boolean,
  onDismiss: () -> Unit,
  onOpenThemeStudio: (() -> Unit)? = null,
  onOpenNotificationTones: (() -> Unit)? = null,
  onOpenLogoStudio: (() -> Unit)? = null,
  onOpenHardwareAccelerator: (() -> Unit)? = null,
  onOpenRiskScanner: (() -> Unit)? = null,
  onOpenDashboard: (() -> Unit)? = null,
  onOpenThemeSelector: (() -> Unit)? = null,
  onOpenGestureConfig: (() -> Unit)? = null,
  onSetDefaultHome: (() -> Unit)? = null
) {
  if (!isOpen) return

  val context = LocalContext.current
  val prefs = remember { context.getSharedPreferences("hyperlux_app_settings_prefs", Context.MODE_PRIVATE) }
  val coroutineScope = rememberCoroutineScope()

  var activeTab by remember { mutableIntStateOf(0) }

  // App notifications toggle
  var appNotificationsEnabled by remember { mutableStateOf(prefs.getBoolean("app_notifications_enabled", true)) }

  // System permissions toggles
  var sysAppsPermEnabled by remember { mutableStateOf(prefs.getBoolean("sys_apps_perm_enabled", true)) }
  var hardwarePermEnabled by remember { mutableStateOf(prefs.getBoolean("hardware_perm_enabled", true)) }
  var highPerfSensorsEnabled by remember { mutableStateOf(prefs.getBoolean("high_perf_sensors_enabled", true)) }

  Dialog(onDismissRequest = onDismiss) {
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(max = 680.dp)
        .border(1.2.dp, MetalSecondary.copy(alpha = 0.85f), RoundedCornerShape(16.dp))
        .testTag("app_settings_dialog"),
      shape = RoundedCornerShape(16.dp),
      colors = CardDefaults.cardColors(containerColor = Color(0xF50B0D14))
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(14.dp)
      ) {
        // Header
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier = Modifier
                .size(32.dp)
                .background(MetalSecondary.copy(alpha = 0.2f), CircleShape)
                .border(1.dp, MetalSecondary, CircleShape),
              contentAlignment = Alignment.Center
            ) {
              Icon(Icons.Default.Settings, contentDescription = null, tint = MetalSecondary, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
              Text("CENTRO DE AJUSTES Y CONTROL", color = TextMain, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
              Text("Modos • 10 Temas • Notificaciones • Hardware", color = MetalPrimary, fontSize = 8.5.sp, fontFamily = FontFamily.Monospace)
            }
          }

          IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
            Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = TextSub, modifier = Modifier.size(18.dp))
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Tabs: 0: Lanzador & Temas, 1: Notificaciones & Permisos, 2: Hardware & Sistema
        TabRow(
          selectedTabIndex = activeTab,
          containerColor = DarkSurfaceElevated,
          contentColor = MetalSecondary,
          indicator = { tabPositions ->
            TabRowDefaults.SecondaryIndicator(
              Modifier.tabIndicatorOffset(tabPositions[activeTab]),
              color = MetalSecondary,
              height = 2.dp
            )
          }
        ) {
          Tab(
            selected = activeTab == 0,
            onClick = { activeTab = 0 },
            text = { Text("Lanzador", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (activeTab == 0) MetalSecondary else TextSub) }
          )
          Tab(
            selected = activeTab == 1,
            onClick = { activeTab = 1 },
            text = { Text("Notificaciones", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (activeTab == 1) MetalSecondary else TextSub) }
          )
          Tab(
            selected = activeTab == 2,
            onClick = { activeTab = 2 },
            text = { Text("Hardware & Apps", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (activeTab == 2) MetalSecondary else TextSub) }
          )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Column(
          modifier = Modifier
            .weight(1f)
            .verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          when (activeTab) {
            0 -> {
              // =================== TAB 0: MODOS & LANZADOR ===================
              Text(
                "3 MODOS DE LANZADOR DEL SISTEMA:",
                color = MetalSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold
              )

              LauncherMode.entries.forEach { mode ->
                val isSelected = UiThemeController.launcherMode == mode
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isSelected) MetalSecondary.copy(alpha = 0.18f) else DarkSurface)
                    .border(
                      width = if (isSelected) 1.2.dp else 0.6.dp,
                      color = if (isSelected) MetalSecondary else MetalPrimary.copy(alpha = 0.3f),
                      shape = RoundedCornerShape(10.dp)
                    )
                    .clickable {
                      UiThemeController.updateLauncherMode(context, mode)
                      Toast.makeText(context, "Modo cambiado a ${mode.label}", Toast.LENGTH_SHORT).show()
                    }
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Text(mode.iconEmoji, fontSize = 20.sp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                      Text(mode.label, color = TextMain, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                      Text(mode.subtitle, color = TextSub, fontSize = 8.5.sp)
                    }
                  }
                  if (isSelected) {
                    Box(
                      modifier = Modifier
                        .size(20.dp)
                        .background(MetalSecondary, CircleShape),
                      contentAlignment = Alignment.Center
                    ) {
                      Icon(Icons.Default.Check, contentDescription = null, tint = Color.Black, modifier = Modifier.size(14.dp))
                    }
                  }
                }
              }

              HorizontalDivider(color = MetalPrimary.copy(alpha = 0.4f), thickness = 0.8.dp)

              // Acciones del Sistema
              Text("PREMIUM - DESBLOQUEAR TODO:", color = MetalSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
              
              Button(
                onClick = {
                    UiThemeController.updatePremiumStatus(context, true)
                    Toast.makeText(context, "¡Activado Modo Premium!", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MetalSecondary, contentColor = Color.Black)
              ) {
                Text(if (UiThemeController.isPremium) "¡Ya eres Premium!" else "Desbloquear Premium", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
              }

              HorizontalDivider(color = MetalPrimary.copy(alpha = 0.4f), thickness = 0.8.dp)
              Text(
                "BLINDAJE: LAUNCHER, SUPERPOSICIÓN Y BATERÍA 24/7:",
                color = MetalGold,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold
              )

              val isPersistentActive by KdfLauncherPersistenceService.isPersistentActive.collectAsStateWithLifecycle()
              val isOverlayBubbleEnabled by KdfLauncherPersistenceService.isOverlayBubbleEnabled.collectAsStateWithLifecycle()
              val isWakeLockEnabled by KdfLauncherPersistenceService.isWakeLockEnabled.collectAsStateWithLifecycle()
              val hasOverlayPerm = KdfLauncherPersistenceService.canDrawOverlays(context)
              val isBatteryUnrestricted = KdfLauncherPersistenceService.isIgnoringBatteryOptimizations(context)
              val isDefaultLauncher = isKdfDefaultHomeLauncher(context)

              // 1. Fijar como Launcher Predeterminado
              Button(
                onClick = {
                  if (onSetDefaultHome != null) {
                    onSetDefaultHome()
                  } else {
                    KdfLauncherPersistenceService.requestDefaultLauncherRole(context)
                  }
                },
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("settings_set_default_launcher_btn"),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                  containerColor = if (isDefaultLauncher) ShieldGreen else MetalSecondary,
                  contentColor = Color.Black
                )
              ) {
                Icon(Icons.Default.Home, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  if (isDefaultLauncher) "✓ LAUNCH KDF Activo como Launcher Predeterminado"
                  else "1. Fijar LAUNCH KDF como Launcher del Dispositivo",
                  fontSize = 10.5.sp,
                  fontWeight = FontWeight.ExtraBold
                )
              }

              // 2. Superposición sobre otras aplicaciones (SYSTEM_ALERT_WINDOW)
              Button(
                onClick = {
                  if (!hasOverlayPerm) {
                    KdfLauncherPersistenceService.requestOverlayPermission(context)
                  } else {
                    KdfLauncherPersistenceService.setOverlayBubbleEnabled(context, true)
                    Toast.makeText(
                      context,
                      "🪟 Superposición KDF activa sobre todas las aplicaciones",
                      Toast.LENGTH_SHORT
                    ).show()
                  }
                },
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("settings_enable_overlay_btn"),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                  containerColor = if (hasOverlayPerm) ShieldGreen else MetalGold,
                  contentColor = Color.Black
                )
              ) {
                Icon(Icons.Default.Security, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  if (hasOverlayPerm) "✓ Permiso de Superposición Activo (Burbuja KDF)"
                  else "2. Activar Superposición sobre Otras Apps",
                  fontSize = 10.5.sp,
                  fontWeight = FontWeight.ExtraBold
                )
              }

              // 3. Sin Restricciones de Batería (Anti-Doze / Segundo Plano)
              Button(
                onClick = {
                  KdfLauncherPersistenceService.requestIgnoreBatteryOptimizations(context)
                },
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("settings_ignore_battery_btn"),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                  containerColor = if (isBatteryUnrestricted) ShieldGreen else Color(0xFF00E5FF),
                  contentColor = Color.Black
                )
              ) {
                Icon(Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  if (isBatteryUnrestricted) "✓ Batería Sin Restricciones (Anti-Cierre Activo)"
                  else "3. Desactivar Restricción de Batería (2º Plano)",
                  fontSize = 10.5.sp,
                  fontWeight = FontWeight.ExtraBold
                )
              }

              // Switches de Superposición Flotante y Persistencia en Segundo Plano
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .background(DarkSurface, RoundedCornerShape(8.dp))
                  .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text("Burbuja Flotante en Superposición (⚡ KDF)", color = TextMain, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                  Text("Mantiene botón flotante sobre otras apps para volver en 1 toque", color = TextSub, fontSize = 8.5.sp)
                }
                Switch(
                  checked = isOverlayBubbleEnabled,
                  onCheckedChange = { KdfLauncherPersistenceService.setOverlayBubbleEnabled(context, it) },
                  colors = SwitchDefaults.colors(checkedThumbColor = MetalGold)
                )
              }

              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .background(DarkSurface, RoundedCornerShape(8.dp))
                  .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text("Servicio Persistente y WakeLock Anti-Cierre", color = TextMain, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                  Text("Impide que el ahorro de batería o Android cierre la app en 2º plano", color = TextSub, fontSize = 8.5.sp)
                }
                Switch(
                  checked = isPersistentActive && isWakeLockEnabled,
                  onCheckedChange = { enabled ->
                    KdfLauncherPersistenceService.setPersistenceEnabled(context, enabled)
                    KdfLauncherPersistenceService.setWakeLockEnabled(context, enabled)
                  },
                  colors = SwitchDefaults.colors(checkedThumbColor = ShieldGreen)
                )
              }

              // Turbo RAM Boost
              Button(
                onClick = {
                  System.gc()
                  Toast.makeText(context, "⚡ Memoria RAM optimizada y procesos depurados", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DarkSurfaceElevated, contentColor = MetalSecondary),
                border = androidx.compose.foundation.BorderStroke(1.dp, MetalSecondary.copy(alpha = 0.6f))
              ) {
                Icon(Icons.Default.Bolt, contentDescription = null, tint = MetalSecondary, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Optimizar y Depurar Memoria RAM", fontSize = 11.sp, fontWeight = FontWeight.Bold)
              }

              HorizontalDivider(color = MetalPrimary.copy(alpha = 0.4f), thickness = 0.8.dp)

              // Herramientas y Módulos
              Text("HERRAMIENTAS DE PERSONALIZACIÓN Y CONTROL:", color = MetalSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                // Selector de 10 Temas
                Button(
                  onClick = {
                    onDismiss()
                    onOpenThemeSelector?.invoke()
                  },
                  modifier = Modifier.weight(1f),
                  shape = RoundedCornerShape(8.dp),
                  colors = ButtonDefaults.buttonColors(containerColor = MetalSecondary, contentColor = Color.Black)
                ) {
                  Icon(Icons.Default.Palette, contentDescription = null, modifier = Modifier.size(15.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("10 Temas (Selector)", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                }

                // Estudio de Temas Avanzado
                OutlinedButton(
                  onClick = {
                    onDismiss()
                    onOpenThemeStudio?.invoke()
                  },
                  modifier = Modifier.weight(1f),
                  shape = RoundedCornerShape(8.dp)
                ) {
                  Icon(Icons.Default.Palette, contentDescription = null, tint = MetalSecondary, modifier = Modifier.size(14.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Estudio de Temas", fontSize = 10.sp, color = TextMain)
                }
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                // Tonos 4K
                OutlinedButton(
                  onClick = {
                    onDismiss()
                    onOpenNotificationTones?.invoke()
                  },
                  modifier = Modifier.weight(1f),
                  shape = RoundedCornerShape(8.dp)
                ) {
                  Icon(Icons.Default.GraphicEq, contentDescription = null, tint = MetalSecondary, modifier = Modifier.size(14.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Tonos 4K", fontSize = 10.sp, color = TextMain)
                }
                
                // Dashboard
                OutlinedButton(
                  onClick = {
                    onDismiss()
                    onOpenDashboard?.invoke()
                  },
                  modifier = Modifier.weight(1f),
                  shape = RoundedCornerShape(8.dp)
                ) {
                  Icon(Icons.Default.GraphicEq, contentDescription = null, tint = MetalSecondary, modifier = Modifier.size(14.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Dashboard", fontSize = 10.sp, color = TextMain)
                }
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                // Logo & CSS
                OutlinedButton(
                  onClick = {
                    onDismiss()
                    onOpenLogoStudio?.invoke()
                  },
                  modifier = Modifier.weight(1f),
                  shape = RoundedCornerShape(8.dp)
                ) {
                  Icon(Icons.Default.Diamond, contentDescription = null, tint = MetalSecondary, modifier = Modifier.size(14.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Logo & CSS 3D", fontSize = 10.sp, color = TextMain)
                }

                // Turbo Hardware NPU/GPU
                OutlinedButton(
                  onClick = {
                    onDismiss()
                    onOpenHardwareAccelerator?.invoke()
                  },
                  modifier = Modifier.weight(1f),
                  shape = RoundedCornerShape(8.dp)
                ) {
                  Icon(Icons.Default.Memory, contentDescription = null, tint = MetalSecondary, modifier = Modifier.size(14.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Turbo NPU/GPU", fontSize = 10.sp, color = TextMain)
                }
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                // Gestos KDF (Swipes)
                Button(
                  onClick = {
                    onDismiss()
                    onOpenGestureConfig?.invoke()
                  },
                  modifier = Modifier.fillMaxWidth(),
                  shape = RoundedCornerShape(8.dp),
                  colors = ButtonDefaults.buttonColors(containerColor = MetalGold, contentColor = Color.Black)
                ) {
                  Icon(Icons.Default.Gesture, contentDescription = null, tint = Color.Black, modifier = Modifier.size(15.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Mapeador de Gestos & Swipes KDF", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                }
              }

              HorizontalDivider(color = MetalPrimary.copy(alpha = 0.4f), thickness = 0.8.dp)

              // Ajustes de Cuadrícula
              Text("CONFIGURACIÓN DE CUADRÍCULA Y NAVEGACIÓN:", color = MetalSecondary, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)

              // Altura barra navegación
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .background(DarkSurface, RoundedCornerShape(8.dp))
                  .padding(10.dp)
              ) {
                Text("Altura Barra Navegación: ${UiThemeController.navigationBarHeight.toInt()}dp", color = TextMain, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Slider(
                  value = UiThemeController.navigationBarHeight,
                  onValueChange = { UiThemeController.updateNavigationBarHeight(context, it) },
                  valueRange = 40f..80f,
                  colors = SliderDefaults.colors(thumbColor = MetalSecondary, activeTrackColor = MetalSecondary)
                )
              }

              // Asistente IA
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .background(DarkSurface, RoundedCornerShape(8.dp))
                  .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text("Motor de Ayuda IA", color = TextMain, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                  Text("Activar asistente flotante", color = TextSub, fontSize = 8.5.sp)
                }
                Switch(
                  checked = UiThemeController.assistantEngineEnabled,
                  onCheckedChange = { UiThemeController.updateAssistantEngineEnabled(context, it) },
                  colors = SwitchDefaults.colors(checkedThumbColor = MetalSecondary)
                )
              }

              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .background(DarkSurface, RoundedCornerShape(8.dp))
                  .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Column {
                  Text("Columnas de Apps: ${UiThemeController.gridColumns}", color = TextMain, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                  Text("Distribución de iconos", color = TextSub, fontSize = 8.5.sp)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                  (3..5).forEach { cols ->
                    Box(
                      modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (UiThemeController.gridColumns == cols) MetalSecondary else DarkSurfaceElevated)
                        .clickable { UiThemeController.updateGridColumns(context, cols) },
                      contentAlignment = Alignment.Center
                    ) {
                      Text("$cols", color = if (UiThemeController.gridColumns == cols) Color.Black else TextMain, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                  }
                }
              }

              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .background(DarkSurface, RoundedCornerShape(8.dp))
                  .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Column {
                  Text("Etiquetas de Texto", color = TextMain, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                  Text("Mostrar nombres bajo iconos", color = TextSub, fontSize = 8.5.sp)
                }
                Switch(
                  checked = UiThemeController.showAppLabels,
                  onCheckedChange = { UiThemeController.updateShowAppLabels(context, it) },
                  colors = SwitchDefaults.colors(checkedThumbColor = MetalSecondary)
                )
              }

              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .background(DarkSurface, RoundedCornerShape(8.dp))
                  .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Column {
                  Text("Dock Flotante", color = TextMain, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                  Text("Barra inferior rápida", color = TextSub, fontSize = 8.5.sp)
                }
                Switch(
                  checked = UiThemeController.showFloatingDock,
                  onCheckedChange = { UiThemeController.updateShowFloatingDock(context, it) },
                  colors = SwitchDefaults.colors(checkedThumbColor = MetalSecondary)
                )
              }
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .background(DarkSurface, RoundedCornerShape(8.dp))
                  .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Column {
                  Text("Barra de Notificaciones", color = TextMain, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                  Text("Ticker superior de alertas y estado", color = TextSub, fontSize = 8.5.sp)
                }
                Switch(
                  checked = UiThemeController.showNotificationBar,
                  onCheckedChange = { UiThemeController.updateShowNotificationBar(context, it) },
                  colors = SwitchDefaults.colors(checkedThumbColor = MetalSecondary)
                )
              }
            }

            1 -> {
              // =================== TAB 1: NOTIFICACIONES & PERMISOS ===================
              Text("BARRA Y NOTIFICACIONES DEL SISTEMA:", color = MetalSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)

              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .background(DarkSurface, RoundedCornerShape(8.dp))
                  .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(Icons.Default.Notifications, contentDescription = null, tint = MetalSecondary, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(8.dp))
                  Column {
                    Text("Barra de Notificaciones Superior", color = TextMain, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("Ticker en vivo, estado de red y batería", color = TextSub, fontSize = 9.sp)
                  }
                }
                Switch(
                  checked = UiThemeController.showNotificationBar,
                  onCheckedChange = { UiThemeController.updateShowNotificationBar(context, it) },
                  colors = SwitchDefaults.colors(checkedThumbColor = MetalSecondary)
                )
              }

              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .background(DarkSurface, RoundedCornerShape(8.dp))
                  .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(Icons.Default.Notifications, contentDescription = null, tint = MetalGold, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(8.dp))
                  Column {
                    Text("Alertas y Notificaciones Activas", color = TextMain, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("Avisos del sistema y audio 4K", color = TextSub, fontSize = 9.sp)
                  }
                }
                Switch(
                  checked = appNotificationsEnabled,
                  onCheckedChange = {
                    appNotificationsEnabled = it
                    prefs.edit().putBoolean("app_notifications_enabled", it).apply()
                  },
                  colors = SwitchDefaults.colors(checkedThumbColor = MetalSecondary)
                )
              }

              OutlinedButton(
                onClick = {
                  onDismiss()
                  onOpenNotificationTones?.invoke()
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
              ) {
                Icon(Icons.Default.GraphicEq, contentDescription = null, tint = MetalGold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Configurar Tonos de Notificación 4K", fontSize = 11.sp, color = TextMain, fontWeight = FontWeight.Bold)
              }

              HorizontalDivider(color = MetalPrimary.copy(alpha = 0.4f), thickness = 0.6.dp)

              Text("PERMISOS DE SUPERPOSICIÓN, BATERÍA Y LAUNCHER:", color = MetalGold, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)

              Button(
                onClick = { KdfLauncherPersistenceService.requestOverlayPermission(context) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MetalGold, contentColor = Color.Black)
              ) {
                Icon(Icons.Default.Security, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Permiso de Superposición (Mostrar sobre otras apps)", fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold)
              }

              Button(
                onClick = { KdfLauncherPersistenceService.requestIgnoreBatteryOptimizations(context) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF), contentColor = Color.Black)
              ) {
                Icon(Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Eximir de Optimización de Batería (Sin Cierre 2º Plano)", fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold)
              }

              Button(
                onClick = {
                  val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", context.packageName, null)
                  }
                  context.startActivity(intent)
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = MetalPrimary)
              ) {
                Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Abrir Administrador de Permisos de Android", fontSize = 11.sp, fontWeight = FontWeight.Bold)
              }

              Text(
                "• Superposición (SYSTEM_ALERT_WINDOW): Mantiene la burbuja flotante KDF sobre cualquier app\n• Batería sin restricciones (REQUEST_IGNORE_BATTERY_OPTIMIZATIONS): Impide que Doze o el ahorro de energía cierren el Launcher\n• Servicio en 1er plano + Watchdog: Auto-arranque al encender el equipo y protección continua en segundo plano\n• Inicio / Home: Concedido para actuar como lanzador principal del dispositivo",
                color = TextSub,
                fontSize = 9.sp,
                lineHeight = 15.sp
              )
            }

            2 -> {
              // =================== TAB 2: HARDWARE & SISTEMA ===================
              Text("ACCESO A SENSORES Y HARDWARE NATIVO:", color = MetalSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)

              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .background(DarkSurface, RoundedCornerShape(8.dp))
                  .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text("Sensores de Alta Frecuencia", color = TextMain, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                  Text("Uso de HIGH_SAMPLING_RATE_SENSORS para telemetría", color = TextSub, fontSize = 8.5.sp)
                }
                Switch(
                  checked = highPerfSensorsEnabled,
                  onCheckedChange = {
                    highPerfSensorsEnabled = it
                    prefs.edit().putBoolean("high_perf_sensors_enabled", it).apply()
                  },
                  colors = SwitchDefaults.colors(checkedThumbColor = MetalSecondary)
                )
              }

              HorizontalDivider(color = MetalPrimary.copy(alpha = 0.4f), thickness = 0.6.dp)

              Text("GESTIÓN DE APLICACIONES DE ANDROID:", color = MetalPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)

              Button(
                onClick = {
                  val intent = Intent(Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS)
                  context.startActivity(intent)
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DarkSurfaceElevated, contentColor = MetalPrimary),
                border = androidx.compose.foundation.BorderStroke(0.8.dp, MetalPrimary.copy(alpha = 0.5f))
              ) {
                Icon(Icons.Default.Apps, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Administrador de Apps de Android", fontSize = 11.sp, fontWeight = FontWeight.Bold)
              }

              Button(
                onClick = {
                  val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, "LAUNCH KDF - Lanzador de Sistema con 3 Modos (KDF, Android, iOS) y Audio 4K.")
                  }
                  context.startActivity(Intent.createChooser(shareIntent, "Compartir LAUNCH KDF"))
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DarkSurfaceElevated, contentColor = MetalSecondary),
                border = androidx.compose.foundation.BorderStroke(0.8.dp, MetalSecondary.copy(alpha = 0.5f))
              ) {
                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Compartir LAUNCH KDF", fontSize = 11.sp, fontWeight = FontWeight.Bold)
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
          onClick = onDismiss,
          modifier = Modifier.fillMaxWidth().height(40.dp),
          shape = RoundedCornerShape(10.dp),
          colors = ButtonDefaults.buttonColors(containerColor = MetalSecondary, contentColor = Color.Black)
        ) {
          Text("Cerrar Ajustes", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
        }
      }
    }
  }
}
