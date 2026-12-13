package com.zyon.horizonte

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import android.util.Base64

class MainActivity : ComponentActivity() {
    private fun securePrefs() = EncryptedSharedPreferences.create(
        this,
        "secure_settings",
        MasterKey.Builder(this).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build(),
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                val context = LocalContext.current
                var lastKey by remember { mutableStateOf("Aguardando tecla…") }
                var keyboardMonitorEnabled by remember { mutableStateOf(true) }
                var apiKey by remember { mutableStateOf("") }
                var status by remember { mutableStateOf("API Groq não testada.") }
                var analysis by remember { mutableStateOf("Nenhuma análise realizada.") }
                var busy by remember { mutableStateOf(false) }
                var capturePending by remember { mutableStateOf(false) }
                var overlayRunning by remember { mutableStateOf(false) }
                val scope = rememberCoroutineScope()
                val prefs = remember {
                    getSharedPreferences(
                        com.zyon.horizonte.input.ExternalKeyboardAccessibilityService.PREFS,
                        MODE_PRIVATE
                    )
                }
                val scrollState = rememberScrollState()

                val captureLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.StartActivityForResult()
                ) { result ->
                    val data = result.data
                    if (result.resultCode == Activity.RESULT_OK && data != null) {
                        capturePending = true
                        analysis = "Capturando a tela autorizada…"
                        val serviceIntent = Intent(context, ScreenCaptureService::class.java).apply {
                            putExtra(ScreenCaptureService.EXTRA_RESULT_CODE, result.resultCode)
                            putExtra(ScreenCaptureService.EXTRA_RESULT_DATA, data)
                        }
                        try {
                            context.startForegroundService(serviceIntent)
                        } catch (e: Exception) {
                            capturePending = false
                            analysis = "Não foi possível iniciar a captura: ${e.localizedMessage}"
                        }
                    } else {
                        analysis = "Captura cancelada. Nenhuma imagem foi enviada."
                    }
                }

                DisposableEffect(context, apiKey) {
                    val receiver = object : BroadcastReceiver() {
                        override fun onReceive(ctx: Context?, intent: Intent?) {
                            val bytes = intent?.getByteArrayExtra(ScreenCaptureService.EXTRA_IMAGE_BYTES)
                            capturePending = false
                            if (bytes == null || bytes.isEmpty()) {
                                analysis = "Não foi possível obter a imagem da tela."
                            } else if (!apiKey.startsWith("gsk_")) {
                                analysis = "Imagem capturada, mas informe e salve uma API Key Groq válida antes de analisar."
                            } else {
                                busy = true
                                analysis = "Imagem capturada. Enviando para análise visual…"
                                scope.launch {
                                    val resultText = withContext(Dispatchers.IO) { analyzeGroqImage(apiKey, bytes) }
                                    analysis = resultText
                                    getSharedPreferences(OverlayService.PREFS, MODE_PRIVATE)
                                        .edit().putString(OverlayService.KEY_ANALYSIS, resultText).apply()
                                    busy = false
                                }
                            }
                            getSharedPreferences(OverlayService.PREFS, MODE_PRIVATE)
                                .edit().putString(OverlayService.KEY_ANALYSIS, analysis).apply()
                        }
                    }
                    val filter = IntentFilter(ScreenCaptureService.ACTION_IMAGE_READY)
                    if (android.os.Build.VERSION.SDK_INT >= 33) {
                        context.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
                    } else {
                        @Suppress("DEPRECATION")
                        context.registerReceiver(receiver, filter)
                    }
                    onDispose { runCatching { context.unregisterReceiver(receiver) } }
                }

                LaunchedEffect(Unit) {
                    apiKey = runCatching { securePrefs().getString("groq_api_key", "") ?: "" }.getOrDefault("")
                    keyboardMonitorEnabled = prefs.getBoolean("monitor_enabled", true)
                    overlayRunning = Settings.canDrawOverlays(context) &&
                        getSharedPreferences(OverlayService.PREFS, MODE_PRIVATE).getBoolean("enabled", false)
                    while (true) {
                        lastKey = prefs.getString(
                            com.zyon.horizonte.input.ExternalKeyboardAccessibilityService.LAST_KEY,
                            "Aguardando tecla…"
                        ) ?: "Aguardando tecla…"
                        kotlinx.coroutines.delay(250)
                    }
                }

