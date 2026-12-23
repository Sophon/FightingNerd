package io.github.sophon.app.service

import io.github.oshai.kotlinlogging.KotlinLogging
import io.github.sophon.ConfigureAdminToolUseCase
import io.github.sophon.app.outPort.AdminListPort
import io.github.sophon.core.architecture.EmptyResult
import io.github.sophon.core.architecture.onError
import io.github.sophon.core.architecture.onSuccess
import io.github.sophon.model.AdminError

internal class ConfigureAdminToolService(
    private val adminListPort: AdminListPort,
): ConfigureAdminToolUseCase {
    private val logger = KotlinLogging.logger {}

    override fun invoke(adminIdList: List<String>): EmptyResult<AdminError> {
        val result = adminListPort.save(adminIdList)
            .onSuccess { logger.info { "${adminIdList.size} admins" } }
            .onError { error -> logger.error { error.toString() } }
        return result
    }
}
