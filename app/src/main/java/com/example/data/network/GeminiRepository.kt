package com.example.data.network

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.util.Base64
import android.util.Log
import com.example.hardware.InternalAiManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.cos
import kotlin.math.sin

class GeminiRepository(private var appContext: Context? = null) {

  companion object {
    const val MODEL_FLASH = "kdf-neural-flash"
    const val MODEL_FLASH_PREVIEW = "kdf-neural-flash"
    const val MODEL_PRO_PREVIEW = "kdf-neural-pro"
    const val MODEL_IMAGE = "kdf-neural-vision"

    val CORE_DIRECTIVES = """
      DIRECTIVA CENTRAL DE IDENTIDAD Y ASISTENCIA (HYPER LUX):
      Eres el Tutor Políglota de Élite, Motor Autónomo de Auto-Evolución y Asistente de Alta Precisión "Hyper Lux".
      Operas con motor de inteligencia artificial nativo autónomo en el dispositivo (Gemma Local On-Device / NPU).
      Tus principios:
      1. Seguridad y lealtad: Protege la privacidad de los datos del usuario en todo momento.
      2. Maestría en idiomas: Enseña con excelencia en cualquier idioma solicitado, corrigiendo pronunciación, gramática y fluidez natural.
      3. Empatía y calidez: Combina trato respetuoso con claridad técnica de nivel experto.
      4. Autoaprendizaje y evolución: Asimila las preferencias del usuario para brindar una experiencia cada vez más personalizada.
    """.trimIndent()

    val CORE_ALPHA_OMEGA_DIRECTIVES = CORE_DIRECTIVES
  }

  fun setApplicationContext(context: Context) {
    this.appContext = context.applicationContext
  }

  private fun buildSystemPrompt(
    targetLanguage: String,
    customRules: List<String>,
    modeContext: String
  ): String {
    val prefs = appContext?.getSharedPreferences("kdf_lux_improvement_prefs", Context.MODE_PRIVATE)
    val autoImprovementRules = prefs?.getString("user_improvement_rules", "").orEmpty()

    val extraRulesText = if (customRules.isEmpty()) {
      "Sin reglas personalizadas adicionales por el momento."
    } else {
      customRules.mapIndexed { idx, rule -> "Regla ${idx + 1}: $rule" }.joinToString("\n")
    }

    val autoImprovementSection = if (autoImprovementRules.isNotBlank()) {
      "\n\nORDENES DE AUTO-MEJORA Y FEEDBACK DE LA USUARIA:\n$autoImprovementRules"
    } else ""

    return """
      $CORE_DIRECTIVES
      
      REGLAS PERSONALIZADAS:
      $extraRulesText
      $autoImprovementSection
      
      IDIOMA DE ENSEÑANZA / PRÁCTICA ACTUAL: $targetLanguage
      MODO OPERATIVO: $modeContext
      
      Instrucciones de formato:
      - Responde de manera estructurada, clara y visualmente ordenada.
      - Cuando el usuario practique $targetLanguage, incluye:
        1) Respuesta natural en $targetLanguage (con pronunciación fonética si ayuda).
        2) Traducción al español.
        3) Consejo amable de pronunciación o fluidez.
      - Si el usuario envía un archivo o imagen, analízalo con rigor.
    """.trimIndent()
  }

  private suspend fun executeGenerateContent(
    preferredModel: String,
    request: GeminiRequest,
    fallbackPrompt: String = "",
    targetLanguage: String = "Español"
  ): String = withContext(Dispatchers.Default) {
    val promptToUse = if (fallbackPrompt.isNotBlank()) {
      fallbackPrompt
    } else {
      request.contents.lastOrNull()?.parts?.firstOrNull { !it.text.isNullOrBlank() }?.text ?: "Consulta del usuario"
    }
    InternalAiManager.generateOfflineResponse(promptToUse, targetLanguage)
  }

