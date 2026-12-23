package io.github.sophon.obs

import io.github.sophon.obs.adapter.outbound.log.KotlinLoggingLogEventAdapter
import io.github.sophon.obs.app.outPort.LogEventPort
import io.github.sophon.obs.app.service.PublishDailyReportService
import io.github.sophon.obs.app.service.PublishServerCountService
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val obsModule = module {
    singleOf(::PublishDailyReportService) { bind<PublishDailyReportUseCase>() }
    singleOf(::PublishServerCountService) { bind<PublishServerCountUseCase>() }
    singleOf(::KotlinLoggingLogEventAdapter) { bind<LogEventPort>() }
}
