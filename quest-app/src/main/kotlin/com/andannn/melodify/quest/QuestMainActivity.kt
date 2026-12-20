/*
 * Copyright 2026, the Melodify project contributors
 * SPDX-License-Identifier: Apache-2.0
 */
package com.andannn.melodify.quest

import android.Manifest
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.core.content.ContextCompat
import com.andannn.melodify.util.mediadelete.AndroidMediaFileDeleteHelper
import com.andannn.melodify.core.player.MediaBrowserManager
import com.andannn.melodify.core.syncer.MediaLibrarySyncRepository
import com.andannn.melodify.core.syncer.SyncJobService
import com.andannn.melodify.core.syncer.SyncWorkHelper
import com.andannn.melodify.domain.MediaFileDeleteHelper
import com.andannn.melodify.domain.PlayerStateMonitoryRepository
import com.andannn.melodify.domain.UserPreferenceRepository
import com.andannn.melodify.domain.model.AudioItemModel
import com.andannn.melodify.domain.model.VideoItemModel
import com.andannn.melodify.quest.ui.QuestAudioCoverPanel
import com.andannn.melodify.quest.ui.QuestLibraryPanel
import com.andannn.melodify.quest.ui.QuestLibraryPanelUiState
import com.andannn.melodify.quest.ui.QuestVideoControlsBar
import com.andannn.melodify.quest.ui.QuestVideoProjection
import com.andannn.melodify.quest.ui.QuestVideoSettings
import com.andannn.melodify.quest.ui.QuestVideoStereoMode
import com.andannn.melodify.quest.ui.isImmersive
import com.andannn.melodify.shared.compose.common.theme.MelodifyTheme
import com.andannn.melodify.shared.compose.usecase.startSyncMediaLibraryIfNeeded
import com.andannn.melodify.util.volumn.VolumeController
import com.meta.spatial.compose.ComposeFeature
import com.meta.spatial.compose.ComposeViewPanelRegistration
import com.meta.spatial.core.Entity
import com.meta.spatial.core.Pose
import com.meta.spatial.core.Quaternion
import com.meta.spatial.core.Query
import com.meta.spatial.core.SpatialFeature
import com.meta.spatial.core.SystemBase
import com.meta.spatial.core.Vector3
import com.meta.spatial.runtime.ButtonBits
import com.meta.spatial.runtime.ReferenceSpace
import com.meta.spatial.runtime.StereoMode
import com.meta.spatial.toolkit.AppSystemActivity
import com.meta.spatial.toolkit.Controller
import com.meta.spatial.toolkit.CylinderShapeOptions
import com.meta.spatial.toolkit.DpDisplayOptions
import com.meta.spatial.toolkit.Equirect180ShapeOptions
import com.meta.spatial.toolkit.Equirect360ShapeOptions
import com.meta.spatial.toolkit.Grabbable
import com.meta.spatial.toolkit.MediaPanelRenderOptions
import com.meta.spatial.toolkit.MediaPanelSettings
import com.meta.spatial.toolkit.Panel
import com.meta.spatial.toolkit.PanelRegistration
import com.meta.spatial.toolkit.PixelDisplayOptions
import com.meta.spatial.toolkit.QuadShapeOptions
import com.meta.spatial.toolkit.Scale
import com.meta.spatial.toolkit.Transform
import com.meta.spatial.toolkit.TransformParent
import com.meta.spatial.toolkit.UIPanelSettings
import com.meta.spatial.toolkit.VideoSurfacePanelRegistration
import com.meta.spatial.toolkit.Visible
import com.meta.spatial.vr.VRFeature
import com.meta.spatial.vr.VrInputSystemType
import io.github.aakira.napier.Napier
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject

private const val TAG = "QuestMainActivity"
private const val REQUEST_CODE_PERMISSIONS = 1001
private const val REQUEST_CODE_DELETE_MEDIA = 1002
private const val OVERLAY_RAYCAST_DISTANCE = 5f

