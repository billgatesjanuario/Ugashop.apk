package com.example.util

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import android.util.Log
import androidx.core.content.ContextCompat
import java.io.File

private const val VOICE_TAG = "UgashopVoice"

data class RecordedVoiceNote(
    val filePath: String,
    val durationSec: Int,
)

object VoiceNoteHelper {

    fun hasAudioPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO,
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun formatDuration(seconds: Int): String {
        val safe = seconds.coerceAtLeast(0)
        val mins = safe / 60
        val secs = safe % 60
        return "%d:%02d".format(mins, secs)
    }

    fun createOutputFile(context: Context): File {
        val dir = File(context.filesDir, "ugashop_voice").apply { mkdirs() }
        return File(dir, "voice_${System.currentTimeMillis()}.m4a")
    }
}

/**
 * Android 7–17+ (including Android 13+) safe voice note recorder backed by MediaRecorder.
 */
class VoiceNoteRecorder(private val context: Context) {
    private var recorder: MediaRecorder? = null
    private var outputFile: File? = null
    private var startedAtMs: Long = 0L

    val isRecording: Boolean
        get() = recorder != null

    fun start(): Result<File> {
        stopAndDiscard()
        return runCatching {
            val file = VoiceNoteHelper.createOutputFile(context)
            val mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            mediaRecorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(64_000)
                setAudioSamplingRate(22_050)
                setAudioChannels(1)
                setOutputFile(file.absolutePath)
                prepare()
                start()
            }
            recorder = mediaRecorder
            outputFile = file
            startedAtMs = System.currentTimeMillis()
            file
        }.onFailure { err ->
            Log.e(VOICE_TAG, "Failed to start voice recording", err)
            stopAndDiscard()
        }
    }

    fun stopAndSave(): RecordedVoiceNote? {
        val current = recorder ?: return null
        val file = outputFile
        val elapsedSec = (((System.currentTimeMillis() - startedAtMs) + 500L) / 1000L)
            .toInt()
            .coerceAtLeast(1)
        recorder = null
        outputFile = null
        return runCatching {
            current.stop()
            current.release()
            if (file != null && file.exists() && file.length() > 0L) {
                RecordedVoiceNote(filePath = file.absolutePath, durationSec = elapsedSec)
            } else {
                null
            }
        }.getOrElse { err ->
            Log.w(VOICE_TAG, "Failed to stop voice recording cleanly: ${err.message}")
            runCatching { current.release() }
            runCatching { file?.delete() }
            null
        }
    }

    fun stopAndDiscard() {
        val current = recorder
        val file = outputFile
        recorder = null
        outputFile = null
        if (current != null) {
            runCatching { current.stop() }
            runCatching { current.release() }
        }
        if (file != null && file.exists()) {
            runCatching { file.delete() }
        }
    }
}

/**
 * Lightweight single-active voice note player for chat bubbles.
 */
class VoiceNotePlayer {
    private var mediaPlayer: MediaPlayer? = null
    private var currentPath: String? = null

    fun play(
        filePath: String,
        onCompleted: () -> Unit,
        onError: (String) -> Unit,
    ) {
        stop()
        val file = File(filePath)
        if (!file.exists()) {
            onError("Voice note file is unavailable on this device.")
            return
        }
        runCatching {
            val player = MediaPlayer().apply {
                setDataSource(file.absolutePath)
                setOnCompletionListener {
                    stop()
                    onCompleted()
                }
                setOnErrorListener { _, _, _ ->
                    stop()
                    onError("Could not play this voice note.")
                    true
                }
                prepare()
                start()
            }
            mediaPlayer = player
            currentPath = filePath
        }.onFailure { err ->
            Log.e(VOICE_TAG, "Playback error", err)
            stop()
            onError("Could not play this voice note.")
        }
    }

    fun isPlaying(filePath: String): Boolean {
        return currentPath == filePath && runCatching { mediaPlayer?.isPlaying == true }.getOrDefault(false)
    }

    fun stop() {
        val existing = mediaPlayer
        mediaPlayer = null
        currentPath = null
        if (existing != null) {
            runCatching {
                if (existing.isPlaying) existing.stop()
            }
            runCatching { existing.release() }
        }
    }
}
