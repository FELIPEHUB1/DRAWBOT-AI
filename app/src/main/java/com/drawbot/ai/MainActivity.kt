package com.drawbot.ai

import android.os.Bundle
import android.net.Uri
import android.content.Intent
import android.provider.Settings
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.media.MediaMetadataRetriever
import android.view.Gravity
import android.view.View
import android.widget.*
import android.graphics.Typeface
import androidx.activity.ComponentActivity
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts

class MainActivity : ComponentActivity() {

    private lateinit var status: TextView
    private lateinit var imagePreview: ImageView
    private lateinit var videoPreview: VideoView
    private lateinit var info: TextView

    private var selectedUri: Uri? = null
    private var selectedType = ""
    private var currentMode = "Automático"

    private val imagePicker = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedUri = uri
            selectedType = "imagem"
            showImage(uri)
        }
    }

    private val videoPicker = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedUri = uri
            selectedType = "vídeo"
            showVideo(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        createInterface()
    }

    private fun createInterface() {

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(12, 19, 28))
        }

        val scroll = ScrollView(this)

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 28, 22, 32)
        }

        fun text(
            value: String,
            size: Float,
            color: Int,
            bold: Boolean = false
        ): TextView {
            return TextView(this).apply {
                text = value
                textSize = size
                setTextColor(color)
                if (bold) setTypeface(null, Typeface.BOLD)
                gravity = Gravity.CENTER_VERTICAL
            }
        }

        fun button(value: String, action: () -> Unit): Button {
            return Button(this).apply {
                text = value
                textSize = 13f
                setTextColor(Color.WHITE)
                setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(
                        Color.rgb(31, 165, 112)
                    )
                )
                setOnClickListener { action() }
            }
        }

        content.addView(
            text("DRAWBOT AI", 30f, Color.rgb(66, 211, 146), true)
        )

        content.addView(
            text(
                "ASSISTENTE DE DESENHO E ANIMAÇÃO",
                11f,
                Color.LTGRAY,
                true
            )
        )

        content.addView(space(20))

        content.addView(
            text("Seu estúdio de desenho", 22f, Color.WHITE, true)
        )

        content.addView(
            text(
                "Envie uma imagem ou vídeo para começar.",
                14f,
                Color.LTGRAY
            )
        )

        content.addView(space(18))

        content.addView(
            text("01  |  IMPORTAR ARQUIVO", 14f,
                Color.rgb(66, 211, 146), true)
        )

        content.addView(space(8))

        content.addView(button("SELECIONAR IMAGEM") {
            imagePicker.launch(
                PickVisualMediaRequest(
                    ActivityResultContracts.PickVisualMedia.ImageOnly
                )
            )
        })

        content.addView(button("SELECIONAR VÍDEO") {
            videoPicker.launch(
                PickVisualMediaRequest(
                    ActivityResultContracts.PickVisualMedia.VideoOnly
                )
            )
        })

        content.addView(space(16))

        content.addView(
            text("02  |  PRÉ-VISUALIZAÇÃO", 14f,
                Color.rgb(66, 211, 146), true)
        )

        content.addView(space(8))

        imagePreview = ImageView(this).apply {
            visibility = View.GONE
            adjustViewBounds = true
            scaleType = ImageView.ScaleType.FIT_CENTER
            setBackgroundColor(Color.rgb(27, 37, 48))
        }

        videoPreview = VideoView(this).apply {
            visibility = View.GONE
            setBackgroundColor(Color.BLACK)
        }

        content.addView(
            imagePreview,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 350
            )
        )

        content.addView(
            videoPreview,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 260
            )
        )

        status = text(
            "Nenhum arquivo selecionado.",
            13f,
            Color.WHITE
        )

        content.addView(status)

        info = text(
            "As informações do arquivo aparecerão aqui.",
            13f,
            Color.LTGRAY
        )

        content.addView(info)

        content.addView(space(22))

        content.addView(
            text("03  |  MODO DE DESENHO", 14f,
                Color.rgb(66, 211, 146), true)
        )

        content.addView(button("MODO AUTOMÁTICO") {
            currentMode = "Automático"
            status.text = "Modo automático selecionado."
        })

        content.addView(button("MODO MANUAL") {
            currentMode = "Manual"
            status.text = "Modo manual selecionado."
        })

        content.addView(space(14))

        content.addView(button("ANALISAR ARQUIVO") {
            analyzeFile()
        })

        content.addView(space(22))

        content.addView(
            text("04  |  PERMISSÕES", 14f,
                Color.rgb(66, 211, 146), true)
        )

        content.addView(button("CONFIGURAR SOBREPOSIÇÃO") {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION
            )
            startActivity(intent)
        })

        content.addView(space(15))

        content.addView(
            text(
                "DRAWBOT AI • Versão 1.0\n\n" +
                "Importação e análise inicial de arquivos.\n" +
                "Os recursos de automação serão adicionados " +
                "nas próximas etapas.",
                12f,
                Color.GRAY
            )
        )

        scroll.addView(content)
        root.addView(
            scroll,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
        )

        setContentView(root)
    }

    private fun space(height: Int): View {
        return View(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                1, height
            )
        }
    }

    private fun showImage(uri: Uri) {
        try {
            imagePreview.setImageURI(uri)
            imagePreview.visibility = View.VISIBLE
            videoPreview.visibility = View.GONE

            status.text = "Imagem carregada com sucesso!"
            info.text = "Pronta para análise."
        } catch (e: Exception) {
            status.text = "Erro ao abrir imagem: ${e.message}"
        }
    }

    private fun showVideo(uri: Uri) {
        try {
            imagePreview.visibility = View.GONE
            videoPreview.visibility = View.VISIBLE

            videoPreview.setVideoURI(uri)

            val controller = MediaController(this)
            controller.setAnchorView(videoPreview)
            videoPreview.setMediaController(controller)
            videoPreview.start()

            status.text = "Vídeo carregado com sucesso!"
            info.text = "Pronto para análise de frames."
        } catch (e: Exception) {
            status.text = "Erro ao abrir vídeo: ${e.message}"
        }
    }

    private fun analyzeFile() {
        val uri = selectedUri

        if (uri == null) {
            status.text = "Primeiro selecione uma imagem ou vídeo."
            return
        }

        status.text = "Analisando arquivo..."

        Thread {
            try {
                if (selectedType == "imagem") {
                    analyzeImage(uri)
                } else {
                    analyzeVideo(uri)
                }
            } catch (e: Exception) {
                runOnUiThread {
                    status.text = "Falha na análise: ${e.message}"
                }
            }
        }.start()
    }

    private fun analyzeImage(uri: Uri) {

        val stream = contentResolver.openInputStream(uri)
            ?: throw Exception("Não foi possível abrir a imagem.")

        val bitmap = stream.use {
            BitmapFactory.decodeStream(it)
        } ?: throw Exception("Imagem inválida.")

        val width = bitmap.width
        val height = bitmap.height

        val colors = HashMap<Int, Int>()

        val stepX = (width / 100).coerceAtLeast(1)
        val stepY = (height / 100).coerceAtLeast(1)

        var y = 0

        while (y < height) {
            var x = 0

            while (x < width) {
                val pixel = bitmap.getPixel(x, y)

                val r = Color.red(pixel) / 32
                val g = Color.green(pixel) / 32
                val b = Color.blue(pixel) / 32

                val key = (r shl 16) or (g shl 8) or b

                colors[key] = (colors[key] ?: 0) + 1

                x += stepX
            }

            y += stepY
        }

        val colorCount = colors.size

        val dominant = colors.maxByOrNull { it.value }?.key ?: 0

        val red = ((dominant shr 16) and 7) * 32
        val green = ((dominant shr 8) and 7) * 32
        val blue = (dominant and 7) * 32

        val result =
            "Imagem analisada!\n\n" +
            "Resolução: ${width} x ${height}\n" +
            "Grupos de cores encontrados: $colorCount\n" +
            "Cor predominante aproximada: " +
            "RGB($red, $green, $blue)\n" +
            "Modo selecionado: $currentMode"

        bitmap.recycle()

        runOnUiThread {
            status.text = "Análise concluída!"
            info.text = result
        }
    }

    private fun analyzeVideo(uri: Uri) {

        val retriever = MediaMetadataRetriever()

        try {
            retriever.setDataSource(this, uri)

            val duration = retriever.extractMetadata(
                MediaMetadataRetriever.METADATA_KEY_DURATION
            )?.toLongOrNull() ?: 0L

            val frame = retriever.getFrameAtTime(
                0,
                MediaMetadataRetriever.OPTION_CLOSEST_SYNC
            )

            val width = frame?.width ?: 0
            val height = frame?.height ?: 0

            frame?.recycle()

            val seconds = duration / 1000
            val frameSamples = if (duration > 0) {
                ((duration / 1000) * 2).coerceAtLeast(1)
            } else 0

            runOnUiThread {
                status.text = "Vídeo analisado!"
                info.text =
                    "Duração: ${seconds}s\n" +
                    "Resolução do primeiro frame: " +
                    "${width} x ${height}\n" +
                    "Amostras estimadas: $frameSamples\n" +
                    "Modo: $currentMode\n\n" +
                    "Extração completa dos frames será " +
                    "implementada na próxima etapa."
            }

        } finally {
            retriever.release()
        }
    }
}
