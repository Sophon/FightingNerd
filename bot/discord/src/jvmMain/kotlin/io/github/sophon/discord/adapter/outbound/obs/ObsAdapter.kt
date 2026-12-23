package io.github.sophon.discord.adapter.outbound.obs

import io.github.sophon.core.architecture.EmptyResult
import io.github.sophon.core.architecture.mapError
import io.github.sophon.discord.app.model.BotError
import io.github.sophon.discord.app.model.ServerCount
import io.github.sophon.discord.app.model.UsageReport
import io.github.sophon.discord.app.outPort.PostObsReportPort
import io.github.sophon.discord.app.outPort.PostObsServerCountPort
import io.github.sophon.obs.PublishDailyReportUseCase
import io.github.sophon.obs.PublishServerCountUseCase

internal class ObsAdapter(
    private val publishDailyReportUseCase: PublishDailyReportUseCase,
    private val publishServerCountUseCase: PublishServerCountUseCase,
): PostObsReportPort, PostObsServerCountPort {
    override suspend fun post(usageReport: UsageReport): EmptyResult<BotError> {
        val result = publishDailyReportUseCase(usageReport.toDailyUsage())
            .mapError { it.toDomainError() }
        return result
    }

    override suspend fun post(serverCount: ServerCount): EmptyResult<BotError> {
        val result = publishServerCountUseCase(serverCount.toObs())
            .mapError { it.toDomainError() }
        return result
    }
}
