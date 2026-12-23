package io.github.sophon.app.service

import io.github.sophon.UnbanUserUseCase
import io.github.sophon.app.outPort.AdminListPort
import io.github.sophon.app.outPort.AdminLogPort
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
    private val logPort: AdminLogPort,
): UnbanUserUseCase {
    override suspend fun invoke(unbanRequest: UnbanRequest): EmptyResult<AdminError> {
        if (adminListPort.isAdmin(unbanRequest.issuerId).not()) {
            return Result.Error(AdminError.PermissionDenied)
        }

        val result = banPort.unban(unbanRequest.offenderId)
            .mapError { error -> AdminError.Database(error) }
            .onSuccess { logPort.i(tag = TAG) { "Unbanned ${unbanRequest.offenderId}" } }
            .onError { error -> logPort.e(tag = TAG) { "${unbanRequest.offenderId}: $error" } }
        return result
    }


    private companion object {
        const val TAG = "UnbanUserService"
    }
}
