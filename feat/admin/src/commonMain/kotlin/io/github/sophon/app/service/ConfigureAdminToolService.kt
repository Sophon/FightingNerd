package io.github.sophon.app.service

import io.github.sophon.ConfigureAdminToolUseCase
import io.github.sophon.app.outPort.AdminListPort
import io.github.sophon.app.outPort.AdminLogPort
import io.github.sophon.core.architecture.EmptyResult
import io.github.sophon.core.architecture.onError
import io.github.sophon.core.architecture.onSuccess
import io.github.sophon.model.AdminError

internal class ConfigureAdminToolService(
    private val adminListPort: AdminListPort,
    private val logPort: AdminLogPort,
): ConfigureAdminToolUseCase {
    override fun invoke(adminIdList: List<String>): EmptyResult<AdminError> {
        val result = adminListPort.save(adminIdList)
            .onSuccess { logPort.i(tag = TAG) { "${adminIdList.size} admins" } }
            .onError { error -> logPort.e(tag = TAG) { error.toString() } }
        return result
    }


    private companion object {
        const val TAG = "ConfigureAdminToolService"
    }
}
