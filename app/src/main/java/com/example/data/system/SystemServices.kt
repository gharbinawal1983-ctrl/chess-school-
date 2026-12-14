package com.example.data.system

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioManager
import android.media.ToneGenerator
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Build
import android.speech.tts.TextToSpeech
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.R
import com.example.chess.ChessBoard
import com.example.chess.ChessMove
import com.example.chess.PieceType
import com.example.ui.theme.ArabicFormatters
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

class ConnectivityObserver(context: Context) {
    private val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    private val _isOffline = MutableStateFlow(!hasActiveInternet())
    val isOffline: StateFlow<Boolean> = _isOffline.asStateFlow()

    private val callback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            _isOffline.value = !hasActiveInternet()
        }

        override fun onLost(network: Network) {
            _isOffline.value = !hasActiveInternet()
        }

        override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
            _isOffline.value = !hasActiveInternet()
        }
    }

    init {
        runCatching {
            val req = NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build()
            cm.registerNetworkCallback(req, callback)
        }
    }

    private fun hasActiveInternet(): Boolean {
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    fun unregister() {
        runCatching { cm.unregisterNetworkCallback(callback) }
    }
}

class ArabicTtsManager(context: Context) {
    private var tts: TextToSpeech? = null
    private val _arabicVoiceAvailable = MutableStateFlow(false)
    val arabicVoiceAvailable: StateFlow<Boolean> = _arabicVoiceAvailable.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val res = tts?.setLanguage(Locale.forLanguageTag("ar-SA"))
                    ?: TextToSpeech.LANG_NOT_SUPPORTED
                val ok = res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED
                _arabicVoiceAvailable.value = ok
                if (!ok) {
                    _statusMessage.value = "الصوت العربي غير متوفر على هذا الجهاز. فعّل حزمة العربية في إعدادات تحويل النص إلى كلام."
                }
            } else {
                _arabicVoiceAvailable.value = false
                _statusMessage.value = "تعذر تشغيل محرك النطق الصوتي على هذا الجهاز."
            }
        }
    }

    fun speakArabic(text: String) {
        if (!_arabicVoiceAvailable.value) return
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "chess_move_${System.currentTimeMillis()}")
    }

    fun announceMove(boardBefore: ChessBoard, move: ChessMove) {
        if (!_arabicVoiceAvailable.value) return
        val text = buildArabicAnnouncement(boardBefore, move)
        speakArabic(text)
    }

    fun buildArabicAnnouncement(boardBefore: ChessBoard, move: ChessMove): String {
        val piece = boardBefore.pieceAt(move.from)
        val after = boardBefore.applyMove(move)
        val isCheck = after.isInCheck()
        val isMate = isCheck && after.generateLegalMoves().isEmpty()

        val base = when {
            move.isCastleKingSide -> "تبييت قصير"
            move.isCastleQueenSide -> "تبييت طويل"
            piece != null -> {
                val pieceName = when (piece.type) {
                    PieceType.KING -> "الملك"
                    PieceType.QUEEN -> "الوزير"
                    PieceType.ROOK -> "الرخ"
                    PieceType.BISHOP -> "الفيل"
                    PieceType.KNIGHT -> "الحصان"
                    PieceType.PAWN -> "البيدق"
                }
                val dest = move.to.toAlgebraic()
                if (move.isCapture) "أخذ $pieceName على $dest" else "$pieceName إلى $dest"
            }
            else -> "نقلة إلى ${move.to.toAlgebraic()}"
        }
        return when {
            isMate -> "$base، كش مات!"
            isCheck -> "$base، كش"
            else -> base
        }
    }

    fun shutdown() {
        runCatching { tts?.shutdown() }
    }
}

object ChessSoundPlayer {
    private const val SAMPLE_RATE = 22050

    private val toneGen by lazy {
        runCatching { ToneGenerator(AudioManager.STREAM_NOTIFICATION, 45) }.getOrNull()
    }

