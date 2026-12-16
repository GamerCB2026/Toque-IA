package com.ejemplo.toqueia

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.content.Intent
import android.graphics.Path
import android.graphics.Rect
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Toast

class ToqueService : AccessibilityService(), RecognitionListener {
    private val reloj = Handler(Looper.getMainLooper())
    private var oido: SpeechRecognizer? = null
    private var cada = 0L
    private var voz: TextToSpeech? = null

    private val escuchar = Runnable {
        val i = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-CO")
        oido?.startListening(i)
    }

    private val pasar = object : Runnable {
        override fun run() {
            val app = rootInActiveWindow?.packageName?.toString() ?: ""
            if (listOf("musically", "trill", "youtube").any { app.contains(it) }) deslizar()
            reloj.postDelayed(this, cada)
        }
    }

    override fun onServiceConnected() {
        oido = SpeechRecognizer.createSpeechRecognizer(this)
        oido?.setRecognitionListener(this)
        reloj.post(escuchar)
        voz = TextToSpeech(this) { estado ->
            if (estado == TextToSpeech.SUCCESS) {
                voz?.language = java.util.Locale("es", "US")
                voz?.setPitch(0.8f)
                voz?.setSpeechRate(1.05f)
            }
        }
    }

    override fun onDestroy() {
        reloj.removeCallbacksAndMessages(null)
        oido?.destroy()
        voz?.shutdown()
        super.onDestroy()
    }

    private fun repetir(espera: Long) {
        reloj.removeCallbacks(escuchar)
        reloj.postDelayed(escuchar, espera)
    }

    override fun onResults(results: Bundle?) {
        val frase = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            ?.firstOrNull()?.lowercase() ?: ""
        val llamada = Regex("(oye|hey) (chit|chip|chi|shit|cheat)\\b").find(frase)
        if (llamada != null) obedecer(frase.substring(llamada.range.last + 1).trim(' ', ',', '.'))
        repetir(500)
    }

    override fun onError(error: Int) = repetir(1500)

    private fun avisar(t: String) {
        Toast.makeText(this, "Chit: $t", Toast.LENGTH_SHORT).show()
        voz?.speak(t, TextToSpeech.QUEUE_FLUSH, null, "chit")
    }

    private fun obedecer(orden: String) {
        avisar(orden)
        when {
            Regex("^(para|detente|det[eé]n|quieto)\\b").containsMatchIn(orden) -> parar()
            orden.startsWith("comenta") -> comentar(orden.removePrefix("comenta").trim())
            "like" in orden || "me gusta" in orden -> {
                if (!pulsar("me gusta", "like")) avisar("no encontré el botón de like")
            }
            "desliza" in orden -> {
                val palabras = mapOf("dos" to 2, "tres" to 3, "cuatro" to 4, "cinco" to 5, "diez" to 10)
                val n = Regex("\\d+").find(orden)?.value?.toIntOrNull()
                    ?: palabras.entries.firstOrNull { it.key in orden }?.value
                parar()
                if (n == null) deslizar() else {
                    cada = n.coerceIn(2, 60) * 1000L
                    reloj.postDelayed(pasar, cada)
                }
            }
            "tiktok" in orden || "tik tok" in orden ->
                abrir("com.zhiliaoapp.musically", "https://www.tiktok.com")
            "youtube" in orden -> abrir("com.google.android.youtube", "https://youtube.com")
            "google" in orden ->
                abrir("com.google.android.googlequicksearchbox", "https://google.com")
            else -> avisar("todavía no sé hacer eso")
        }
    }

    private fun parar() = reloj.removeCallbacks(pasar)

    private fun abrir(paquete: String, web: String) {
        parar()
        val i = packageManager.getLaunchIntentForPackage(paquete)
            ?: Intent(Intent.ACTION_VIEW, Uri.parse(web))
        startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    private fun gesto(p: Path, ms: Long) {
        val g = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(p, 0, ms)).build()
        dispatchGesture(g, null, null)
    }

    private fun deslizar() {
        val w = resources.displayMetrics.widthPixels.toFloat()
        val h = resources.displayMetrics.heightPixels.toFloat()
        gesto(Path().apply { moveTo(w / 2, h * 0.75f); lineTo(w / 2, h * 0.25f) }, 250)
    }

    private fun buscar(n: AccessibilityNodeInfo?, sirve: (AccessibilityNodeInfo) -> Boolean): AccessibilityNodeInfo? {
        if (n == null) return null
        if (n.isVisibleToUser && sirve(n)) return n
        for (i in 0 until n.childCount) buscar(n.getChild(i), sirve)?.let { return it }
        return null
    }

    private fun pulsar(vararg nombres: String): Boolean {
        val nodo = buscar(rootInActiveWindow) { n ->
            val d = n.contentDescription?.toString()?.lowercase() ?: ""
            nombres.any { it in d }
        } ?: return false
        if (!nodo.performAction(AccessibilityNodeInfo.ACTION_CLICK)) {
            val r = Rect()
            nodo.getBoundsInScreen(r)
            gesto(Path().apply { moveTo(r.exactCenterX(), r.exactCenterY()) }, 50)
        }
        return true
    }

    // Escribe el comentario; enviarlo queda en tus manos
    private fun comentar(texto: String) {
        parar()
        if (!pulsar("comentario", "comment")) return avisar("no encontré los comentarios")
        reloj.postDelayed({
            val campo = buscar(rootInActiveWindow) { it.isEditable }
            if (campo == null) avisar("toca la caja de comentarios y repite")
            else campo.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, Bundle().apply {
                putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, texto)
            })
        }, 2000)
    }

    override fun onReadyForSpeech(params: Bundle?) {}
    override fun onBeginningOfSpeech() {}
    override fun onRmsChanged(rmsdB: Float) {}
    override fun onBufferReceived(buffer: ByteArray?) {}
    override fun onEndOfSpeech() {}
    override fun onPartialResults(partialResults: Bundle?) {}
    override fun onEvent(eventType: Int, params: Bundle?) {}
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}
}
