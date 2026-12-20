/*
 * Copyright 2025, the Melodify project contributors
 * SPDX-License-Identifier: Apache-2.0
 */
package com.andannn.melodify.shared.compose.common.model

sealed class MediaBrowserConnectionState {
    data class Error(
        private val e: Exception,
    ) : MediaBrowserConnectionState()

    data object Ready : MediaBrowserConnectionState()

    data object Init : MediaBrowserConnectionState()
}