    private fun synthToneSamples(freqsHz: DoubleArray, durationMs: Int, amplitude: Double): ShortArray {
        val count = (SAMPLE_RATE * durationMs / 1000).coerceAtLeast(1)
        val out = ShortArray(count)
        for (i in 0 until count) {
            val env = kotlin.math.exp(-6.0 * i / count)
            var sum = 0.0
            for (f in freqsHz) {
                sum += kotlin.math.sin(2.0 * kotlin.math.PI * f * i / SAMPLE_RATE)
            }
            val normalized = (sum / freqsHz.size) * env * amplitude
            out[i] = (normalized * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun playSamplesAsync(samples: ShortArray, fallbackTone: Int) {
        val played = runCatching {
            val track = android.media.AudioTrack.Builder()
                .setAudioAttributes(
                    android.media.AudioAttributes.Builder()
                        .setUsage(android.media.AudioAttributes.USAGE_GAME)
                        .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    android.media.AudioFormat.Builder()
                        .setEncoding(android.media.AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(android.media.AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(samples.size * 2)
                .setTransferMode(android.media.AudioTrack.MODE_STATIC)
                .build()
            track.write(samples, 0, samples.size)
            track.setNotificationMarkerPosition(samples.size)
            track.setPlaybackPositionUpdateListener(object : android.media.AudioTrack.OnPlaybackPositionUpdateListener {
                override fun onMarkerReached(t: android.media.AudioTrack?) {
                    runCatching { t?.release() }
                }
                override fun onPeriodicNotification(t: android.media.AudioTrack?) {}
            })
            track.play()
            true
        }.getOrDefault(false)

        if (!played) {
            runCatching { toneGen?.startTone(fallbackTone, 55) }
        }
    }

    fun playMoveSound(
        enabled: Boolean,
        isCapture: Boolean = false,
        isCheck: Boolean = false,
        isCheckmate: Boolean = false
    ) {
        if (!enabled) return
        when {
            isCheckmate -> playSamplesAsync(
                synthToneSamples(doubleArrayOf(523.25, 659.25, 783.99), 260, 0.55),
                ToneGenerator.TONE_PROP_PROMPT
            )
            isCheck -> playSamplesAsync(
                synthToneSamples(doubleArrayOf(660.0, 880.0), 120, 0.50),
                ToneGenerator.TONE_PROP_BEEP2
            )
            isCapture -> playSamplesAsync(
                synthToneSamples(doubleArrayOf(220.0, 440.0), 75, 0.55),
                ToneGenerator.TONE_PROP_ACK
            )
            else -> playSamplesAsync(
                synthToneSamples(doubleArrayOf(310.0), 48, 0.42),
                ToneGenerator.TONE_PROP_BEEP
            )
        }
    }
}

object ReviewNotificationHelper {
    private const val CHANNEL_ID = "chess_school_daily_review"

    fun showReviewReminder(context: Context, dueCount: Int, streakDays: Int): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return false
        }
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "تذكير مراجعة الشطرنج اليومية",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            manager.createNotificationChannel(channel)
        }
        val notif = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("مراجعة اليوم في مدرسة الشطرنج")
            .setContentText(
                "لديك ${ArabicFormatters.countPhrase(dueCount, "عنصر واحد مستحق", "عنصران مستحقان", "عناصر مستحقة", "عنصرًا مستحقًا")} للمراجعة • سلسلتك الحالية: ${ArabicFormatters.daysCount(streakDays)}"
            )
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(4012, notif)
        return true
    }

    fun showCorrespondenceTurnNotification(
        context: Context,
        roomTitle: String,
        opponentName: String
    ): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return false
        }
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "تذكير مراجعة الشطرنج اليومية",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            manager.createNotificationChannel(channel)
        }
        val notif = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("دورك في شطرنج المراسلة")
            .setContentText("لعب $opponentName نقلته في غرفة «$roomTitle» — افتح الغرفة للرد.")
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(4019, notif)
        return true
    }
}
