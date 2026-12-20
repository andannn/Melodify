/*
 * Copyright 2026, the Melodify project contributors
 * SPDX-License-Identifier: Apache-2.0
 */
package com.andannn.melodify.ui

import androidx.compose.material3.adaptive.WindowAdaptiveInfo
import androidx.compose.runtime.compositionLocalOf
import androidx.window.core.layout.WindowSizeClass

val LocalWindowAdaptiveInfo =
    compositionLocalOf<WindowAdaptiveInfo> { error("no WindowAdaptiveInfo") }

val WindowSizeClass.isMediumOrLargerWidth: Boolean
    get() = isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND)

val WindowSizeClass.isExpandedWidth: Boolean
    get() = isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND)

val WindowSizeClass.isCompactWidth: Boolean
    get() = !isMediumOrLargerWidth
