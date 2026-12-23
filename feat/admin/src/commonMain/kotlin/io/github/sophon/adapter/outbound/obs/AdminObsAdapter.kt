package io.github.sophon.adapter.outbound.obs

import io.github.sophon.app.outPort.AdminLogPort
import io.github.sophon.obs.LogUseCase

internal class AdminObsAdapter(
    private val logUseCase: LogUseCase,
) : AdminLogPort {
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
