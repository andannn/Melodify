/*
 * Copyright 2025, the Melodify project contributors
 * SPDX-License-Identifier: Apache-2.0
 */
package com.andannn.melodify.util.mediadelete

import android.app.Activity
import android.content.Context
import android.content.IntentSender
import android.media.MediaScannerConnection
import android.net.Uri
import android.provider.MediaStore
import com.andannn.melodify.domain.MediaContentRepository
import com.andannn.melodify.domain.MediaFileDeleteHelper
import com.andannn.melodify.domain.model.AudioItemModel
import com.andannn.melodify.domain.model.MediaItemModel
import com.andannn.melodify.domain.model.VideoItemModel
import io.github.aakira.napier.Napier
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.File

private const val TAG = "AndroidMediaFileDeleteHelper"

class AndroidMediaFileDeleteHelper(
    private val context: Context,
    private val mediaLibraryRepository: MediaContentRepository,
) : MediaFileDeleteHelper {
    var launchDeleteRequest: ((IntentSender) -> Unit)? = null

    private val resolver get() = context.contentResolver
    private var currentCompleter: CompletableDeferred<Int>? = null
    private val mutex = Mutex()

    override suspend fun deleteMedias(mediaList: List<MediaItemModel>): MediaFileDeleteHelper.Result =
        mutex.withLock {
            val launcher = launchDeleteRequest
            if (launcher == null) {
                Napier.w(tag = TAG) { "launchDeleteRequest is not set." }
                return@withLock MediaFileDeleteHelper.Result.Failed
            }

            val completer = CompletableDeferred<Int>()
            currentCompleter = completer

            try {
                val uriList =
                    mediaList.map { itemModel ->
                        when (itemModel) {
                            is AudioItemModel -> Uri.parse(itemModel.source)
                            is VideoItemModel -> Uri.parse(itemModel.source)
                            else -> error("Not supported")
                        }
                    }

                val pendingIntent =
                    MediaStore.createDeleteRequest(
                        resolver,
                        uriList,
                    )
                Napier.d(tag = TAG) { "request delete uriList: $uriList" }
                launcher.invoke(pendingIntent.intentSender)
                val resultCode = completer.await()
                if (resultCode == Activity.RESULT_OK) {
                    Napier.d(tag = TAG) { "delete success" }
                    val paths =
                        mediaList
                            .mapNotNull { item ->
                                val path =
                                    when (item) {
                                        is AudioItemModel -> item.path
                                        is VideoItemModel -> item.path
                                        else -> error("Not support")
                                    }
                                File(path).parentFile?.path
                            }.distinct()
                            .toTypedArray()

                    // Mark file as deleted.
                    mediaList.filterIsInstance<AudioItemModel>().let {
                        mediaLibraryRepository.markMediaAsDeleted(it.map { itemModel -> itemModel.id })
                    }
                    mediaList.filterIsInstance<VideoItemModel>().let {
                        mediaLibraryRepository.markVideoAsDeleted(it.map { itemModel -> itemModel.id })
                    }

                    // Side Effect to re-scan MediaStore.
                    Napier.d(tag = TAG) { "scan start ${paths.toList()}" }
                    MediaScannerConnection.scanFile(
                        context,
                        paths,
                        arrayOf("audio/*", "video/*"),
                    ) { _, _ ->
                        Napier.d(tag = TAG) { "scan finished. ${Thread.currentThread().name}" }
                    }
                    MediaFileDeleteHelper.Result.Success
                } else {
                    MediaFileDeleteHelper.Result.Denied
                }
            } catch (e: Exception) {
                Napier.e(tag = TAG, throwable = e) { "delete failed" }
                MediaFileDeleteHelper.Result.Failed
            } finally {
                currentCompleter = null
            }
        }

    fun onResult(resultCode: Int) {
        Napier.d(tag = TAG) { "activity resultCode=$resultCode" }
        currentCompleter?.complete(resultCode)
    }
}
