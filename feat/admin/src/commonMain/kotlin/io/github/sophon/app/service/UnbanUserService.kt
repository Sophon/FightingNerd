package io.github.sophon.app.service

import io.github.oshai.kotlinlogging.KotlinLogging
import io.github.sophon.UnbanUserUseCase
import io.github.sophon.app.outPort.AdminListPort
import io.github.sophon.app.outPort.BanPort
import io.github.sophon.core.architecture.EmptyResult
import io.github.sophon.core.architecture.Result
import io.github.sophon.core.architecture.mapError
import io.github.sophon.core.architecture.onError
import io.github.sophon.core.architecture.onSuccess
import io.github.sophon.model.AdminError
import io.github.sophon.model.UnbanRequest

internal class UnbanUserService(
    private val adminListPort: AdminListPort,
    private val banPort: BanPort,
): UnbanUserUseCase {
    private val logger = KotlinLogging.logger {}

    override suspend fun invoke(unbanRequest: UnbanRequest): EmptyResult<AdminError> {
        if (adminListPort.isAdmin(unbanRequest.issuerId).not()) {
            return Result.Error(AdminError.PermissionDenied)
        }

        val result = banPort.unban(unbanRequest.offenderId)
            .mapError { error -> AdminError.Database(error) }
            .onSuccess { logger.info { "Unbanned ${unbanRequest.offenderId}" } }
            .onError { error -> logger.error { "${unbanRequest.offenderId}: $error" } }
        return result
    }
}
