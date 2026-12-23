package io.github.sophon.discord.app.service

import io.github.sophon.core.architecture.ExcludeFromCoverage
import io.github.sophon.discord.app.outPort.LogPort
import io.github.sophon.discord.inPort.LogUseCase

@ExcludeFromCoverage("Logging")
internal class LogServiceImpl(
    private val logPort: LogPort,
) : LogUseCase {
    override fun d(tag: String, throwable: Throwable?, message: () -> String) {
        logPort.d(tag = tag, throwable = throwable, message = message)
    }

    override fun i(tag: String, throwable: Throwable?, message: () -> String) {
        logPort.i(tag = tag, throwable = throwable, message = message)
    }

    override fun w(tag: String, throwable: Throwable?, message: () -> String) {
        logPort.w(tag = tag, throwable = throwable, message = message)
    }

    override fun e(tag: String, throwable: Throwable?, message: () -> String) {
        logPort.e(tag = tag, throwable = throwable, message = message)
    }
}
