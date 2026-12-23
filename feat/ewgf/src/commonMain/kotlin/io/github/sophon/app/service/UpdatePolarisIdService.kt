package io.github.sophon.app.service

import io.github.oshai.kotlinlogging.KotlinLogging
import io.github.sophon.UpdatePolarisIdUseCase
import io.github.sophon.app.outPort.UpdatePolarisIdPort
import io.github.sophon.app.util.toPolarisId
import io.github.sophon.core.architecture.EmptyResult
import io.github.sophon.core.architecture.mapError
import io.github.sophon.core.architecture.onError
import io.github.sophon.core.architecture.onSuccess
import io.github.sophon.model.EwgfError
import io.github.sophon.model.Player

internal class UpdatePolarisIdService(
    private val updatePolarisIdPort: UpdatePolarisIdPort,
): UpdatePolarisIdUseCase {
    private val logger = KotlinLogging.logger {}

    override suspend fun invoke(player: Player): EmptyResult<EwgfError> {
        val polarisId = player.polarisId.toPolarisId()

        val result = updatePolarisIdPort.update(discordId = player.discordId, polarisId = polarisId)
            .mapError { error -> EwgfError.Database(error) }
            .onSuccess { logger.info { "updated: ${player.discordId} - $polarisId" } }
            .onError { error -> logger.error { "${player.discordId}: $error" } }
        return result
    }
}
