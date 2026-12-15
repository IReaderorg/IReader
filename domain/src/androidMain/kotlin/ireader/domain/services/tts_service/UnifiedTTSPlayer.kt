package ireader.domain.services.tts_service

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import ireader.core.log.Log
import ireader.domain.models.entities.Chapter
import ireader.domain.services.tts.CoquiTTSService
import ireader.domain.services.tts_service.v2.TTSSentenceSplitter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Unified TTS Player Interface
 * Abstracts Native TTS and Gradio TTS behind a single interface
 */
interface UnifiedTTSPlayer {
    fun speak(text: String, utteranceId: String)
    fun stop()
    fun pause()
    fun resume()
    fun setSpeed(speed: Float)
    fun setPitch(pitch: Float)
    fun setCallback(callback: TTSCallback)
    fun cleanup()
    fun isReady(): Boolean
}

/**
 * Callback interface for TTS events
 */
interface TTSCallback {
    fun onStart(utteranceId: String)
    fun onDone(utteranceId: String)
    fun onError(utteranceId: String, error: String)
    /** Called when TTS engine becomes ready to speak */
    fun onReady() {}
}

/**
 * Native Android TTS implementation
 */
class NativeTTSPlayer(
    private val context: Context
) : UnifiedTTSPlayer {
    
    private var tts: TextToSpeech? = null
    private var callback: TTSCallback? = null
    private var isInitialized = false
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var pendingVoice: ireader.domain.preferences.models.prefs.IReaderVoice? = null
    
    // Pending speak request to execute when TTS is ready
    private var pendingSpeak: Pair<String, String>? = null

    // Track active chunked utterance for sentence/clause pipelining
    private data class ActiveUtterance(
        val utteranceId: String,
        val chunks: List<String>,
        var nextChunkToQueue: Int = 0,
        var completedCount: Int = 0,
        var hasStarted: Boolean = false,
        var hasSuccessfulChunk: Boolean = false
    )
    private val utteranceLock = Any()
    private var activeUtterance: ActiveUtterance? = null
    private var isListenerConfigured = false
    
    init {
        try {
            val appContext = context.applicationContext ?: context
            tts = TextToSpeech(appContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    isInitialized = true
                    ensureUtteranceListener()
                    Log.info { "Native TTS initialized successfully" }
                    
                    // Apply pending voice if set before initialization
                    pendingVoice?.let { voice ->
                        applyVoice(voice)
                        pendingVoice = null
                    }
                    
                    // Notify that TTS is ready
                    scope.launch {
                        callback?.onReady()
                    }
                    
                    // Execute pending speak request if any
                    pendingSpeak?.let { (text, utteranceId) ->
                        pendingSpeak = null
                        speakInternal(text, utteranceId)
                    }
                } else {
                    Log.error { "Native TTS initialization failed with status: $status" }
                    // Notify error for pending request
                    pendingSpeak?.let { (_, utteranceId) ->
                        pendingSpeak = null
                        scope.launch {
                            callback?.onError(utteranceId, "TTS initialization failed with status: $status")
                        }
                    }
                }
            }
        } catch (e: Throwable) {
            Log.error { "Failed to initialize Native TTS: ${e.message}" }
            pendingSpeak?.let { (_, utteranceId) ->
                pendingSpeak = null
                scope.launch {
                    callback?.onError(utteranceId, "TTS initialization error: ${e.message}")
                }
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
    
    private fun ensureUtteranceListener() {
        if (isListenerConfigured) return
        isListenerConfigured = true
        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                handleUtteranceStart(utteranceId)
            }

            override fun onDone(utteranceId: String?) {
                handleUtteranceDone(utteranceId)
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                handleUtteranceError(utteranceId, TextToSpeech.ERROR)
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                handleUtteranceError(utteranceId, errorCode)
            }
        })
    }

    private fun handleUtteranceStart(subId: String?) {
        val (parentUtteranceId, _) = parseSubUtteranceId(subId) ?: return
        var shouldNotifyStart = false
        synchronized(utteranceLock) {
            val current = activeUtterance
            if (current != null && current.utteranceId == parentUtteranceId) {
                if (!current.hasStarted) {
                    current.hasStarted = true
                    shouldNotifyStart = true
                }
            }
        }
        if (shouldNotifyStart) {
            scope.launch {
                callback?.onStart(parentUtteranceId)
            }
        }
    }

    private fun handleUtteranceDone(subId: String?) {
        val (parentUtteranceId, _) = parseSubUtteranceId(subId) ?: return
        var shouldNotifyDone = false
        var nextChunkToSpeak: Pair<String, String>? = null

        synchronized(utteranceLock) {
            val current = activeUtterance
            if (current != null && current.utteranceId == parentUtteranceId) {
                current.hasSuccessfulChunk = true
                current.completedCount++

                if (current.nextChunkToQueue < current.chunks.size) {
                    val nextIdx = current.nextChunkToQueue
                    val nextSubId = makeSubUtteranceId(parentUtteranceId, nextIdx)
                    val nextText = current.chunks[nextIdx]
                    current.nextChunkToQueue++
                    nextChunkToSpeak = nextText to nextSubId
                }

                if (current.completedCount >= current.chunks.size) {
                    shouldNotifyDone = true
                    activeUtterance = null
                }
            }
        }

        nextChunkToSpeak?.let { (text, nextId) ->
            tts?.speak(text, TextToSpeech.QUEUE_ADD, null, nextId)
        }

        if (shouldNotifyDone) {
            scope.launch {
                callback?.onDone(parentUtteranceId)
            }
        }
    }

    private fun handleUtteranceError(subId: String?, errorCode: Int) {
        Log.error { "Native TTS error on chunk $subId, code=$errorCode" }
        val (parentUtteranceId, _) = parseSubUtteranceId(subId) ?: return
        var shouldNotifyDone = false
        var shouldNotifyError = false
        var nextChunkToSpeak: Pair<String, String>? = null

        synchronized(utteranceLock) {
            val current = activeUtterance
            if (current != null && current.utteranceId == parentUtteranceId) {
                current.completedCount++

                if (current.nextChunkToQueue < current.chunks.size) {
                    // Resiliency: skip the failed chunk and continue with next chunk
                    val nextIdx = current.nextChunkToQueue
                    val nextSubId = makeSubUtteranceId(parentUtteranceId, nextIdx)
                    val nextText = current.chunks[nextIdx]
                    current.nextChunkToQueue++
                    nextChunkToSpeak = nextText to nextSubId
                } else if (current.completedCount >= current.chunks.size) {
                    if (current.hasSuccessfulChunk) {
                        shouldNotifyDone = true
                    } else {
                        shouldNotifyError = true
                    }
                    activeUtterance = null
                }
            }
        }

        nextChunkToSpeak?.let { (text, nextId) ->
            tts?.speak(text, TextToSpeech.QUEUE_ADD, null, nextId)
        }

        if (shouldNotifyError) {
            scope.launch {
                callback?.onError(parentUtteranceId, "TTS error code: $errorCode")
            }
        } else if (shouldNotifyDone) {
            scope.launch {
                callback?.onDone(parentUtteranceId)
            }
        }
    }

    override fun speak(text: String, utteranceId: String) {
        if (text.isBlank()) {
            scope.launch {
                callback?.onDone(utteranceId)
            }
            return
        }
        if (!isReady()) {
            // Queue the request to be executed when TTS is ready
            Log.info { "Native TTS not ready yet, queuing speak request: $utteranceId" }
            pendingSpeak = text to utteranceId
            return
        }
        
        speakInternal(text, utteranceId)
    }
    
    private fun speakInternal(text: String, utteranceId: String) {
        if (!isReady()) {
            scope.launch {
                callback?.onError(utteranceId, "TTS not initialized")
            }
            return
        }
        
        val chunks = TTSSentenceSplitter.split(text)
        if (chunks.isEmpty()) {
            scope.launch {
                callback?.onDone(utteranceId)
            }
            return
        }

        ensureUtteranceListener()

        val utterance = ActiveUtterance(
            utteranceId = utteranceId,
            chunks = chunks,
            nextChunkToQueue = 1,
            completedCount = 0,
            hasStarted = false,
            hasSuccessfulChunk = false
        )

        val firstSubId = makeSubUtteranceId(utteranceId, 0)
        val firstChunk = chunks[0]

        val secondChunkInfo: Pair<String, String>? = if (chunks.size > 1) {
            utterance.nextChunkToQueue = 2
            chunks[1] to makeSubUtteranceId(utteranceId, 1)
        } else {
            null
        }

        synchronized(utteranceLock) {
            activeUtterance = utterance
        }

        // Chunk 0 flushes previous speech
        tts?.speak(firstChunk, TextToSpeech.QUEUE_FLUSH, null, firstSubId)

        // Chunk 1 is queued immediately with QUEUE_ADD so there is zero gap
        secondChunkInfo?.let { (chunkText, chunkId) ->
            tts?.speak(chunkText, TextToSpeech.QUEUE_ADD, null, chunkId)
        }
    }

    private fun makeSubUtteranceId(parentUtteranceId: String, chunkIndex: Int): String {
        return "${parentUtteranceId}__sub__${chunkIndex}"
    }

    private fun parseSubUtteranceId(subId: String?): Pair<String, Int>? {
        if (subId == null) return null
        val delimiter = "__sub__"
        val idx = subId.lastIndexOf(delimiter)
        if (idx == -1) return subId to 0
        val parentId = subId.substring(0, idx)
        val chunkIdx = subId.substring(idx + delimiter.length).toIntOrNull() ?: 0
        return parentId to chunkIdx
    }
    
    override fun stop() {
        pendingSpeak = null
        synchronized(utteranceLock) {
            activeUtterance = null
        }
        tts?.stop()
    }
    
    override fun pause() {
        pendingSpeak = null
        synchronized(utteranceLock) {
            activeUtterance = null
        }
        tts?.stop()
    }
    
    override fun resume() {
        // Native TTS doesn't support resume, caller should re-speak
    }
    
    override fun setSpeed(speed: Float) {
        tts?.setSpeechRate(speed)
    }
    
    override fun setPitch(pitch: Float) {
        tts?.setPitch(pitch)
    }
    
    override fun setCallback(callback: TTSCallback) {
        this.callback = callback
        // If TTS is already initialized, notify immediately
        if (isInitialized) {
            scope.launch {
                callback.onReady()
            }
        }
    }
    
    override fun cleanup() {
        pendingSpeak = null
        synchronized(utteranceLock) {
            activeUtterance = null
        }
        isListenerConfigured = false
        tts?.stop()
        tts?.shutdown()
        tts = null
        isInitialized = false
    }
    
    override fun isReady(): Boolean = isInitialized && tts != null
}

