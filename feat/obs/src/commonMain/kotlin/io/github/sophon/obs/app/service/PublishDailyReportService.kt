package io.github.sophon.obs.app.service

import io.github.sophon.core.architecture.EmptyResult
import io.github.sophon.obs.PublishDailyReportUseCase
import io.github.sophon.obs.app.outPort.LogEventPort
import io.github.sophon.obs.model.DailyUsage
import io.github.sophon.obs.model.ObservabilityError

internal class PublishDailyReportService(
    private val logEventPort: LogEventPort,
) : PublishDailyReportUseCase {
    override suspend fun invoke(dailyUsage: DailyUsage): EmptyResult<ObservabilityError> {
        TODO("Not yet implemented")
    }
}
