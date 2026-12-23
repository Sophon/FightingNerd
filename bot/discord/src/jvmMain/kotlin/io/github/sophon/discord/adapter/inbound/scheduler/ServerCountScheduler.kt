package io.github.sophon.discord.adapter.inbound.scheduler

import io.github.oshai.kotlinlogging.KotlinLogging
import io.github.sophon.core.architecture.onError
import io.github.sophon.discord.TIME_SERVER_COUNT_INTERVAL_H
import io.github.sophon.discord.inPort.PostServerCountUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlin.time.Duration.Companion.hours

internal class ServerCountScheduler(
    private val scheduler: Scheduler,
    private val coroutineScope: CoroutineScope,
    private val postServerCountUseCase: PostServerCountUseCase,
) {
    private val logger = KotlinLogging.logger {}

    fun start() {
        scheduler.start(period = TIME_SERVER_COUNT_INTERVAL_H.hours) { postServerCountUseCase() }
            .onEach { result -> result.onError { error -> logger.error { "Server count failed: $error" } } }
            .launchIn(coroutineScope)
    }
}
