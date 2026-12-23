package io.github.sophon.discord.adapter.outbound.obs

import io.github.sophon.discord.app.outPort.LogPort
import io.github.sophon.obs.LogUseCase

internal class ObsAdapter(
    private val logUseCase: LogUseCase,
): LogPort {
    override fun d(tag: String, throwable: Throwable?, message: () -> String) {
        logUseCase.d(tag = tag, throwable = throwable, message = message)
    }

    override fun i(tag: String, throwable: Throwable?, message: () -> String) {
        logUseCase.i(tag = tag, throwable = throwable, message = message)
    }

    override fun w(tag: String, throwable: Throwable?, message: () -> String) {
        logUseCase.w(tag = tag, throwable = throwable, message = message)
    }

    override fun e(tag: String, throwable: Throwable?, message: () -> String) {
        logUseCase.e(tag = tag, throwable = throwable, message = message)
    }
}
