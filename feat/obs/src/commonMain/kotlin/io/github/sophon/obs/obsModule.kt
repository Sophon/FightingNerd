package io.github.sophon.obs

import io.github.sophon.obs.app.model.LogDropRuleList
import io.github.sophon.obs.app.service.LogService
import io.github.sophon.obs.model.LogDropRule
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

/**
 * @param dropRuleList logs matching any rule are dropped before reaching any output; JVM only for now
 */
fun obsModule(dropRuleList: List<LogDropRule> = emptyList()): Module = module {
    includes(platformModule)

    single { LogDropRuleList(dropRuleList) }
    singleOf(::LogService).bind<LogUseCase>()
}

internal expect val platformModule: Module
