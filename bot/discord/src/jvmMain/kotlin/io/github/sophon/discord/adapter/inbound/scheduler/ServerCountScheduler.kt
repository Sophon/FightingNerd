package io.github.sophon.discord.adapter.inbound.scheduler

import io.github.oshai.kotlinlogging.KotlinLogging
import io.github.sophon.core.architecture.onError
import io.github.sophon.discord.inPort.PostServerCountUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

internal class ServerCountScheduler(
    private val scheduler: Scheduler,
    private val coroutineScope: CoroutineScope,
    private val postServerCountUseCase: PostServerCountUseCase,
) {
    private val logger = KotlinLogging.logger {}

    fun start() {
        scheduler.startTwiceDaily { postServerCountUseCase() }
            .onEach { result -> result.onError { error -> logger.error { "Server count failed: $error" } } }
            .launchIn(coroutineScope)
    }
}
