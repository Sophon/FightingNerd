package io.github.sophon.obs.app.service

import io.github.sophon.core.architecture.EmptyResult
import io.github.sophon.core.architecture.Result
import io.github.sophon.obs.PublishDailyReportUseCase
import io.github.sophon.obs.app.outPort.LogEventPort
import io.github.sophon.obs.model.DailyUsage
import io.github.sophon.obs.model.ObservabilityError

internal class PublishDailyReportService(
    private val logEventPort: LogEventPort,
) : PublishDailyReportUseCase {
    // we log twice, one for the text report, one numeric for the graph
    override suspend fun invoke(dailyUsage: DailyUsage): EmptyResult<ObservabilityError> {
        logEventPort.apply {
            log(dailyUsage.toSummaryReport())
            log(dailyUsage.toCommandBreakdownReport())
        }
        return Result.Success(Unit)
    }


    private fun DailyUsage.toSummaryReport(): String {
        val line = "$METRIC_TAG date=$date usage=${totalUsage()} errors=$errorCount"
        return line
    }

    private fun DailyUsage.toCommandBreakdownReport(): String {
        val partList = (
            listOf("$TEXT_TAG date=$date") +
                usageList.map { it.toText() } +
                "errors: $errorCount" +
                "total: ${totalUsage()}"
        )
        val line = partList.joinToString(separator = SEPARATOR)
        return line
    }

    private fun DailyUsage.totalUsage(): Long {
        val total = usageList.sumOf { it.count } + errorCount
        return total
    }

    private fun DailyUsage.Usage.toText(): String {
        val text = if (game == null) {
            "$command: $count"
        } else {
            "$game $command: $count"
        }
        return text
    }
}


private const val METRIC_TAG = "daily_report"
private const val TEXT_TAG = "daily_report_text"
private const val SEPARATOR = "; "
