package io.github.sophon.obs

import io.github.sophon.core.architecture.EmptyResult
import io.github.sophon.obs.model.DailyUsage
import io.github.sophon.obs.model.ObservabilityError
import io.github.sophon.obs.model.ServerCount

interface PublishDailyReportUseCase {
    suspend operator fun invoke(dailyUsage: DailyUsage): EmptyResult<ObservabilityError>
}

interface PublishServerCountUseCase {
    suspend operator fun invoke(serverCount: ServerCount): EmptyResult<ObservabilityError>
}
