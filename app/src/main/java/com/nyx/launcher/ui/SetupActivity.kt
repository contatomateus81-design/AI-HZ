package com.nyx.launcher.ui

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.nyx.launcher.R
import com.nyx.launcher.core.GameCore
import java.io.File
import java.io.FileOutputStream

class SetupActivity : AppCompatActivity() {

    private lateinit var tvStatus: TextView
    private lateinit var btnDownload: Button
    private lateinit var btnSelectZip: Button
    private lateinit var btnSkip: Button

    private val selectZipLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                processImportedFile(uri)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_setup)

        tvStatus = findViewById(R.id.tvSetupStatus)
        btnDownload = findViewById(R.id.btnStartDownload)
        btnSkip = findViewById(R.id.btnSkipSetup)

        // Adiciona de forma segura o container ou usa a raiz com o id adequado
        val rootLayout = findViewById<LinearLayout>(R.id.setupRootLayout) ?: run {
            val parentView = tvStatus.parent as? LinearLayout
            parentView
        }

        btnSelectZip = Button(this).apply {
            text = "Selecionar OBB / APK Local (GTA SA 2.10)"
            setOnClickListener { openFilePicker() }
        }
        rootLayout?.addView(btnSelectZip, rootLayout.indexOfChild(btnDownload) + 1)

        tvStatus.text = "Bem-vindo ao Nyx Launcher.\nNecessário GTA SA 2.10 e arquivos OBB (main e patch)."

        btnDownload.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Links Oficiais de Instalação")
                .setMessage("Deseja abrir os links para baixar o APK GTA SA 2.10 e os arquivos OBB?")
                .setPositiveButton("Abrir Links") { _, _ ->
                    val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.mediafire.com/file/jcft2hpi5pr873e/OBB+GTA+SA+(1).rar/file"))
                    startActivity(browserIntent)
                    Toast.makeText(this, "Baixe os arquivos e use 'Selecionar OBB / APK Local'.", Toast.LENGTH_LONG).show()
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }

        btnSkip.setOnClickListener {
            checkAndProceed()
        }
    }

    private fun openFilePicker() {
        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "*/*"
            addCategory(Intent.CATEGORY_OPENABLE)
        }
        selectZipLauncher.launch(intent)
    }

    private fun processImportedFile(uri: Uri) {
        tvStatus.text = "Processando arquivo..."
        Toast.makeText(this, "Importando e alocando arquivo...", Toast.LENGTH_LONG).show()

        try {
            val externalFilesDir = getExternalFilesDir(null) ?: return
            val obbDir = File(externalFilesDir, "game/obb")
            obbDir.mkdirs()

            contentResolver.openInputStream(uri)?.use { inputStream ->
                val targetFile = File(obbDir, "main.8.com.rockstargames.gtasa.obb")
                FileOutputStream(targetFile).use { outputStream ->
                    inputStream.copyTo(outputStream)
                }
            }

            tvStatus.text = "Arquivo OBB importado com sucesso!\nVerificando ambiente..."
            Toast.makeText(this, "Importação concluída!", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            tvStatus.text = "Erro ao importar: ${e.message}"
            Toast.makeText(this, "Erro: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun checkAndProceed() {
        val gameCore = GameCore(this)
        if (gameCore.isEnvironmentReady()) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        } else {
            Toast.makeText(this, "Ambiente ainda requer arquivos do GTA SA 2.10.", Toast.LENGTH_LONG).show()
        }
    }
}
