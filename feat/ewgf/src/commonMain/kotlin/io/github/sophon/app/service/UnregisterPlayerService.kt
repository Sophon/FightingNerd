package io.github.sophon.app.service

import io.github.oshai.kotlinlogging.KotlinLogging
import io.github.sophon.UnregisterPlayerUseCase
import io.github.sophon.app.outPort.DeletePlayerPort
import io.github.sophon.core.architecture.EmptyResult
import io.github.sophon.core.architecture.mapError
import io.github.sophon.core.architecture.onError
import io.github.sophon.core.architecture.onSuccess
import io.github.sophon.model.EwgfError

internal class UnregisterPlayerService(
    private val deletePlayerPort: DeletePlayerPort,
): UnregisterPlayerUseCase {
    private val logger = KotlinLogging.logger {}

    override suspend fun invoke(discordId: String): EmptyResult<EwgfError> {
        val result = deletePlayerPort.delete(discordId)
            .mapError { error -> EwgfError.Database(error) }
            .onSuccess { logger.info { "unregistered: $discordId" } }
            .onError { error -> logger.error { "$discordId: $error" } }
        return result
    }
}
