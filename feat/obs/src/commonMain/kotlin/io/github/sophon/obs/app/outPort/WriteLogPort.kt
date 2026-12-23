package io.github.sophon.obs.app.outPort

import io.github.sophon.obs.app.model.LogLevel

internal interface WriteLogPort {
    fun write(level: LogLevel, tag: String, throwable: Throwable?, message: () -> String)
}