/**
 * Gradio TTS implementation
 */
class CoquiTTSPlayer(
    private val context: Context,
    private val spaceUrl: String,
    private val apiKey: String? = null
) : UnifiedTTSPlayer {
    
    private var coquiService: CoquiTTSService? = null
    private var callback: TTSCallback? = null
    private var currentSpeed = 1.0f
    private var currentPitch = 1.0f
    @Volatile
    private var isInitialized = false
    private val initDeferred = kotlinx.coroutines.CompletableDeferred<Boolean>()
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val mainScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    
    // Cache for pre-synthesized audio
    private val cacheLock = Any()
    private val audioCache = mutableMapOf<String, ireader.domain.models.tts.AudioData>()
    private val cacheSize = 3
    
    // Cache status tracking: utteranceId -> CacheStatus
    enum class CacheStatus { LOADING, CACHED, FAILED }
    private val cacheStatus = mutableMapOf<String, CacheStatus>()
    
    init {
        // Initialize asynchronously on IO dispatcher to avoid blocking main thread (no runBlocking)
        scope.launch {
            val ready = try {
                val service = CoquiTTSService(context, spaceUrl, apiKey)
                coquiService = service
                if (service.isAvailable()) {
                    isInitialized = true
                    true
                } else {
                    Log.error { "Gradio TTS not available" }
                    false
                }
            } catch (e: Exception) {
                Log.error { "Gradio TTS initialization failed: ${e.message}" }
                false
            }
            initDeferred.complete(ready)
        }
    }
    
    override fun speak(text: String, utteranceId: String) {
        scope.launch {
            if (!isReady() && !initDeferred.await()) {
                mainScope.launch {
                    callback?.onError(utteranceId, "Gradio TTS not initialized")
                }
                return@launch
            }
            try {
                mainScope.launch {
                    callback?.onStart(utteranceId)
                }
                
                Log.info { "Gradio TTS speaking: $utteranceId - ${text.take(50)}..." }
                
                // Check if audio is already cached
                val cachedAudio = synchronized(cacheLock) {
                    val data = audioCache.remove(utteranceId)
                    cacheStatus.remove(utteranceId)
                    data
                }
                
                val audioData = cachedAudio ?: run {
                    Log.info { "Gradio TTS synthesizing (not cached): $utteranceId" }
                    val result = coquiService?.synthesize(
                        text = text,
                        voiceId = "default",
                        speed = currentSpeed,
                        pitch = currentPitch
                    )
                    
                    result?.getOrNull() ?: run {
                        mainScope.launch {
                            callback?.onError(utteranceId, result?.exceptionOrNull()?.message ?: "Synthesis failed")
                        }
                        return@launch
                    }
                }
                
                Log.info { "Gradio TTS audio: ${audioData.samples.size} bytes, duration: ${audioData.duration}" }
                
                // Check if it's MP3 or PCM
                val isMp3 = audioData.samples.size > 3 &&
                           audioData.samples[0] == 0xFF.toByte() &&
                           (audioData.samples[1].toInt() and 0xE0) == 0xE0
                
                if (isMp3) {
                    // For MP3, use MediaPlayer with proper completion callback
                    val completionSignal = kotlinx.coroutines.CompletableDeferred<Unit>()
                    
                    playMp3WithCompletion(audioData.samples) {
                        completionSignal.complete(Unit)
                    }
                    
                    // Wait for actual completion with timeout
                    kotlinx.coroutines.withTimeoutOrNull(120000L) {
                        completionSignal.await()
                    }
                } else {
                    // For PCM, calculate actual duration from audio data
                    val bytesPerSample = audioData.bitsPerSample / 8
                    val totalSamples = if (bytesPerSample > 0) audioData.samples.size / bytesPerSample else 0
                    val calculatedDurationMs = if (audioData.sampleRate > 0 && audioData.channels > 0) {
                        (totalSamples * 1000L) / (audioData.sampleRate * audioData.channels)
                    } else {
                        audioData.duration.inWholeMilliseconds
                    }
                    
                    // Use the longer of calculated or reported duration
                    val duration = maxOf(calculatedDurationMs, audioData.duration.inWholeMilliseconds)
                        .coerceAtLeast(500L)
                    
                    Log.info { "Gradio TTS PCM duration: calculated=${calculatedDurationMs}ms, reported=${audioData.duration.inWholeMilliseconds}ms, using=${duration}ms" }
                    
                    // Play audio
                    coquiService?.playAudio(audioData)
                    
                    // Wait for actual duration plus buffer
                    kotlinx.coroutines.delay(duration + 300L)
                }
                
                Log.info { "Gradio TTS completed: $utteranceId" }
                
                mainScope.launch {
                    callback?.onDone(utteranceId)
                }
            } catch (e: Exception) {
                Log.error { "Gradio TTS error: ${e.message}" }
                mainScope.launch {
                    callback?.onError(utteranceId, e.message ?: "Unknown error")
                }
            }
        }
    }
    
    /**
     * Play MP3 audio with completion callback
     */
    private fun playMp3WithCompletion(mp3Bytes: ByteArray, onComplete: () -> Unit) {
        try {
            val tempFile = java.io.File.createTempFile("coqui_tts_", ".mp3", context.cacheDir)
            tempFile.writeBytes(mp3Bytes)
            
            val mediaPlayer = android.media.MediaPlayer()
            mediaPlayer.setDataSource(tempFile.absolutePath)
            mediaPlayer.setAudioAttributes(
                android.media.AudioAttributes.Builder()
                    .setUsage(android.media.AudioAttributes.USAGE_MEDIA)
                    .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            
            mediaPlayer.setOnPreparedListener { mp ->
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                    try {
                        val params = mp.playbackParams
                        params.speed = currentSpeed
                        mp.playbackParams = params
                    } catch (e: Exception) {
                        Log.warn { "Failed to set CoquiTTS MP3 playback speed: ${e.message}" }
                    }
                }
                mp.start()
                Log.info { "Gradio TTS MP3 playback started with speed $currentSpeed" }
            }
            
            mediaPlayer.setOnCompletionListener { mp ->
                mp.release()
                tempFile.delete()
                Log.info { "Gradio TTS MP3 playback completed" }
                onComplete()
            }
            
            mediaPlayer.setOnErrorListener { mp, what, extra ->
                Log.error { "Gradio TTS MediaPlayer error: what=$what, extra=$extra" }
                mp.release()
                tempFile.delete()
                onComplete()
                true
            }
            
            mediaPlayer.prepareAsync()
        } catch (e: Exception) {
            Log.error { "Failed to play MP3: ${e.message}" }
            onComplete()
        }
    }
    
    /**
     * Pre-cache the next N paragraphs for smoother playback
     */
    fun precacheParagraphs(paragraphs: List<Pair<String, String>>) {
        scope.launch {
            if (!isReady() && !initDeferred.await()) return@launch
            paragraphs.take(cacheSize).forEach { (utteranceId, text) ->
                // Skip if already cached or loading
                val shouldSkip = synchronized(cacheLock) {
                    audioCache.containsKey(utteranceId) || cacheStatus[utteranceId] == CacheStatus.LOADING
                }
                if (shouldSkip) return@forEach
                
                try {
                    synchronized(cacheLock) {
                        cacheStatus[utteranceId] = CacheStatus.LOADING
                    }
                    
                    val result = coquiService?.synthesize(
                        text = text,
                        voiceId = "default",
                        speed = currentSpeed,
                        pitch = currentPitch
                    )
                    
                    result?.onSuccess { audioData ->
                        synchronized(cacheLock) {
                            audioCache[utteranceId] = audioData
                            cacheStatus[utteranceId] = CacheStatus.CACHED
                        }
                    }?.onFailure { error ->
                        synchronized(cacheLock) {
                            cacheStatus[utteranceId] = CacheStatus.FAILED
                        }
                        Log.error { "Gradio TTS cache failed: ${error.message}" }
                    }
                } catch (e: Exception) {
                    synchronized(cacheLock) {
                        cacheStatus[utteranceId] = CacheStatus.FAILED
                    }
                    Log.error { "Gradio TTS cache error: ${e.message}" }
                }
            }
        }
    }
    
    /**
     * Get cache status for a specific utterance ID
     */
    fun getCacheStatus(utteranceId: String): CacheStatus? = synchronized(cacheLock) { cacheStatus[utteranceId] }
    
    /**
     * Get all cached utterance IDs
     */
    fun getCachedParagraphs(): Set<String> = synchronized(cacheLock) { audioCache.keys.toSet() }
    
    override fun stop() {
        coquiService?.stopAudio()
    }
    
    override fun pause() {
        coquiService?.pauseReading()
    }
    
    override fun resume() {
        // Gradio doesn't support resume, caller should re-speak
    }
    
    override fun setSpeed(speed: Float) {
        currentSpeed = speed.coerceIn(0.5f, 2.0f)
    }
    
    override fun setPitch(pitch: Float) {
        currentPitch = pitch.coerceIn(0.5f, 2.0f)
    }
    
    override fun setCallback(callback: TTSCallback) {
        this.callback = callback
    }
    
    override fun cleanup() {
        synchronized(cacheLock) {
            audioCache.clear()
            cacheStatus.clear()
        }
        coquiService?.cleanup()
        coquiService = null
        isInitialized = false
    }
    
    override fun isReady(): Boolean = isInitialized && coquiService != null
}
