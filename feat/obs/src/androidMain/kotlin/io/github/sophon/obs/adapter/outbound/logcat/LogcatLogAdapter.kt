package io.github.sophon.obs.adapter.outbound.logcat

import android.util.Log
import io.github.sophon.obs.app.model.LogLevel
import io.github.sophon.obs.app.outPort.WriteLogPort

internal class LogcatLogAdapter : WriteLogPort {

    override fun write(level: LogLevel, tag: String, throwable: Throwable?, message: () -> String) {
        when (level) {
            LogLevel.DEBUG -> Log.d(tag, message(), throwable)
            LogLevel.INFO -> Log.i(tag, message(), throwable)
            LogLevel.WARN -> Log.w(tag, message(), throwable)
            LogLevel.ERROR -> Log.e(tag, message(), throwable)
        }
    }
}
