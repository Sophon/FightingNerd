package io.github.sophon.obs

import io.github.sophon.obs.app.model.LogDropRuleList
import io.github.sophon.obs.app.service.LogService
import io.github.sophon.obs.model.LogDropRule
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val obsModule: Module = module {
    includes(platformModule)

    singleOf(::LogService).bind<LogUseCase>()
}

fun obsDropRulesModule(dropRuleList: List<LogDropRule>): Module = module {
    single { LogDropRuleList(dropRuleList) }
}

internal expect val platformModule: Module
