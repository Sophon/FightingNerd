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
            log(dailyUsage.toMetricLine())
            log(dailyUsage.toTextLine())
        }
        return Result.Success(Unit)
    }


    private fun DailyUsage.toMetricLine(): String {
        val usage = usageList.sumOf { it.count }
        val line = "$METRIC_TAG date=$date usage=$usage errors=$errorCount"
        return line
    }

    private fun DailyUsage.toTextLine(): String {
        val usageText = usageList.joinToString(separator = SEPARATOR) { it.toText() }
        val line = "$TEXT_TAG date=$date$SEPARATOR$usageText${SEPARATOR}errors: $errorCount"
        return line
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
