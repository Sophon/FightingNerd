package io.github.sophon.obs.app.service

import io.github.sophon.core.architecture.EmptyResult
import io.github.sophon.obs.PublishServerCountUseCase
import io.github.sophon.obs.app.outPort.LogEventPort
import io.github.sophon.obs.model.ObservabilityError
import io.github.sophon.obs.model.ServerCount

internal class PublishServerCountService(
    private val logEventPort: LogEventPort,
) : PublishServerCountUseCase {
    override suspend fun invoke(serverCount: ServerCount): EmptyResult<ObservabilityError> {
        TODO("Not yet implemented")
    }
}
