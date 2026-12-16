package ireader.domain.usecases.tts

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import ireader.core.log.Log
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.*
import kotlin.coroutines.resume

/**
 * Native Android TTS Player implementation
 * 
 * Wraps Android's TextToSpeech API with the unified TTSPlayer interface.
 */
class NativeTTSPlayer(
    private val context: Context
) : TTSPlayer {
    
    private var tts: TextToSpeech? = null
    private var callback: TTSPlayerCallback? = null
    private var isInitialized = false
    private var currentSpeechRate = 1.0f
    private var currentPitch = 1.0f
    private var pendingVoice: ireader.domain.preferences.models.prefs.IReaderVoice? = null
    
    override suspend fun initialize(): Result<Unit> = suspendCancellableCoroutine { continuation ->
        try {
            val appContext = context.applicationContext ?: context
            tts = TextToSpeech(appContext) { status ->
                if (!continuation.isActive) {
                    return@TextToSpeech
                }
                if (status == TextToSpeech.SUCCESS) {
                    isInitialized = true
                    
                    // Set default language
                    tts?.language = Locale.getDefault()
                    
                    // Apply pending voice if set before initialization
                    pendingVoice?.let { voice ->
                        applyVoice(voice)
                        pendingVoice = null
                    }
                    
                    // Set up utterance listener
                    tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            utteranceId?.let { callback?.onStart(it) }
                        }
                        
                        override fun onDone(utteranceId: String?) {
                            utteranceId?.let { callback?.onDone(it) }
                        }
                        
                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            utteranceId?.let { callback?.onError(it, "TTS Error") }
                        }
                        
                        override fun onError(utteranceId: String?, errorCode: Int) {
                            utteranceId?.let { callback?.onError(it, "TTS Error: $errorCode") }
                        }
                        
                        override fun onStop(utteranceId: String?, interrupted: Boolean) {
                            callback?.onStopped()
                        }
                    })
                    
                    Log.info { "Native TTS initialized successfully" }
                    if (continuation.isActive) {
                        continuation.resume(Result.success(Unit))
                    }
                } else {
                    Log.error { "Native TTS initialization failed: $status" }
                    if (continuation.isActive) {
                        continuation.resume(Result.failure(Exception("TTS initialization failed with status: $status")))
                    }
                }
            }
            
            continuation.invokeOnCancellation {
                tts?.shutdown()
            }
        } catch (e: Throwable) {
            Log.error { "Failed to create TTS: ${e.message}" }
            if (continuation.isActive) {
                continuation.resume(Result.failure(e))
            }
        }
    }
    
    /**
     * Set voice by IReaderVoice
     */
    fun setVoice(voice: ireader.domain.preferences.models.prefs.IReaderVoice): Int {
        if (!isInitialized) {
            // Store voice to apply after initialization
            pendingVoice = voice
            Log.warn { "TTS not initialized yet, voice will be applied after initialization" }
            return TextToSpeech.SUCCESS
        }
        
        return applyVoice(voice)
    }
    
    /**
     * Apply voice to TTS engine
     */
    private fun applyVoice(voice: ireader.domain.preferences.models.prefs.IReaderVoice): Int {
        val ttsVoice = tts?.voices?.find { it.name == voice.name }
        return if (ttsVoice != null) {
            val result = tts?.setVoice(ttsVoice)
            if (result == TextToSpeech.SUCCESS) {
                Log.info { "Voice applied successfully: ${voice.name}" }
            } else {
                Log.warn { "Failed to apply voice: ${voice.name}, result: $result" }
            }
            result ?: TextToSpeech.ERROR
        } else {
            Log.warn { "Voice not found: ${voice.name}" }
            TextToSpeech.ERROR
        }
    }
    
    override fun isReady(): Boolean = isInitialized && tts != null
    
    override suspend fun speak(text: String, utteranceId: String): Result<Unit> {
        if (text.isBlank()) {
            callback?.onDone(utteranceId)
            return Result.success(Unit)
        }
        return try {
            if (!isReady()) {
                return Result.failure(Exception("TTS not initialized"))
            }
            
            val result = tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
            
            if (result == TextToSpeech.SUCCESS) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("TTS speak failed: $result"))
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.error { "Failed to speak: ${e.message}" }
            Result.failure(e)
        }
    }
    
    override fun stop() {
        tts?.stop()
        callback?.onStopped()
    }
    
    override fun pause() {
        // Native TTS doesn't support pause, so we stop
        stop()
    }
    
    override fun resume() {
        // Native TTS doesn't support resume
        // Caller needs to re-speak the text
    }
    
    override fun isSpeaking(): Boolean {
        return tts?.isSpeaking ?: false
    }
    
    override fun setSpeechRate(rate: Float) {
        currentSpeechRate = rate.coerceIn(0.5f, 2.0f)
        tts?.setSpeechRate(currentSpeechRate)
    }
    
    override fun setPitch(pitch: Float) {
        currentPitch = pitch.coerceIn(0.5f, 2.0f)
        tts?.setPitch(currentPitch)
    }
    
    override fun getSpeechRate(): Float = currentSpeechRate
    
    override fun getPitch(): Float = currentPitch
    
    override fun setCallback(callback: TTSPlayerCallback) {
        this.callback = callback
    }
    
    override fun getProviderName(): String = "Native TTS"
    
    override fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        isInitialized = false
        Log.info { "Native TTS shut down" }
    }
    
    /**
     * Set language
     */
    fun setLanguage(locale: Locale): Int {
        return tts?.setLanguage(locale) ?: TextToSpeech.LANG_NOT_SUPPORTED
    }
    
    /**
     * Get available languages
     */
    fun getAvailableLanguages(): Set<Locale>? {
        return tts?.availableLanguages
    }
}
