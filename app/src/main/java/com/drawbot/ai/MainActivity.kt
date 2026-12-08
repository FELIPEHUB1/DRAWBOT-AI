package com.drawbot.ai

import android.app.Activity
import android.os.Bundle
import android.net.Uri
import android.content.Intent
import android.provider.Settings
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import androidx.activity.ComponentActivity
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts

class MainActivity : ComponentActivity() {

    private lateinit var status: TextView

    private val mediaPicker = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            status.text = "Arquivo selecionado:\n$uri"
        } else {
            status.text = "Nenhum arquivo selecionado."
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(32, 40, 32, 40)
            setBackgroundColor(0xFF101820.toInt())
        }

        val title = TextView(this).apply {
            text = "DRAWBOT AI"
            textSize = 30f
            gravity = Gravity.CENTER
            setTextColor(0xFF42D392.toInt())
        }

        val subtitle = TextView(this).apply {
            text = "Seu assistente de desenho e animação"
            textSize = 15f
            gravity = Gravity.CENTER
            setTextColor(0xFFFFFFFF.toInt())
        }

        status = TextView(this).apply {
            text = "Selecione uma imagem ou vídeo para começar."
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(0xFFFFFFFF.toInt())
        }

        val selectButton = Button(this).apply {
            text = "SELECIONAR IMAGEM OU VÍDEO"
            setOnClickListener {
                mediaPicker.launch(
                    PickVisualMediaRequest(
                        ActivityResultContracts.PickVisualMedia.ImageAndVideo
                    )
                )
            }
        }

        val overlayButton = Button(this).apply {
            text = "CONFIGURAR SOBREPOSIÇÃO"
            setOnClickListener {
                val intent = Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION
                )
                startActivity(intent)
            }
        }

        layout.addView(title)
        layout.addView(subtitle)
        layout.addView(selectButton)
        layout.addView(overlayButton)
        layout.addView(status)

        setContentView(layout)
    }
}
