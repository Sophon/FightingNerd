package io.github.sophon.app.service

import io.github.oshai.kotlinlogging.KotlinLogging
import io.github.sophon.GetCurrentReportUseCase
import io.github.sophon.core.architecture.Result
import io.github.sophon.core.architecture.onError
import io.github.sophon.model.DailyReport
import io.github.sophon.model.StatsError

internal class GetCurrentReportService(
    private val dayRolloverService: DayRolloverService,
) : GetCurrentReportUseCase {
    private val logger = KotlinLogging.logger {}

    override suspend fun invoke(): Result<DailyReport, StatsError> {
        val result = dayRolloverService
            .withCurrentReport { currentReport -> Result.Success(currentReport) }
            .onError { error -> logger.error { error.errors.joinToString() } }
        return result
    }
}