                Surface(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier.fillMaxSize().verticalScroll(scrollState).padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Horizonte Auto Helper", style = MaterialTheme.typography.headlineSmall)
                        Text("Teclado físico USB OTG · WASD")

                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Monitor do teclado", style = MaterialTheme.typography.titleMedium)
                                Text("Última tecla observada: $lastKey")
                                Text("W/A/S/D e setas: o teclado é encaminhado diretamente ao jogo quando ele oferece suporte.")
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(if (keyboardMonitorEnabled) "Monitor ativo" else "Monitor pausado")
                                    Switch(
                                        checked = keyboardMonitorEnabled,
                                        onCheckedChange = { enabled ->
                                            keyboardMonitorEnabled = enabled
                                            prefs.edit().putBoolean("monitor_enabled", enabled).apply()
                                            if (!enabled) {
                                                listOf("W", "A", "S", "D", "UP", "DOWN", "LEFT", "RIGHT", "SPACE").forEach {
                                                    prefs.edit().putBoolean("pressed_$it", false).apply()
                                                }
                                            }
                                        }
                                    )
                                }
                                Text("O monitor não injeta teclas nem toca na tela. Desconectar o teclado interrompe a entrada física; desligar o monitor pausa apenas o diagnóstico.")
                            }
                        }
                        Button(
                            onClick = { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Abrir configurações de acessibilidade") }

                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Sobreposição flutuante", style = MaterialTheme.typography.titleMedium)
                                Text("Mostra a resposta mais recente da IA e o indicador WASD por cima do jogo. Arraste os dois elementos para reposicionar.")
                                Button(
                                    onClick = {
                                        if (!Settings.canDrawOverlays(context)) {
                                            val intent = Intent(
                                                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                                Uri.parse("package:${context.packageName}")
                                            )
                                            context.startActivity(intent)
                                        } else {
                                            context.startService(Intent(context, OverlayService::class.java))
                                            getSharedPreferences(OverlayService.PREFS, MODE_PRIVATE)
                                                .edit().putBoolean("enabled", true).putString(
                                                    OverlayService.KEY_ANALYSIS, analysis
                                                ).apply()
                                            overlayRunning = true
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text(if (overlayRunning) "Sobreposição ativada" else "Ativar sobreposição") }
                                Button(
                                    onClick = {
                                        stopService(Intent(context, OverlayService::class.java))
                                        getSharedPreferences(OverlayService.PREFS, MODE_PRIVATE)
                                            .edit().putBoolean("enabled", false).apply()
                                        overlayRunning = false
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text("Ocultar sobreposição") }
                            }
                        }

                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("IA de direção · Groq", style = MaterialTheme.typography.titleMedium)
                                Text("Modelo de visão: qwen/qwen3.8-27b")
                                OutlinedTextField(
                                    value = apiKey,
                                    onValueChange = { apiKey = it.trim() },
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text("Groq API Key") },
                                    placeholder = { Text("gsk_…") },
                                    singleLine = true,
                                    visualTransformation = PasswordVisualTransformation()
                                )
                                Button(
                                    onClick = {
                                        runCatching {
                                            securePrefs().edit().putString("groq_api_key", apiKey).apply()
                                        }.onSuccess {
                                            status = "Chave salva com armazenamento criptografado neste aparelho."
                                        }.onFailure {
                                            status = "Não foi possível salvar a chave: ${it.message}"
                                        }
                                    },
                                    enabled = apiKey.isNotBlank() && !busy,
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text("Salvar API Key") }

                                Button(
                                    onClick = {
                                        scope.launch {
                                            busy = true
                                            status = "Testando conexão com a Groq…"
                                            val resultText = withContext(Dispatchers.IO) { testGroq(apiKey) }
                                            status = resultText
                                            busy = false
                                        }
                                    },
                                    enabled = apiKey.startsWith("gsk_") && !busy,
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text(if (busy) "Testando…" else "Testar conexão") }
                                Text(status, style = MaterialTheme.typography.bodySmall)
                            }
                        }

                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Análise visual da tela", style = MaterialTheme.typography.titleMedium)
                                Text("Depois de confirmar a permissão do Android, volte ao jogo. A captura acontece uma única vez após 10 segundos.")
                                Button(
                                    onClick = {
                                        val manager = getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
                                        captureLauncher.launch(manager.createScreenCaptureIntent())
                                    },
                                    enabled = !busy && !capturePending,
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text(if (capturePending) "Capturando…" else "Capturar e analisar tela") }
                                Text(analysis, style = MaterialTheme.typography.bodyMedium)
                                Text("A IA fornece recomendações em texto. Ela não controla o veículo nem envia comandos ao jogo.")
                            }
                        }

                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Comando salvo para uso manual", style = MaterialTheme.typography.titleMedium)
                                Text("/vprofissao")
                                Button(
                                    onClick = {
                                        val clipboard = getSystemService(CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                        clipboard.setPrimaryClip(android.content.ClipData.newPlainText("Comando de profissão", "/vprofissao"))
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text("Copiar /vprofissao") }
                            }
                        }
                    }
                }
            }
        }
    }

    private fun testGroq(key: String): String {
        if (!key.startsWith("gsk_")) return "Informe uma API Key Groq válida."
        var connection: HttpURLConnection? = null
        return try {
            connection = (URL("https://api.groq.com/openai/v1/chat/completions").openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15000
                readTimeout = 20000
                doOutput = true
                setRequestProperty("Authorization", "Bearer $key")
                setRequestProperty("Content-Type", "application/json")
            }
            val body = JSONObject().apply {
                put("model", "qwen/qwen3.8-27b")
                put("max_completion_tokens", 80)
                put("messages", JSONArray().put(JSONObject().apply {
                    put("role", "user")
                    put("content", "Responda somente: conexão estabelecida.")
                }))
            }.toString()
            connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val response = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (code in 200..299) "Conexão com a Groq estabelecida! Modelo respondeu corretamente."
            else {
                val message = runCatching { JSONObject(response).optJSONObject("error")?.optString("message") }.getOrNull()
                "Erro HTTP $code: ${message?.takeIf { it.isNotBlank() } ?: "verifique a chave e o acesso ao modelo"}"
            }
        } catch (e: Exception) {
            "Falha na conexão: ${e.localizedMessage ?: "erro desconhecido"}"
        } finally {
            connection?.disconnect()
        }
    }

    private fun analyzeGroqImage(key: String, imageBytes: ByteArray): String {
        var connection: HttpURLConnection? = null
        return try {
            val encoded = Base64.encodeToString(imageBytes, Base64.NO_WRAP)
            val prompt = "Analise esta captura de um jogo de direção em terceira pessoa. Descreva apenas o que for visível: estado aparente do veículo, obstáculos, orientação e espaço livre. Depois recomende uma ação simples e prudente (por exemplo, parar, ré curta, virar à esquerda/direita ou seguir), explicando a incerteza. Não presuma informações que não aparecem na imagem. Não execute ações."
            val content = JSONArray()
                .put(JSONObject().put("type", "text").put("text", prompt))
                .put(JSONObject().put("type", "image_url").put(
                    "image_url", JSONObject().put("url", "data:image/jpeg;base64,$encoded")
                ))
            val body = JSONObject().apply {
                put("model", "qwen/qwen3.8-27b")
                put("max_completion_tokens", 350)
                put("temperature", 0.2)
                put("messages", JSONArray().put(JSONObject().apply {
                    put("role", "user")
                    put("content", content)
                }))
            }.toString()
            connection = (URL("https://api.groq.com/openai/v1/chat/completions").openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 20000
                readTimeout = 60000
                doOutput = true
                setRequestProperty("Authorization", "Bearer $key")
                setRequestProperty("Content-Type", "application/json")
            }
            connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val response = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (code in 200..299) {
                val text = JSONObject(response).optJSONArray("choices")
                    ?.optJSONObject(0)?.optJSONObject("message")?.optString("content")
                text?.takeIf { it.isNotBlank() } ?: "A Groq respondeu, mas não retornou texto de análise."
            } else {
                val message = runCatching { JSONObject(response).optJSONObject("error")?.optString("message") }.getOrNull()
                "Erro HTTP $code na análise: ${message?.takeIf { it.isNotBlank() } ?: "verifique o modelo e os limites da API"}"
            }
        } catch (e: Exception) {
            "Falha na análise: ${e.localizedMessage ?: "erro desconhecido"}"
        } finally {
            connection?.disconnect()
        }
    }
}