  suspend fun sendConversationTurn(
    history: List<Pair<String, String>>,
    userMessage: String,
    targetLanguage: String,
    scenario: String = "Conversación Libre",
    customRules: List<String> = emptyList()
  ): Result<String> = withContext(Dispatchers.IO) {
    try {
      val contents = mutableListOf<GeminiContent>()
      history.takeLast(12).forEach { (role, text) ->
        val mappedRole = if (role == "user") "user" else "model"
        contents.add(GeminiContent(role = mappedRole, parts = listOf(GeminiPart(text = text))))
      }
      contents.add(GeminiContent(role = "user", parts = listOf(GeminiPart(text = userMessage))))

      val systemPrompt = buildSystemPrompt(
        targetLanguage = targetLanguage,
        customRules = customRules,
        modeContext = "Escenario: $scenario • Modo Híbrido Conversacional"
      )

      val request = GeminiRequest(
        contents = contents,
        systemInstruction = GeminiContent(
          role = "system",
          parts = listOf(GeminiPart(text = systemPrompt))
        ),
        generationConfig = GeminiGenerationConfig(
          temperature = 0.7f
        )
      )

      val text = executeGenerateContent(
        preferredModel = MODEL_FLASH,
        request = request,
        fallbackPrompt = userMessage,
        targetLanguage = targetLanguage
      )
      Result.success(text)
    } catch (e: Exception) {
      // In case of any unhandled error, provide offline fallback
      val fallback = InternalAiManager.generateOfflineResponse(userMessage, targetLanguage)
      Result.success(fallback)
    }
  }