val DEFAULT_FLAT_VIDEO_POSE = Pose(Vector3(0f, 0.15f, 2.5f))
val DEFAULT_AUDIO_COVER_LOCAL_POSE = Pose(Vector3(0f, 0.12f, 0f))
val DEFAULT_VIDEO_CONTROLS_POSE = Pose(Vector3(0f, -0.50f, -0.35f))
val IMMERSIVE_VIDEO_CONTROLS_POSE = Pose(Vector3(0f, -0.28f, 1.85f))
val CENTER_LIBRARY_LOCAL_POSE = Pose(Vector3(0f, -0.05f, -0.50f))
val DEFAULT_LIBRARY_LOCAL_POSE =
    Pose(
        Vector3(-1.75f, -0.05f, -0.50f),
        Quaternion.lookRotationAroundY(Vector3(-1.75f, 0f, 2.0f)),
    )
val IMMERSIVE_LIBRARY_LOCAL_POSE =
    Pose(
        Vector3(-1.75f, 0.10f, 2.00f),
        Quaternion.lookRotationAroundY(Vector3(-1.75f, 0f, 2.0f)),
    )

private val runtimePermissions =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        listOf(Manifest.permission.READ_MEDIA_AUDIO, Manifest.permission.READ_MEDIA_VIDEO)
    } else {
        listOf(Manifest.permission.READ_EXTERNAL_STORAGE)
    }

private enum class BrowserConnectionState {
    Connecting,
    Ready,
    Error,
}

/**
 * Spatial entry activity for Meta Quest using Meta Spatial SDK.
 */
class QuestMainActivity : AppSystemActivity() {
    private val mediaBrowserManager: MediaBrowserManager by inject()
    private val playerStateMonitoryRepository: PlayerStateMonitoryRepository by inject()
    private val userPreferenceRepository: UserPreferenceRepository by inject()
    private val mediaFileDeleteHelper: MediaFileDeleteHelper by inject()
    private val syncWorkHelper: SyncWorkHelper by inject()
    private val syncer: MediaLibrarySyncRepository by inject()
    private val volumeController: VolumeController by inject()

    private val deleteHelper: AndroidMediaFileDeleteHelper
        get() = mediaFileDeleteHelper as AndroidMediaFileDeleteHelper

    private val activityScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var permissionGranted by mutableStateOf(false)
    private var connectionState by mutableStateOf(BrowserConnectionState.Connecting)
    private var canAdjustBrightness by mutableStateOf(false)
    private var videoSurface: Surface? = null

    private val systemBrightness by lazy { QuestSystemBrightness(this) }
    private val currentVolumeFlow by lazy {
        volumeController
            .getCurrentVolumeFlow()
            .stateIn(activityScope, SharingStarted.Lazily, initialValue = volumeController.getCurrentVolume())
    }

    private val maxVolume by lazy { volumeController.getMaxVolume().coerceAtLeast(1) }
    private val brightnessFlow by lazy {
        systemBrightness
            .observeBrightness()
            .stateIn(activityScope, SharingStarted.Lazily, initialValue = systemBrightness.getBrightness())
    }

    private val isOverlayUiVisibleFlow = MutableStateFlow(true)
    private val isPassthroughEnabledFlow = MutableStateFlow(false)
    private val recenterViewRequests = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    private val videoSettingFlow = MutableStateFlow(QuestVideoSettings())

    private val playingMediaFlow =
        playerStateMonitoryRepository
            .getPlayingMediaStateFlow()
            .stateIn(activityScope, SharingStarted.Lazily, null)

    private val isVideoPlayingFlow =
        playingMediaFlow
            .map { it is VideoItemModel }
            .stateIn(activityScope, SharingStarted.Lazily, false)

    private val playingAudioFlow =
        playingMediaFlow
            .map { it as? AudioItemModel }
            .stateIn(activityScope, SharingStarted.Lazily, null)

    private val isAudioPlayingFlow =
        playingMediaFlow
            .map { it is AudioItemModel }
            .stateIn(activityScope, SharingStarted.Lazily, false)

