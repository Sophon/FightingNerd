package io.github.sophon.obs.app.service

import io.github.sophon.obs.LogUseCase
import io.github.sophon.obs.app.model.LogLevel
import io.github.sophon.obs.app.outPort.WriteLogPort

internal class LogService(
    private val writeLogPort: WriteLogPort,
) : LogUseCase {

    override fun d(tag: String, throwable: Throwable?, message: () -> String) {
        writeLogPort.write(level = LogLevel.DEBUG, tag = tag, throwable = throwable, message = message)
    }

    override fun i(tag: String, throwable: Throwable?, message: () -> String) {
        writeLogPort.write(level = LogLevel.INFO, tag = tag, throwable = throwable, message = message)
    }

    override fun w(tag: String, throwable: Throwable?, message: () -> String) {
        writeLogPort.write(level = LogLevel.WARN, tag = tag, throwable = throwable, message = message)
    }

    override fun e(tag: String, throwable: Throwable?, message: () -> String) {
        writeLogPort.write(level = LogLevel.ERROR, tag = tag, throwable = throwable, message = message)
    }
}