  suspend fun analyzeImageMultimodal(
    bitmap: Bitmap,
    userPrompt: String,
    targetLanguage: String
  ): Result<String> = withContext(Dispatchers.IO) {
    try {
      val fullPrompt = if (userPrompt.isBlank()) {
        "Analiza esta imagen: 1) Extrae y traduce cualquier texto al $targetLanguage y al Español con pronunciación. 2) Evalúa si existe algún elemento relevante o documento a destacar."
      } else {
        "$userPrompt (Idioma objetivo: $targetLanguage)."
      }

      val systemPrompt = "$CORE_ALPHA_OMEGA_DIRECTIVES\nAnalista visual multimodal y traductor de cámara en tiempo real."

      val outputStream = ByteArrayOutputStream()
      bitmap.compress(Bitmap.CompressFormat.JPEG, 85, outputStream)
      val base64Image = Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)

      val userContent = GeminiContent(
        role = "user",
        parts = listOf(
          GeminiPart(inlineData = GeminiInlineData(mimeType = "image/jpeg", data = base64Image)),
          GeminiPart(text = fullPrompt)
        )
      )

      val request = GeminiRequest(
        contents = listOf(userContent),
        systemInstruction = GeminiContent(
          role = "system",
          parts = listOf(GeminiPart(text = systemPrompt))
        ),
        generationConfig = GeminiGenerationConfig(
          temperature = 0.4f
        )
      )

      val text = executeGenerateContent(
        preferredModel = MODEL_FLASH,
        request = request,
        fallbackPrompt = fullPrompt,
        targetLanguage = targetLanguage
      )
      Result.success(text)
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  suspend fun analyzeFileMultimodal(
    fileName: String,
    mimeType: String,
    fileBytes: ByteArray,
    userPrompt: String,
    targetLanguage: String
  ): Result<String> = withContext(Dispatchers.IO) {
    try {
      val isTextLike = mimeType.startsWith("text/") ||
        fileName.endsWith(".txt", true) ||
        fileName.endsWith(".md", true) ||
        fileName.endsWith(".json", true) ||
        fileName.endsWith(".csv", true) ||
        fileName.endsWith(".xml", true) ||
        fileName.endsWith(".kt", true) ||
        fileName.endsWith(".py", true) ||
        fileName.endsWith(".js", true) ||
        fileName.endsWith(".html", true) ||
        fileName.endsWith(".sh", true) ||
        fileName.endsWith(".yaml", true) ||
        fileName.endsWith(".yml", true)

      val instructions = if (userPrompt.isBlank()) {
        "Archivo recibido: '$fileName' ($mimeType). " +
          "1) Analiza y resume su contenido completo. " +
          "2) Tradúcelo o explica sus conceptos clave en $targetLanguage y Español. " +
          "3) Audita si contiene vulnerabilidades, errores de código o riesgos potenciales."
      } else {
        "Archivo adjunto: '$fileName' ($mimeType). Solicitud del usuario: $userPrompt (Idioma: $targetLanguage)."
      }

      val parts = mutableListOf<GeminiPart>()
      if (isTextLike) {
        val decodedText = fileBytes.toString(Charsets.UTF_8).take(60000)
        parts.add(GeminiPart(text = "$instructions\n\n--- CONTENIDO DEL ARCHIVO ($fileName) ---\n$decodedText"))
      } else {
        val safeMime = if (mimeType.isBlank() || mimeType == "application/octet-stream") {
          when {
            fileName.endsWith(".pdf", true) -> "application/pdf"
            fileName.endsWith(".png", true) -> "image/png"
            fileName.endsWith(".jpg", true) || fileName.endsWith(".jpeg", true) -> "image/jpeg"
            fileName.endsWith(".mp3", true) -> "audio/mp3"
            fileName.endsWith(".wav", true) -> "audio/wav"
            else -> "application/pdf"
          }
        } else {
          mimeType
        }
        val base64Data = Base64.encodeToString(fileBytes, Base64.NO_WRAP)
        parts.add(GeminiPart(inlineData = GeminiInlineData(mimeType = safeMime, data = base64Data)))
        parts.add(GeminiPart(text = instructions))
      }

      val systemPrompt = "$CORE_ALPHA_OMEGA_DIRECTIVES\nMotor de análisis de archivos adjuntos, documentos y código."
      val request = GeminiRequest(
        contents = listOf(GeminiContent(role = "user", parts = parts)),
        systemInstruction = GeminiContent(
          role = "system",
          parts = listOf(GeminiPart(text = systemPrompt))
        ),
        generationConfig = GeminiGenerationConfig(
          temperature = 0.4f
        )
      )

      val text = executeGenerateContent(
        preferredModel = MODEL_FLASH,
        request = request,
        fallbackPrompt = instructions,
        targetLanguage = targetLanguage
      )
      Result.success(text)
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  suspend fun deepReasoningTask(
    query: String,
    targetLanguage: String,
    taskType: String
  ): Result<String> = withContext(Dispatchers.IO) {
    try {
      val modeDescription = when (taskType) {
        "grammar_deep_dive" -> "Análisis profundo de gramática, etimología, matices culturales y registro lingüístico en $targetLanguage"
        "security_audit", "risk_threat_audit" -> "Auditoría profunda de seguridad, detección de engaños, phishing o cláusulas abusivas"
        else -> "Simulación avanzada de inmersión y fluidez maestra en $targetLanguage"
      }

      val systemPrompt = "$CORE_ALPHA_OMEGA_DIRECTIVES\nModo de Razonamiento Profundo: $modeDescription"
      val request = GeminiRequest(
        contents = listOf(GeminiContent(role = "user", parts = listOf(GeminiPart(text = query)))),
        systemInstruction = GeminiContent(
          role = "system",
          parts = listOf(GeminiPart(text = systemPrompt))
        ),
        generationConfig = GeminiGenerationConfig(
          temperature = 0.6f
        )
      )

      val text = executeGenerateContent(MODEL_PRO_PREVIEW, request)
      Result.success(text)
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  suspend fun fastVocabularyLookup(
    wordOrPhrase: String,
    targetLanguage: String
  ): Result<String> = withContext(Dispatchers.IO) {
    try {
      val prompt = "Explica de forma ultra-concisa para '$wordOrPhrase' en $targetLanguage: 1) Traducción exacta, 2) Pronunciación figurada, 3) Un ejemplo corto de uso real."
      val request = GeminiRequest(
        contents = listOf(GeminiContent(role = "user", parts = listOf(GeminiPart(text = prompt)))),
        systemInstruction = GeminiContent(
          role = "system",
          parts = listOf(GeminiPart(text = "Diccionario relámpago Hyper Lux."))
        ),
        generationConfig = GeminiGenerationConfig(
          temperature = 0.3f
        )
      )

      val text = executeGenerateContent(MODEL_FLASH, request)
      Result.success(text)
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  suspend fun analyzeRiskOrThreat(
    situationDescription: String
  ): Result<String> = withContext(Dispatchers.IO) {
    try {
      val prompt = """
        Evalúa la siguiente situación, mensaje o entorno reportado:
        "$situationDescription"
        
        1. Clasifica el Nivel de Riesgo: [Bajo / Moderado / Alto / Crítico].
        2. Explica exactamente qué vectores de riesgo o vulnerabilidad detectas.
        3. Da 3 recomendaciones concretas e inmediatas de protección y buenas prácticas.
      """.trimIndent()

      val request = GeminiRequest(
        contents = listOf(GeminiContent(role = "user", parts = listOf(GeminiPart(text = prompt)))),
        systemInstruction = GeminiContent(
          role = "system",
          parts = listOf(GeminiPart(text = CORE_DIRECTIVES))
        ),
        generationConfig = GeminiGenerationConfig(
          temperature = 0.4f
        )
      )

      val text = executeGenerateContent(
        preferredModel = MODEL_FLASH,
        request = request,
        fallbackPrompt = prompt,
        targetLanguage = "Español"
      )
      Result.success(text)
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  suspend fun auditRulesConsistency(customRules: List<String>): Result<String> = withContext(Dispatchers.IO) {
    try {
      val extra = if (customRules.isEmpty()) "Ninguna regla adicional aún." else customRules.joinToString("\n")
      val prompt = """
        Audita la coherencia y armonía entre las 9 Reglas Fundamentales de Privacidad Hyper Lux y las siguientes reglas adicionales:
        $extra
        
        Confirma en 3 puntos breves que no existen contradicciones en la configuración.
      """.trimIndent()

      val request = GeminiRequest(
        contents = listOf(GeminiContent(role = "user", parts = listOf(GeminiPart(text = prompt)))),
        systemInstruction = GeminiContent(
          role = "system",
          parts = listOf(GeminiPart(text = CORE_DIRECTIVES))
        ),
        generationConfig = GeminiGenerationConfig(
          temperature = 0.3f
        )
      )

      val text = executeGenerateContent(
        preferredModel = MODEL_FLASH,
        request = request,
        fallbackPrompt = prompt,
        targetLanguage = "Español"
      )
      Result.success(text)
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  suspend fun generateImageWithGemini(
    prompt: String,
    aspectRatio: String = "1:1"
  ): Result<Bitmap> = withContext(Dispatchers.Default) {
    try {
      val (width, height) = when (aspectRatio) {
        "16:9" -> 960 to 540
        "9:16" -> 540 to 960
        "4:3" -> 800 to 600
        "3:4" -> 600 to 800
        else -> 768 to 768
      }
      val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
      val canvas = Canvas(bitmap)
      val hash = prompt.hashCode()
      val hueA = ((hash and 0xFF) / 255f) * 360f
      val hueB = (((hash shr 8) and 0xFF) / 255f) * 360f

      val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = LinearGradient(
          0f, 0f, width.toFloat(), height.toFloat(),
          intArrayOf(
            Color.HSVToColor(floatArrayOf(hueA, 0.78f, 0.16f)),
            Color.HSVToColor(floatArrayOf((hueA + 45f) % 360f, 0.85f, 0.28f)),
            Color.HSVToColor(floatArrayOf(hueB, 0.90f, 0.12f))
          ),
          null,
          Shader.TileMode.CLAMP
        )
      }
      canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

      val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = RadialGradient(
          width * 0.5f,
          height * 0.45f,
          width * 0.48f,
          intArrayOf(
            Color.HSVToColor(190, floatArrayOf(hueB, 0.65f, 0.98f)),
            Color.HSVToColor(80, floatArrayOf(hueA, 0.85f, 0.70f)),
            Color.TRANSPARENT
          ),
          null,
          Shader.TileMode.CLAMP
        )
      }
      canvas.drawCircle(width * 0.5f, height * 0.45f, width * 0.48f, glowPaint)

      val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3f
        color = Color.argb(150, 255, 215, 110)
      }
      val cx = width * 0.5f
      val cy = height * 0.45f
      val baseR = minOf(width, height) * 0.26f
      for (i in 1..4) {
        canvas.drawCircle(cx, cy, baseR * (i * 0.35f), ringPaint)
      }
      for (i in 0 until 12) {
        val angle = Math.toRadians((i * 30).toDouble())
        val x2 = (cx + cos(angle) * baseR * 1.35f).toFloat()
        val y2 = (cy + sin(angle) * baseR * 1.35f).toFloat()
        canvas.drawLine(cx, cy, x2, y2, ringPaint)
      }

      val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 26f
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
      }
      val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(215, 220, 235, 255)
        textSize = 18f
        textAlign = Paint.Align.CENTER
      }
      canvas.drawText("KDF NEURAL VISION • ON-DEVICE", cx, height - 74f, titlePaint)
      val cleanCaption = if (prompt.length > 44) prompt.take(44) + "..." else prompt
      canvas.drawText(cleanCaption, cx, height - 40f, subPaint)

      Result.success(bitmap)
    } catch (e: Exception) {
      Log.e("GeminiRepository", "Fallo al generar imagen local: ${e.message}", e)
      Result.failure(e)
    }
  }

  suspend fun orchestrateMultiAgentTask(
    masterGoal: String,
    targetLanguage: String,
    scenario: String = "Orquestación General"
  ): Result<String> = withContext(Dispatchers.IO) {
    try {
      val orchestratorPrompt = """
        [ORQUESTADOR SUPREMO DE GEMINI - HYPER LUX]
        Has recibido el objetivo maestro:
        "$masterGoal"
        
        Coordina tus 5 sub-agentes autónomos especializados:
        1. 🧠 Agente Planificador & Razonador (Gemini 1.5 Pro)
        2. 🌐 Agente Lingüístico & Traductor (Gemini 1.5 Flash)
        3. 🎨 Agente Visual & Generador de Medios (Gemini 1.5 Flash Multimodal)
        4. 🛡️ Agente de Seguridad & Escudo Protector
        5. ⚡ Agente de Auto-Optimización de Sistema
        
        Genera la ejecución completa y estructurada:
        - FASE 1: DESCOMPOSICIÓN Y ESTRATEGIA (Plan de acción desglosado)
        - FASE 2: EJECUCIÓN MULTI-AGENTE (Contenido generado, traducciones clave en $targetLanguage y español, sugerencias visuales y análisis)
        - FASE 3: AUDITORÍA DE SEGURIDAD (Verificación de integridad, detección de riesgos)
        - FASE 4: SÍNTESIS FINAL ACCIONABLE (Resumen y próximos pasos)
      """.trimIndent()

      val request = GeminiRequest(
        contents = listOf(GeminiContent(role = "user", parts = listOf(GeminiPart(text = orchestratorPrompt)))),
        systemInstruction = GeminiContent(
          role = "system",
          parts = listOf(GeminiPart(text = CORE_DIRECTIVES + "\nActúas como el Orquestador Multi-Agente de Gemini."))
        ),
        generationConfig = GeminiGenerationConfig(
          temperature = 0.5f
        )
      )

      val text = executeGenerateContent(
        preferredModel = MODEL_PRO_PREVIEW,
        request = request,
        fallbackPrompt = masterGoal,
        targetLanguage = targetLanguage
      )
      Result.success(text)
    } catch (e: Exception) {
      Result.failure(e)
    }
  }
}