    private val isMediaPlayingFlow =
        playingMediaFlow
            .map { it is VideoItemModel || it is AudioItemModel }
            .stateIn(activityScope, SharingStarted.Lazily, false)

    private val isImmersiveFlow =
        combine(videoSettingFlow, isVideoPlayingFlow) { settings, isVideo ->
            isVideo && settings.projection.isImmersive
        }.stateIn(activityScope, SharingStarted.Lazily, false)

    private val currentScaleFlow =
        combine(videoSettingFlow, isImmersiveFlow) { settings, isImmersive ->
            if (isImmersive) 1f else settings.scale
        }.stateIn(activityScope, SharingStarted.Lazily, 1f)

    private val libraryPanelVisibleFlow =
        combine(isMediaPlayingFlow, isOverlayUiVisibleFlow) { isPlaying, overlayVisible ->
            !isPlaying || overlayVisible
        }.stateIn(activityScope, SharingStarted.Lazily, true)

    private val controlsPanelVisibleFlow =
        combine(isMediaPlayingFlow, isOverlayUiVisibleFlow) { isPlaying, overlayVisible ->
            isPlaying && overlayVisible
        }.stateIn(activityScope, SharingStarted.Lazily, false)

    private val videoPanelRegistrationIdFlow =
        videoSettingFlow
            .map { videoPanelRegistrationId(it.projection, it.stereoMode) }
            .stateIn(activityScope, SharingStarted.Lazily, R.id.panel_quest_video)

    private val libraryLocalPoseFlow =
        combine(isMediaPlayingFlow, isImmersiveFlow) { isMediaPlaying, isImmersive ->
            when {
                !isMediaPlaying -> CENTER_LIBRARY_LOCAL_POSE
                isImmersive -> IMMERSIVE_LIBRARY_LOCAL_POSE
                else -> DEFAULT_LIBRARY_LOCAL_POSE
            }
        }.stateIn(activityScope, SharingStarted.Lazily, CENTER_LIBRARY_LOCAL_POSE)

    private val controlsLocalPoseFlow =
        isImmersiveFlow
            .map { isImmersive ->
                if (isImmersive) IMMERSIVE_VIDEO_CONTROLS_POSE else DEFAULT_VIDEO_CONTROLS_POSE
            }.stateIn(activityScope, SharingStarted.Lazily, DEFAULT_VIDEO_CONTROLS_POSE)

    private val effectivePassthroughEnabledFlow =
        combine(isPassthroughEnabledFlow, isImmersiveFlow) { enabled, isImmersive ->
            enabled && !isImmersive
        }.stateIn(activityScope, SharingStarted.Lazily, false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Napier.d(tag = TAG) { "onCreate() savedInstanceState=$savedInstanceState" }

        SyncJobService.scheduleSyncLibraryJob(this)
        syncWorkHelper.registerPeriodicSyncWork(this)
        deleteHelper.launchDeleteRequest = { intentSender ->
            startIntentSenderForResult(
                intentSender,
                REQUEST_CODE_DELETE_MEDIA,
                null,
                0,
                0,
                0,
            )
        }

        connectMediaBrowser()

        permissionGranted = isPermissionGranted()
        canAdjustBrightness = systemBrightness.canWrite()
        if (permissionGranted) {
            if (savedInstanceState == null) {
                launchSyncIfNeeded()
            }
        } else {
            requestMissingPermissions()
        }
    }

