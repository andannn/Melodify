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
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.andannn.melodify.core.player.MediaBrowserManager
import com.andannn.melodify.core.syncer.MediaLibrarySyncRepository
import com.andannn.melodify.core.syncer.SyncJobService
import com.andannn.melodify.core.syncer.SyncWorkHelper
import com.andannn.melodify.domain.MediaFileDeleteHelper
import com.andannn.melodify.domain.UserPreferenceRepository
import com.andannn.melodify.shared.compose.common.model.MediaBrowserConnectionState
import com.andannn.melodify.shared.compose.common.theme.MelodifyTheme
import com.andannn.melodify.shared.compose.common.widgets.ConnectFailedAlertDialog
import com.andannn.melodify.shared.compose.usecase.startSyncMediaLibraryIfNeeded
import com.andannn.melodify.ui.LocalScreenOrientationController
import com.andannn.melodify.ui.LocalSystemUiController
import com.andannn.melodify.ui.app.MelodifyApp
import com.andannn.melodify.ui.player.LocalPlayerStateHolder
import com.andannn.melodify.ui.player.PlayerStateHolder
import com.andannn.melodify.util.brightness.AndroidBrightnessController
import com.andannn.melodify.util.brightness.LocalBrightnessController
import com.andannn.melodify.util.immersive.NoActionSystemUiController
import com.andannn.melodify.util.mediadelete.AndroidMediaFileDeleteHelper
import com.andannn.melodify.util.orientation.ScreenOrientationController
import io.github.aakira.napier.Napier
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject

private const val TAG = "QuestPanelActivity"

private val panelRuntimePermissions =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        listOf(Manifest.permission.READ_MEDIA_AUDIO, Manifest.permission.READ_MEDIA_VIDEO)
    } else {
        listOf(Manifest.permission.READ_EXTERNAL_STORAGE)
    }

private object NoOpScreenOrientationController : ScreenOrientationController {
    override fun requestLandscape() = Unit

    override fun isRequestLandscape(): Boolean = false

    override fun cancelRequest() = Unit
}

/**
 * 2D desktop panel activity for Meta Horizon OS hybrid mode, reusing [MelodifyApp].
 */
class QuestPanelActivity : ComponentActivity() {
    private val mediaBrowserManager: MediaBrowserManager by inject()
    private val userPreferenceRepository: UserPreferenceRepository by inject()
    private val mediaFileDeleteHelper: MediaFileDeleteHelper by inject()
    private val syncWorkHelper: SyncWorkHelper by inject()
    private val syncer: MediaLibrarySyncRepository by inject()

    private val deleteHelper: AndroidMediaFileDeleteHelper
        get() = mediaFileDeleteHelper as AndroidMediaFileDeleteHelper

    private var connectionState by mutableStateOf<MediaBrowserConnectionState>(MediaBrowserConnectionState.Init)
    private var isSwitchingMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Napier.d(tag = TAG) { "onCreate() savedInstanceState=$savedInstanceState" }

        SyncJobService.scheduleSyncLibraryJob(this)
        syncWorkHelper.registerPeriodicSyncWork(this)

        val deleteIntentSenderLauncher: ActivityResultLauncher<IntentSenderRequest> =
            registerForActivityResult(
                contract = ActivityResultContracts.StartIntentSenderForResult(),
            ) { result ->
                deleteHelper.onResult(result.resultCode)
            }
        deleteHelper.launchDeleteRequest = { intentSender ->
            deleteIntentSenderLauncher.launch(
                IntentSenderRequest.Builder(intentSender).build(),
            )
        }

        connectMediaBrowser()

        setContent {
            var permissionGranted by remember {
                mutableStateOf(isPermissionGranted())
            }
            val permissionLauncher =
                rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestMultiplePermissions(),
                    onResult = { results ->
                        results.forEach { (_, granted) ->
                            if (!granted) {
                                finish()
                            }
                        }
                        permissionGranted = true
                    },
                )

            if (!permissionGranted) {
                LaunchedEffect(Unit) {
                    panelRuntimePermissions
                        .filter { permission ->
                            ContextCompat.checkSelfPermission(
                                this@QuestPanelActivity,
                                permission,
                            ) == PackageManager.PERMISSION_DENIED
                        }.let { missing ->
                            Napier.d(tag = TAG) { "requesting permissions: $missing" }
                            permissionLauncher.launch(missing.toTypedArray())
                        }
                }
            }

            LaunchedEffect(permissionGranted) {
                if (permissionGranted && savedInstanceState == null) {
                    syncIfNeeded()
                }
            }

            MelodifyTheme {
                CompositionLocalProvider(
                    LocalPlayerStateHolder provides retain { PlayerStateHolder() },
                    LocalScreenOrientationController provides NoOpScreenOrientationController,
                    LocalBrightnessController provides AndroidBrightnessController(this),
                    LocalSystemUiController provides NoActionSystemUiController,
                ) {
                    when (connectionState) {
                        MediaBrowserConnectionState.Init -> Unit

                        is MediaBrowserConnectionState.Error -> {
                            ConnectFailedAlertDialog(
                                onDismiss = { finish() },
                            )
                        }

                        MediaBrowserConnectionState.Ready -> {
                            MelodifyApp(
                                extraHomeActions = {
                                    IconButton(onClick = ::switchToImmersiveMode) {
                                        Icon(
                                            imageVector = Icons.Rounded.OpenInFull,
                                            contentDescription = "Switch to Immersive Mode",
                                        )
                                    }
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        deleteHelper.launchDeleteRequest = null
        if (!isSwitchingMode) {
            mediaBrowserManager.disConnect()
        }
    }

    private fun connectMediaBrowser() {
        lifecycleScope.launch {
            connectionState = MediaBrowserConnectionState.Init
            try {
                mediaBrowserManager.connect()
                connectionState = MediaBrowserConnectionState.Ready
            } catch (e: TimeoutCancellationException) {
                Napier.d(tag = TAG) { "connect error: $e" }
                connectionState = MediaBrowserConnectionState.Error(e)
            }
        }
    }

    private fun switchToImmersiveMode() {
        isSwitchingMode = true
        startActivity(Intent(this, QuestMainActivity::class.java))
        finish()
    }

    private suspend fun syncIfNeeded() {
        context(syncer, userPreferenceRepository) {
            startSyncMediaLibraryIfNeeded()
        }
    }

    private fun isPermissionGranted(): Boolean =
        panelRuntimePermissions.all { permission ->
            ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED
        }
}
