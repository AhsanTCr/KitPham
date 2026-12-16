package com.example.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.widget.Toast
import com.example.data.local.MedicineEntity
import java.net.URLEncoder

object WhatsAppHelper {
    fun shareMedicine(context: Context, medicine: MedicineEntity, isUrdu: Boolean) {
        val rxText = if (medicine.prescriptionRequired) {
            if (isUrdu) "ڈاکٹر کا نسخہ لازمی" else "Prescription Required (Rx)"
        } else {
            if (isUrdu) "او ٹی سی (OTC)" else "Over-the-Counter (OTC)"
        }
        val body = buildString {
            append("*KitPham Pakistan • Medicine Guide*\n\n")
            append("*Generic:* ${medicine.genericName}\n")
            append("*Pakistani Brands:* ${medicine.brandNames}\n")
            append("*Category:* ${medicine.category} ($rxText)\n")
            append("*Used For:* ${if (isUrdu) medicine.usedForUr else medicine.usedFor}\n")
            append("*Recommended Dose:* ${medicine.recommendedDose}\n")
            append("*Side Effects:* ${medicine.sideEffects}\n")
            append("*Warnings:* ${medicine.warnings}\n")
            append("*Storage:* ${medicine.storage}\n\n")
            append("_Disclaimer: Verify with a licensed doctor or pharmacist before use._")
        }

        val whatsappIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            setPackage("com.whatsapp")
            putExtra(Intent.EXTRA_TEXT, body)
        }
        try {
            context.startActivity(whatsappIntent)
        } catch (_: Exception) {
            try {
                val encoded = URLEncoder.encode(body, "UTF-8")
                val browserIntent = Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://wa.me/?text=$encoded")
                )
                context.startActivity(browserIntent)
            } catch (_: Exception) {
                val fallback = Intent.createChooser(
                    Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, body)
                    },
                    "Share Medicine Info"
                )
                context.startActivity(fallback)
            }
        }
    }

    fun openWhatsAppChat(context: Context, phoneNumber: String, message: String) {
        try {
            val clean = phoneNumber.replace(Regex("[^0-9]"), "")
            val encoded = URLEncoder.encode(message, "UTF-8")
            val intent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://wa.me/$clean?text=$encoded")
            )
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "Unable to open WhatsApp", Toast.LENGTH_SHORT).show()
        }
    }

    fun dialEmergency(context: Context, phone: String) {
        try {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "Dialer unavailable", Toast.LENGTH_SHORT).show()
        }
    }

    fun openUrl(context: Context, url: String) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: Exception) {
            Toast.makeText(context, "Unable to open link", Toast.LENGTH_SHORT).show()
        }
    }
}

class VoiceSearchController(
    private val context: Context,
    private val onResult: (String) -> Unit,
    private val onListeningChanged: (Boolean) -> Unit,
    private val onError: (String) -> Unit
) {
    private var recognizer: SpeechRecognizer? = null

    fun startListening(isUrdu: Boolean) {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            onError(
                if (isUrdu) "اس ڈیوائس پر وائس سرچ دستیاب نہیں ہے"
                else "Speech recognition service is unavailable on this device."
            )
            return
        }
        stop()
        val sr = SpeechRecognizer.createSpeechRecognizer(context)
        recognizer = sr
        sr.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) = onListeningChanged(true)
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() = onListeningChanged(false)
            override fun onError(error: Int) {
                onListeningChanged(false)
                onError(
                    if (isUrdu) "آواز واضح نہیں تھی، دوبارہ کوشش کریں"
                    else "Could not hear clearly. Please try again."
                )
            }
            override fun onResults(results: Bundle?) {
                onListeningChanged(false)
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val top = matches?.firstOrNull().orEmpty()
                if (top.isNotBlank()) onResult(top)
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (isUrdu) "ur-PK" else "en-US")
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        onListeningChanged(true)
        sr.startListening(intent)
    }

    fun stop() {
        recognizer?.destroy()
        recognizer = null
        onListeningChanged(false)
    }
}
