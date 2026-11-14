package com.example.ui.screens
import androidx.compose.ui.geometry.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import com.example.ui.theme.*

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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

@Composable
fun LanguageSelectorDialog(
  isOpen: Boolean,
  currentLanguage: String,
  currentPersona: String = "Tutor Políglota de Élite",
  currentTeachingStyle: String = "Inmersión Total & Corrección Activa",
  onDismiss: () -> Unit,
  onSelectLanguage: (String) -> Unit,
  onSelectPersona: (String) -> Unit = {},
  onSelectTeachingStyle: (String) -> Unit = {}
) {
  if (!isOpen) return

  var activeTab by remember { mutableIntStateOf(0) }

  val availableLanguages = listOf(
    "Inglés" to "English (US / UK)",
    "Español" to "Español (Latinoamérica / España)",
    "Francés" to "Français (France / Canada)",
    "Alemán" to "Deutsch (Deutschland)",
    "Italiano" to "Italiano (Italia)",
    "Portugués" to "Português (Brasil / Portugal)",
    "Japonés" to "日本語 (Nihongo)",
    "Chino Mandarín" to "中文 (Mandarin)",
    "Ruso" to "Русский (Ruso)",
    "Árabe" to "العربية (Árabe)",
    "Coreano" to "한국어 (Coreano)"
  )

  val availablePersonas = listOf(
    "Tutor Políglota de Élite" to "Enfoque en fluidez natural, pronunciación y corrección adaptativa",
    "Asistente Analítico y Técnico" to "Explicaciones profundas, código estructurado y análisis riguroso",
    "Coach Conversacional Amigable" to "Práctica relajada, empática y orientada a la confianza conversacional",
    "Profesor Estricto de Gramática" to "Corrección milimétrica de sintaxis, vocabulario avanzado y fonética"
  )

  val availableStyles = listOf(
    "Inmersión Total & Corrección Activa" to "Uso fluido del idioma con corrección simultánea en cada turno",
    "Explicación Detallada en Español" to "Desglose bilingüe paso a paso para comprensión absoluta",
    "Práctica por Casos Prácticos" to "Simulación de escenarios corporativos y del mundo real",
    "Modo Socrático de Preguntas" to "Estimula el pensamiento crítico mediante preguntas orientadoras"
  )

  Dialog(onDismissRequest = onDismiss) {
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(max = 600.dp)
        .border(1.2.dp, MetalSecondary.copy(alpha = 0.85f), RoundedCornerShape(16.dp)),
      shape = RoundedCornerShape(16.dp),
      colors = CardDefaults.cardColors(containerColor = Color(0xF50B0D14))
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(14.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier = Modifier
                .size(34.dp)
                .background(MetalSecondary.copy(alpha = 0.18f), CircleShape),
              contentAlignment = Alignment.Center
            ) {
              Icon(Icons.Default.Language, contentDescription = null, tint = MetalSecondary, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text("IDIOMA, PERSONA & ESTILO", color = TextMain, fontWeight = FontWeight.Bold, fontSize = 13.sp)
              Text("Personalización DataStore On-Device", color = MetalPrimary, fontSize = 9.sp)
            }
          }

          IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
            Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = TextSub, modifier = Modifier.size(18.dp))
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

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
            text = { Text("Idioma", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (activeTab == 0) MetalSecondary else TextSub) }
          )
          Tab(
            selected = activeTab == 1,
            onClick = { activeTab = 1 },
            text = { Text("Personalidad", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (activeTab == 1) MetalSecondary else TextSub) }
          )
          Tab(
            selected = activeTab == 2,
            onClick = { activeTab = 2 },
            text = { Text("Estilo IA", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (activeTab == 2) MetalSecondary else TextSub) }
          )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Column(
          modifier = Modifier
            .weight(1f)
            .verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          when (activeTab) {
            0 -> {
              availableLanguages.forEach { (lang, nativeName) ->
                val isSelected = currentLanguage.equals(lang, ignoreCase = true)
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isSelected) MetalSecondary.copy(alpha = 0.22f) else Color.White)
                    .border(
                      width = if (isSelected) 1.2.dp else 0.6.dp,
                      color = if (isSelected) MetalSecondary else MetalPrimary,
                      shape = RoundedCornerShape(10.dp)
                    )
                    .clickable {
                      onSelectLanguage(lang)
                    }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Column {
                    Text(text = lang, color = if (isSelected) MetalSecondary else TextMain, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text(text = nativeName, color = TextSub, fontSize = 10.sp)
                  }
                  if (isSelected) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = MetalSecondary, modifier = Modifier.size(18.dp))
                  }
                }
              }
            }
            1 -> {
              availablePersonas.forEach { (persona, desc) ->
                val isSelected = currentPersona.equals(persona, ignoreCase = true)
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isSelected) MetalSecondary.copy(alpha = 0.22f) else Color.White)
                    .border(
                      width = if (isSelected) 1.2.dp else 0.6.dp,
                      color = if (isSelected) MetalSecondary else MetalPrimary,
                      shape = RoundedCornerShape(10.dp)
                    )
                    .clickable {
                      onSelectPersona(persona)
                    }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(text = persona, color = if (isSelected) MetalSecondary else TextMain, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                    Text(text = desc, color = TextSub, fontSize = 9.5.sp)
                  }
                  if (isSelected) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(Icons.Default.Check, contentDescription = null, tint = MetalSecondary, modifier = Modifier.size(18.dp))
                  }
                }
              }
            }
            2 -> {
              availableStyles.forEach { (style, desc) ->
                val isSelected = currentTeachingStyle.equals(style, ignoreCase = true)
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isSelected) MetalSecondary.copy(alpha = 0.22f) else Color.White)
                    .border(
                      width = if (isSelected) 1.2.dp else 0.6.dp,
                      color = if (isSelected) MetalSecondary else MetalPrimary,
                      shape = RoundedCornerShape(10.dp)
                    )
                    .clickable {
                      onSelectTeachingStyle(style)
                    }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(text = style, color = if (isSelected) MetalSecondary else TextMain, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                    Text(text = desc, color = TextSub, fontSize = 9.5.sp)
                  }
                  if (isSelected) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(Icons.Default.Check, contentDescription = null, tint = MetalSecondary, modifier = Modifier.size(18.dp))
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}
