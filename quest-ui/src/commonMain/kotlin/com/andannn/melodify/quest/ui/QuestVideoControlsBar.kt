/*
 * Copyright 2026, the Melodify project contributors
 * SPDX-License-Identifier: Apache-2.0
 */
package com.andannn.melodify.quest.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.BrightnessLow
import androidx.compose.material.icons.rounded.BrightnessMedium
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.ShuffleOn
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.andannn.melodify.domain.model.PlayMode
import com.andannn.melodify.domain.model.PlayerState
import com.andannn.melodify.shared.compose.common.getIcon
import com.andannn.melodify.shared.compose.common.theme.MelodifyTheme
import com.andannn.melodify.shared.compose.components.play.control.PlayerUiEvent
import com.andannn.melodify.shared.compose.components.play.control.PlayerUiState
import com.andannn.melodify.shared.compose.components.play.control.rememberPlayerPresenter
import com.andannn.melodify.shared.compose.popup.snackbar.SnackBarController
import com.andannn.melodify.util.volumn.VolumeController
import io.github.andannn.popup.PopupHostState
import kotlin.math.roundToInt

const val QUEST_VIDEO_MIN_SCALE = 0.5f
const val QUEST_VIDEO_MAX_SCALE = 2.0f
const val QUEST_VIDEO_DEFAULT_SCALE = 1.0f

data class QuestVideoSettings(
    val projection: QuestVideoProjection = QuestVideoProjection.Flat,
    val stereoMode: QuestVideoStereoMode = QuestVideoStereoMode.Mono,
    val scale: Float = QUEST_VIDEO_DEFAULT_SCALE,
)

val QuestVideoProjection.isImmersive get() =
    this == QuestVideoProjection.Vr180 || this == QuestVideoProjection.Vr360

enum class QuestVideoProjection(
    val label: String,
    val shortLabel: String,
) {
    Flat("平面", "平面"),
    Curved("弧形", "弧形"),
    Vr180("180°", "180°"),
    Vr360("360°", "360°"),
}

enum class QuestVideoStereoMode(
    val label: String,
    val shortLabel: String,
) {
    Mono("2D", "2D"),
    SideBySide("左右 SBS", "SBS"),
    TopBottom("上下 OU", "OU"),
}

private enum class QuestHudPopup {
    None,
    Volume,
    Brightness,
    VrMode,
}

/**
 * Full-screen HUD video controls overlay attached directly in front of the video surface.
 */
