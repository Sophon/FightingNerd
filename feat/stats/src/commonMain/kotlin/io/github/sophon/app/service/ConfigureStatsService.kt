package io.github.sophon.app.service

import io.github.oshai.kotlinlogging.KotlinLogging
import io.github.sophon.ConfigureStatsUseCase
import io.github.sophon.app.outPort.PrepareStoragePort
import io.github.sophon.core.architecture.EmptyResult
import io.github.sophon.core.architecture.onError
import io.github.sophon.model.StatsError

internal class ConfigureStatsService(
    private val prepareStoragePort: PrepareStoragePort,
) : ConfigureStatsUseCase {
    private val logger = KotlinLogging.logger {}

    override suspend fun invoke(): EmptyResult<StatsError> {
        val result = prepareStoragePort.prepare()
            .onError { error -> logger.error { error.errors.joinToString() } }
        return result
    }
}
