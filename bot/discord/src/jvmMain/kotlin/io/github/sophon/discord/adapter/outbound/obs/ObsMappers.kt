package io.github.sophon.discord.adapter.outbound.obs

import io.github.sophon.discord.adapter.outbound.stats.FAILED_COMMAND_NAME
import io.github.sophon.discord.app.model.BotError
import io.github.sophon.discord.app.model.ServerCount
import io.github.sophon.discord.app.model.UsageReport
import io.github.sophon.obs.model.DailyUsage
import io.github.sophon.obs.model.ObservabilityError
import io.github.sophon.obs.model.ServerCount as ObsServerCount

/**
 * Failures are recorded by stats as a usage of [FAILED_COMMAND_NAME] - they're split out into [DailyUsage.errorCount].
 */
internal fun UsageReport.toDailyUsage(): DailyUsage {
    val (failedList, usedList) = usageList.partition { usage -> usage.command == FAILED_COMMAND_NAME }
    val dailyUsage = DailyUsage(
        date = date,
        usageList = usedList.map { usage -> usage.toObs() },
        errorCount = failedList.sumOf { usage -> usage.count },
    )
    return dailyUsage
}

internal fun ServerCount.toObs(): ObsServerCount {
    val serverCount = ObsServerCount(
        date = date,
        serverCount = serverCount,
        userCount = userCount,
    )
    return serverCount
}

internal fun ObservabilityError.toDomainError(): BotError {
    val botError = when (this) {
        is ObservabilityError.Unknown -> BotError.ObsError(error.toString())
    }
    return botError
}


private fun UsageReport.Usage.toObs(): DailyUsage.Usage {
    val usage = DailyUsage.Usage(
        game = game,
        command = command,
        count = count,
    )
    return usage
}
