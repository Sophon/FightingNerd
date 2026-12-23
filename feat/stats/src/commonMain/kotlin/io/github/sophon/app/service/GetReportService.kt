package io.github.sophon.app.service

import io.github.oshai.kotlinlogging.KotlinLogging
import io.github.sophon.GetReportUseCase
import io.github.sophon.app.outPort.MonthReportPort
import io.github.sophon.core.architecture.Result
import io.github.sophon.core.architecture.onError
import io.github.sophon.model.DailyReport
import io.github.sophon.model.StatsError

internal class GetReportService(
    private val dayRolloverService: DayRolloverService,
    private val monthReportPort: MonthReportPort,
) : GetReportUseCase {
    private val logger = KotlinLogging.logger {}

    override suspend fun invoke(): Result<List<DailyReport>, StatsError> {
        val result = dayRolloverService
            .withCurrentReport { monthReportPort.loadMonth() }
            .onError { error -> logger.error { error.errors.joinToString() } }
        return result
    }
}