    @Deprecated("Deprecated in Android Activity API; required by AppSystemActivity")
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray,
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_CODE_PERMISSIONS) {
            val allGranted = grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED } && isPermissionGranted()
            permissionGranted = allGranted
            if (allGranted) {
                launchSyncIfNeeded()
            }
        }
    }

    @Deprecated("Deprecated in Android Activity API; required by AppSystemActivity")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?,
    ) {
        if (requestCode == REQUEST_CODE_DELETE_MEDIA) {
            deleteHelper.onResult(resultCode)
        } else {
            super.onActivityResult(requestCode, resultCode, data)
        }
    }

    override fun onResume() {
        super.onResume()
        canAdjustBrightness = systemBrightness.canWrite()
    }

    override fun onDestroy() {
        super.onDestroy()
        deleteHelper.launchDeleteRequest = null
        if (connectionState == BrowserConnectionState.Ready) {
            mediaBrowserManager.mediaBrowser.clearVideoSurface(videoSurface)
        }
        videoSurface = null
        mediaBrowserManager.disConnect()
        activityScope.cancel()
    }

    override fun registerFeatures(): List<SpatialFeature> =
        listOf(
            VRFeature(this, inputSystemType = VrInputSystemType.SIMPLE_CONTROLLER),
            ComposeFeature(),
        )

    override fun registerPanels(): List<PanelRegistration> =
        buildList {
            add(
                ComposeViewPanelRegistration(
                    registrationId = R.id.panel_quest_library,
                    composeViewCreator = { _, context ->
                        ComposeView(context).apply {
                            setContent {
                                MelodifyTheme(darkTheme = true) {
                                    val libraryUiState =
                                        when {
                                            !permissionGranted -> QuestLibraryPanelUiState.PermissionRequired
                                            connectionState == BrowserConnectionState.Error -> QuestLibraryPanelUiState.ConnectionFailed
                                            connectionState == BrowserConnectionState.Ready -> QuestLibraryPanelUiState.Ready
                                            else -> QuestLibraryPanelUiState.Connecting
                                        }

                                    QuestLibraryPanel(
                                        uiState = libraryUiState,
                                        onRequestPermission = ::requestMissingPermissions,
                                        onRetryConnect = ::connectMediaBrowser,
                                    )
                                }
                            }
                        }
                    },
                    settingsCreator = { _ ->
                        UIPanelSettings(
                            shape = QuadShapeOptions(width = 1.15f, height = 1.25f),
                            display = DpDisplayOptions(width = 520f, height = 580f),
                        )
                    },
                ),
            )
            for (projection in QuestVideoProjection.entries) {
                for (stereoMode in QuestVideoStereoMode.entries) {
                    add(
                        VideoSurfacePanelRegistration(
                            registrationId = videoPanelRegistrationId(projection, stereoMode),
                            surfaceConsumer = { _, surface ->
                                Napier.d(tag = TAG) { "VideoSurface ready ($projection/$stereoMode): $surface" }
                                videoSurface = surface
                                if (connectionState == BrowserConnectionState.Ready) {
                                    mediaBrowserManager.mediaBrowser.setVideoSurface(surface)
                                }
                            },
                            settingsCreator = { _ ->
                                createVideoPanelSettings(
                                    projection = projection,
                                    stereoMode = stereoMode,
                                )
                            },
                        ),
                    )
                }
            }
            add(
                ComposeViewPanelRegistration(
                    registrationId = R.id.panel_quest_audio_cover,
                    composeViewCreator = { _, context ->
                        ComposeView(context).apply {
                            setContent {
                                MelodifyTheme(darkTheme = true) {
                                    val playingAudio by playingAudioFlow.collectAsState()
                                    QuestAudioCoverPanel(audio = playingAudio)
                                }
                            }
                        }
                    },
                    settingsCreator = { _ ->
                        UIPanelSettings(
                            shape = QuadShapeOptions(width = 1.0f, height = 1.15f),
                            display = DpDisplayOptions(width = 480f, height = 560f),
                        )
                    },
                ),
            )
            add(
                ComposeViewPanelRegistration(
                    registrationId = R.id.panel_quest_video_controls,
                    composeViewCreator = { _, context ->
                        ComposeView(context).apply {
                            setContent {
                                MelodifyTheme(darkTheme = true) {
                                    val isPassthroughEnabled by effectivePassthroughEnabledFlow.collectAsState()
                                    val isVideoPlaying by isVideoPlayingFlow.collectAsState()
                                    val videoSettings by videoSettingFlow.collectAsState()
                                    val brightness by brightnessFlow.collectAsState()
                                    val currentVolume by currentVolumeFlow.collectAsState()
                                    QuestVideoControlsBar(
                                        currentVolume = currentVolume,
                                        maxVolume = maxVolume,
                                        onVolumeChange = volumeController::setVolume,
                                        brightness = brightness,
                                        canAdjustBrightness = canAdjustBrightness,
                                        onBrightnessChange = systemBrightness::setBrightness,
                                        onRequestBrightnessPermission = systemBrightness::openWriteSettings,
                                        projection = videoSettings.projection,
                                        stereoMode = videoSettings.stereoMode,
                                        videoScale = videoSettings.scale,
                                        showVrModeControls = isVideoPlaying,
                                        onProjectionChange = { projection ->
                                            videoSettingFlow.update { it.copy(projection = projection) }
                                        },
                                        onStereoModeChange = { stereoMode ->
                                            videoSettingFlow.update { it.copy(stereoMode = stereoMode) }
                                        },
                                        onVideoScaleChange = { scale ->
                                            videoSettingFlow.update { it.copy(scale = scale) }
                                        },
                                        isPassthroughEnabled = isPassthroughEnabled,
                                        onTogglePassthrough = {
                                            isPassthroughEnabledFlow.update { !it }
                                        },
                                        onSwitchToDesktop = ::switchToDesktopPanel,
                                        onRecenterView = {
                                            recenterViewRequests.tryEmit(Unit)
                                        },
                                        onDismissOverlay = {
                                            isOverlayUiVisibleFlow.value = false
                                        },
                                    )
                                }
                            }
                        }
                    },
                    settingsCreator = { _ ->
                        UIPanelSettings(
                            shape = QuadShapeOptions(width = 1.5f, height = 0.90f),
                            display = DpDisplayOptions(width = 1000f, height = 600f),
                        )
                    },
                ),
            )
        }

    override fun onSceneReady() {
        super.onSceneReady()

        scene.setReferenceSpace(ReferenceSpace.LOCAL)

        val videoPanelEntity =
            Entity.create(
                listOf(
                    Panel(R.id.panel_quest_video),
                    Transform(DEFAULT_FLAT_VIDEO_POSE),
                    Scale(Vector3(1f, 1f, 1f)),
                    Visible(false),
                    Grabbable(),
                ),
            )

        val uiAnchorEntity =
            Entity.create(
                listOf(
                    Transform(Pose()),
                    Scale(Vector3(1f, 1f, 1f)),
                    TransformParent(videoPanelEntity),
                ),
            )

        val libraryPanelEntity =
            Entity.create(
                listOf(
                    Panel(R.id.panel_quest_library),
                    Transform(CENTER_LIBRARY_LOCAL_POSE),
                    TransformParent(uiAnchorEntity),
                ),
            )

        val audioCoverPanelEntity =
            Entity.create(
                listOf(
                    Panel(R.id.panel_quest_audio_cover),
                    Transform(DEFAULT_AUDIO_COVER_LOCAL_POSE),
                    TransformParent(uiAnchorEntity),
                    Visible(false),
                ),
            )

        val controlsPanelEntity =
            Entity.create(
                listOf(
                    Panel(R.id.panel_quest_video_controls),
                    Transform(DEFAULT_VIDEO_CONTROLS_POSE),
                    TransformParent(uiAnchorEntity),
                    Visible(false),
                ),
            )

        activityScope.launch {
            isVideoPlayingFlow.collect { isVideo ->
                videoPanelEntity.setComponent(Visible(isVideo))
            }
        }

        activityScope.launch {
            isAudioPlayingFlow.collect { isAudio ->
                audioCoverPanelEntity.setComponent(Visible(isAudio))
            }
        }

        activityScope.launch {
            libraryLocalPoseFlow.collect { pose ->
                libraryPanelEntity.setComponent(Transform(pose))
            }
        }

        activityScope.launch {
            controlsLocalPoseFlow.collect { pose ->
                controlsPanelEntity.setComponent(Transform(pose))
            }
        }

        activityScope.launch {
            libraryPanelVisibleFlow.collect { visible ->
                libraryPanelEntity.setComponent(Visible(visible))
            }
        }

        activityScope.launch {
            controlsPanelVisibleFlow.collect { visible ->
                controlsPanelEntity.setComponent(Visible(visible))
            }
        }

        activityScope.launch {
            effectivePassthroughEnabledFlow.collect { enabled ->
                scene.enablePassthrough(enabled)
            }
        }

        activityScope.launch {
            videoPanelRegistrationIdFlow.collect { registrationId ->
                videoPanelEntity.setComponent(Panel(registrationId))
            }
        }

        activityScope.launch {
            currentScaleFlow.collect { scale ->
                videoPanelEntity.setComponent(Scale(Vector3(scale, scale, scale)))
                val inverseScale = 1f / scale
                uiAnchorEntity.setComponent(Scale(Vector3(inverseScale, inverseScale, inverseScale)))
            }
        }

        activityScope.launch {
            isImmersiveFlow.collect { isImmersive ->
                videoPanelEntity.setComponent(Grabbable(enabled = !isImmersive))
            }
        }

        activityScope.launch {
            merge(
                isImmersiveFlow,
                recenterViewRequests.map { isImmersiveFlow.value },
            ).collect { isImmersive ->
                val headPose = computeHeadPose()
                val targetPose = if (isImmersive) headPose else headPose * DEFAULT_FLAT_VIDEO_POSE
                videoPanelEntity.setComponent(Transform(targetPose))
            }
        }

        systemManager.registerSystem(
            object : SystemBase() {
                override fun execute() {
                    if (!isMediaPlayingFlow.value) return
                    val controllers = Query.where { has(Controller.id) }.eval()
                    for (entity in controllers) {
                        val controller = entity.getComponent<Controller>()
                        if (!controller.isActive) continue
                        val triggerReleased =
                            controller.isReleased(ButtonBits.ButtonTriggerL) ||
                                controller.isReleased(ButtonBits.ButtonTriggerR)
                        if (!triggerReleased) continue

                        if (!isOverlayUiVisibleFlow.value) {
                            isOverlayUiVisibleFlow.value = true
                            break
                        }

                        // Ignore triggers aimed at interactive UI panels so clicking buttons
                        // or controls does not immediately dismiss the overlay.
                        val hitEntity =
                            entity.tryGetComponent<Transform>()?.transform?.let { pose ->
                                val origin = pose.t
                                val end = origin + (pose.q * Vector3(0f, 0f, OVERLAY_RAYCAST_DISTANCE))
                                scene.lineSegmentIntersect(origin, end)?.entity
                            }
                        if (hitEntity != libraryPanelEntity && hitEntity != controlsPanelEntity) {
                            isOverlayUiVisibleFlow.value = false
                            break
                        }
                    }
                }
            },
        )
    }

    private fun computeHeadPose(): Pose {
        val viewerPose = scene.getViewerPose()
        val forward = viewerPose.q * Vector3(0f, 0f, 1f)
        val up =
            if (kotlin.math.abs(forward.y) > 0.98f) {
                viewerPose.q * Vector3(0f, 1f, 0f)
            } else {
                Vector3(0f, 1f, 0f)
            }
        return Pose(viewerPose.t, Quaternion.lookRotation(forward, up))
    }

    private fun videoPanelRegistrationId(
        projection: QuestVideoProjection,
        stereoMode: QuestVideoStereoMode,
    ): Int =
        when (projection) {
            QuestVideoProjection.Flat ->
                when (stereoMode) {
                    QuestVideoStereoMode.Mono -> R.id.panel_quest_video
                    QuestVideoStereoMode.SideBySide -> R.id.panel_quest_video_flat_sbs
                    QuestVideoStereoMode.TopBottom -> R.id.panel_quest_video_flat_ou
                }

            QuestVideoProjection.Curved ->
                when (stereoMode) {
                    QuestVideoStereoMode.Mono -> R.id.panel_quest_video_curved_mono
                    QuestVideoStereoMode.SideBySide -> R.id.panel_quest_video_curved_sbs
                    QuestVideoStereoMode.TopBottom -> R.id.panel_quest_video_curved_ou
                }

            QuestVideoProjection.Vr180 ->
                when (stereoMode) {
                    QuestVideoStereoMode.Mono -> R.id.panel_quest_video_180_mono
                    QuestVideoStereoMode.SideBySide -> R.id.panel_quest_video_180_sbs
                    QuestVideoStereoMode.TopBottom -> R.id.panel_quest_video_180_ou
                }

            QuestVideoProjection.Vr360 ->
                when (stereoMode) {
                    QuestVideoStereoMode.Mono -> R.id.panel_quest_video_360_mono
                    QuestVideoStereoMode.SideBySide -> R.id.panel_quest_video_360_sbs
                    QuestVideoStereoMode.TopBottom -> R.id.panel_quest_video_360_ou
                }
        }

    private fun createVideoPanelSettings(
        projection: QuestVideoProjection,
        stereoMode: QuestVideoStereoMode,
    ): MediaPanelSettings {
        val shape =
            when (projection) {
                QuestVideoProjection.Flat -> QuadShapeOptions(width = 2.4f, height = 1.35f)
                QuestVideoProjection.Curved -> CylinderShapeOptions(radius = 3.0f, width = 2.4f, height = 1.35f)
                QuestVideoProjection.Vr180 -> Equirect180ShapeOptions(radius = 8.0f)
                QuestVideoProjection.Vr360 -> Equirect360ShapeOptions(radius = 8.0f)
            }
        val sdkStereoMode =
            when (stereoMode) {
                QuestVideoStereoMode.Mono -> StereoMode.None
                QuestVideoStereoMode.SideBySide -> StereoMode.LeftRight
                QuestVideoStereoMode.TopBottom -> StereoMode.UpDown
            }
        return MediaPanelSettings(
            shape = shape,
            display = PixelDisplayOptions(width = 3840, height = 2160),
            rendering = MediaPanelRenderOptions(stereoMode = sdkStereoMode),
        )
    }

    private fun connectMediaBrowser() {
        activityScope.launch {
            connectionState = BrowserConnectionState.Connecting
            try {
                mediaBrowserManager.connect()
                connectionState = BrowserConnectionState.Ready
                videoSurface?.let { surface ->
                    mediaBrowserManager.mediaBrowser.setVideoSurface(surface)
                }
            } catch (e: TimeoutCancellationException) {
                Napier.d(tag = TAG) { "connect error: $e" }
                connectionState = BrowserConnectionState.Error
            }
        }
    }

    private fun requestMissingPermissions() {
        val missing =
            runtimePermissions.filter { permission ->
                ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_DENIED
            }
        if (missing.isEmpty()) {
            permissionGranted = true
            launchSyncIfNeeded()
        } else {
            Napier.d(tag = TAG) { "requesting permissions: $missing" }
            requestPermissions(missing.toTypedArray(), REQUEST_CODE_PERMISSIONS)
        }
    }

    private fun launchSyncIfNeeded() {
        activityScope.launch {
            context(syncer, userPreferenceRepository) {
                startSyncMediaLibraryIfNeeded()
            }
        }
    }

    private fun switchToDesktopPanel() {
        if (connectionState == BrowserConnectionState.Ready) {
            mediaBrowserManager.mediaBrowser.clearVideoSurface(videoSurface)
        }

        val appContext = applicationContext
        val panelIntent =
            Intent(appContext, QuestPanelActivity::class.java).apply {
                action = Intent.ACTION_MAIN
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        val pendingPanelIntent =
            PendingIntent.getActivity(
                appContext,
                0,
                panelIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        val homeIntent =
            Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_HOME)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                putExtra("extra_launch_in_home_pending_intent", pendingPanelIntent)
            }
        startActivity(homeIntent)
        finish()
    }

    private fun isPermissionGranted(): Boolean =
        runtimePermissions.all { permission ->
            ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED
        }
}
