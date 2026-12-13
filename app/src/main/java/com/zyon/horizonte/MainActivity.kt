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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.zyon.horizonte.input.ExternalKeyboardAccessibilityService

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                var lastKey by remember { mutableStateOf("Aguardando tecla…") }
                val prefs = remember {
                    getSharedPreferences(ExternalKeyboardAccessibilityService.PREFS, MODE_PRIVATE)
                }
                LaunchedEffect(Unit) {
                    while (true) {
                        lastKey = prefs.getString(
                            ExternalKeyboardAccessibilityService.LAST_KEY,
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
                        Text("Entrada física: USB OTG · WASD")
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
                        ) {
                            Text("Abrir configurações de acessibilidade")
                        }
                        Text("Comando salvo para uso manual", style = MaterialTheme.typography.titleMedium)
                        Text(ProfessionCommand.DEFAULT)
                        Button(
                            onClick = {
                                val clipboard = getSystemService(CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                clipboard.setPrimaryClip(
                                    android.content.ClipData.newPlainText("Comando de profissão", ProfessionCommand.DEFAULT)
                                )
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Copiar /vprofissao") }
                        Text(
                            "O teclado envia WASD diretamente ao jogo. O serviço apenas observa eventos " +
                                "quando o Android permite; não simula movimento, não toca no chat e não " +
                                "executa comandos automaticamente."
                        )
                    }
                }
            }
        }
    }
}

object ProfessionCommand {
    const val DEFAULT = "/vprofissao"
}
