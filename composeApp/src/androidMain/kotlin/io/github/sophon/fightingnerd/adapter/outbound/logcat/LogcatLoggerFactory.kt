package io.github.sophon.fightingnerd.adapter.outbound.logcat

import android.util.Log
import io.github.oshai.kotlinlogging.KLogger
import io.github.oshai.kotlinlogging.KLoggerFactory
import io.github.oshai.kotlinlogging.KLoggingEventBuilder
import io.github.oshai.kotlinlogging.Level
import io.github.oshai.kotlinlogging.Marker

/**
 * kotlin-logging's own Android backend gates on `Log.isLoggable`, which hides debug logs unless set per tag via adb
 */
internal object LogcatLoggerFactory : KLoggerFactory {
    override fun logger(name: String): KLogger {
        val logger = LogcatLogger(name)
        return logger
    }
}

private class LogcatLogger(
    override val name: String,
) : KLogger {
    private val tag = name.substringAfterLast('.')

    override fun at(level: Level, marker: Marker?, block: KLoggingEventBuilder.() -> Unit) {
        val event = KLoggingEventBuilder().apply(block)
        val message = event.message.orEmpty()
        when (level) {
            Level.TRACE -> Log.v(tag, message, event.cause)
            Level.DEBUG -> Log.d(tag, message, event.cause)
            Level.INFO -> Log.i(tag, message, event.cause)
            Level.WARN -> Log.w(tag, message, event.cause)
            Level.ERROR -> Log.e(tag, message, event.cause)
            Level.OFF -> Unit
        }
    }

    override fun isLoggingEnabledFor(level: Level, marker: Marker?): Boolean {
        val isEnabled = (level != Level.OFF)
        return isEnabled
    }
}