@Composable
fun QuestVideoControlsBar(
    volumeController: VolumeController,
    brightness: Float,
    canAdjustBrightness: Boolean,
    onBrightnessChange: (Float) -> Unit,
    onRequestBrightnessPermission: () -> Unit,
    projection: QuestVideoProjection,
    stereoMode: QuestVideoStereoMode,
    videoScale: Float = QUEST_VIDEO_DEFAULT_SCALE,
    showVrModeControls: Boolean = true,
    onProjectionChange: (QuestVideoProjection) -> Unit,
    onStereoModeChange: (QuestVideoStereoMode) -> Unit,
    onVideoScaleChange: (Float) -> Unit = {},
    isPassthroughEnabled: Boolean,
    onTogglePassthrough: () -> Unit,
    onRecenterView: () -> Unit = {},
    onDismissOverlay: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val popupHostState = remember { PopupHostState() }
    val snackBarController = remember { SnackBarController() }
    val playerUiState =
        rememberPlayerPresenter(
            popupHostState = popupHostState,
            snackBarController = snackBarController,
        ).present()
    val active = playerUiState as? PlayerUiState.Active

    val currentVolume by volumeController
        .getCurrentVolumeFlow()
        .collectAsState(initial = volumeController.getCurrentVolume())
    val maxVolume = remember(volumeController) { volumeController.getMaxVolume().coerceAtLeast(1) }
    var lastNonZeroVolume by remember { mutableIntStateOf(currentVolume.coerceAtLeast(1)) }
    if (currentVolume > 0) {
        lastNonZeroVolume = currentVolume
    }

    var isDoubleSpeed by remember { mutableStateOf(false) }

    QuestVideoControlsBarContent(
        title = active?.mediaItem?.name ?: "Video Player",
        isPlaying = active?.playerState == PlayerState.PLAYING,
        progress = active?.progress ?: 0f,
        durationMs = active?.duration ?: 0L,
        isShuffle = active?.isShuffle ?: false,
        playMode = active?.playMode ?: PlayMode.REPEAT_ALL,
        currentVolume = currentVolume,
        maxVolume = maxVolume,
        brightness = brightness,
        canAdjustBrightness = canAdjustBrightness,
        projection = projection,
        stereoMode = stereoMode,
        videoScale = videoScale,
        showVrModeControls = showVrModeControls,
        controlsEnabled = active != null,
        isDoubleSpeed = isDoubleSpeed,
        isPassthroughEnabled = isPassthroughEnabled,
        onPrevious = { active?.eventSink?.invoke(PlayerUiEvent.OnPreviousButtonClick) },
        onSeekBackward = { active?.eventSink?.invoke(PlayerUiEvent.OnSeekBackwardGesture) },
        onPlayPause = { active?.eventSink?.invoke(PlayerUiEvent.OnPlayButtonClick) },
        onSeekForward = { active?.eventSink?.invoke(PlayerUiEvent.OnSeekForwardGesture) },
        onNext = { active?.eventSink?.invoke(PlayerUiEvent.OnNextButtonClick) },
        onToggleShuffle = { active?.eventSink?.invoke(PlayerUiEvent.OnShuffleButtonClick) },
        onTogglePlayMode = { active?.eventSink?.invoke(PlayerUiEvent.OnPlayModeButtonClick) },
        onVolumeChange = { volumeController.setVolume(it) },
        onToggleMute = {
            if (currentVolume > 0) {
                volumeController.setVolume(0)
            } else {
                volumeController.setVolume(lastNonZeroVolume.coerceAtLeast(1))
            }
        },
        onBrightnessChange = onBrightnessChange,
        onRequestBrightnessPermission = onRequestBrightnessPermission,
        onProjectionChange = onProjectionChange,
        onStereoModeChange = onStereoModeChange,
        onVideoScaleChange = onVideoScaleChange,
        onSeekTo = { active?.eventSink?.invoke(PlayerUiEvent.OnProgressChange(it)) },
        onToggleSpeed = {
            isDoubleSpeed = !isDoubleSpeed
            active?.eventSink?.invoke(
                if (isDoubleSpeed) {
                    PlayerUiEvent.OnSetDoublePlaySpeed
                } else {
                    PlayerUiEvent.OnSetPlaySpeedToNormal
                },
            )
        },
        onTogglePassthrough = onTogglePassthrough,
        onRecenterView = onRecenterView,
        onDismissOverlay = onDismissOverlay,
        modifier = modifier,
    )
}

