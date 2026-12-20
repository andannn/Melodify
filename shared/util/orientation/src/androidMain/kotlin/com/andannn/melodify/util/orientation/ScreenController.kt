/*
 * Copyright 2025, the Melodify project contributors
 * SPDX-License-Identifier: Apache-2.0
 */
package com.andannn.melodify.util.orientation

import android.app.Activity
import android.content.pm.ActivityInfo

@Suppress("ktlint:standard:function-naming")
fun ScreenOrientationController(activity: Activity): ScreenOrientationController = ScreenOrientationControllerImpl(activity)

private class ScreenOrientationControllerImpl(
    private val activity: Activity,
) : ScreenOrientationController {
    override fun requestLandscape() {
        activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
    }

    override fun isRequestLandscape(): Boolean = activity.requestedOrientation == ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE

    override fun cancelRequest() {
        activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
    }
}
