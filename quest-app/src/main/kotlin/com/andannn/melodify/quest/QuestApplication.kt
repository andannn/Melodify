/*
 * Copyright 2026, the Melodify project contributors
 * SPDX-License-Identifier: Apache-2.0
 */
package com.andannn.melodify.quest

import android.app.Application
import com.andannn.melodify.core.data.domainImplModule
import com.andannn.melodify.core.syncer.di.syncerModule
import io.github.aakira.napier.DebugAntilog
import io.github.aakira.napier.Napier
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.GlobalContext.startKoin

class QuestApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) {
            Napier.base(DebugAntilog())
        }

        Napier.d { "QuestApplication onCreate" }

        startKoin {
            androidContext(this@QuestApplication)
            modules(
                buildList {
                    add(domainImplModule)
                    add(syncerModule)
                },
            )
        }
    }
}
