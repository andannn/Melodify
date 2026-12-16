/*
 * Copyright 2026, the Melodify project contributors
 * SPDX-License-Identifier: Apache-2.0
 */
package com.andannn.melodify.quest

import android.content.Context
import android.content.Intent
import android.database.ContentObserver
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlin.math.roundToInt

/**
 * Reads and writes Horizon OS system display brightness via [Settings.System.SCREEN_BRIGHTNESS].
 */
internal class QuestSystemBrightness(
    private val context: Context,
) {
    fun canWrite(): Boolean = Settings.System.canWrite(context)

    fun openWriteSettings() {
        val intent =
            Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS).apply {
                data = Uri.parse("package:${context.packageName}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        context.startActivity(intent)
    }

    fun getBrightness(): Float {
        val raw = Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, 128)
        return (raw / 255f).coerceIn(MIN_BRIGHTNESS, 1f)
    }

    fun setBrightness(fraction: Float) {
        if (!canWrite()) return
        val clamped = fraction.coerceIn(MIN_BRIGHTNESS, 1f)
        val raw = (clamped * 255f).roundToInt().coerceIn(5, 255)
        Settings.System.putInt(
            context.contentResolver,
            Settings.System.SCREEN_BRIGHTNESS_MODE,
            Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL,
        )
        Settings.System.putInt(
            context.contentResolver,
            Settings.System.SCREEN_BRIGHTNESS,
            raw,
        )
    }

    fun observeBrightness(): Flow<Float> =
        callbackFlow {
            val uri = Settings.System.getUriFor(Settings.System.SCREEN_BRIGHTNESS)
            val observer =
                object : ContentObserver(Handler(Looper.getMainLooper())) {
                    override fun onChange(selfChange: Boolean) {
                        trySend(getBrightness())
                    }
                }
            context.contentResolver.registerContentObserver(uri, false, observer)
            trySend(getBrightness())
            awaitClose {
                context.contentResolver.unregisterContentObserver(observer)
            }
        }

    private companion object {
        const val MIN_BRIGHTNESS = 0.02f
    }
}
