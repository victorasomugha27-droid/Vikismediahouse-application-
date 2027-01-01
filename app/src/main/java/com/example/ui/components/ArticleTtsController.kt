package com.example.ui.components

import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.TextDecrease
import androidx.compose.material.icons.filled.TextIncrease
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ForestGreen
import java.util.Locale
import java.util.UUID

@Stable
class ArticleTtsState(private val ttsProvider: () -> TextToSpeech?) {
    var isReady by mutableStateOf(false)
        internal set
    var isSpeaking by mutableStateOf(false)
        internal set
    var activeArticleId by mutableStateOf<String?>(null)
        internal set

    fun speak(articleId: String, text: String) {
        val engine = ttsProvider() ?: return
        if (!isReady) return
        val clean = text.trim().take(3800)
        if (clean.isEmpty()) return
        activeArticleId = articleId
        isSpeaking = true
        engine.speak(clean, TextToSpeech.QUEUE_FLUSH, null, "vikis_${UUID.randomUUID()}")
    }

    fun stop() {
        ttsProvider()?.stop()
        isSpeaking = false
        activeArticleId = null
    }
}

/**
 * On-device Text-to-Speech controller for reading news articles aloud (works completely offline).
 */
@Composable
fun rememberArticleTts(): ArticleTtsState {
    val context = LocalContext.current
    var engine by remember { mutableStateOf<TextToSpeech?>(null) }
    val state = remember { ArticleTtsState { engine } }

    DisposableEffect(context) {
        var instance: TextToSpeech? = null
        instance = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                runCatching {
                    val res = instance?.setLanguage(Locale.getDefault())
                    if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                        instance?.setLanguage(Locale.ENGLISH)
                    }
                    instance?.setSpeechRate(0.96f)
                }
                instance?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        state.isSpeaking = true
                    }

                    override fun onDone(utteranceId: String?) {
                        state.isSpeaking = false
                        state.activeArticleId = null
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        state.isSpeaking = false
                        state.activeArticleId = null
                    }
                })
                state.isReady = true
            }
        }
        engine = instance
        onDispose {
            runCatching {
                instance?.stop()
                instance?.shutdown()
            }
            engine = null
        }
    }
    return state
}

/**
 * Accessible reader toolbar providing on-device Listen Aloud (TTS) and A-/A+ text scaling.
 */
@Composable
fun ArticleReaderControlsBar(
    articleId: String,
    fullSpeechText: String,
    ttsState: ArticleTtsState,
    textScale: Float,
    onTextScaleChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val speakingThis = ttsState.isSpeaking && ttsState.activeArticleId == articleId
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            OutlinedButton(
                onClick = {
                    if (speakingThis) ttsState.stop()
                    else ttsState.speak(articleId, fullSpeechText)
                },
                enabled = ttsState.isReady,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("reader_listen_button")
            ) {
                Icon(
                    imageVector = if (speakingThis) Icons.Filled.Stop else Icons.Filled.VolumeUp,
                    contentDescription = if (speakingThis) "Stop reading" else "Listen to article",
                    tint = ForestGreen,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (speakingThis) "Stop" else "Listen",
                    maxLines = 1
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { onTextScaleChange((textScale - 0.1f).coerceAtLeast(0.85f)) },
                    enabled = textScale > 0.86f,
                    modifier = Modifier.testTag("reader_text_decrease")
                ) {
                    Icon(
                        imageVector = Icons.Filled.TextDecrease,
                        contentDescription = "Decrease text size",
                        modifier = Modifier.size(20.dp)
                    )
                }
                Text(
                    text = "${(textScale * 100).toInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                IconButton(
                    onClick = { onTextScaleChange((textScale + 0.1f).coerceAtMost(1.45f)) },
                    enabled = textScale < 1.44f,
                    modifier = Modifier.testTag("reader_text_increase")
                ) {
                    Icon(
                        imageVector = Icons.Filled.TextIncrease,
                        contentDescription = "Increase text size",
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
