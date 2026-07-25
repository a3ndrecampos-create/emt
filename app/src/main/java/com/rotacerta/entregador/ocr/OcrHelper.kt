package com.rotacerta.entregador.ocr

import android.graphics.Bitmap
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

object OcrHelper {
    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    suspend fun recognize(bitmap: Bitmap): String = suspendCancellableCoroutine { cont ->
        val image = InputImage.fromBitmap(bitmap, 0)
        recognizer.process(image)
            .addOnSuccessListener { visionText ->
                cont.resume(visionText.text.replace(Regex("\n{2,}"), "\n").trim())
            }
            .addOnFailureListener { e -> cont.resumeWithException(e) }
    }

    /** Extrai o primeiro CEP encontrado no texto reconhecido, se houver. */
    fun extractCep(text: String): String? =
        Regex("\\d{5}-?\\d{3}").find(text)?.value
}
