package com.hanzijourney.app.ui.components

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.hanzijourney.app.HanziApp
import com.hanzijourney.app.R
import com.hanzijourney.app.domain.audio.SpeechStatus
import com.hanzijourney.app.domain.model.UserSettings
import com.hanzijourney.app.ui.theme.Spacing

/** Nút nghe + thông báo rõ ràng khi máy không có giọng tiếng Trung hoặc âm thanh đang tắt. */
@Composable
fun SpeakButton(text: String, modifier: Modifier = Modifier, label: String = stringResource(R.string.audio_listen)) {
    val context = LocalContext.current
    val container = (context.applicationContext as HanziApp).container
    val player = container.speechPlayer
    val status by player.status.collectAsState()
    val settings by container.settingsRepository.settings.collectAsState(initial = UserSettings())
    var tapped by remember(text) { mutableStateOf(false) }

    DisposableEffect(text) { onDispose { player.stop() } }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        OutlinedButton(
            onClick = {
                tapped = true
                if (settings.soundEnabled) player.speak(text)
            },
            modifier = Modifier.heightIn(min = Spacing.touchTarget)
        ) {
            Text("🔊 $label", style = MaterialTheme.typography.titleMedium)
        }
        if (tapped) {
            if (!settings.soundEnabled) {
                Text(stringResource(R.string.audio_sound_off), style = MaterialTheme.typography.bodyMedium)
            } else when (status) {
                SpeechStatus.NO_CHINESE_VOICE -> {
                    Text(stringResource(R.string.audio_no_voice), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                    TextButton(
                        onClick = {
                            try {
                                context.startActivity(Intent("com.android.settings.TTS_SETTINGS").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                            } catch (e: Exception) {
                                try {
                                    context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                                } catch (e2: Exception) { /* bỏ qua */ }
                            }
                        }
                    ) { Text(stringResource(R.string.audio_open_settings)) }
                }
                SpeechStatus.ENGINE_UNAVAILABLE ->
                    Text(stringResource(R.string.audio_no_engine), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                else -> Unit
            }
        }
    }
}
