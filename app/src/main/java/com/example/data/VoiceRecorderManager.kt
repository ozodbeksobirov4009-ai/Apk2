package com.example.data

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

data class RecordingState(
    val isRecording: Boolean = false,
    val elapsedSec: Int = 0,
    val locked: Boolean = false,
    val amplitude: Float = 0f,
)

class VoiceRecorderManager(private val context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var recorder: MediaRecorder? = null
    private var outputFile: File? = null
    private var timerJob: Job? = null

    private val _state = MutableStateFlow(RecordingState())
    val state: StateFlow<RecordingState> = _state.asStateFlow()

    fun start(): Boolean {
        if (_state.value.isRecording) return true
        return runCatching {
            val file = File(context.cacheDir, "voice_${System.currentTimeMillis()}.m4a")
            val r = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            r.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(64000)
                setAudioSamplingRate(44100)
                setOutputFile(file.absolutePath)
                prepare()
                start()
            }
            recorder = r
            outputFile = file
            _state.value = RecordingState(isRecording = true, elapsedSec = 0, locked = false)
            startTimer()
            true
        }.getOrElse {
            cancel()
            false
        }
    }

    fun lock() {
        _state.value = _state.value.copy(locked = true)
    }

    fun stopAndGetFile(): Pair<File, Int>? {
        val dur = _state.value.elapsedSec
        val file = outputFile
        stopTimer()
        runCatching {
            recorder?.stop()
        }
        runCatching {
            recorder?.release()
        }
        recorder = null
        outputFile = null
        _state.value = RecordingState()
        return if (file != null && file.exists() && file.length() > 100 && dur >= 1) {
            file to dur
        } else {
            file?.delete()
            null
        }
    }

    fun cancel() {
        stopTimer()
        runCatching { recorder?.stop() }
        runCatching { recorder?.release() }
        recorder = null
        outputFile?.delete()
        outputFile = null
        _state.value = RecordingState()
    }

    private fun startTimer() {
        stopTimer()
        val started = System.currentTimeMillis()
        timerJob = scope.launch {
            while (_state.value.isRecording) {
                val sec = ((System.currentTimeMillis() - started) / 1000L).toInt()
                val amp = runCatching { (recorder?.maxAmplitude ?: 0) / 32767f }.getOrDefault(0f)
                _state.value = _state.value.copy(elapsedSec = sec, amplitude = amp.coerceIn(0f, 1f))
                delay(160L)
            }
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
    }
}
