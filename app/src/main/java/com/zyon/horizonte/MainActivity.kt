package com.zyon.horizonte

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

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
                var lastKey by remember { mutableStateOf("Aguardando tecla…") }
                var apiKey by remember { mutableStateOf("") }
                var status by remember { mutableStateOf("API Groq não testada.") }
                var busy by remember { mutableStateOf(false) }
                val scope = rememberCoroutineScope()
                val prefs = remember {
                    getSharedPreferences(
                        com.zyon.horizonte.input.ExternalKeyboardAccessibilityService.PREFS,
                        MODE_PRIVATE
                    )
                }

                LaunchedEffect(Unit) {
                    apiKey = runCatching { securePrefs().getString("groq_api_key", "") ?: "" }.getOrDefault("")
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
                        modifier = Modifier.fillMaxSize().padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text("Horizonte Auto Helper", style = MaterialTheme.typography.headlineSmall)
                        Text("Teclado físico USB OTG · WASD")

                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Monitor do teclado", style = MaterialTheme.typography.titleMedium)
                                Text("Última tecla observada: $lastKey")
                                Text("W: frente   A: esquerda   S: trás   D: direita")
                            }
                        }
                        Button(
                            onClick = { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Abrir configurações de acessibilidade") }

                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                                            val result = withContext(Dispatchers.IO) { testGroq(apiKey) }
                                            status = result
                                            busy = false
                                        }
                                    },
                                    enabled = apiKey.startsWith("gsk_") && !busy,
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text(if (busy) "Testando…" else "Testar conexão") }
                                Text(status, style = MaterialTheme.typography.bodySmall)
                                Text(
                                    "Nesta etapa, o app testa a API. A análise de imagens da tela será adicionada depois, mediante autorização de captura do Android. A IA apenas recomendará manobras; não controlará o veículo."
                                )
                            }
                        }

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
                put("messages", org.json.JSONArray().put(JSONObject().apply {
                    put("role", "user")
                    put("content", "Responda somente: conexão estabelecida.")
                }))
            }.toString()
            connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val response = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (code in 200..299) {
                "Conexão com a Groq estabelecida! Modelo respondeu corretamente."
            } else {
                val message = runCatching { JSONObject(response).optJSONObject("error")?.optString("message") }.getOrNull()
                "Erro HTTP $code: ${message?.takeIf { it.isNotBlank() } ?: "verifique a chave e o acesso ao modelo"}"
            }
        } catch (e: Exception) {
            "Falha na conexão: ${e.localizedMessage ?: "erro desconhecido"}"
        } finally {
            connection?.disconnect()
        }
    }
}
