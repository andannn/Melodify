/*
 * Copyright 2026, the Melodify project contributors
 * SPDX-License-Identifier: Apache-2.0
 */
package com.andannn.melodify.quest

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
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
import com.andannn.melodify.domain.UserPreferenceRepository
import com.andannn.melodify.quest.ui.QuestRootUiState
import com.andannn.melodify.quest.ui.QuestRootView
import com.andannn.melodify.shared.compose.common.theme.MelodifyTheme
import com.andannn.melodify.shared.compose.usecase.startSyncMediaLibraryIfNeeded
import com.meta.spatial.compose.ComposeFeature
import com.meta.spatial.compose.ComposeViewPanelRegistration
import com.meta.spatial.core.Entity
import com.meta.spatial.core.Pose
import com.meta.spatial.core.SpatialFeature
import com.meta.spatial.core.Vector3
import com.meta.spatial.runtime.ReferenceSpace
import com.meta.spatial.toolkit.AppSystemActivity
import com.meta.spatial.toolkit.DpDisplayOptions
import com.meta.spatial.toolkit.Grabbable
import com.meta.spatial.toolkit.Panel
import com.meta.spatial.toolkit.PanelRegistration
import com.meta.spatial.toolkit.QuadShapeOptions
import com.meta.spatial.toolkit.Transform
import com.meta.spatial.toolkit.UIPanelSettings
import com.meta.spatial.toolkit.Visible
import com.meta.spatial.vr.VRFeature
import io.github.aakira.napier.Napier
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject

private const val TAG = "QuestMainActivity"
private const val REQUEST_CODE_PERMISSIONS = 1001
private const val REQUEST_CODE_DELETE_MEDIA = 1002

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
    private val userPreferenceRepository: UserPreferenceRepository by inject()
    private val mediaFileDeleteHelper: MediaFileDeleteHelper by inject()
    private val syncWorkHelper: SyncWorkHelper by inject()
    private val syncer: MediaLibrarySyncRepository by inject()

    private val deleteHelper: AndroidMediaFileDeleteHelper
        get() = mediaFileDeleteHelper as AndroidMediaFileDeleteHelper

    private val activityScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var permissionGranted by mutableStateOf(false)
    private var connectionState by mutableStateOf(BrowserConnectionState.Connecting)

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

    override fun onDestroy() {
        super.onDestroy()
        deleteHelper.launchDeleteRequest = null
        mediaBrowserManager.disConnect()
        activityScope.cancel()
    }

    override fun registerFeatures(): List<SpatialFeature> =
        listOf(
            VRFeature(this),
            ComposeFeature(),
        )

    override fun registerPanels(): List<PanelRegistration> =
        listOf(
            ComposeViewPanelRegistration(
                registrationId = R.id.panel_quest_root,
                composeViewCreator = { _, context ->
                    ComposeView(context).apply {
                        setContent {
                            MelodifyTheme {
                                val rootUiState =
                                    when {
                                        !permissionGranted -> QuestRootUiState.PermissionRequired
                                        connectionState == BrowserConnectionState.Error -> QuestRootUiState.ConnectionFailed
                                        connectionState == BrowserConnectionState.Ready -> QuestRootUiState.Ready
                                        else -> QuestRootUiState.Connecting
                                    }

                                QuestRootView(
                                    uiState = rootUiState,
                                    onRequestPermission = ::requestMissingPermissions,
                                    onRetryConnect = ::connectMediaBrowser,
                                )
                            }
                        }
                    }
                },
                settingsCreator = { _ ->
                    UIPanelSettings(
                        shape = QuadShapeOptions(width = 1.6f, height = 1.0f),
                        display = DpDisplayOptions(width = 1280f, height = 800f),
                    )
                },
            ),
        )

    override fun onSceneReady() {
        super.onSceneReady()

        scene.setReferenceSpace(ReferenceSpace.LOCAL)
        scene.enablePassthrough(false)

        Entity.create(
            listOf(
                Panel(R.id.panel_quest_root),
                Transform(Pose(Vector3(0f, 0f, 1.8f))),
                Visible(true),
                Grabbable(),
            ),
        )
    }

    private fun connectMediaBrowser() {
        activityScope.launch {
            connectionState = BrowserConnectionState.Connecting
            try {
                mediaBrowserManager.connect()
                connectionState = BrowserConnectionState.Ready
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

    private fun isPermissionGranted(): Boolean =
        runtimePermissions.all { permission ->
            ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED
        }
}