@Composable
internal fun QuestVideoControlsBarContent(
    title: String,
    isPlaying: Boolean,
    progress: Float,
    durationMs: Long,
    isShuffle: Boolean,
    playMode: PlayMode,
    currentVolume: Int,
    maxVolume: Int,
    brightness: Float,
    canAdjustBrightness: Boolean,
    projection: QuestVideoProjection,
    stereoMode: QuestVideoStereoMode,
    videoScale: Float,
    showVrModeControls: Boolean,
    controlsEnabled: Boolean,
    isDoubleSpeed: Boolean,
    isPassthroughEnabled: Boolean,
    onPrevious: () -> Unit,
    onSeekBackward: () -> Unit,
    onPlayPause: () -> Unit,
    onSeekForward: () -> Unit,
    onNext: () -> Unit,
    onToggleShuffle: () -> Unit,
    onTogglePlayMode: () -> Unit,
    onVolumeChange: (Int) -> Unit,
    onToggleMute: () -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onRequestBrightnessPermission: () -> Unit,
    onProjectionChange: (QuestVideoProjection) -> Unit,
    onStereoModeChange: (QuestVideoStereoMode) -> Unit,
    onVideoScaleChange: (Float) -> Unit,
    onSeekTo: (Float) -> Unit,
    onToggleSpeed: () -> Unit,
    onTogglePassthrough: () -> Unit,
    onRecenterView: () -> Unit,
    onDismissOverlay: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var isSeeking by remember { mutableStateOf(false) }
    var seekSliderValue by remember { mutableFloatStateOf(0f) }
    var activePopup by remember { mutableStateOf(QuestHudPopup.None) }
    val currentProgress = if (isSeeking) seekSliderValue else progress.coerceIn(0f, 1f)
    val currentPositionMs = (durationMs * currentProgress).toLong()
    val backgroundInteraction = remember { MutableInteractionSource() }
    val popupCardInteraction = remember { MutableInteractionSource() }

    val volumeIcon =
        when {
            currentVolume <= 0 -> Icons.AutoMirrored.Rounded.VolumeOff
            currentVolume * 2 < maxVolume -> Icons.AutoMirrored.Rounded.VolumeDown
            else -> Icons.AutoMirrored.Rounded.VolumeUp
        }
    val brightnessIcon =
        when {
            brightness < 0.35f -> Icons.Rounded.BrightnessLow
            brightness < 0.7f -> Icons.Rounded.BrightnessMedium
            else -> Icons.Rounded.BrightnessHigh
        }

    CompositionLocalProvider(LocalContentColor provides Color.White) {
        Box(
            modifier =
                modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = backgroundInteraction,
                        indication = null,
                        onClick = {
                            if (activePopup != QuestHudPopup.None) {
                                activePopup = QuestHudPopup.None
                            } else {
                                onDismissOverlay()
                            }
                        },
                    ).padding(horizontal = 16.dp, vertical = 12.dp),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Expandable Volume / Brightness / VR Mode Popup Card (floats above dock)
                AnimatedVisibility(
                    visible = activePopup != QuestHudPopup.None,
                    enter = fadeIn(),
                    exit = fadeOut(),
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.94f),
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier =
                            Modifier
                                .width(if (activePopup == QuestHudPopup.VrMode) 440.dp else 360.dp)
                                .clickable(
                                    interactionSource = popupCardInteraction,
                                    indication = null,
                                    onClick = {},
                                ),
                    ) {
                        when (activePopup) {
                            QuestHudPopup.Volume -> {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    IconButton(
                                        onClick = onToggleMute,
                                        modifier = Modifier.size(44.dp),
                                    ) {
                                        Icon(
                                            imageVector = volumeIcon,
                                            contentDescription = "Mute",
                                            tint = Color.White,
                                        )
                                    }

                                    Slider(
                                        value = currentVolume.toFloat(),
                                        valueRange = 0f..maxVolume.toFloat(),
                                        onValueChange = { onVolumeChange(it.roundToInt()) },
                                        colors =
                                            SliderDefaults.colors(
                                                thumbColor = Color.White,
                                                activeTrackColor = Color.White,
                                                inactiveTrackColor = Color.White.copy(alpha = 0.35f),
                                            ),
                                        modifier = Modifier.weight(1f),
                                    )

                                    val volumePercent = (currentVolume * 100f / maxVolume).roundToInt().coerceIn(0, 100)
                                    Text(
                                        text = "$volumePercent%",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color.White,
                                        modifier = Modifier.width(44.dp),
                                    )
                                }
                            }

                            QuestHudPopup.Brightness -> {
                                if (canAdjustBrightness) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                        Icon(
                                            imageVector = brightnessIcon,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(28.dp),
                                        )

                                        Slider(
                                            value = brightness.coerceIn(0.02f, 1f),
                                            valueRange = 0.02f..1f,
                                            onValueChange = onBrightnessChange,
                                            colors =
                                                SliderDefaults.colors(
                                                    thumbColor = Color.White,
                                                    activeTrackColor = Color.White,
                                                    inactiveTrackColor = Color.White.copy(alpha = 0.35f),
                                                ),
                                            modifier = Modifier.weight(1f),
                                        )

                                        val brightnessPercent = (brightness * 100f).roundToInt().coerceIn(2, 100)
                                        Text(
                                            text = "$brightnessPercent%",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = Color.White,
                                            modifier = Modifier.width(44.dp),
                                        )
                                    }
                                } else {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            text = "Allow system brightness access",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color.White,
                                            modifier = Modifier.weight(1f),
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Button(onClick = onRequestBrightnessPermission) {
                                            Text(text = "Grant")
                                        }
                                    }
                                }
                            }

                            QuestHudPopup.VrMode -> {
                                Column(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        text = "画面形态",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White.copy(alpha = 0.78f),
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        QuestVideoProjection.entries.forEach { item ->
                                            VrModeOptionChip(
                                                label = item.label,
                                                selected = projection == item,
                                                onClick = { onProjectionChange(item) },
                                                modifier = Modifier.weight(1f),
                                            )
                                        }
                                    }

                                    Text(
                                        text = "3D 立体",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White.copy(alpha = 0.78f),
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        QuestVideoStereoMode.entries.forEach { item ->
                                            VrModeOptionChip(
                                                label = item.label,
                                                selected = stereoMode == item,
                                                onClick = { onStereoModeChange(item) },
                                                modifier = Modifier.weight(1f),
                                            )
                                        }
                                    }

                                    val scaleEnabled = !projection.isImmersive
                                    val clampedScale = videoScale.coerceIn(QUEST_VIDEO_MIN_SCALE, QUEST_VIDEO_MAX_SCALE)
                                    val scalePercent = (clampedScale * 100f).roundToInt()
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            text = if (scaleEnabled) "画面缩放 ($scalePercent%)" else "画面缩放（全景模式不可用）",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color.White.copy(alpha = if (scaleEnabled) 0.78f else 0.45f),
                                        )
                                        TextButton(
                                            enabled = scaleEnabled && scalePercent != 100,
                                            onClick = { onVideoScaleChange(QUEST_VIDEO_DEFAULT_SCALE) },
                                        ) {
                                            Text(
                                                text = "100%",
                                                style = MaterialTheme.typography.labelLarge,
                                            )
                                        }
                                    }
                                    Slider(
                                        value = clampedScale,
                                        enabled = scaleEnabled,
                                        valueRange = QUEST_VIDEO_MIN_SCALE..QUEST_VIDEO_MAX_SCALE,
                                        onValueChange = onVideoScaleChange,
                                        colors =
                                            SliderDefaults.colors(
                                                thumbColor = Color.White,
                                                activeTrackColor = Color.White,
                                                inactiveTrackColor = Color.White.copy(alpha = 0.35f),
                                            ),
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                            }

                            QuestHudPopup.None -> Unit
                        }
                    }
                }

                // Floating Dock Control Bar
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.92f),
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .clickable(
                                interactionSource = popupCardInteraction,
                                indication = null,
                                onClick = {},
                            ),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        // Row 1: Title + quick mode/environment actions
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )

                            TextButton(
                                enabled = controlsEnabled,
                                onClick = onToggleSpeed,
                            ) {
                                Text(
                                    text = if (isDoubleSpeed) "2.0x" else "1.0x",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White,
                                )
                            }

                            if (showVrModeControls) {
                                val vrModeLabel =
                                    when {
                                        projection == QuestVideoProjection.Flat && stereoMode == QuestVideoStereoMode.Mono -> "2D"
                                        stereoMode == QuestVideoStereoMode.Mono -> projection.shortLabel
                                        else -> "${projection.shortLabel}·${stereoMode.shortLabel}"
                                    }
                                TextButton(
                                    onClick = {
                                        activePopup =
                                            if (activePopup == QuestHudPopup.VrMode) {
                                                QuestHudPopup.None
                                            } else {
                                                QuestHudPopup.VrMode
                                            }
                                    },
                                ) {
                                    Text(
                                        text = vrModeLabel,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color.White,
                                    )
                                }
                            }

                            IconToggleButton(
                                checked = activePopup == QuestHudPopup.Volume,
                                onCheckedChange = {
                                    activePopup =
                                        if (activePopup == QuestHudPopup.Volume) {
                                            QuestHudPopup.None
                                        } else {
                                            QuestHudPopup.Volume
                                        }
                                },
                                modifier = Modifier.size(44.dp),
                            ) {
                                Icon(
                                    imageVector = volumeIcon,
                                    contentDescription = "Volume",
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp),
                                )
                            }

                            IconToggleButton(
                                checked = activePopup == QuestHudPopup.Brightness,
                                onCheckedChange = {
                                    activePopup =
                                        if (activePopup == QuestHudPopup.Brightness) {
                                            QuestHudPopup.None
                                        } else {
                                            QuestHudPopup.Brightness
                                        }
                                },
                                modifier = Modifier.size(44.dp),
                            ) {
                                Icon(
                                    imageVector = brightnessIcon,
                                    contentDescription = "Brightness",
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp),
                                )
                            }

                            IconButton(
                                onClick = onRecenterView,
                                modifier = Modifier.size(44.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CenterFocusStrong,
                                    contentDescription = "视角回正",
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp),
                                )
                            }

                            IconToggleButton(
                                checked = isPassthroughEnabled,
                                onCheckedChange = { onTogglePassthrough() },
                                modifier = Modifier.size(44.dp),
                            ) {
                                Icon(
                                    imageVector =
                                        if (isPassthroughEnabled) {
                                            Icons.Rounded.Visibility
                                        } else {
                                            Icons.Rounded.VisibilityOff
                                        },
                                    contentDescription = "Toggle Passthrough",
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp),
                                )
                            }

                            IconButton(
                                onClick = onDismissOverlay,
                                modifier = Modifier.size(44.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "隐藏控制栏",
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        }

                        // Row 2: Seek bar + timestamps
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = formatDuration(currentPositionMs),
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                            )

                            Spacer(modifier = Modifier.width(12.dp))

                            Slider(
                                value = currentProgress,
                                enabled = controlsEnabled,
                                onValueChange = {
                                    isSeeking = true
                                    seekSliderValue = it
                                },
                                onValueChangeFinished = {
                                    isSeeking = false
                                    onSeekTo(seekSliderValue)
                                },
                                colors =
                                    SliderDefaults.colors(
                                        thumbColor = Color.White,
                                        activeTrackColor = Color.White,
                                        inactiveTrackColor = Color.White.copy(alpha = 0.35f),
                                    ),
                                modifier = Modifier.weight(1f),
                            )

                            Spacer(modifier = Modifier.width(12.dp))

                            Text(
                                text = formatDuration(durationMs),
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White.copy(alpha = 0.85f),
                            )
                        }

                        // Row 3: Transport controls + Shuffle / PlayMode
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.align(Alignment.CenterStart),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                IconToggleButton(
                                    checked = isShuffle,
                                    enabled = controlsEnabled,
                                    onCheckedChange = { onToggleShuffle() },
                                    modifier = Modifier.size(44.dp),
                                ) {
                                    Icon(
                                        imageVector = if (isShuffle) Icons.Rounded.ShuffleOn else Icons.Rounded.Shuffle,
                                        contentDescription = "Shuffle",
                                        tint = if (isShuffle) Color.White else Color.White.copy(alpha = 0.72f),
                                        modifier = Modifier.size(24.dp),
                                    )
                                }

                                IconButton(
                                    enabled = controlsEnabled,
                                    onClick = onTogglePlayMode,
                                    modifier = Modifier.size(44.dp),
                                ) {
                                    Icon(
                                        imageVector = playMode.getIcon(),
                                        contentDescription = "Play Mode",
                                        tint = Color.White,
                                        modifier = Modifier.size(24.dp),
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.align(Alignment.Center),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                            ) {
                                IconButton(
                                    enabled = controlsEnabled,
                                    onClick = onPrevious,
                                    modifier = Modifier.size(48.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.SkipPrevious,
                                        contentDescription = "Previous",
                                        tint = Color.White,
                                        modifier = Modifier.size(30.dp),
                                    )
                                }

                                IconButton(
                                    enabled = controlsEnabled,
                                    onClick = onSeekBackward,
                                    modifier = Modifier.size(48.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Replay10,
                                        contentDescription = "Seek Backward 10s",
                                        tint = Color.White,
                                        modifier = Modifier.size(30.dp),
                                    )
                                }

                                IconButton(
                                    enabled = controlsEnabled,
                                    onClick = onPlayPause,
                                    colors =
                                        IconButtonDefaults.iconButtonColors(
                                            containerColor = Color.White.copy(alpha = 0.22f),
                                            contentColor = Color.White,
                                        ),
                                    modifier = Modifier.size(56.dp).clip(CircleShape),
                                ) {
                                    Icon(
                                        imageVector =
                                            if (isPlaying) {
                                                Icons.Rounded.Pause
                                            } else {
                                                Icons.Rounded.PlayArrow
                                            },
                                        contentDescription = if (isPlaying) "Pause" else "Play",
                                        tint = Color.White,
                                        modifier = Modifier.size(34.dp),
                                    )
                                }

                                IconButton(
                                    enabled = controlsEnabled,
                                    onClick = onSeekForward,
                                    modifier = Modifier.size(48.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Forward10,
                                        contentDescription = "Seek Forward 10s",
                                        tint = Color.White,
                                        modifier = Modifier.size(30.dp),
                                    )
                                }

                                IconButton(
                                    enabled = controlsEnabled,
                                    onClick = onNext,
                                    modifier = Modifier.size(48.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.SkipNext,
                                        contentDescription = "Next",
                                        tint = Color.White,
                                        modifier = Modifier.size(30.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VrModeOptionChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        colors =
            ButtonDefaults.buttonColors(
                containerColor = if (selected) Color.White else Color.White.copy(alpha = 0.14f),
                contentColor = if (selected) Color.Black else Color.White,
            ),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 8.dp),
        modifier = modifier,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
        )
    }
}

private fun formatDuration(durationMs: Long): String {
    val totalSeconds = (durationMs.coerceAtLeast(0L) / 1000L)
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return if (hours > 0L) {
        "$hours:${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}"
    } else {
        "${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}"
    }
}

@Preview(widthDp = 1000, heightDp = 600)
@Composable
private fun QuestVideoControlsBarPreview() {
    MelodifyTheme {
        QuestVideoControlsBarContent(
            title = "Sample Cinema Video.mp4",
            isPlaying = true,
            progress = 0.35f,
            durationMs = 540_000L,
            isShuffle = false,
            playMode = PlayMode.REPEAT_ALL,
            currentVolume = 10,
            maxVolume = 15,
            brightness = 0.65f,
            canAdjustBrightness = true,
            projection = QuestVideoProjection.Flat,
            stereoMode = QuestVideoStereoMode.Mono,
            videoScale = QUEST_VIDEO_DEFAULT_SCALE,
            showVrModeControls = true,
            controlsEnabled = true,
            isDoubleSpeed = false,
            isPassthroughEnabled = true,
            onPrevious = {},
            onSeekBackward = {},
            onPlayPause = {},
            onSeekForward = {},
            onNext = {},
            onToggleShuffle = {},
            onTogglePlayMode = {},
            onVolumeChange = {},
            onToggleMute = {},
            onBrightnessChange = {},
            onRequestBrightnessPermission = {},
            onProjectionChange = {},
            onStereoModeChange = {},
            onVideoScaleChange = {},
            onSeekTo = {},
            onToggleSpeed = {},
            onTogglePassthrough = {},
            onRecenterView = {},
            onDismissOverlay = {},
        )
    }
}
