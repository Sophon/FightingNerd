package io.github.sophon.obs.app.service

import io.github.sophon.core.architecture.EmptyResult
import io.github.sophon.core.architecture.ExcludeFromCoverage
import io.github.sophon.core.architecture.Result
import io.github.sophon.obs.PublishServerCountUseCase
import io.github.sophon.obs.app.outPort.LogEventPort
import io.github.sophon.obs.model.ObservabilityError
import io.github.sophon.obs.model.ServerCount

@ExcludeFromCoverage("plain port call")
internal class PublishServerCountService(
    private val logEventPort: LogEventPort,
) : PublishServerCountUseCase {
    override suspend fun invoke(serverCount: ServerCount): EmptyResult<ObservabilityError> {
        logEventPort.log(serverCount.toMetricLine())
        return Result.Success(Unit)
    }


    private fun ServerCount.toMetricLine(): String {
        val line = "$METRIC_TAG date=$date servers=$serverCount users=$userCount"
        return line
    }
}


private const val METRIC_TAG = "server_count"
