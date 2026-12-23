package io.github.sophon.fightingnerd

import android.app.Application
import io.github.oshai.kotlinlogging.KotlinLoggingConfiguration
import io.github.sophon.fightingnerd.adapter.outbound.logcat.LogcatLoggerFactory
import io.github.sophon.fightingnerd.adapter.outbound.revenueCat.initRevenueCat
import org.koin.android.ext.koin.androidContext

fun androidAppInit(application: Application) {
    KotlinLoggingConfiguration.loggerFactory = LogcatLoggerFactory

    initKoin {
        androidContext(application)
    }

    initRevenueCat(BuildKonfig.REVENUECAT_API_KEY)
}
