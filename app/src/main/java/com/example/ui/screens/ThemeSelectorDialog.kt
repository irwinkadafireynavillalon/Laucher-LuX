package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PhoneIphone
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.HYPER_LUX_THEME_PRESETS
import com.example.ui.theme.LauncherMode
import com.example.ui.theme.LuxuryThemePreset
import com.example.ui.theme.MetalGold
import com.example.ui.theme.MetalPrimary
import com.example.ui.theme.MetalSecondary
import com.example.ui.theme.MetalSilver
import com.example.ui.theme.TextMain
import com.example.ui.theme.TextSub
import com.example.ui.theme.UiThemeController
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ThemeSelectorDialog(
  isOpen: Boolean,
  onDismiss: () -> Unit
) {
  if (!isOpen) return

  val context = LocalContext.current
  val currentAppliedId = UiThemeController.selectedPresetId
  var previewThemeId by remember { mutableStateOf(currentAppliedId) }
  var previewLauncherMode by remember { mutableStateOf(UiThemeController.launcherMode) }

  val previewPreset = remember(previewThemeId) {
    HYPER_LUX_THEME_PRESETS.find { it.id == previewThemeId } ?: HYPER_LUX_THEME_PRESETS.first()
  }

  // The 10 customizable themes mentioned in the project plan
  val themesList = remember { HYPER_LUX_THEME_PRESETS }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false)
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 12.dp, vertical = 20.dp)
        .testTag("theme_selector_dialog_root"),
      contentAlignment = Alignment.Center
    ) {
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(max = 740.dp)
          .border(
            width = 1.4.dp,
            brush = Brush.linearGradient(
              listOf(
                previewPreset.goldAccent,
                previewPreset.secondaryAccent,
                previewPreset.silverAccent
              )
            ),
            shape = RoundedCornerShape(20.dp)
          ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xF7080A12))
      ) {
        Column(
          modifier = Modifier
            .fillMaxSize()
            .padding(14.dp)
        ) {
          // Top Header Bar
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier = Modifier
                  .size(36.dp)
                  .clip(CircleShape)
                  .background(
                    Brush.sweepGradient(
                      listOf(
                        previewPreset.goldAccent,
                        previewPreset.secondaryAccent,
                        previewPreset.silverAccent,
                        previewPreset.goldAccent
                      )
                    )
                  )
                  .padding(2.dp),
                contentAlignment = Alignment.Center
              ) {
                Box(
                  modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(Color.Black),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    Icons.Default.Palette,
                    contentDescription = null,
                    tint = previewPreset.secondaryAccent,
                    modifier = Modifier.size(20.dp)
                  )
                }
              }

              Spacer(modifier = Modifier.width(10.dp))

              Column {
                Text(
                  "SELECTOR DE TEMAS KDF",
                  color = TextMain,
                  fontSize = 13.5.sp,
                  fontWeight = FontWeight.ExtraBold,
                  letterSpacing = 0.5.sp
                )
                Text(
                  "10 Estilos Visuales • Vista Previa Interactiva 60FPS",
                  color = previewPreset.goldAccent,
                  fontSize = 9.sp,
                  fontFamily = FontFamily.Monospace
                )
              }
            }

            IconButton(
              onClick = onDismiss,
              modifier = Modifier.size(30.dp)
            ) {
              Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = TextSub, modifier = Modifier.size(18.dp))
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          Column(
            modifier = Modifier
              .weight(1f)
              .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            // ================= LIVE INTERACTIVE PREVIEW CARD =================
            ThemeInteractiveMockupCard(
              preset = previewPreset,
              previewMode = previewLauncherMode,
              onToggleMode = { mode ->
                previewLauncherMode = mode
                UiThemeController.updateLauncherMode(context, mode)
              },
              isCurrentlyApplied = currentAppliedId == previewPreset.id,
              onApplyTheme = {
                if (previewPreset.isPremium && !UiThemeController.isPremium) {
                  Toast.makeText(context, "🌟 Tema Premium desbloqueable en Ajustes", Toast.LENGTH_SHORT).show()
                } else {
                  UiThemeController.selectPreset(context, previewPreset.id)
                  Toast.makeText(context, "✅ Tema \"${previewPreset.name}\" aplicado al Launcher", Toast.LENGTH_SHORT).show()
                }
              }
            )

            // ================= QUICK THEME TOGGLES & SYNC =================
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(DarkSurfaceElevated.copy(alpha = 0.85f))
                .border(0.8.dp, previewPreset.goldAccent.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  "Sincronizar Fondo e Iconos al Elegir Tema",
                  color = TextMain,
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold
                )
                Text(
                  "Aplica automáticamente el fondo dinámico y aura temática",
                  color = TextSub,
                  fontSize = 8.5.sp
                )
              }
              Switch(
                checked = UiThemeController.autoSyncWallpaperWithTheme,
                onCheckedChange = { UiThemeController.updateAutoSyncWallpaperWithTheme(context, it) },
                colors = SwitchDefaults.colors(
                  checkedThumbColor = previewPreset.goldAccent,
                  checkedTrackColor = previewPreset.secondaryAccent.copy(alpha = 0.5f)
                )
              )
            }

            // ================= 10 CUSTOMIZABLE THEMES LIST =================
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Text(
                "COLECCIÓN DE LOS 10 TEMAS (${themesList.size}):",
                color = previewPreset.secondaryAccent,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.5.sp
              )
              Text(
                "Toca para Previsualizar",
                color = TextSub,
                fontSize = 9.sp
              )
            }

            themesList.forEachIndexed { index, theme ->
              val isFocusedForPreview = previewThemeId == theme.id
              val isAppliedInLauncher = currentAppliedId == theme.id

              ThemeItemCard(
                index = index + 1,
                theme = theme,
                isFocusedForPreview = isFocusedForPreview,
                isAppliedInLauncher = isAppliedInLauncher,
                onPreviewClick = {
                  previewThemeId = theme.id
                },
                onApplyClick = {
                  if (theme.isPremium && !UiThemeController.isPremium) {
                    Toast.makeText(context, "🌟 Tema Premium desbloqueable en Ajustes", Toast.LENGTH_SHORT).show()
                  } else {
                    previewThemeId = theme.id
                    UiThemeController.selectPreset(context, theme.id)
                    Toast.makeText(context, "✅ Tema \"${theme.name}\" aplicado al Launcher", Toast.LENGTH_SHORT).show()
                  }
                }
              )
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          // Bottom Close / Apply Button
          Button(
            onClick = {
              if (currentAppliedId != previewThemeId) {
                UiThemeController.selectPreset(context, previewThemeId)
                Toast.makeText(context, "✅ Tema \"${previewPreset.name}\" activo", Toast.LENGTH_SHORT).show()
              }
              onDismiss()
            },
            modifier = Modifier
              .fillMaxWidth()
              .height(42.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = previewPreset.secondaryAccent,
              contentColor = Color.Black
            )
          ) {
            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              if (currentAppliedId == previewThemeId) "Cerrar Selector" else "Aplicar \"${previewPreset.name}\" y Salir",
              fontWeight = FontWeight.ExtraBold,
              fontSize = 12.sp
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ThemeInteractiveMockupCard(
  preset: LuxuryThemePreset,
  previewMode: LauncherMode,
  onToggleMode: (LauncherMode) -> Unit,
  isCurrentlyApplied: Boolean,
  onApplyTheme: () -> Unit
) {
  val animatedPrimary by animateColorAsState(preset.primaryAccent, tween(300))
  val animatedSecondary by animateColorAsState(preset.secondaryAccent, tween(300))
  val animatedSurface by animateColorAsState(preset.tertiaryAccent, tween(300))
  val animatedGold by animateColorAsState(preset.goldAccent, tween(300))

  Card(
    modifier = Modifier
      .fillMaxWidth()
      .border(
        width = 1.dp,
        brush = Brush.horizontalGradient(listOf(animatedGold, animatedSecondary, preset.silverAccent)),
        shape = RoundedCornerShape(14.dp)
      ),
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = DarkSurfaceElevated.copy(alpha = 0.95f))
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Column {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              "VISTA PREVIA EN VIVO",
              color = animatedGold,
              fontSize = 10.sp,
              fontWeight = FontWeight.ExtraBold,
              letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.width(6.dp))
            if (isCurrentlyApplied) {
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(4.dp))
                  .background(animatedSecondary.copy(alpha = 0.25f))
                  .border(0.5.dp, animatedSecondary, RoundedCornerShape(4.dp))
                  .padding(horizontal = 5.dp, vertical = 1.dp)
              ) {
                Text("ACTIVO", color = animatedSecondary, fontSize = 7.5.sp, fontWeight = FontWeight.Bold)
              }
            }
          }
          Text(
            preset.name + " • " + preset.subtitle,
            color = TextMain,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }

        // Apply Button if not already applied
        if (!isCurrentlyApplied) {
          Button(
            onClick = onApplyTheme,
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = animatedSecondary,
              contentColor = Color.Black
            ),
            modifier = Modifier.height(28.dp)
          ) {
            Text("Aplicar", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
          }
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      // 3-Mode Visual Style Switcher for Previewing the Theme
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(8.dp))
          .background(Color(0xFF070911))
          .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
      ) {
        LauncherMode.entries.forEach { mode ->
          val isSelected = previewMode == mode
          Box(
            modifier = Modifier
              .weight(1f)
              .clip(RoundedCornerShape(6.dp))
              .background(if (isSelected) animatedSecondary else Color.Transparent)
              .clickable { onToggleMode(mode) }
              .padding(vertical = 4.dp),
            contentAlignment = Alignment.Center
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(mode.iconEmoji, fontSize = 11.sp)
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                mode.label.replace("Estilo ", ""),
                color = if (isSelected) Color.Black else TextSub,
                fontSize = 9.sp,
                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Realistic Mini Phone Mockup Screen
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(140.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(preset.baseSurfaceTint)
          .border(1.dp, animatedSecondary.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
          .padding(8.dp)
      ) {
        // Decorative background geometric wave
        Canvas(modifier = Modifier.fillMaxSize()) {
          drawCircle(
            color = animatedSecondary.copy(alpha = 0.15f),
            radius = size.width * 0.45f,
            center = Offset(size.width * 0.8f, size.height * 0.2f)
          )
          drawCircle(
            color = animatedGold.copy(alpha = 0.12f),
            radius = size.width * 0.35f,
            center = Offset(size.width * 0.15f, size.height * 0.9f)
          )
        }

        Column(
          modifier = Modifier.fillMaxSize(),
          verticalArrangement = Arrangement.SpaceBetween
        ) {
          // Mini Status Bar / Notification Bar preview
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(4.dp))
              .background(animatedSurface.copy(alpha = 0.65f))
              .padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text("🔔", fontSize = 8.sp)
              Spacer(modifier = Modifier.width(3.dp))
              Text("LAUNCH KDF • 4K Sound", color = animatedPrimary, fontSize = 7.5.sp, fontFamily = FontFamily.Monospace)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text("⚡ 98%", color = animatedGold, fontSize = 7.5.sp, fontWeight = FontWeight.Bold)
              Spacer(modifier = Modifier.width(4.dp))
              Text("12:00", color = TextMain, fontSize = 7.5.sp, fontWeight = FontWeight.Bold)
            }
          }

          // Center: Clock / Widget Mockup based on selected mode
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
          ) {
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(animatedSurface.copy(alpha = 0.85f))
                .border(0.8.dp, animatedGold, RoundedCornerShape(8.dp))
                .padding(horizontal = 14.dp, vertical = 4.dp),
              contentAlignment = Alignment.Center
            ) {
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                  SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()),
                  color = animatedGold,
                  fontSize = 15.sp,
                  fontWeight = FontWeight.Black,
                  letterSpacing = 1.sp
                )
                Text(
                  when (previewMode) {
                    LauncherMode.KDF_OS -> "HUD ORBITAL 60FPS"
                    LauncherMode.ANDROID -> "AT-A-GLANCE STOCK"
                    LauncherMode.IOS -> "SPRINGBOARD DOCK"
                  },
                  color = animatedPrimary,
                  fontSize = 6.5.sp,
                  fontWeight = FontWeight.Bold
                )
              }
            }
          }

          // Sample App Icons row with Theme Accents
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
          ) {
            listOf("KDF", "IA Voz", "Escudo", "Ajustes").forEachIndexed { i, label ->
              Column(
                horizontalAlignment = Alignment.CenterHorizontally
              ) {
                Box(
                  modifier = Modifier
                    .size(24.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(
                      Brush.linearGradient(
                        listOf(
                          animatedSurface,
                          animatedSecondary.copy(alpha = 0.5f)
                        )
                      )
                    )
                    .border(0.8.dp, if (i == 0) animatedGold else animatedSecondary, RoundedCornerShape(6.dp)),
                  contentAlignment = Alignment.Center
                ) {
                  Text(
                    when (i) {
                      0 -> "👑"
                      1 -> "🎙️"
                      2 -> "🛡️"
                      else -> "⚙️"
                    },
                    fontSize = 10.sp
                  )
                }
                Text(label, color = TextMain, fontSize = 6.5.sp, maxLines = 1)
              }
            }
          }

          // Mini Bottom Floating Dock
          Box(
            modifier = Modifier
              .align(Alignment.CenterHorizontally)
              .clip(RoundedCornerShape(50))
              .background(animatedSurface.copy(alpha = 0.9f))
              .border(0.7.dp, animatedGold.copy(alpha = 0.6f), RoundedCornerShape(50))
              .padding(horizontal = 12.dp, vertical = 2.dp)
          ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Text("📞", fontSize = 8.sp)
              Text("💬", fontSize = 8.sp)
              Text("🌐", fontSize = 8.sp)
              Text("📷", fontSize = 8.sp)
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      // Theme Color Palette Chips Row
      Text("PALETA DE COLOR OFICIAL:", color = animatedPrimary, fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
      Spacer(modifier = Modifier.height(3.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        ColorSwatchChip("Secundario", preset.secondaryAccent, Modifier.weight(1f))
        ColorSwatchChip("Primario", preset.primaryAccent, Modifier.weight(1f))
        ColorSwatchChip("Oro 24K", preset.goldAccent, Modifier.weight(1f))
        ColorSwatchChip("Plata", preset.silverAccent, Modifier.weight(1f))
        ColorSwatchChip("Fondo", preset.baseSurfaceTint, Modifier.weight(1f))
      }
    }
  }
}

@Composable
private fun ColorSwatchChip(
  label: String,
  color: Color,
  modifier: Modifier = Modifier
) {
  Column(
    modifier = modifier
      .clip(RoundedCornerShape(6.dp))
      .background(Color(0xFF0B0D16))
      .border(0.5.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
      .padding(horizontal = 4.dp, vertical = 3.dp),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Box(
      modifier = Modifier
        .size(12.dp)
        .clip(CircleShape)
        .background(color)
        .border(0.5.dp, Color.White.copy(alpha = 0.4f), CircleShape)
    )
    Spacer(modifier = Modifier.height(2.dp))
    Text(label, color = TextSub, fontSize = 6.5.sp, maxLines = 1, textAlign = TextAlign.Center)
  }
}

@Composable
private fun ThemeItemCard(
  index: Int,
  theme: LuxuryThemePreset,
  isFocusedForPreview: Boolean,
  isAppliedInLauncher: Boolean,
  onPreviewClick: () -> Unit,
  onApplyClick: () -> Unit
) {
  val borderColor = when {
    isAppliedInLauncher -> theme.secondaryAccent
    isFocusedForPreview -> theme.goldAccent
    else -> MetalPrimary.copy(alpha = 0.25f)
  }

  val backgroundColor = when {
    isAppliedInLauncher -> theme.secondaryAccent.copy(alpha = 0.15f)
    isFocusedForPreview -> DarkSurfaceElevated.copy(alpha = 0.95f)
    else -> DarkSurface.copy(alpha = 0.85f)
  }

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(12.dp))
      .background(backgroundColor)
      .border(
        width = if (isAppliedInLauncher || isFocusedForPreview) 1.4.dp else 0.7.dp,
        color = borderColor,
        shape = RoundedCornerShape(12.dp)
      )
      .clickable { onPreviewClick() }
      .padding(10.dp)
      .testTag("theme_card_${theme.id}"),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.weight(1f)
    ) {
      // Quad Color Swatch Concentric Ring
      Box(
        modifier = Modifier
          .size(38.dp)
          .clip(CircleShape)
          .background(theme.baseSurfaceTint)
          .border(
            width = 2.dp,
            brush = Brush.sweepGradient(
              listOf(
                theme.goldAccent,
                theme.silverAccent,
                theme.secondaryAccent,
                theme.goldAccent
              )
            ),
            shape = CircleShape
          ),
        contentAlignment = Alignment.Center
      ) {
        Box(
          modifier = Modifier
            .size(16.dp)
            .clip(CircleShape)
            .background(theme.secondaryAccent)
            .border(1.dp, theme.primaryAccent, CircleShape)
        )
      }

      Spacer(modifier = Modifier.width(10.dp))

      Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            "$index. ${theme.name}",
            color = TextMain,
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold
          )

          Spacer(modifier = Modifier.width(6.dp))

          // Gold/Silver tiny dots
          Box(modifier = Modifier.size(7.dp).background(theme.goldAccent, CircleShape))
          Spacer(modifier = Modifier.width(3.dp))
          Box(modifier = Modifier.size(7.dp).background(theme.silverAccent, CircleShape))

          if (theme.isPremium && !UiThemeController.isPremium) {
            Spacer(modifier = Modifier.width(4.dp))
            Icon(Icons.Default.Lock, contentDescription = "Premium", tint = theme.goldAccent, modifier = Modifier.size(11.dp))
          }

          if (isAppliedInLauncher) {
            Spacer(modifier = Modifier.width(6.dp))
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(theme.secondaryAccent)
                .padding(horizontal = 4.dp, vertical = 1.dp)
            ) {
              Text("EN USO", color = Color.Black, fontSize = 7.sp, fontWeight = FontWeight.Black)
            }
          }
        }

        Text(
          theme.subtitle,
          color = TextSub,
          fontSize = 9.sp,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )

        Row(
          modifier = Modifier.padding(top = 2.dp),
          horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
          Box(
            modifier = Modifier
              .background(Color(0xFF141724), RoundedCornerShape(3.dp))
              .padding(horizontal = 4.dp, vertical = 1.dp)
          ) {
            Text(
              "Fondo: ${theme.defaultWallpaperEffectId.replace('_', ' ').lowercase().capitalizeFirst()}",
              color = theme.goldAccent,
              fontSize = 7.sp
            )
          }
          Box(
            modifier = Modifier
              .background(Color(0xFF141724), RoundedCornerShape(3.dp))
              .padding(horizontal = 4.dp, vertical = 1.dp)
          ) {
            Text(
              "Pack: ${theme.defaultIconPackStyleId.replace('_', ' ').lowercase().capitalizeFirst()}",
              color = theme.primaryAccent,
              fontSize = 7.sp
            )
          }
        }
      }
    }

    Spacer(modifier = Modifier.width(8.dp))

    // Action buttons: Preview & Apply
    Row(verticalAlignment = Alignment.CenterVertically) {
      IconButton(
        onClick = onPreviewClick,
        modifier = Modifier.size(32.dp)
      ) {
        Icon(
          Icons.Default.Visibility,
          contentDescription = "Previsualizar",
          tint = if (isFocusedForPreview) theme.goldAccent else TextSub,
          modifier = Modifier.size(18.dp)
        )
      }

      Spacer(modifier = Modifier.width(2.dp))

      Button(
        onClick = onApplyClick,
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = if (isAppliedInLauncher) theme.secondaryAccent.copy(alpha = 0.3f) else theme.secondaryAccent,
          contentColor = if (isAppliedInLauncher) theme.secondaryAccent else Color.Black
        ),
        modifier = Modifier.height(28.dp)
      ) {
        Text(
          if (isAppliedInLauncher) "Activo" else "Aplicar",
          fontSize = 9.5.sp,
          fontWeight = FontWeight.Bold
        )
      }
    }
  }
}

private fun String.capitalizeFirst(): String {
  return replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
}
